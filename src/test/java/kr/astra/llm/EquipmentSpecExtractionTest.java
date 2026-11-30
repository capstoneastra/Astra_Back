package kr.astra.llm;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;
import kr.astra.equipment.entity.EquipmentType;
import kr.astra.equipment.entity.SpecDefinition;
import kr.astra.equipment.repository.SpecDefinitionRepository;
import kr.astra.equipment.service.SpecDefinitionService;
import kr.astra.global.exception.BusinessException;
import kr.astra.global.exception.ErrorCode;
import kr.astra.global.security.CurrentUser;
import kr.astra.llm.client.LlmClient;
import kr.astra.llm.client.LlmDeadline;
import kr.astra.llm.document.SpecDocumentReader;
import kr.astra.llm.document.SpecDocumentReader.Kind;
import kr.astra.llm.document.SpecDocumentReader.SpecDocument;
import kr.astra.llm.dto.SpecExtractionResponse;
import kr.astra.llm.dto.SpecExtractionResponse.SpecDraft;
import kr.astra.llm.prompt.PromptLoader;
import kr.astra.llm.service.EquipmentSpecExtractionService;
import kr.astra.llm.service.StructuredJson;
import kr.astra.requirement.entity.ConditionValueType;
import kr.astra.testtype.entity.TestType;
import kr.astra.testtype.service.TestTypeService;
import kr.astra.user.entity.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockMultipartFile;
import tools.jackson.databind.json.JsonMapper;

/** AI 는 가짜 응답, 사양 검사는 실제 SpecDefinitionService(사전만 가짜)로 확인합니다. 유료 API 호출 없음. */
class EquipmentSpecExtractionTest {
    final LlmClient llm = mock(LlmClient.class);
    final TestTypeService types = mock(TestTypeService.class);
    final SpecDefinitionRepository definitionRepository = mock(SpecDefinitionRepository.class);
    final StructuredJson json = new StructuredJson(JsonMapper.builder().build());
    final CurrentUser manager = new CurrentUser(7L, UserRole.INSTITUTION_MANAGER, 3L);
    EquipmentSpecExtractionService service;

    static final String TEXT = """
            진동시험기 EDS-5000
            제조사 (주)팜테크
            주파수 범위 | 5~2,000 Hz
            최대 가진력 44.5 kN
            냉각 방식 | 공랭식""";

    @BeforeEach void setup() {
        List<SpecDefinition> definitions = List.of(
                definition("frequency", "주파수 범위", "Hz", ConditionValueType.RANGE),
                definition("rated_sine_force", "정현파 가진력 예시", "kN", ConditionValueType.NUMBER),
                definition("max_payload", "최대 시료 질량", "kg", ConditionValueType.NUMBER),
                definition("temperature", "온도 범위", "°C", ConditionValueType.RANGE),
                definition("magnification", "배율 예시", "x", ConditionValueType.NUMBER),
                definition("cooling", "냉각 방식", null, ConditionValueType.TEXT));
        when(definitionRepository.findAll()).thenReturn(definitions);
        definitions.forEach(d -> when(definitionRepository.findById(d.getSpecKey())).thenReturn(Optional.of(d)));
        List<TestType> testTypes = List.of(testType("VIBRATION", "진동시험"), testType("THERMAL", "온도시험"));
        when(types.findAllOrdered()).thenReturn(testTypes);
        service = service(5);
    }

    EquipmentSpecExtractionService service(int perMinute) {
        return new EquipmentSpecExtractionService(llm, new PromptLoader(), json, types,
                new SpecDefinitionService(definitionRepository), new SpecDocumentReader(1, 100), 60, 90, perMinute);
    }

    static SpecDefinition definition(String key, String name, String unit, ConditionValueType type) {
        SpecDefinition d = mock(SpecDefinition.class);
        when(d.getSpecKey()).thenReturn(key);
        when(d.getNameKo()).thenReturn(name);
        when(d.getBaseUnit()).thenReturn(unit);
        when(d.getValueType()).thenReturn(type);
        return d;
    }

    static TestType testType(String code, String name) {
        TestType t = mock(TestType.class);
        when(t.getCode()).thenReturn(code);
        when(t.getNameKo()).thenReturn(name);
        when(t.getKeywords()).thenReturn(List.of(name));
        return t;
    }

    void reply(String text) {
        when(llm.complete(any())).thenReturn(new LlmClient.Reply(text, "test-model", "req-1", 100, 50));
    }

    static String output(String specs, String testTypes, String equipmentType) {
        return """
                {"name":"진동시험기","model":"EDS-5000","manufacturer":"(주)팜테크","category":"진동시험기",
                 "equipmentType":%s,"description":"전동식 진동시험기입니다.","specs":[%s],"testTypes":[%s]}"""
                .formatted(equipmentType, specs, testTypes);
    }

    static String spec(String key, String value, String min, String max, String valueText, String unit, String evidence,
                       String confidence) {
        return "{\"key\":\"%s\",\"value\":%s,\"min\":%s,\"max\":%s,\"valueText\":%s,\"unit\":%s,\"evidence\":%s,\"confidence\":%s,\"note\":null}"
                .formatted(key, value, min, max, quote(valueText), quote(unit), quote(evidence), confidence);
    }

    static String quote(String s) { return s == null ? "null" : "\"" + s + "\""; }

    static SpecDocument pdf() {
        return new SpecDocument(Kind.PDF, "spec.pdf", "%PDF-1.4 test".getBytes(StandardCharsets.UTF_8), null, false);
    }

    SpecExtractionResponse extract(SpecDocument document) {
        // 공개 진입점(파일 업로드)으로 부름: PDF 는 그 바이트, 글 문서는 같은 본문의 DOCX 로 만들어 올림
        byte[] bytes = document.kind() == Kind.PDF ? document.pdf() : docx(document.text());
        String name = document.kind() == Kind.PDF ? "spec.pdf" : "spec.docx";
        return service.extract(manager, new MockMultipartFile("file", name, "application/octet-stream", bytes));
    }

    /** 줄마다 문단 하나인 최소 DOCX */
    static byte[] docx(String text) {
        try {
            StringBuilder body = new StringBuilder("<w:document xmlns:w=\"w\"><w:body>");
            for (String line : text.split("\n")) body.append("<w:p><w:r><w:t>").append(line).append("</w:t></w:r></w:p>");
            body.append("</w:body></w:document>");
            var out = new java.io.ByteArrayOutputStream();
            try (var zip = new java.util.zip.ZipOutputStream(out)) {
                zip.putNextEntry(new java.util.zip.ZipEntry("word/document.xml"));
                zip.write(body.toString().getBytes(StandardCharsets.UTF_8));
                zip.closeEntry();
            }
            return out.toByteArray();
        } catch (java.io.IOException e) { throw new java.io.UncheckedIOException(e); }
    }

    SpecDraft draft(SpecExtractionResponse result, String key) {
        return result.specs().stream().filter(s -> s.key().equals(key)).findFirst().orElseThrow();
    }

    @Test void pdfIsSentAsAttachmentWithLongerTimeoutAndValidatedPerItem() {
        boolean[] deadline = {false};
        when(llm.complete(any())).thenAnswer(i -> {
            deadline[0] = LlmDeadline.active();
            return new LlmClient.Reply(output(String.join(",",
                    spec("frequency", "null", "0.005", "3", null, "kHz", "주파수 0.005 ~ 3 kHz", "0.95"),
                    spec("rated_sine_force", "44.5", "null", "null", null, "kN", "가진력 44.5 kN", "0.95"),
                    spec("max_payload", "300", "null", "null", null, null, "최대 적재 300", "0.95"),
                    spec("temperature", "-40", "null", "null", null, "℃", "-40℃", "0.95"),
                    spec("magnification", "10", "null", "null", null, "mm", "10mm", "0.95"),
                    spec("cooling", "null", "null", "null", "공랭식", null, "냉각: 공랭식", "0.5"),
                    spec("frequency", "null", "1", "2", null, "Hz", "중복", "0.95")),
                    "{\"code\":\"VIBRATION\",\"evidence\":\"진동 시험용\"},{\"code\":\"VIBRATION\",\"evidence\":null}",
                    "\"TEST\""), "test-model", "req-1", 100, 50);
        });

        SpecExtractionResponse result = extract(pdf());

        var captor = ArgumentCaptor.forClass(LlmClient.Request.class);
        verify(llm).complete(captor.capture());
        LlmClient.Request request = captor.getValue();
        assertThat(request.attachments()).singleElement().satisfies(a -> {
            assertThat(a.mimeType()).isEqualTo("application/pdf");
            assertThat(new String(a.data(), StandardCharsets.UTF_8)).isEqualTo("%PDF-1.4 test");
        });
        assertThat(request.modelTimeout()).isEqualTo(Duration.ofSeconds(60));
        assertThat(deadline[0]).as("전체 마감 안에서 호출").isTrue();
        assertThat(request.system()).contains("specDefinitions의 specKey만");
        assertThat(request.input()).contains("specDefinitions", "rated_sine_force", "VIBRATION").doesNotContain("documentText");
        assertThat(json.write(request.schema())).contains("\"rated_sine_force\"", "\"MEASUREMENT\"", "\"VIBRATION\"");

        assertThat(result.fileType()).isEqualTo("PDF");
        assertThat(result.equipment().equipmentType()).isEqualTo(EquipmentType.TEST);
        assertThat(result.equipment().model()).isEqualTo("EDS-5000");
        // 값·단위는 문서 그대로 (저장할 때 서버가 Hz 로 환산)
        SpecDraft frequency = draft(result, "frequency");
        assertThat(frequency.min()).isEqualByComparingTo("0.005");
        assertThat(frequency.max()).isEqualByComparingTo("3");
        assertThat(frequency.unit()).isEqualTo("kHz");
        assertThat(frequency.label()).isEqualTo("주파수 범위");
        assertThat(frequency.needsReview()).isFalse();
        assertThat(draft(result, "rated_sine_force").needsReview()).isFalse();
        // 단위가 없으면 기준 단위로 가정하고 확인 필요
        SpecDraft payload = draft(result, "max_payload");
        assertThat(payload.unit()).isEqualTo("kg");
        assertThat(payload.needsReview()).isTrue();
        assertThat(payload.note()).contains("기준 단위(kg)");
        // 확신도가 낮은 글 사양은 남기되 확인 필요
        SpecDraft cooling = draft(result, "cooling");
        assertThat(cooling.valueText()).isEqualTo("공랭식");
        assertThat(cooling.needsReview()).isTrue();
        // 범위 사양에 한쪽 값만, 다른 차원의 단위는 그 항목만 제외
        assertThat(result.specs()).extracting(SpecDraft::key).containsExactly("frequency", "rated_sine_force", "max_payload", "cooling");
        assertThat(result.warnings()).anyMatch(w -> w.startsWith("온도 범위:")).anyMatch(w -> w.startsWith("배율 예시:"))
                .anyMatch(w -> w.contains("여러 번"));
        assertThat(result.testTypes()).singleElement().satisfies(t -> {
            assertThat(t.code()).isEqualTo("VIBRATION");
            assertThat(t.nameKo()).isEqualTo("진동시험");
        });
    }

    @Test void textDocumentDropsNumbersThatAreNotInTheDocument() {
        reply("""
                {"name":"진동시험기","model":"EDS-9999","manufacturer":"(주)팜테크","category":null,"equipmentType":"TEST",
                 "description":null,"testTypes":[],"specs":[%s]}""".formatted(String.join(",",
                spec("frequency", "null", "5", "2000", null, "Hz", "주파수 범위 5~2,000 Hz", "0.95"),
                spec("rated_sine_force", "50", "null", "null", null, "kN", "최대 가진력 44.5 kN", "0.95"),
                spec("cooling", "null", "null", "null", "공랭식", null, "냉각 방식 공랭식", "0.95"),
                spec("max_payload", "44.5", "null", "null", null, "kg", "지어낸 근거", "0.95"))));

        SpecExtractionResponse result = extract(new SpecDocument(Kind.DOCX, "spec.docx", null, TEXT, false));

        var captor = ArgumentCaptor.forClass(LlmClient.Request.class);
        verify(llm).complete(captor.capture());
        assertThat(captor.getValue().attachments()).isEmpty();
        assertThat(captor.getValue().input()).contains("documentText", "최대 가진력 44.5 kN");

        assertThat(result.fileType()).isEqualTo("DOCX");
        // "2,000" 과 표 구분자(|)가 있어도 근거·숫자를 원문에서 찾음
        assertThat(draft(result, "frequency").needsReview()).isFalse();
        assertThat(draft(result, "cooling").needsReview()).isFalse();
        // 숫자는 문서에 있지만 근거 문구가 없으면 확인 필요
        assertThat(draft(result, "max_payload").needsReview()).isTrue();
        assertThat(result.specs()).extracting(SpecDraft::key).doesNotContain("rated_sine_force");
        assertThat(result.warnings()).contains("정현파 가진력 예시: 문서에 없는 숫자라 제외했습니다.",
                "모델명을 문서에서 그대로 찾지 못했습니다. 확인해 주세요.",
                "시험·측정 장비는 가능 시험유형을 하나 이상 골라야 등록할 수 있습니다.");
        assertThat(result.warnings()).noneMatch(w -> w.contains("제조사") || w.contains("장비명"));
    }

    @Test void mixedUnitRangeIsGroundedThroughUnitConversion() {
        reply(output(String.join(",",
                spec("frequency", "null", "5", "3000", null, "Hz", "주파수 5Hz~3kHz", "0.95"),
                spec("rated_sine_force", "44500", "null", "null", null, "N", "가진력 44.5kN이며", "0.95")), "", "\"TEST\""));
        var ok = extract(new SpecDocument(Kind.DOCX, "a.docx", null, "주파수 5Hz~3kHz\n가진력 44.5kN이며 공랭식", false));
        assertThat(ok.specs()).extracting(SpecDraft::key).containsExactly("frequency", "rated_sine_force");
        assertThat(draft(ok, "rated_sine_force").unit()).isEqualTo("N");

        reset(llm);
        reply(output(spec("frequency", "null", "5", "4000", null, "Hz", "주파수 5Hz~3kHz", "0.95"), "", "null"));
        var dropped = extract(new SpecDocument(Kind.DOCX, "a.docx", null, "주파수 5Hz~3kHz", false));
        assertThat(dropped.specs()).isEmpty();
        assertThat(dropped.warnings()).contains("주파수 범위: 문서에 없는 숫자라 제외했습니다.");
    }

    @Test void unknownKeysAndTestTypesAreDroppedButNothingFoundIsExplained() {
        reply(output(spec("unknown_key", "1", "null", "null", null, "kg", "x", "0.9"),
                "{\"code\":\"NOPE\",\"evidence\":null}", "null"));
        SpecExtractionResponse result = extract(pdf());
        assertThat(result.specs()).isEmpty();
        assertThat(result.testTypes()).isEmpty();
        assertThat(result.equipment().equipmentType()).isNull();
        assertThat(result.warnings()).contains("형식을 알 수 없는 사양 항목 하나를 제외했습니다.",
                "알 수 없는 시험유형 하나를 제외했습니다.", "사양 사전에 맞는 사양을 찾지 못했습니다. 사양은 직접 입력해 주세요.");
    }

    @ParameterizedTest
    @ValueSource(strings = {"not json", "{}", "{\"name\":1,\"model\":null,\"manufacturer\":null,\"category\":null,"
            + "\"equipmentType\":null,\"description\":null,\"specs\":[],\"testTypes\":[]}",
            "{\"name\":null,\"model\":null,\"manufacturer\":null,\"category\":null,\"equipmentType\":null,"
                    + "\"description\":null,\"specs\":{},\"testTypes\":[]}",
            "{\"name\":null,\"model\":null,\"manufacturer\":null,\"category\":null,\"equipmentType\":null,"
                    + "\"description\":null,\"specs\":[],\"testTypes\":[],\"extra\":true}"})
    void brokenResponseStructureIsUpstreamError(String raw) {
        reply(raw);
        assertThatThrownBy(() -> extract(pdf())).isInstanceOfSatisfying(BusinessException.class,
                e -> assertThat(e.getErrorCode()).isEqualTo(ErrorCode.AI_UPSTREAM_ERROR));
    }

    @Test void onlyOrganizationMembersAndAdminsMayUseItAndBadFilesNeverReachTheAi() {
        var file = new MockMultipartFile("file", "a.pdf", "application/pdf", "%PDF-1.4".getBytes(StandardCharsets.UTF_8));
        assertThatThrownBy(() -> service.extract(new CurrentUser(9L, UserRole.COMPANY_USER, null), file))
                .isInstanceOfSatisfying(BusinessException.class, e -> assertThat(e.getErrorCode()).isEqualTo(ErrorCode.FORBIDDEN));
        assertThatThrownBy(() -> service.extract(null, file))
                .isInstanceOfSatisfying(BusinessException.class, e -> assertThat(e.getErrorCode()).isEqualTo(ErrorCode.AUTH_REQUIRED));
        var text = new MockMultipartFile("file", "a.txt", "text/plain", "사양".getBytes(StandardCharsets.UTF_8));
        assertThatThrownBy(() -> service.extract(manager, text))
                .isInstanceOfSatisfying(BusinessException.class, e -> assertThat(e.getErrorCode()).isEqualTo(ErrorCode.VALIDATION_FAILED));
        verifyNoInteractions(llm);

        reply(output("", "", "null"));
        assertThat(service.extract(new CurrentUser(1L, UserRole.ADMIN, null), file).fileType()).isEqualTo("PDF");
    }

    @Test void requestsArePerUserRateLimitedAndRejectedFilesDoNotCount() {
        service = service(2);
        reply(output("", "", "null"));
        var file = new MockMultipartFile("file", "a.pdf", "application/pdf", "%PDF-1.4".getBytes(StandardCharsets.UTF_8));
        var bad = new MockMultipartFile("file", "a.txt", "text/plain", "x".getBytes(StandardCharsets.UTF_8));
        assertThatThrownBy(() -> service.extract(manager, bad)).isInstanceOf(BusinessException.class);
        service.extract(manager, file);
        service.extract(manager, file);
        assertThatThrownBy(() -> service.extract(manager, file)).isInstanceOfSatisfying(BusinessException.class, e -> {
            assertThat(e.getErrorCode()).isEqualTo(ErrorCode.TOO_MANY_REQUESTS);
            assertThat(e.getDetails()).isInstanceOf(Map.class);
        });
        // 다른 사용자는 따로 셈
        service.extract(new CurrentUser(8L, UserRole.INSTITUTION_MANAGER, 3L), file);
        verify(llm, times(3)).complete(any());
    }

    @Test void truncatedDocumentIsMentioned() {
        reply(output(spec("rated_sine_force", "44.5", "null", "null", null, "kN", "최대 가진력 44.5 kN", "0.95"), "", "\"TEST\""));
        // 본문 글자 수 상한(6만 자)을 넘는 문서: 앞부분(사양)만 AI 에 보냄
        String longText = TEXT + "\n" + "나".repeat(70_000);
        SpecExtractionResponse result = extract(new SpecDocument(Kind.DOCX, "spec.docx", null, longText, true));
        assertThat(result.warnings()).anyMatch(w -> w.contains("앞부분만"));
        assertThat(draft(result, "rated_sine_force").value()).isEqualByComparingTo(new BigDecimal("44.5"));
    }
}
