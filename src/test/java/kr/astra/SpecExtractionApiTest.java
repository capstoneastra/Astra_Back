package kr.astra;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import kr.astra.TestApi.Res;
import kr.astra.global.security.JwtProvider;
import kr.astra.llm.client.LlmClient;
import kr.astra.user.entity.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/**
 * 실제 서버(보안·multipart·사양 사전 DB)로 POST /equipment/spec-extractions 를 확인합니다. AI 만 가짜로 바꿉니다.
 * 뽑은 초안을 그대로 POST /equipment 에 보내 등록까지 되는지도 봅니다.
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SpecExtractionApiTest {
    @Value("${local.server.port}") int port;
    @Autowired JwtProvider jwtProvider;
    @Autowired JdbcTemplate jdbc;
    @MockitoBean LlmClient llm;
    TestApi api;
    String manager;
    final ObjectMapper json = JsonMapper.builder().build();
    static final String PATH = "/api/v1/equipment/spec-extractions";
    static final byte[] PDF = "%PDF-1.4\n<< /Type /Page >>".getBytes(StandardCharsets.UTF_8);

    @BeforeEach void setup() {
        api = new TestApi(port, null);
        var row = jdbc.queryForMap("SELECT id, organization_id FROM users WHERE email = 'lab1@astra.kr'");
        manager = jwtProvider.createAccessToken(((Number) row.get("id")).longValue(), UserRole.INSTITUTION_MANAGER,
                ((Number) row.get("organization_id")).longValue());
        when(llm.complete(any())).thenReturn(new LlmClient.Reply("""
                {"name":"진동시험기","model":"EDS-5000","manufacturer":"(주)팜테크","category":"검사/시험장비",
                 "equipmentType":"TEST","description":"전동식 진동시험기입니다.",
                 "specs":[{"key":"frequency","value":null,"min":0.005,"max":3,"valueText":null,"unit":"kHz",
                           "evidence":"주파수 5Hz~3kHz","confidence":0.95,"note":null},
                          {"key":"max_payload","value":50,"min":null,"max":null,"valueText":null,"unit":"kg",
                           "evidence":"최대 시료 질량 50kg","confidence":0.95,"note":null}],
                 "testTypes":[{"code":"VIBRATION","evidence":"정현파·랜덤 진동시험"}]}""", "test-model", "req", 10, 10));
    }

    @Test void pdfDraftCanBeRegisteredAsIs() throws Exception {
        Res extracted = api.upload(PATH, "사양서.pdf", "application/pdf", PDF, manager);
        assertThat(extracted.status()).as(extracted.body().toString()).isEqualTo(200);
        JsonNode data = extracted.data();
        assertThat(data.path("fileType").asString()).isEqualTo("PDF");
        assertThat(data.path("fileName").asString()).isEqualTo("사양서.pdf");
        assertThat(data.path("equipment").path("equipmentType").asString()).isEqualTo("TEST");
        assertThat(data.path("specs").get(0).path("label").asString()).isEqualTo("주파수 범위");
        assertThat(data.path("specs").get(0).path("needsReview").asBoolean()).isFalse();
        assertThat(data.path("testTypes").get(0).path("nameKo").asString()).isEqualTo("진동시험");

        var captor = ArgumentCaptor.forClass(LlmClient.Request.class);
        verify(llm).complete(captor.capture());
        assertThat(captor.getValue().attachments()).singleElement().satisfies(a -> assertThat(a.data()).isEqualTo(PDF));
        // 실제 사양 사전(V6)·시험유형이 AI 에 전달됨
        assertThat(captor.getValue().input()).contains("rated_sine_force", "VIBRATION");

        // 프론트가 하는 것처럼 초안으로 등록 요청을 만들어 보냄 → 기존 등록 API 가 그대로 받음
        JsonNode eq = data.path("equipment");
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", eq.path("name").asString() + " " + UUID.randomUUID());
        body.put("model", eq.path("model").asString());
        body.put("manufacturer", eq.path("manufacturer").asString());
        body.put("category", eq.path("category").asString());
        body.put("equipmentType", eq.path("equipmentType").asString());
        body.put("description", eq.path("description").asString());
        List<Map<String, Object>> specs = new ArrayList<>();
        for (JsonNode s : data.path("specs")) {
            Map<String, Object> spec = new LinkedHashMap<>();
            for (String f : List.of("key", "label", "valueText", "unit")) spec.put(f, s.path(f).isNull() ? null : s.path(f).asString());
            for (String f : List.of("value", "min", "max")) spec.put(f, s.path(f).isNull() ? null : s.path(f).decimalValue());
            specs.add(spec);
        }
        body.put("specs", specs);
        List<Map<String, Object>> testTypes = new ArrayList<>();
        for (JsonNode t : data.path("testTypes")) testTypes.add(Map.of("code", t.path("code").asString()));
        body.put("testTypes", testTypes);
        Res created = api.post("/api/v1/equipment", json.writeValueAsString(body), manager);
        assertThat(created.status()).as(created.body().toString()).isEqualTo(201);

        long id = created.data().path("id").asLong();
        // 저장할 때 kHz → Hz 환산 (원래 단위는 originalUnit)
        assertThat(jdbc.queryForObject("SELECT max_num FROM equipment_specs WHERE equipment_id = ? AND spec_key = 'frequency'",
                java.math.BigDecimal.class, id)).isEqualByComparingTo("3000");
    }

    @Test void hwpxIsReadAsTextAndNothingIsStored() throws Exception {
        Integer before = jdbc.queryForObject("SELECT count(*) FROM equipment", Integer.class);
        var out = new java.io.ByteArrayOutputStream();
        try (var zip = new java.util.zip.ZipOutputStream(out)) {
            zip.putNextEntry(new java.util.zip.ZipEntry("Contents/section0.xml"));
            zip.write("<hs:sec xmlns:hs=\"s\" xmlns:hp=\"p\"><hp:p><hp:run><hp:t>진동시험기 EDS-5000 (주)팜테크 주파수 5Hz~3kHz 최대 시료 질량 50kg</hp:t></hp:run></hp:p></hs:sec>"
                    .getBytes(StandardCharsets.UTF_8));
            zip.closeEntry();
        }
        Res res = api.upload(PATH, "spec.hwpx", "application/octet-stream", out.toByteArray(), manager);
        assertThat(res.status()).as(res.body().toString()).isEqualTo(200);
        assertThat(res.data().path("fileType").asString()).isEqualTo("HWPX");
        assertThat(res.data().path("specs").size()).isEqualTo(2);
        var captor = ArgumentCaptor.forClass(LlmClient.Request.class);
        verify(llm).complete(captor.capture());
        assertThat(captor.getValue().attachments()).isEmpty();
        assertThat(captor.getValue().input()).contains("최대 시료 질량 50kg");
        assertThat(jdbc.queryForObject("SELECT count(*) FROM equipment", Integer.class)).isEqualTo(before);
    }

    @Test void unsupportedMissingOrAnonymousRequestsFailBeforeTheAi() throws Exception {
        Res legacy = api.upload(PATH, "spec.hwp", "application/x-hwp",
                new byte[]{(byte) 0xD0, (byte) 0xCF, 0x11, (byte) 0xE0, (byte) 0xA1, (byte) 0xB1, 0x1A, (byte) 0xE1}, manager);
        assertThat(legacy.status()).isEqualTo(400);
        assertThat(legacy.code()).isEqualTo("VALIDATION_FAILED");
        assertThat(legacy.body().path("error").path("message").asString()).contains("PDF");
        assertThat(legacy.details().path("field").asString()).isEqualTo("file");

        // 파일을 file 이 아닌 이름으로 보내면 400 (500 이 아님), JSON 으로 보내도 400
        String boundary = "----astra" + UUID.randomUUID();
        byte[] wrongPart = ("--" + boundary + "\r\nContent-Disposition: form-data; name=\"document\"; filename=\"a.pdf\"\r\n"
                + "Content-Type: application/pdf\r\n\r\n%PDF-1.4\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8);
        var wrongField = java.net.http.HttpClient.newHttpClient().send(java.net.http.HttpRequest.newBuilder(
                        java.net.URI.create("http://localhost:" + port + PATH))
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .header("Authorization", "Bearer " + manager)
                .POST(java.net.http.HttpRequest.BodyPublishers.ofByteArray(wrongPart)).build(),
                java.net.http.HttpResponse.BodyHandlers.ofString());
        assertThat(wrongField.statusCode()).as(wrongField.body()).isEqualTo(400);
        assertThat(wrongField.body()).contains("\"success\":false", "VALIDATION_FAILED");
        Res asJson = api.post(PATH, "{}", manager);
        assertThat(asJson.status()).isEqualTo(400); // 프레임워크 4xx(415)는 공통 규칙대로 400 VALIDATION_FAILED
        assertThat(asJson.code()).isEqualTo("VALIDATION_FAILED");
        assertThat(asJson.body().path("success").asBoolean()).isFalse();

        Res anonymous = api.upload(PATH, "a.pdf", "application/pdf", PDF, null);
        assertThat(anonymous.status()).isEqualTo(401);

        // 테스트 설정의 multipart 상한(1MB)을 넘으면 공통 400
        byte[] big = new byte[1024 * 1024 + 10];
        System.arraycopy(PDF, 0, big, 0, PDF.length);
        Res tooBig = api.upload(PATH, "big.pdf", "application/pdf", big, manager);
        assertThat(tooBig.status()).isEqualTo(400);
        assertThat(tooBig.code()).isEqualTo("VALIDATION_FAILED");

        verifyNoInteractions(llm);
    }
}
