package kr.astra.requirement.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import kr.astra.global.response.ApiResponse;
import kr.astra.global.security.CurrentUser;
import kr.astra.llm.service.ConditionPresetService;
import kr.astra.requirement.dto.PresetRecommendationResponse;
import kr.astra.requirement.dto.RequirementResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 시험 조건 프리셋 추천·적용 (BE-A, V25). 프리셋 목록 자체는 GET /test-types/{code} 의 presets */
@Tag(name = "시험조건")
@RestController
@RequestMapping("/requirements/{id}/presets")
@RequiredArgsConstructor
public class ConditionPresetController {

    private final ConditionPresetService presets;

    @Operation(summary = "조건 프리셋 AI 추천", description = "의뢰 내용(제목·목적·시료명)에 맞는 프리셋 하나를 추천합니다. "
            + "시험조건은 바꾸지 않습니다. AI 를 쓸 수 없으면 첫 번째 프리셋을 aiRecommended=false 로 제안합니다.")
    @PostMapping("/recommend")
    public ApiResponse<PresetRecommendationResponse> recommend(@AuthenticationPrincipal CurrentUser user,
                                                               @PathVariable Long id) {
        return ApiResponse.ok(presets.recommend(user, id));
    }

    @Operation(summary = "조건 프리셋 적용", description = "프리셋 값을 시험조건에 넣습니다 (CONFIRMED, source=USER). "
            + "프리셋에 있는 조건만 바꾸고 시료 질량 등 나머지는 그대로 둡니다. DRAFT 만 가능")
    @PostMapping("/{presetCode}/apply")
    public ApiResponse<RequirementResponse> apply(@AuthenticationPrincipal CurrentUser user, @PathVariable Long id,
                                                  @PathVariable String presetCode) {
        return ApiResponse.ok(presets.apply(user, id, presetCode));
    }
}
