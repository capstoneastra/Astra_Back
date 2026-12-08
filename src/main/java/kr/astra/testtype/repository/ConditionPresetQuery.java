package kr.astra.testtype.repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import kr.astra.testtype.dto.ConditionPresetResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowCallbackHandler;
import org.springframework.stereotype.Repository;

/** test_condition_presets(+ values): 시험유형별 조건 프리셋 (V25, 읽기 전용) */
@Repository
@RequiredArgsConstructor
public class ConditionPresetQuery {

    private final JdbcTemplate jdbc;

    /** 표시 순서대로. 값은 조건 규칙 표시 순서대로, 라벨·단위는 조건 규칙에서 */
    public List<ConditionPresetResponse> forType(String code) {
        Map<String, ConditionPresetResponse> presets = new LinkedHashMap<>();
        jdbc.query("""
                SELECT preset_code, name, description, standard_ref FROM test_condition_presets
                WHERE test_type_code = ? ORDER BY display_order, preset_code
                """, (RowCallbackHandler) rs -> presets.put(rs.getString(1), new ConditionPresetResponse(
                rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4), new ArrayList<>())), code);
        if (presets.isEmpty()) return List.of();
        jdbc.query("""
                SELECT v.preset_code, v.condition_key, r.label, v.value_num, v.min_num, v.max_num, v.value_text, r.unit
                FROM test_condition_preset_values v
                JOIN test_condition_rules r ON r.test_type_code = v.test_type_code AND r.condition_key = v.condition_key
                WHERE v.test_type_code = ? ORDER BY r.display_order, v.condition_key
                """, (RowCallbackHandler) rs -> {
            ConditionPresetResponse preset = presets.get(rs.getString(1));
            if (preset != null) preset.conditions().add(new ConditionPresetResponse.Value(rs.getString(2),
                    rs.getString(3), rs.getBigDecimal(4), rs.getBigDecimal(5), rs.getBigDecimal(6),
                    rs.getString(7), rs.getString(8)));
        }, code);
        return presets.values().stream().map(p -> new ConditionPresetResponse(p.code(), p.name(), p.description(),
                p.standardRef(), List.copyOf(p.conditions()))).toList();
    }
}
