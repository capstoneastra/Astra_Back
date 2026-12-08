package kr.astra;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import kr.astra.TestApi.Res;
import kr.astra.global.security.JwtProvider;
import kr.astra.requirement.dto.ConditionInput;
import kr.astra.requirement.entity.ConditionStatus;
import kr.astra.requirement.service.ConditionValidator;
import kr.astra.testtype.service.TestTypeService;
import kr.astra.user.entity.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.JsonNode;

/**
 * 시험 조건 프리셋 (V25): GET /test-types/{code} 의 presets, POST /requirements/{id}/presets/{code}/apply.
 * AI 추천(recommend)은 ConditionPresetServiceTest 에서 LLM 없이 검증합니다. Docker 필요.
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ConditionPresetApiTest {

    @Value("${local.server.port}")
    int port;

    @Autowired
    JwtProvider jwtProvider;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    TestTypeService testTypes;

    @Autowired
    ConditionValidator validator;

    TestApi api;
    String token;

    @BeforeEach
    void setUp() {
        api = new TestApi(port, null);
        long userId = jdbc.queryForObject("SELECT id FROM users WHERE email = 'company@astra.kr'", Long.class);
        token = jwtProvider.createAccessToken(userId, UserRole.COMPANY_USER, null);
    }

    @Test
    void 진동시험_정보에_프리셋_5개가_조건_규칙_단위로_나온다() throws Exception {
        JsonNode presets = api.get("/api/v1/test-types/VIBRATION", token).data().path("presets");
        List<String> codes = new ArrayList<>();
        presets.forEach(p -> codes.add(p.path("code").asString()));
        assertThat(codes).containsExactly("SINE_GENERAL", "RANDOM_AUTOMOTIVE", "TRANSPORT_PACKAGE",
                "AEROSPACE_RANDOM", "RESONANCE_SEARCH");
        JsonNode sine = presets.get(0);
        assertThat(sine.path("name").asString()).isEqualTo("일반 부품 정현파 소인");
        assertThat(sine.path("standardRef").asString()).contains("IEC 60068-2-6");
        JsonNode frequency = sine.path("conditions").get(0);
        assertThat(frequency.path("key").asString()).isEqualTo("frequency");
        assertThat(frequency.path("label").asString()).isEqualTo("주파수 범위");
        assertThat(frequency.path("min").asInt()).isEqualTo(10);
        assertThat(frequency.path("max").asInt()).isEqualTo(500);
        assertThat(frequency.path("unit").asString()).isEqualTo("Hz");
        assertThat(sine.path("conditions").get(1).path("valueText").asString()).isEqualTo("X·Y·Z 3축");
        // 시료마다 다른 값(질량)은 프리셋에 없음
        presets.forEach(p -> p.path("conditions").forEach(c ->
                assertThat(c.path("key").asString()).isNotIn("sample_mass", "fixture_mass")));
    }

    @Test
    void 모든_시험유형에_프리셋이_3개_이상_있고_시료마다_다른_값은_없다() {
        assertThat(testTypes.findAllOrdered()).hasSize(20).allSatisfy(type -> {
            var presets = testTypes.getPresets(type.getCode());
            assertThat(presets).as(type.getCode()).hasSizeGreaterThanOrEqualTo(3);
            presets.forEach(p -> {
                assertThat(p.conditions()).as(p.code()).isNotEmpty();
                assertThat(p.conditions()).extracting(v -> v.key())
                        .doesNotContain("sample_mass", "fixture_mass", "current", "accredited_required");
            });
        });
    }

    /** 사용자가 넣어야 하는 값 (시료·기기마다 다름, 공인성적서 여부) */
    static final java.util.Set<String> USER_KEYS = java.util.Set.of("sample_mass", "fixture_mass", "current",
            "daily_sample_count", "reach", "part_mass", "accredited_required");
    /** 시험유형마다 사용자가 넣는 값 (치수 측정·가공·적층은 크기 등급 프리셋이라 채움) */
    static final java.util.Map<String, java.util.Set<String>> TYPE_USER_KEYS = java.util.Map.of(
            "TEMPERATURE_HUMIDITY", java.util.Set.of("sample_size_x", "sample_size_y", "sample_size_z"),
            "FORMING_HEAT_TREATMENT", java.util.Set.of("sample_size_x", "sample_size_z"));
    /** 시험 방식상 일부러 비우는 값 (V27 주석) */
    static final java.util.Map<String, java.util.Set<String>> INTENTIONALLY_BLANK = java.util.Map.of(
            "TEMPERATURE_HUMIDITY:HIGH_TEMP", java.util.Set.of("humidity"),
            "TEMPERATURE_HUMIDITY:LOW_TEMP", java.util.Set.of("humidity"),
            "TEMPERATURE_HUMIDITY:THERMAL_CYCLE", java.util.Set.of("humidity"),
            "TEMPERATURE_HUMIDITY:AUTOMOTIVE_WIDE", java.util.Set.of("humidity"),
            "TEMPERATURE_HUMIDITY:DAMP_HEAT", java.util.Set.of("temperature_change_rate"),
            "TEMPERATURE_HUMIDITY:HUMIDITY_CYCLE", java.util.Set.of("temperature_change_rate"),
            "FORMING_HEAT_TREATMENT:VACUUM_HEAT_TREAT", java.util.Set.of("press_force"),
            "FORMING_HEAT_TREATMENT:HIP", java.util.Set.of("press_force"),
            "FORMING_HEAT_TREATMENT:AUTOCLAVE", java.util.Set.of("press_force"),
            "FORMING_HEAT_TREATMENT:PRESS_FORMING", java.util.Set.of("process_temperature"));

    @Test
    void 프리셋은_사용자_입력값과_일부러_비우는_값을_뺀_모든_조건을_채운다() {
        List<String> problems = new ArrayList<>();
        testTypes.findAllOrdered().forEach(type -> testTypes.getPresets(type.getCode()).forEach(preset -> {
            java.util.Set<String> filled = new java.util.HashSet<>();
            preset.conditions().forEach(v -> filled.add(v.key()));
            testTypes.getConditionRules(type.getCode()).forEach(rule -> {
                String key = rule.conditionKey();
                boolean blankOk = USER_KEYS.contains(key)
                        || TYPE_USER_KEYS.getOrDefault(type.getCode(), java.util.Set.of()).contains(key)
                        || INTENTIONALLY_BLANK.getOrDefault(type.getCode() + ":" + preset.code(), java.util.Set.of()).contains(key);
                if (!filled.contains(key) && !blankOk) problems.add(type.getCode() + ":" + preset.code() + " 빈 칸 " + key);
                if (filled.contains(key) && (USER_KEYS.contains(key)
                        || TYPE_USER_KEYS.getOrDefault(type.getCode(), java.util.Set.of()).contains(key)))
                    problems.add(type.getCode() + ":" + preset.code() + " 사용자 값을 채움 " + key);
            });
        }));
        assertThat(problems).isEmpty();
    }

    @Test
    void 온습도_프리셋은_규격에_정한_변화율과_습도를_채우고_습도_비제어_시험은_비운다() throws Exception {
        JsonNode presets = api.get("/api/v1/test-types/TEMPERATURE_HUMIDITY", token).data().path("presets");
        List<String> codes = new ArrayList<>();
        presets.forEach(p -> codes.add(p.path("code").asString()));
        assertThat(codes).containsExactly("HIGH_TEMP", "LOW_TEMP", "DAMP_HEAT", "HUMIDITY_CYCLE",
                "THERMAL_CYCLE", "AUTOMOTIVE_WIDE");
        for (JsonNode p : presets) {
            List<String> keys = new ArrayList<>();
            p.path("conditions").forEach(c -> keys.add(c.path("key").asString()));
            switch (p.path("code").asString()) {
                case "HIGH_TEMP", "LOW_TEMP", "AUTOMOTIVE_WIDE", "THERMAL_CYCLE" ->
                        assertThat(keys).containsExactly("temperature", "temperature_change_rate");
                case "DAMP_HEAT", "HUMIDITY_CYCLE" -> assertThat(keys).containsExactly("temperature", "humidity");
                default -> throw new AssertionError(p.path("code").asString());
            }
        }
        JsonNode cycle = presets.get(3).path("conditions");
        assertThat(cycle.get(0).path("min").asInt()).isEqualTo(25);
        assertThat(cycle.get(0).path("max").asInt()).isEqualTo(55);
        assertThat(cycle.get(1).path("min").asInt()).isEqualTo(90);
        assertThat(cycle.get(1).path("max").asInt()).isEqualTo(97);
        assertThat(presets.get(0).path("conditions").get(1).path("value").asInt()).isEqualTo(1);
    }

    @Test
    void 고정구_질량은_선택이라_모름으로_두어도_매칭할_수_있다() throws Exception {
        Res created = api.post("/api/v1/requirements", """
                { "testTypeCode": "VIBRATION", "title": "고정구 모름", "sampleQuantity": 1,
                  "conditions": [
                    { "key": "sample_mass", "value": 3, "unit": "kg", "status": "CONFIRMED" },
                    { "key": "fixture_mass", "unit": "kg", "status": "MISSING", "note": "모름 · 기관 고정구 사용" },
                    { "key": "frequency", "min": 10, "max": 500, "unit": "Hz", "status": "CONFIRMED" } ] }""", token);
        assertThat(created.status()).isEqualTo(201);
        JsonNode analysis = api.post("/api/v1/requirements/" + created.data().path("id").asLong() + "/analyze", "", token).data();
        assertThat(analysis.path("missing").isEmpty()).isTrue();
        assertThat(analysis.path("readyForMatching").asBoolean()).isTrue();
        assertThat(condition(created.data(), "fixture_mass").path("note").asString()).isEqualTo("모름 · 기관 고정구 사용");
    }

    @Test
    void 모든_프리셋_값은_조건_입력_검증을_통과한다() {
        testTypes.findAllOrdered().forEach(type -> testTypes.getPresets(type.getCode()).forEach(preset -> {
            List<ConditionInput> inputs = preset.conditions().stream().map(v -> new ConditionInput(v.key(), v.value(),
                    v.min(), v.max(), v.valueText(), v.unit(), ConditionStatus.CONFIRMED, null, "프리셋")).toList();
            assertThat(validator.validate(inputs, testTypes.getConditionRules(type.getCode()))).hasSize(inputs.size());
        }));
    }

    @Test
    void 프리셋_값은_숫자_범위_텍스트_중_하나만_허용한다() {
        assertThatThrownBy(() -> jdbc.update("""
                INSERT INTO test_condition_preset_values (test_type_code, preset_code, condition_key, min_num, max_num)
                VALUES ('VIBRATION', 'SINE_GENERAL', 'sample_mass', 10, 5)""")).isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> jdbc.update("""
                INSERT INTO test_condition_preset_values (test_type_code, preset_code, condition_key, value_num)
                VALUES ('VIBRATION', 'SINE_GENERAL', 'no_such_key', 1)""")).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void 적용하면_프리셋_조건만_바꾸고_시료_질량은_그대로_둔다() throws Exception {
        Res created = api.post("/api/v1/requirements", """
                { "testTypeCode": "VIBRATION", "title": "블랙박스 진동시험", "sampleName": "차량용 블랙박스", "sampleQuantity": 1,
                  "conditions": [
                    { "key": "sample_mass", "value": 15, "unit": "kg", "status": "CONFIRMED" },
                    { "key": "fixture_mass", "value": 2, "unit": "kg", "status": "CONFIRMED" } ] }""", token);
        assertThat(created.status()).isEqualTo(201);
        long id = created.data().path("id").asLong();
        String base = "/api/v1/requirements/" + id + "/presets/";

        // 필수인 주파수가 없어 아직 매칭 불가
        assertThat(api.post("/api/v1/requirements/" + id + "/analyze", "", token).data()
                .path("readyForMatching").asBoolean()).isFalse();

        Res applied = api.post(base + "RANDOM_AUTOMOTIVE/apply", "", token);
        assertThat(applied.status()).isEqualTo(200);
        JsonNode frequency = condition(applied.data(), "frequency");
        assertThat(frequency.path("min").asInt()).isEqualTo(10);
        assertThat(frequency.path("max").asInt()).isEqualTo(1000);
        assertThat(frequency.path("status").asString()).isEqualTo("CONFIRMED");
        assertThat(frequency.path("source").asString()).isEqualTo("USER");
        assertThat(frequency.path("note").asString()).isEqualTo("프리셋: 차량 탑재 전자부품 랜덤 진동");
        assertThat(condition(applied.data(), "excitation_axis").path("valueText").asString()).isEqualTo("X·Y·Z 3축");
        assertThat(condition(applied.data(), "sample_mass").path("value").asInt()).isEqualTo(15);
        assertThat(api.post("/api/v1/requirements/" + id + "/analyze", "", token).data()
                .path("readyForMatching").asBoolean()).isTrue();

        // 다른 프리셋으로 바꾸면 프리셋 조건만 바뀜
        Res changed = api.post(base + "TRANSPORT_PACKAGE/apply", "", token);
        assertThat(condition(changed.data(), "frequency").path("max").asInt()).isEqualTo(200);
        assertThat(condition(changed.data(), "excitation_axis").path("valueText").asString()).isEqualTo("Z축(수직)");
        assertThat(condition(changed.data(), "fixture_mass").path("value").asInt()).isEqualTo(2);

        assertThat(api.post(base + "NOPE/apply", "", token).code()).isEqualTo("NOT_FOUND");
        // 남의 시험조건에는 적용 불가
        String other = jwtProvider.createAccessToken(
                jdbc.queryForObject("SELECT id FROM users WHERE email = 'company2@astra.kr'", Long.class),
                UserRole.COMPANY_USER, null);
        assertThat(api.post(base + "SINE_GENERAL/apply", "", other).status()).isEqualTo(403);
    }

    private static JsonNode condition(JsonNode requirement, String key) {
        for (JsonNode c : requirement.path("conditions"))
            if (key.equals(c.path("key").asString())) return c;
        throw new AssertionError("조건 없음: " + key);
    }
}
