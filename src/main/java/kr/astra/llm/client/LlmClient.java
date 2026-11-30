package kr.astra.llm.client;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

/** Provider boundary; tests replace this interface without making paid requests. */
public interface LlmClient {
    /** 요청과 함께 AI 에 보내는 파일. 지금은 PDF 만 (Gemini·Claude 모두 PDF 를 직접 읽음) */
    record Attachment(String mimeType, byte[] data) {
        public static final String PDF = "application/pdf";
        public Attachment {
            if (!PDF.equals(mimeType)) throw new IllegalArgumentException("지원하지 않는 첨부 형식: " + mimeType);
            Objects.requireNonNull(data);
        }
    }
    /**
     * @param attachments 함께 보낼 파일 (없으면 빈 목록. 기존 4개 인자 생성자는 빈 목록)
     * @param modelTimeout 모델 하나당 기다릴 최대 시간. null 이면 클라이언트 기본값 (Gemini model-timeout-seconds, Claude 45초).
     *                     문서처럼 오래 걸리는 요청만 늘려 씀. 바깥 {@link LlmDeadline} 이 있으면 그보다 늦어지지 않음
     */
    record Request(String system, String input, Map<String, Object> schema, String effort,
            List<Attachment> attachments, Duration modelTimeout) {
        public Request {
            attachments = attachments == null ? List.of() : List.copyOf(attachments);
        }
        public Request(String system, String input, Map<String, Object> schema, String effort) {
            this(system, input, schema, effort, List.of(), null);
        }
    }
    record Reply(String text, String model, String requestId, long inputTokens, long outputTokens) {}
    Reply complete(Request request);
    Reply stream(Request request, Consumer<String> onText);
}
