package kr.astra.requirement.dto;

import java.util.List;
import kr.astra.testtype.dto.ConditionPresetResponse;

/**
 * POST /requirements/{id}/presets/recommend: AI 가 의뢰 내용에 맞는 조건 프리셋 하나를 추천합니다. 시험조건은 바꾸지 않습니다.
 *
 * @param presetCode    추천 프리셋 코드. 이 시험유형에 프리셋이 없으면 null
 * @param reason        추천 이유 (사용자에게 그대로 보여 줌)
 * @param aiRecommended true = AI 가 골랐음, false = AI 를 쓸 수 없어 기본(첫 번째) 프리셋을 제안
 * @param presets       고를 수 있는 프리셋 전체 (다른 것으로 바꿀 수 있게)
 */
public record PresetRecommendationResponse(Long requirementId, String testTypeCode, String presetCode,
                                           String presetName, String reason, boolean aiRecommended,
                                           List<ConditionPresetResponse> presets) {
}
