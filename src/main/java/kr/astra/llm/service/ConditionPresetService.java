package kr.astra.llm.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import kr.astra.global.exception.BusinessException;
import kr.astra.global.exception.ErrorCode;
import kr.astra.global.security.CurrentUser;
import kr.astra.llm.client.LlmClient;
import kr.astra.llm.prompt.PromptLoader;
import kr.astra.requirement.dto.ConditionInput;
import kr.astra.requirement.dto.PresetRecommendationResponse;
import kr.astra.requirement.dto.RequirementResponse;
import kr.astra.requirement.dto.RequirementSnapshot;
import kr.astra.requirement.entity.ConditionStatus;
import kr.astra.requirement.service.RequirementApplicationService;
import kr.astra.testtype.dto.ConditionPresetResponse;
import kr.astra.testtype.service.TestTypeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 시험 조건 프리셋 추천·적용 (V25). 시험 이름만 아는 사용자가 조건을 몰라도 의뢰할 수 있게 합니다.
 * <ul>
 *   <li>추천: AI 가 의뢰 내용(제목·목적·시료명)을 보고 프리셋 목록 안에서만 하나를 고릅니다. 값은 바꾸지 않습니다.</li>
 *   <li>적용: 사용자가 고른 프리셋 값을 시험조건에 넣습니다. 조건 숫자는 언제나 DB 프리셋에서 오고 AI 가 만들지 않습니다.</li>
 * </ul>
 * AI 가 실패하면(502·429) 첫 번째(가장 일반적인) 프리셋을 aiRecommended=false 로 제안합니다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ConditionPresetService {

    static final String FALLBACK_REASON = "AI 추천을 사용할 수 없어 가장 일반적인 조건을 먼저 보여 드립니다. 맞지 않으면 다른 프리셋을 골라 주세요.";
    static final String NO_CONTEXT_REASON = "의뢰 내용이 아직 없어 가장 일반적인 조건을 먼저 보여 드립니다. 시험할 제품을 적으면 더 맞는 조건을 추천해 드려요.";

    private final RequirementApplicationService requirements;
    private final TestTypeService testTypes;
    private final LlmClient llm;
    private final StructuredJson json;
    private final PromptLoader prompts;

    public PresetRecommendationResponse recommend(CurrentUser user, Long requirementId) {
        RequirementSnapshot r = requirements.snapshot(user, requirementId);
        List<ConditionPresetResponse> presets = testTypes.getPresets(r.testTypeCode());
        if (presets.isEmpty())
            return new PresetRecommendationResponse(requirementId, r.testTypeCode(), null, null,
                    "이 시험유형에는 아직 준비된 프리셋이 없습니다. 조건을 직접 입력해 주세요.", false, presets);
        ConditionPresetResponse first = presets.getFirst();
        if (blank(r.title()) && blank(r.purpose()) && blank(r.sampleName()))
            return response(r, first, NO_CONTEXT_REASON, false, presets);
        try {
            Choice choice = choose(r, presets);
            ConditionPresetResponse chosen = presets.stream().filter(p -> p.code().equals(choice.code()))
                    .findFirst().orElseThrow(() -> StructuredJson.invalid("목록에 없는 프리셋"));
            return response(r, chosen, choice.reason(), true, presets);
        } catch (BusinessException e) {
            if (!AiFallback.recoverable(e)) throw e;
            log.warn("조건 프리셋 추천 실패, 기본 프리셋으로 응답합니다: {}", e.getErrorCode());
            return response(r, first, FALLBACK_REASON, false, presets);
        }
    }

    /** 사용자가 고른 프리셋 값을 넣습니다 (프리셋에 있는 키만 바꿈). 없는 프리셋이면 404 */
    public RequirementResponse apply(CurrentUser user, Long requirementId, String presetCode) {
        RequirementSnapshot r = requirements.snapshot(user, requirementId);
        ConditionPresetResponse preset = testTypes.getPresets(r.testTypeCode()).stream()
                .filter(p -> p.code().equals(presetCode)).findFirst()
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "이 시험유형의 프리셋을 찾을 수 없습니다.", null));
        String note = "프리셋: " + preset.name();
        List<ConditionInput> inputs = preset.conditions().stream()
                .map(v -> new ConditionInput(v.key(), v.value(), v.min(), v.max(), v.valueText(), v.unit(),
                        ConditionStatus.CONFIRMED, null, note))
                .toList();
        return requirements.applyPreset(user, requirementId, inputs);
    }

    private record Choice(String code, String reason) {}

    private Choice choose(RequirementSnapshot r, List<ConditionPresetResponse> presets) {
        List<String> codes = presets.stream().map(ConditionPresetResponse::code).toList();
        Map<String, Object> input = new LinkedHashMap<>();
        input.put("testType", testTypes.nameMap().getOrDefault(r.testTypeCode(), r.testTypeCode()));
        input.put("request", Map.of("title", text(r.title()), "purpose", text(r.purpose()), "sampleName", text(r.sampleName())));
        input.put("presets", presets.stream().map(p -> Map.of("code", p.code(), "name", p.name(),
                "description", p.description())).toList());
        var reply = llm.complete(new LlmClient.Request(prompts.load("condition-preset"), json.write(input),
                StructuredJson.object(Map.of("presetCode", Map.of("type", "string", "enum", codes),
                        "reason", Map.of("type", "string"))), "low"));
        var root = json.parse(reply.text());
        json.fields(root, "presetCode", "reason");
        String code = json.text(root, "presetCode", true, 50);
        String reason = json.text(root, "reason", true, 300);
        if (!Set.copyOf(codes).contains(code)) throw StructuredJson.invalid("목록에 없는 프리셋");
        return new Choice(code, reason.strip());
    }

    private PresetRecommendationResponse response(RequirementSnapshot r, ConditionPresetResponse preset, String reason,
                                                  boolean ai, List<ConditionPresetResponse> presets) {
        return new PresetRecommendationResponse(r.requirementId(), r.testTypeCode(), preset.code(), preset.name(),
                reason, ai, presets);
    }

    private static boolean blank(String s) { return s == null || s.isBlank(); }

    /** 너무 긴 목적 문단은 앞부분만 보냄 (프리셋 선택에는 충분) */
    private static String text(String s) {
        if (s == null) return "";
        return s.length() > 2000 ? s.substring(0, 2000) : s;
    }
}
