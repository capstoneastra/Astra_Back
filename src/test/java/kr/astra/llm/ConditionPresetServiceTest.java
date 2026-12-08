package kr.astra.llm;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import kr.astra.global.exception.BusinessException;
import kr.astra.global.exception.ErrorCode;
import kr.astra.global.security.CurrentUser;
import kr.astra.llm.client.LlmClient;
import kr.astra.llm.prompt.PromptLoader;
import kr.astra.llm.service.ConditionPresetService;
import kr.astra.llm.service.StructuredJson;
import kr.astra.requirement.dto.ConditionInput;
import kr.astra.requirement.dto.RequirementSnapshot;
import kr.astra.requirement.entity.ConditionStatus;
import kr.astra.requirement.service.RequirementApplicationService;
import kr.astra.testtype.dto.ConditionPresetResponse;
import kr.astra.testtype.service.TestTypeService;
import kr.astra.user.entity.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import tools.jackson.databind.json.JsonMapper;

class ConditionPresetServiceTest {
    final CurrentUser user = new CurrentUser(1L, UserRole.COMPANY_USER, null);
    final RequirementApplicationService requirements = mock(RequirementApplicationService.class);
    final TestTypeService types = mock(TestTypeService.class);
    final LlmClient llm = mock(LlmClient.class);
    final ConditionPresetService service = new ConditionPresetService(requirements, types, llm,
            new StructuredJson(JsonMapper.builder().build()), new PromptLoader());

    final List<ConditionPresetResponse> presets = List.of(
            preset("SINE_GENERAL", "일반 부품 정현파 소인", 10, 500, "X·Y·Z 3축"),
            preset("RANDOM_AUTOMOTIVE", "차량 탑재 전자부품 랜덤 진동", 10, 1000, "X·Y·Z 3축"));

    static ConditionPresetResponse preset(String code, String name, int min, int max, String axis) {
        return new ConditionPresetResponse(code, name, name + " 설명", null, List.of(
                new ConditionPresetResponse.Value("frequency", "주파수 범위", null, BigDecimal.valueOf(min),
                        BigDecimal.valueOf(max), null, "Hz"),
                new ConditionPresetResponse.Value("excitation_axis", "가진 축", null, null, null, axis, null)));
    }

    void request(String title, String sampleName) {
        when(requirements.snapshot(user, 7L)).thenReturn(new RequirementSnapshot(7L, "VIBRATION", title, null,
                sampleName, 1, List.of()));
    }

    void reply(String text) {
        when(llm.complete(any())).thenReturn(new LlmClient.Reply(text, "m", "r", 1, 1));
    }

    @BeforeEach
    void setup() {
        when(types.getPresets("VIBRATION")).thenReturn(presets);
        when(types.nameMap()).thenReturn(Map.of("VIBRATION", "진동시험"));
    }

    @Test
    void AI_가_의뢰_내용에_맞는_프리셋을_고른다() {
        request("블랙박스 진동시험", "차량용 블랙박스");
        reply("{\"presetCode\":\"RANDOM_AUTOMOTIVE\",\"reason\":\"차량에 장착되는 전자부품이라 차량 진동 조건이 맞습니다.\"}");
        var result = service.recommend(user, 7L);
        assertThat(result.presetCode()).isEqualTo("RANDOM_AUTOMOTIVE");
        assertThat(result.presetName()).isEqualTo("차량 탑재 전자부품 랜덤 진동");
        assertThat(result.aiRecommended()).isTrue();
        assertThat(result.reason()).contains("차량");
        assertThat(result.presets()).hasSize(2);
        // AI 에는 프리셋 코드 목록만 enum 으로 줌 (조건 숫자는 보내지도 받지도 않음)
        ArgumentCaptor<LlmClient.Request> sent = ArgumentCaptor.forClass(LlmClient.Request.class);
        verify(llm).complete(sent.capture());
        assertThat(sent.getValue().input()).contains("차량용 블랙박스").doesNotContain("1000");
        verify(requirements, never()).applyPreset(any(), any(), any());
    }

    @Test
    void 목록에_없는_코드나_형식_오류면_첫_번째_프리셋으로_대신한다() {
        request("블랙박스 진동시험", null);
        for (String raw : List.of("{\"presetCode\":\"INVENTED\",\"reason\":\"x\"}", "not json",
                "{\"presetCode\":\"SINE_GENERAL\"}", "{\"presetCode\":\"SINE_GENERAL\",\"reason\":\"x\",\"value\":3}")) {
            reset(llm);
            reply(raw);
            var result = service.recommend(user, 7L);
            assertThat(result.presetCode()).isEqualTo("SINE_GENERAL");
            assertThat(result.aiRecommended()).isFalse();
        }
    }

    @Test
    void 공급자_오류와_한도_초과는_기본_프리셋으로_권한_오류는_그대로() {
        request("블랙박스 진동시험", null);
        for (var failure : List.of(new BusinessException(ErrorCode.AI_UPSTREAM_ERROR),
                new BusinessException(ErrorCode.TOO_MANY_REQUESTS))) {
            reset(llm);
            when(llm.complete(any())).thenThrow(failure);
            assertThat(service.recommend(user, 7L).aiRecommended()).isFalse();
        }
        reset(llm);
        when(llm.complete(any())).thenThrow(new BusinessException(ErrorCode.FORBIDDEN));
        assertThatThrownBy(() -> service.recommend(user, 7L)).isInstanceOf(BusinessException.class);
    }

    @Test
    void 의뢰_내용이_비어_있으면_AI_를_부르지_않는다() {
        request(" ", null);
        var result = service.recommend(user, 7L);
        assertThat(result.presetCode()).isEqualTo("SINE_GENERAL");
        assertThat(result.aiRecommended()).isFalse();
        verifyNoInteractions(llm);
    }

    @Test
    void 프리셋이_없는_시험유형은_추천_없이_응답한다() {
        when(requirements.snapshot(user, 7L)).thenReturn(new RequirementSnapshot(7L, "HARDNESS", "경도", null, null, 1, List.of()));
        when(types.getPresets("HARDNESS")).thenReturn(List.of());
        var result = service.recommend(user, 7L);
        assertThat(result.presetCode()).isNull();
        assertThat(result.presets()).isEmpty();
        verifyNoInteractions(llm);
    }

    @Test
    void 적용하면_프리셋_값을_확정_조건으로_넘긴다() {
        request("블랙박스", null);
        service.apply(user, 7L, "RANDOM_AUTOMOTIVE");
        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<ConditionInput>> inputs = ArgumentCaptor.forClass(List.class);
        verify(requirements).applyPreset(eq(user), eq(7L), inputs.capture());
        assertThat(inputs.getValue()).extracting(ConditionInput::key).containsExactly("frequency", "excitation_axis");
        ConditionInput frequency = inputs.getValue().getFirst();
        assertThat(frequency.min()).isEqualByComparingTo("10");
        assertThat(frequency.max()).isEqualByComparingTo("1000");
        assertThat(frequency.status()).isEqualTo(ConditionStatus.CONFIRMED);
        assertThat(frequency.note()).isEqualTo("프리셋: 차량 탑재 전자부품 랜덤 진동");
    }

    @Test
    void 다른_시험유형의_프리셋이나_없는_코드는_404() {
        request("블랙박스", null);
        assertThatThrownBy(() -> service.apply(user, 7L, "NOPE")).isInstanceOfSatisfying(BusinessException.class,
                e -> assertThat(e.getErrorCode()).isEqualTo(ErrorCode.NOT_FOUND));
        verify(requirements, never()).applyPreset(any(), any(), any());
    }
}
