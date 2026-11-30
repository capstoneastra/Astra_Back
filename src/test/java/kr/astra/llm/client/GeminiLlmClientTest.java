package kr.astra.llm.client;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import kr.astra.global.exception.BusinessException;
import kr.astra.global.exception.ErrorCode;
import kr.astra.llm.service.StructuredJson;
import org.junit.jupiter.api.*;
import tools.jackson.databind.json.JsonMapper;

/** 로컬 HTTP 대역만 사용. 실제 Google 키나 유료 API를 호출하지 않습니다. */
class GeminiLlmClientTest {
    final StructuredJson json = new StructuredJson(JsonMapper.builder().build());
    HttpServer server;
    GeminiLlmClient client;
    String body;
    String contentType = "application/json";
    int status = 200;
    final Deque<Integer> statuses = new ConcurrentLinkedDeque<>();
    final java.util.concurrent.atomic.AtomicInteger requests = new java.util.concurrent.atomic.AtomicInteger();
    int stallAfterHeaders;
    /** 이 이름이 들어간 모델 경로만 응답 헤더를 늦게 보냄 (시간 초과 대역) */
    volatile String slowModel;
    final List<String> paths = new CopyOnWriteArrayList<>();
    final AtomicReference<String> request = new AtomicReference<>();
    final AtomicReference<String> key = new AtomicReference<>();
    final AtomicReference<String> path = new AtomicReference<>();
    final AtomicReference<String> anthropicHeader = new AtomicReference<>();
    final CountDownLatch headersSent = new CountDownLatch(1);

    @BeforeEach void setup() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/v1beta/models/", exchange -> {
            request.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            requests.incrementAndGet();
            Integer next = statuses.poll();
            int code = next == null ? status : next;
            key.set(exchange.getRequestHeaders().getFirst("x-goog-api-key"));
            path.set(exchange.getRequestURI().toString());
            paths.add(exchange.getRequestURI().getPath());
            if (slowModel != null && exchange.getRequestURI().getPath().contains(slowModel)) {
                try { Thread.sleep(3000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }
            anthropicHeader.set(exchange.getRequestHeaders().getFirst("anthropic-beta"));
            exchange.getResponseHeaders().set("Content-Type", contentType);
            exchange.sendResponseHeaders(code, 0);
            headersSent.countDown();
            try (var out = exchange.getResponseBody()) {
                if (stallAfterHeaders > 0) {
                    out.flush();
                    try { Thread.sleep(stallAfterHeaders); }
                    catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                }
                out.write(body.getBytes(StandardCharsets.UTF_8));
            } catch (java.io.IOException ignored) { /* client timeout/cancellation */ }
        });
        server.setExecutor(Executors.newCachedThreadPool()); // 느린 모델이 다음 모델 응답을 막지 않게
        server.start();
        client = client("local-test-key", Duration.ofSeconds(3));
        body = response("STOP", "정상 응답");
    }

    GeminiLlmClient client(String apiKey, Duration timeout) {
        return new GeminiLlmClient(HttpClient.newHttpClient(), apiKey, "gemini-test-model",
                URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/v1beta/"), timeout, json);
    }

    GeminiLlmClient failover(Duration timeout, LlmClient fallback, String... models) {
        return new GeminiLlmClient(HttpClient.newHttpClient(), "local-test-key", List.of(models),
                URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/v1beta/"), timeout, json,
                new LlmConcurrencyLimiter(8, Duration.ofSeconds(1)), fallback);
    }

    @AfterEach void close() { client.close(); server.stop(0); }
    LlmClient.Request input() { return new LlmClient.Request("system", "input", null, "low"); }
    String response(String finish, String text) {
        var candidate = new LinkedHashMap<String, Object>();
        candidate.put("content", Map.of("parts", List.of(Map.of("text", text))));
        if (finish != null) candidate.put("finishReason", finish);
        return json.write(Map.of("candidates", List.of(candidate), "modelVersion", "actual-gemini-version",
                "responseId", "response-1", "usageMetadata", Map.of("promptTokenCount", 3,
                        "candidatesTokenCount", 2, "thoughtsTokenCount", 1)));
    }
    String event(String data) { return "data: " + data + "\n\n"; }

    @Test void completeSendsSchemaAndSystemAndReportsActualMetadata() {
        var schema = StructuredJson.object(Map.of("name", StructuredJson.nullable("string")));
        body = response("STOP", "{\"name\":null}");
        var reply = client.complete(new LlmClient.Request("system", "input", schema, "medium"));
        var sent = json.parse(request.get());
        assertThat(sent.path("systemInstruction").path("parts").get(0).path("text").asString()).isEqualTo("system");
        assertThat(sent.path("contents").get(0).path("parts").get(0).path("text").asString()).isEqualTo("input");
        assertThat(sent.path("generationConfig").path("responseJsonSchema")).isEqualTo(json.parse(json.write(schema)));
        assertThat(sent.path("generationConfig").path("responseMimeType").asString()).isEqualTo("application/json");
        assertThat(sent.path("generationConfig").path("thinkingConfig").path("thinkingLevel").asString()).isEqualTo("MEDIUM");
        assertThat(reply).isEqualTo(new LlmClient.Reply("{\"name\":null}", "actual-gemini-version", "response-1", 3, 3));
        assertThat(key.get()).isEqualTo("local-test-key");
        assertThat(path.get()).isEqualTo("/v1beta/models/gemini-test-model:generateContent");
        assertThat(anthropicHeader.get()).isNull();
        assertThat(request.get()).doesNotContain("fallbacks", "output_config");
    }

    @Test void streamPreservesWhitespaceAndNeverEmitsThoughtParts() {
        contentType = "text/event-stream; charset=utf-8";
        body = event("{\"candidates\":[{\"content\":{\"parts\":[{\"thought\":true,\"text\":\"private reasoning\"}]}}]}")
                + event(response(null, "안녕")) + event(response(null, " ")) + event(response("STOP", "하세요"));
        List<String> chunks = new ArrayList<>();
        assertThat(client.stream(input(), chunks::add).text()).isEqualTo("안녕 하세요");
        assertThat(chunks).containsExactly("안녕", " ", "하세요");
        assertThat(path.get()).endsWith(":streamGenerateContent?alt=sse");
    }

    @Test void truncatedBlockedMalformedOrHttpFailureNeverBecomesSuccess() {
        for (String invalid : List.of(response("MAX_TOKENS", "partial"), response("SAFETY", "blocked"),
                response(null, "unfinished"), "{\"promptFeedback\":{\"blockReason\":\"SAFETY\"}}", "not json",
                response("STOP", "  "), response("STOP", "ok") + "{}")) {
            body = invalid;
            assertFailure(() -> client.complete(input()));
        }
        status = 429; body = "provider details and local-test-key";
        assertThatThrownBy(() -> client.complete(input())).isInstanceOfSatisfying(BusinessException.class,
                e -> assertThat(e.getMessage()).doesNotContain(body, "local-test-key"));
    }

    @Test void rateLimitOnLastModelIsUpstreamErrorWithoutLeakingProviderBodyOrKey() {
        // 프론트가 AI_UPSTREAM_ERROR 하나로 "AI가 지금 붐벼요"를 안내하므로 한도 초과도 502 로 돌려줌
        status = 429; body = "{\"error\":{\"code\":429,\"message\":\"Quota exceeded for local-test-key\"}}";
        assertThatThrownBy(() -> client.complete(input())).isInstanceOfSatisfying(BusinessException.class, e -> {
            assertThat(e.getErrorCode()).isEqualTo(ErrorCode.AI_UPSTREAM_ERROR);
            assertThat(e.getMessage()).doesNotContain("Quota", "local-test-key");
        });
        assertThat(requests.get()).isEqualTo(1);
    }

    @Test void globalConcurrencyLimitRejectsBeforeSendingRequest() {
        client.close();
        client = new GeminiLlmClient(HttpClient.newHttpClient(), "local-test-key", "gemini-test-model",
                URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/v1beta/"), Duration.ofSeconds(3), json,
                new LlmConcurrencyLimiter(0, Duration.ofMillis(50)));
        assertThatThrownBy(() -> client.complete(input())).isInstanceOfSatisfying(BusinessException.class,
                e -> assertThat(e.getErrorCode()).isEqualTo(ErrorCode.TOO_MANY_REQUESTS));
        assertThat(requests.get()).isZero();
    }

    @Test void overloadedOrRateLimitedModelIsNotRetriedButNextModelAnswers() {
        client.close(); client = failover(Duration.ofSeconds(3), null, "model-a", "model-b");
        for (int code : List.of(503, 429)) {
            statuses.add(code); paths.clear();
            assertThat(client.complete(input()).text()).isEqualTo("정상 응답");
            assertThat(paths).containsExactly("/v1beta/models/model-a:generateContent", "/v1beta/models/model-b:generateContent");
        }
        // 모두 붐비면 같은 모델을 다시 부르지 않고 502
        statuses.add(503); statuses.add(503); paths.clear();
        assertFailure(() -> client.complete(input()));
        assertThat(paths).hasSize(2);
    }

    @Test void timedOutModelMovesToNextModel() {
        client.close(); client = failover(Duration.ofMillis(1200), null, "slow-model", "model-b");
        slowModel = "slow-model";
        assertTimeoutPreemptively(Duration.ofSeconds(3), () -> assertThat(client.complete(input()).text()).isEqualTo("정상 응답"));
        assertThat(paths).containsExactly("/v1beta/models/slow-model:generateContent", "/v1beta/models/model-b:generateContent");
    }

    @Test void streamingSwitchesOnlyBeforeAnyTextWasSent() {
        client.close(); client = failover(Duration.ofSeconds(3), null, "model-a", "model-b");
        contentType = "text/event-stream"; body = event(response("STOP", "ok"));
        statuses.add(503);
        List<String> chunks = new ArrayList<>();
        assertThat(client.stream(input(), chunks::add).text()).isEqualTo("ok");
        assertThat(chunks).containsExactly("ok");
        assertThat(paths).hasSize(2);
    }

    @Test void claudeIsTriedLastOnlyWhenEveryGeminiModelIsBusy() {
        var claudeCalls = new java.util.concurrent.atomic.AtomicInteger();
        LlmClient claude = new LlmClient() {
            public Reply complete(Request r) { claudeCalls.incrementAndGet(); return new Reply("클로드 응답", "claude-test", "c-1", 1, 1); }
            public Reply stream(Request r, java.util.function.Consumer<String> t) { return complete(r); }
        };
        client.close(); client = failover(Duration.ofSeconds(3), claude, "model-a", "model-b");
        assertThat(client.complete(input()).text()).isEqualTo("정상 응답");
        assertThat(claudeCalls.get()).isZero();
        statuses.add(503); statuses.add(429);
        assertThat(client.complete(input()).text()).isEqualTo("클로드 응답");
        assertThat(claudeCalls.get()).isEqualTo(1);
        // 다른 오류(500)는 공급자를 바꿔도 같은 요청이라 넘기지 않음
        statuses.add(500); paths.clear();
        assertFailure(() -> client.complete(input()));
        assertThat(paths).hasSize(1);
        assertThat(claudeCalls.get()).isEqualTo(1);
    }

    @Test void overallDeadlineStopsWaitingAndSkipsRemainingModels() {
        client.close(); client = failover(Duration.ofSeconds(10), null, "slow-model", "model-b");
        slowModel = "slow-model";
        long started = System.nanoTime();
        assertFailure(() -> LlmDeadline.within(Duration.ofMillis(1500), () -> client.complete(input())));
        assertThat(Duration.ofNanos(System.nanoTime() - started)).isLessThan(Duration.ofMillis(2500));
        // 남은 시간이 1초 미만이라 두 번째 모델은 부르지 않음
        assertThat(paths).containsExactly("/v1beta/models/slow-model:generateContent");
    }

    @Test void modelOrderComesFromGeminiModelsOrFallsBackToSingleModel() {
        assertThat(GeminiLlmClient.modelList(" a , b,,a ", "x")).containsExactly("a", "b");
        assertThat(GeminiLlmClient.modelList("", "x")).containsExactly("x");
        assertThat(GeminiLlmClient.modelList(null, "x")).containsExactly("x");
    }

    @Test void streamingAndOtherErrorsAreNeverRetried() {
        contentType = "text/event-stream";
        statuses.add(503); body = event(response("STOP", "ok"));
        assertFailure(() -> client.stream(input(), t -> {}));
        assertThat(requests.get()).isEqualTo(1);
        contentType = "application/json"; status = 500; body = "{}"; requests.set(0);
        assertFailure(() -> client.complete(input()));
        assertThat(requests.get()).isEqualTo(1);
    }

    @Test void streamRequiresStopAndCompleteFrameAndPropagatesDisconnect() {
        contentType = "text/event-stream";
        body = event(response(null, "partial"));
        assertFailure(() -> client.stream(input(), text -> {}));
        body = "data: " + response("STOP", "partial");
        assertFailure(() -> client.stream(input(), text -> {}));
        body = event(response("STOP", "ok"));
        assertFailure(() -> client.stream(input(), text -> { throw new IllegalStateException("disconnected"); }));
    }

    @Test void missingKeyNeverSendsRequest() {
        client.close(); client = client("", Duration.ofSeconds(1));
        assertFailure(() -> client.complete(input()));
        assertThat(request.get()).isNull();
    }

    @Test void deadlineAlsoCoversStalledStreamBodyAfterHeaders() {
        client.close(); client = client("local-test-key", Duration.ofMillis(250));
        contentType = "text/event-stream"; stallAfterHeaders = 1200;
        body = event(response("STOP", "too late"));
        assertTimeoutPreemptively(Duration.ofSeconds(2), () -> assertFailure(() -> client.stream(input(), t -> {})));
    }

    @Test void interruptionStopsBlockedReadAndPreservesInterruptFlag() throws Exception {
        contentType = "text/event-stream"; stallAfterHeaders = 1500;
        body = event(response("STOP", "too late"));
        var result = new CompletableFuture<Boolean>();
        Thread worker = Thread.ofVirtual().start(() -> {
            try { client.stream(input(), t -> {}); result.complete(false); }
            catch (BusinessException e) { result.complete(Thread.currentThread().isInterrupted()); }
        });
        try {
            assertThat(headersSent.await(2, TimeUnit.SECONDS)).isTrue();
            worker.interrupt();
            assertThat(result.get(2, TimeUnit.SECONDS)).isTrue();
        } finally { worker.interrupt(); worker.join(2000); }
    }

    @Test void pdfAttachmentIsSentAsInlineDataBeforeTheText() {
        byte[] pdf = "%PDF-1.4 spec".getBytes(StandardCharsets.UTF_8);
        client.complete(new LlmClient.Request("system", "input", null, "low",
                List.of(new LlmClient.Attachment(LlmClient.Attachment.PDF, pdf)), null));
        var parts = json.parse(request.get()).path("contents").get(0).path("parts");
        assertThat(parts.size()).isEqualTo(2);
        assertThat(parts.get(0).path("inlineData").path("mimeType").asString()).isEqualTo("application/pdf");
        assertThat(parts.get(0).path("inlineData").path("data").asString()).isEqualTo(Base64.getEncoder().encodeToString(pdf));
        assertThat(parts.get(1).path("text").asString()).isEqualTo("input");
    }

    @Test void requestModelTimeoutOverridesTheShortDefaultOnlyForThatRequest() {
        client.close(); client = failover(Duration.ofMillis(1200), null, "slow-model");
        slowModel = "slow-model"; // 3초 뒤 응답
        assertFailure(() -> client.complete(input()));
        var slowButAllowed = new LlmClient.Request("system", "input", null, "low", List.of(), Duration.ofSeconds(8));
        assertThat(client.complete(slowButAllowed).text()).isEqualTo("정상 응답");
        // 바깥 마감이 더 짧으면 그 마감을 넘지 않음
        assertFailure(() -> LlmDeadline.within(Duration.ofMillis(1500), () -> client.complete(slowButAllowed)));
    }

    private void assertFailure(Runnable action) {
        assertThatThrownBy(action::run).isInstanceOfSatisfying(BusinessException.class,
                e -> assertThat(e.getErrorCode()).isEqualTo(ErrorCode.AI_UPSTREAM_ERROR));
    }
}
