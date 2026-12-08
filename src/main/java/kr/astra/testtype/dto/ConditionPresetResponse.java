package kr.astra.testtype.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * 시험 조건 프리셋 (GET /test-types/{code} 의 presets). 고르면 conditions 값이 시험조건에 채워집니다.
 * 시료 질량·크기처럼 시료마다 다른 값은 들어 있지 않습니다.
 *
 * @param code        프리셋 코드 (시험유형 안에서 고유. 적용 API 경로에 씀)
 * @param description 어떤 제품·상황에 쓰는지
 * @param standardRef 참고 규격 (없으면 null)
 */
public record ConditionPresetResponse(String code, String name, String description, String standardRef,
                                      List<Value> conditions) {

    /** conditionRules 와 같은 키·기준 단위. value / min·max / valueText 중 하나만 채워짐 */
    public record Value(String key, String label, BigDecimal value, BigDecimal min, BigDecimal max,
                        String valueText, String unit) {
    }
}
