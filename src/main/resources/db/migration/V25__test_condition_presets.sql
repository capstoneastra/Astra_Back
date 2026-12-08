-- =====================================================================
-- V25: 시험 조건 프리셋 (BE-A, 2026-12-08)
--  시험 이름만 아는 처음 사용자를 위해, 자주 쓰는 시험 조건 묶음을 미리 둔다.
--  · AI 가 의뢰 내용(제목·목적·시료명)을 보고 이 중 하나를 추천하고, 사용자가 고르면 조건이 채워진다.
--  · AI 는 프리셋 목록 안에서만 고른다. 시험 조건 숫자를 AI 가 새로 만들지 않는다.
--  · 시료 질량·크기처럼 시료마다 다른 값은 프리셋에 넣지 않는다 (사용자가 입력).
--  · 값은 규격에서 흔히 쓰는 대표 범위다. 실제 시험 레벨(가속도·PSD 등)은 기관과 협의한다.
--  단위는 test_condition_rules.unit(기준 단위)을 그대로 쓴다.
-- =====================================================================

CREATE TABLE test_condition_presets (
    test_type_code  VARCHAR(50)  NOT NULL REFERENCES test_types(code) ON DELETE CASCADE,
    preset_code     VARCHAR(50)  NOT NULL,
    name            VARCHAR(100) NOT NULL,
    description     VARCHAR(500) NOT NULL,   -- 어떤 제품·상황에 쓰는지 (화면 안내 + AI 추천 근거)
    standard_ref    VARCHAR(200),            -- 참고 규격
    display_order   INT          NOT NULL DEFAULT 0,
    PRIMARY KEY (test_type_code, preset_code)
);

CREATE TABLE test_condition_preset_values (
    test_type_code  VARCHAR(50)  NOT NULL,
    preset_code     VARCHAR(50)  NOT NULL,
    condition_key   VARCHAR(80)  NOT NULL,
    value_num       NUMERIC,
    min_num         NUMERIC,
    max_num         NUMERIC,
    value_text      VARCHAR(300),
    PRIMARY KEY (test_type_code, preset_code, condition_key),
    FOREIGN KEY (test_type_code, preset_code)
        REFERENCES test_condition_presets(test_type_code, preset_code) ON DELETE CASCADE,
    FOREIGN KEY (test_type_code, condition_key)
        REFERENCES test_condition_rules(test_type_code, condition_key) ON DELETE CASCADE,
    -- 숫자 하나 / 범위 / 텍스트 중 정확히 한 가지
    CHECK (
        (value_num IS NOT NULL AND min_num IS NULL AND max_num IS NULL AND value_text IS NULL)
     OR (value_num IS NULL AND min_num IS NOT NULL AND max_num IS NOT NULL AND min_num <= max_num AND value_text IS NULL)
     OR (value_num IS NULL AND min_num IS NULL AND max_num IS NULL AND value_text IS NOT NULL)
    )
);

-- 진동시험 (조건: frequency Hz 범위, excitation_axis 텍스트)
INSERT INTO test_condition_presets (test_type_code, preset_code, name, description, standard_ref, display_order) VALUES
    ('VIBRATION', 'SINE_GENERAL', '일반 부품 정현파 소인',
     '전자·기계 부품의 기본 내진동성을 확인하는 가장 일반적인 시험. 용도를 특정하기 어렵거나 처음 의뢰할 때.',
     'IEC 60068-2-6 (KS C IEC 60068-2-6)', 0),
    ('VIBRATION', 'RANDOM_AUTOMOTIVE', '차량 탑재 전자부품 랜덤 진동',
     '승용·상용차에 장착되는 ECU·센서·블랙박스·배터리 관리장치 등 차량 주행 진동을 받는 부품.',
     'ISO 16750-3', 1),
    ('VIBRATION', 'TRANSPORT_PACKAGE', '포장 화물 운송 진동',
     '완제품을 포장한 상태로 트럭 운송 중 받는 진동을 재현. 포장재·완제품 출하 검증.',
     'ASTM D4169 / ISTA 3A', 2),
    ('VIBRATION', 'AEROSPACE_RANDOM', '항공·우주 탑재품 랜덤 진동',
     '위성·발사체·항공기·드론에 실리는 탑재 장비와 부품의 발사·비행 진동 환경 검증.',
     'NASA GEVS (GSFC-STD-7000) / MIL-STD-810 Method 514', 3),
    ('VIBRATION', 'RESONANCE_SEARCH', '공진 탐색 (저레벨 정현파)',
     '본 시험 전에 시료·고정구의 고유진동수(공진점)를 찾는 사전 시험. 설계 검증·구조 해석 비교용.',
     'IEC 60068-2-6 (공진 탐색)', 4);

INSERT INTO test_condition_preset_values (test_type_code, preset_code, condition_key, min_num, max_num, value_text) VALUES
    ('VIBRATION', 'SINE_GENERAL',      'frequency', 10, 500,  NULL),
    ('VIBRATION', 'RANDOM_AUTOMOTIVE', 'frequency', 10, 1000, NULL),
    ('VIBRATION', 'TRANSPORT_PACKAGE', 'frequency', 1,  200,  NULL),
    ('VIBRATION', 'AEROSPACE_RANDOM',  'frequency', 20, 2000, NULL),
    ('VIBRATION', 'RESONANCE_SEARCH',  'frequency', 5,  2000, NULL);

INSERT INTO test_condition_preset_values (test_type_code, preset_code, condition_key, value_text) VALUES
    ('VIBRATION', 'SINE_GENERAL',      'excitation_axis', 'X·Y·Z 3축'),
    ('VIBRATION', 'RANDOM_AUTOMOTIVE', 'excitation_axis', 'X·Y·Z 3축'),
    ('VIBRATION', 'TRANSPORT_PACKAGE', 'excitation_axis', 'Z축(수직)'),
    ('VIBRATION', 'AEROSPACE_RANDOM',  'excitation_axis', 'X·Y·Z 3축'),
    ('VIBRATION', 'RESONANCE_SEARCH',  'excitation_axis', 'X·Y·Z 3축');
