package kr.astra.llm.service;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import kr.astra.equipment.dto.EquipmentInputs.SpecInput;
import kr.astra.equipment.entity.EquipmentType;
import kr.astra.equipment.service.SpecDefinitionService;
import kr.astra.equipment.service.SpecDefinitionService.Definition;
import kr.astra.global.exception.BusinessException;
import kr.astra.global.exception.ErrorCode;
import kr.astra.global.security.AccessGuard;
import kr.astra.global.security.CurrentUser;
import kr.astra.global.security.TokenBucketRateLimiter;
import kr.astra.llm.client.LlmClient;
import kr.astra.llm.client.LlmDeadline;
import kr.astra.llm.document.SpecDocumentReader;
import kr.astra.llm.document.SpecDocumentReader.Kind;
import kr.astra.llm.document.SpecDocumentReader.SpecDocument;
import kr.astra.llm.dto.SpecExtractionResponse;
import kr.astra.llm.dto.SpecExtractionResponse.EquipmentDraft;
import kr.astra.llm.dto.SpecExtractionResponse.SpecDraft;
import kr.astra.llm.dto.SpecExtractionResponse.TestTypeDraft;
import kr.astra.llm.prompt.PromptLoader;
import kr.astra.requirement.entity.ConditionValueType;
import kr.astra.requirement.service.UnitConverter;
import kr.astra.testtype.entity.TestType;
import kr.astra.testtype.service.TestTypeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.JsonNode;

/**
 * 장비 사양서(PDF·HWPX·DOCX)에서 장비 등록 초안을 뽑습니다 (POST /equipment/spec-extractions).
 * 장비·사양을 저장하지 않으며, 사용자가 확인한 뒤 기존 장비 등록 API 로 저장합니다.
 * <p>검증 원칙은 상담 조건 추출과 같습니다: 사양 키는 사양 사전 안에서만, 사전의 값 형식·단위로 바꿀 수 없는 항목은 그 항목만 버림.
 * 본문 글자가 있는 문서(HWPX·DOCX)는 문서에 없는 숫자를 버리고, 근거가 원문과 다르면 확인 필요(needsReview)로 표시합니다.
 * PDF 는 원문 대조가 안 되므로 확신도·근거로만 확인 필요를 정합니다. 응답 구조 자체가 깨졌을 때만 502 입니다.
 */
@Slf4j
@Service
public class EquipmentSpecExtractionService {
    private static final BigDecimal SURE = new BigDecimal("0.9");
    private static final int MAX_SPECS = 100;
    private static final int MAX_TEST_TYPES = 50;
    /** AI 가 장비 분류를 고를 때 보는 설명 (EquipmentType 순서) */
    private static final Map<EquipmentType, String> TYPE_HINTS;
    static {
        Map<EquipmentType, String> hints = new LinkedHashMap<>();
        hints.put(EquipmentType.MEASUREMENT, "측정·분석 장비 (현미경, 3차원 측정기, 분광기, 분석기 등)");
        hints.put(EquipmentType.MANUFACTURING, "제작·가공 장비 (CNC, 3D 프린터, 레이저 가공기, 로봇 등)");
        hints.put(EquipmentType.TEST, "시험 장비 (진동·충격·환경·인장·전자파 시험기 등)");
        hints.put(EquipmentType.SOFTWARE, "해석·설계 소프트웨어");
        hints.put(EquipmentType.SUPPORT, "그 밖의 지원 장비");
        TYPE_HINTS = Collections.unmodifiableMap(hints);
    }

    private final LlmClient llm;
    private final PromptLoader prompts;
    private final StructuredJson json;
    private final TestTypeService testTypes;
    private final SpecDefinitionService specDefinitions;
    private final SpecDocumentReader reader;
    private final Duration modelTimeout;
    private final Duration timeout;
    private final TokenBucketRateLimiter perUser;

    @Autowired
    public EquipmentSpecExtractionService(LlmClient llm, PromptLoader prompts, StructuredJson json, TestTypeService testTypes,
            SpecDefinitionService specDefinitions, SpecDocumentReader reader,
            @Value("${astra.ai.spec-extraction.model-timeout-seconds:60}") long modelTimeoutSeconds,
            @Value("${astra.ai.spec-extraction.timeout-seconds:90}") long timeoutSeconds,
            @Value("${astra.ai.spec-extraction.per-user-per-minute:5}") int perUserPerMinute) {
        this.llm = llm; this.prompts = prompts; this.json = json; this.testTypes = testTypes;
        this.specDefinitions = specDefinitions; this.reader = reader;
        this.modelTimeout = Duration.ofSeconds(modelTimeoutSeconds);
        this.timeout = Duration.ofSeconds(timeoutSeconds);
        this.perUser = new TokenBucketRateLimiter(perUserPerMinute, Duration.ofMinutes(1), 10_000, System::nanoTime);
    }

    public SpecExtractionResponse extract(CurrentUser user, MultipartFile file) {
        CurrentUser u = AccessGuard.requireLogin(user);
        if (!u.isAdmin() && u.organizationId() == null)
            throw new BusinessException(ErrorCode.FORBIDDEN, "소속 조직이 있는 회원만 장비를 등록할 수 있습니다.", null);
        SpecDocument document = reader.read(file); // 형식 오류는 AI 호출·횟수 차감 전에 400
        long retryAfter = perUser.tryAcquire(String.valueOf(u.userId()));
        if (retryAfter > 0) throw new BusinessException(ErrorCode.TOO_MANY_REQUESTS,
                "사양서 읽기 요청이 너무 잦습니다. %d초 후에 다시 시도해 주세요.".formatted(retryAfter), Map.of("retryAfter", retryAfter));
        return extract(document);
    }

    SpecExtractionResponse extract(SpecDocument document) {
        List<Definition> definitions = specDefinitions.list();
        List<TestType> types = testTypes.findAllOrdered();
        String prompt = prompts.load("spec-extraction");
        List<LlmClient.Attachment> files = document.kind() == Kind.PDF
                ? List.of(new LlmClient.Attachment(LlmClient.Attachment.PDF, document.pdf())) : List.of();
        var request = new LlmClient.Request(prompt, payload(document, definitions, types), schema(definitions, types),
                "medium", files, modelTimeout);
        // Gemini 모델 여러 개·Claude 대체까지 합쳐 전체 시간도 제한
        LlmClient.Reply reply = LlmDeadline.within(timeout, () -> llm.complete(request));
        SpecExtractionResponse result = parse(document, reply.text(), definitions, types);
        log.info("사양서 AI 추출 완료 kind={} specs={} testTypes={} warnings={} model={} inputTokens={} outputTokens={}",
                document.kind(), result.specs().size(), result.testTypes().size(), result.warnings().size(),
                reply.model(), reply.inputTokens(), reply.outputTokens());
        return result;
    }

    // ------------------------------------------------------------ AI 요청

    private Map<String, Object> schema(List<Definition> definitions, List<TestType> types) {
        Map<String, Object> spec = new LinkedHashMap<>();
        spec.put("key", Map.of("type", "string", "enum", definitions.stream().map(Definition::specKey).toList()));
        for (String key : List.of("value", "min", "max")) spec.put(key, StructuredJson.nullable("number"));
        for (String key : List.of("valueText", "unit", "evidence")) spec.put(key, StructuredJson.nullable("string"));
        spec.put("confidence", StructuredJson.nullable("number"));
        spec.put("note", StructuredJson.nullable("string"));
        Map<String, Object> testType = new LinkedHashMap<>();
        testType.put("code", Map.of("type", "string", "enum", types.stream().map(TestType::getCode).toList()));
        testType.put("evidence", StructuredJson.nullable("string"));
        List<Object> equipmentTypes = new ArrayList<>(TYPE_HINTS.keySet().stream().map(Enum::name).toList());
        equipmentTypes.add(null);
        Map<String, Object> props = new LinkedHashMap<>();
        for (String key : List.of("name", "model", "manufacturer", "category")) props.put(key, StructuredJson.nullable("string"));
        props.put("equipmentType", Map.of("type", List.of("string", "null"), "enum", equipmentTypes));
        props.put("description", StructuredJson.nullable("string"));
        props.put("specs", Map.of("type", "array", "items", StructuredJson.object(spec)));
        props.put("testTypes", Map.of("type", "array", "items", StructuredJson.object(testType)));
        return StructuredJson.object(props);
    }

    private String payload(SpecDocument document, List<Definition> definitions, List<TestType> types) {
        Map<String, Object> input = new LinkedHashMap<>();
        input.put("documentKind", document.kind().name());
        input.put("specDefinitions", definitions);
        input.put("testTypes", types.stream().map(t -> Map.of("code", t.getCode(), "nameKo", t.getNameKo(),
                "keywords", t.getKeywords() == null ? List.of() : t.getKeywords())).toList());
        input.put("equipmentTypes", TYPE_HINTS);
        // PDF 는 첨부로 보내고, HWPX·DOCX 는 뽑은 본문을 글로 보냄
        if (document.text() != null) input.put("documentText", document.text());
        return json.write(input);
    }

    // ------------------------------------------------------------ AI 응답 검증

    private SpecExtractionResponse parse(SpecDocument document, String raw, List<Definition> definitions, List<TestType> types) {
        JsonNode root = json.parse(raw);
        json.fields(root, "name", "model", "manufacturer", "category", "equipmentType", "description", "specs", "testTypes");
        Source source = document.text() == null ? null : new Source(document.text());
        List<String> warnings = new ArrayList<>();

        String name = text(root, "name", 200, "장비명", warnings);
        String model = text(root, "model", 200, "모델명", warnings);
        String manufacturer = text(root, "manufacturer", 200, "제조사", warnings);
        String category = text(root, "category", 100, "장비 분류", warnings);
        String description = text(root, "description", 2000, "설명", warnings);
        if (source != null) {
            if (name != null && !source.contains(name)) warnings.add("장비명을 문서에서 그대로 찾지 못했습니다. 확인해 주세요.");
            if (model != null && !source.contains(model)) warnings.add("모델명을 문서에서 그대로 찾지 못했습니다. 확인해 주세요.");
            if (manufacturer != null && !source.contains(manufacturer))
                warnings.add("제조사를 문서에서 그대로 찾지 못했습니다. 확인해 주세요.");
        }
        EquipmentType equipmentType = null;
        String typeName = json.text(root, "equipmentType", false, 30);
        if (typeName != null) {
            try { equipmentType = EquipmentType.valueOf(typeName); }
            catch (IllegalArgumentException e) { warnings.add("장비 유형을 알 수 없어 비워 두었습니다."); }
        }

        List<SpecDraft> specs = specs(root, source, definitions, warnings);
        List<TestTypeDraft> testTypeDrafts = testTypes(root, types, warnings);

        if (specs.isEmpty()) warnings.add("사양 사전에 맞는 사양을 찾지 못했습니다. 사양은 직접 입력해 주세요.");
        if ((equipmentType == EquipmentType.TEST || equipmentType == EquipmentType.MEASUREMENT) && testTypeDrafts.isEmpty())
            warnings.add("시험·측정 장비는 가능 시험유형을 하나 이상 골라야 등록할 수 있습니다.");
        if (document.truncated())
            warnings.add("문서가 길어 앞부분만 읽었습니다. 사양표가 뒤쪽에 있다면 그 부분만 저장해 다시 올려 주세요.");
        return new SpecExtractionResponse(document.fileName(), document.kind().name(),
                new EquipmentDraft(name, model, manufacturer, category, equipmentType, description),
                List.copyOf(specs), List.copyOf(testTypeDrafts), warnings.stream().distinct().limit(30).toList());
    }

    /** 문자열 칸. 형식이 틀리면(숫자 등) 응답 구조 오류(502), 너무 길면 그 칸만 비우고 안내 */
    private String text(JsonNode root, String field, int max, String label, List<String> warnings) {
        JsonNode value = root.get(field);
        if (value == null || value.isNull()) return null;
        if (!value.isString()) throw StructuredJson.invalid(field + " 형식 오류");
        String text = value.asString().strip();
        if (text.isEmpty()) return null;
        if (text.length() > max) {
            warnings.add(label + "의 글자 수가 너무 많아 비워 두었습니다.");
            return null;
        }
        return text;
    }

    private List<SpecDraft> specs(JsonNode root, Source source, List<Definition> definitions, List<String> warnings) {
        JsonNode items = root.get("specs");
        if (items == null || !items.isArray() || items.size() > MAX_SPECS) throw StructuredJson.invalid("specs 배열 아님");
        Map<String, Definition> byKey = new HashMap<>();
        definitions.forEach(d -> byKey.put(d.specKey(), d));
        List<SpecDraft> result = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (JsonNode item : items) {
            try {
                SpecDraft spec = spec(item, byKey, source);
                if (!seen.add(spec.key())) {
                    warnings.add(spec.label() + ": 같은 사양이 여러 번 나와 첫 값만 채웠습니다.");
                    continue;
                }
                result.add(spec);
            } catch (Dropped e) {
                warnings.add(e.getMessage());
            } catch (BusinessException e) {
                // StructuredJson.invalid 가 사유를 이미 기록함
                warnings.add("형식을 알 수 없는 사양 항목 하나를 제외했습니다.");
            }
        }
        return result;
    }

    private SpecDraft spec(JsonNode item, Map<String, Definition> byKey, Source source) {
        json.fields(item, "key", "value", "min", "max", "valueText", "unit", "evidence", "confidence", "note");
        Definition definition = byKey.get(json.text(item, "key", true, 80));
        if (definition == null) throw StructuredJson.invalid("모르는 사양 키");
        String label = definition.nameKo();
        BigDecimal value = json.number(item, "value"), min = json.number(item, "min"), max = json.number(item, "max");
        String valueText = blankToNull(json.text(item, "valueText", false, 300));
        String rawUnit = blankToNull(json.text(item, "unit", false, 30));
        String evidence = blankToNull(json.text(item, "evidence", false, 1000));
        BigDecimal confidence = json.number(item, "confidence");
        String note = blankToNull(json.text(item, "note", false, 300));

        List<String> doubts = new ArrayList<>();
        String unit;
        if (definition.valueType() == ConditionValueType.TEXT) unit = definition.baseUnit(); // 글 사양은 단위 없음
        else {
            unit = UnitConverter.canonical(rawUnit, definition.baseUnit());
            if (unit == null && definition.baseUnit() != null) {
                unit = definition.baseUnit();
                doubts.add("문서에 단위가 없어 기준 단위(" + unit + ")로 가정했습니다.");
            }
        }
        // 저장 API 와 같은 검사 (값 형식·단위 환산). 통과하지 못하면 등록 때도 400 이므로 미리 뺌
        try { specDefinitions.normalize(new SpecInput(definition.specKey(), label, value, min, max, valueText, unit)); }
        catch (BusinessException e) {
            throw new Dropped(label + ": 값 형식이나 단위(" + (rawUnit == null ? "없음" : rawUnit)
                    + ")를 사양 사전에 맞출 수 없어 제외했습니다.");
        }
        if (source != null) {
            for (BigDecimal number : Arrays.asList(value, min, max)) {
                if (number != null && !source.hasNumber(number, unit)) throw new Dropped(label + ": 문서에 없는 숫자라 제외했습니다.");
            }
            if (valueText != null && !source.contains(valueText)) doubts.add("값 표현을 문서에서 그대로 찾지 못했습니다.");
            if (evidence == null || !source.contains(evidence)) doubts.add("근거 문구를 문서에서 그대로 찾지 못했습니다.");
        } else if (evidence == null) doubts.add("근거 문구가 없습니다.");
        if (confidence == null || confidence.compareTo(SURE) < 0 || confidence.compareTo(BigDecimal.ONE) > 0)
            doubts.add("AI가 확실하지 않다고 판단했습니다.");
        if (note != null) doubts.add(note);
        String reason = doubts.isEmpty() ? null : String.join(" ", doubts);
        if (reason != null && reason.length() > 300) reason = reason.substring(0, 300);
        boolean needsReview = doubts.size() > (note == null ? 0 : 1);
        return new SpecDraft(definition.specKey(), label, value, min, max, valueText, unit, evidence, confidence, needsReview, reason);
    }

    private List<TestTypeDraft> testTypes(JsonNode root, List<TestType> types, List<String> warnings) {
        JsonNode items = root.get("testTypes");
        if (items == null || !items.isArray() || items.size() > MAX_TEST_TYPES) throw StructuredJson.invalid("testTypes 배열 아님");
        Map<String, String> names = new LinkedHashMap<>();
        types.forEach(t -> names.put(t.getCode(), t.getNameKo()));
        List<TestTypeDraft> result = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (JsonNode item : items) {
            try {
                json.fields(item, "code", "evidence");
                String code = json.text(item, "code", true, 50);
                if (!names.containsKey(code)) throw StructuredJson.invalid("모르는 시험유형 코드");
                if (!seen.add(code)) continue;
                result.add(new TestTypeDraft(code, names.get(code), blankToNull(json.text(item, "evidence", false, 1000))));
            } catch (BusinessException e) {
                warnings.add("알 수 없는 시험유형 하나를 제외했습니다.");
            }
        }
        return result;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }

    /** 사용자에게 그대로 보여 줄 제외 사유 (스택 없음) */
    private static final class Dropped extends RuntimeException {
        Dropped(String message) { super(message, null, false, false); }
    }

    /**
     * 본문 글자가 있는 문서의 원문 대조. 공백·표 구분자(|)·대소문자는 무시하고,
     * 숫자는 천 단위 콤마("2,000")와 범위 표기("5-2000")·"영하 40" 을 받아들입니다.
     * 숫자 바로 뒤에 환산 가능한 단위가 있으면 환산한 값도 인정합니다 (예: "5Hz~3kHz" 의 max 3000 Hz).
     */
    private static final class Source {
        private static final Pattern NUMBER = Pattern.compile("(?<![0-9.])([-+]?[0-9]+(?:\\.[0-9]+)?)\\s*([^\\s0-9~,()\\[\\]/:;|]*)");
        private record Found(BigDecimal number, String unit) {}
        private final String flat;
        private final Set<BigDecimal> numbers = new HashSet<>();
        private final List<Found> withUnits = new ArrayList<>();

        Source(String text) {
            String t = text.replace('−', '-');
            flat = squash(t);
            boolean belowZero = t.contains("영하") || t.contains("마이너스");
            Matcher m = NUMBER.matcher(t.replaceAll("(?<=\\d),(?=\\d{3}(?!\\d))", ""));
            while (m.find()) {
                BigDecimal n;
                try { n = new BigDecimal(m.group(1)); } catch (NumberFormatException e) { continue; }
                List<BigDecimal> variants = new ArrayList<>(List.of(n, n.abs()));
                if (belowZero) variants.add(n.abs().negate());
                String unit = unitPrefix(m.group(2));
                for (BigDecimal v : variants) {
                    numbers.add(v.stripTrailingZeros());
                    if (unit != null) withUnits.add(new Found(v, unit));
                }
            }
        }

        boolean hasNumber(BigDecimal n, String unit) {
            if (numbers.contains(n.stripTrailingZeros())) return true;
            if (!UnitConverter.convertible(unit)) return false;
            for (Found f : withUnits) {
                try {
                    if (UnitConverter.convert(f.number(), f.unit(), unit).compareTo(n) == 0) return true;
                } catch (IllegalArgumentException ignored) { /* 다른 차원의 단위 */ }
            }
            return false;
        }

        /** "kHz이고"처럼 조사가 붙은 단위에서 가장 긴 환산 가능한 단위 접두어 */
        private static String unitPrefix(String token) {
            for (int end = token.length(); end > 0; end--) {
                String canonical = UnitConverter.canonical(token.substring(0, end), null);
                if (UnitConverter.convertible(canonical)) return canonical;
            }
            return null;
        }

        boolean contains(String phrase) {
            String p = squash(phrase);
            return !p.isEmpty() && flat.contains(p);
        }

        private static String squash(String s) {
            return s.replace('−', '-').replaceAll("[\\s|]+", "").toLowerCase(Locale.ROOT);
        }
    }
}
