-- =====================================================================
-- V27: 프리셋 선택 조건 보강 (BE-A, 2026-12-08)
--  V26 프리셋이 필수 조건만 채운 곳이 많아, 시험유형별 선택 조건 중 규격·시험 방식으로 정해지는 값을 채운다.
--  시료마다 다른 값(질량·전류·하루 시료 수·로봇 반경·시료 크기)과 공인성적서 여부는 여전히 채우지 않는다.
--
--  1) 온습도
--   · 온도 변화율: 고온·저온·차량 넓은 범위 시험은 규격이 '1 °C/min 이하'로 천천히 바꾸도록 정함 → 1 °C/min
--     (매칭은 요구 변화율 ≤ 장비 최대 변화율이라 거의 모든 챔버가 만족, 기관에 전달할 조건으로 의미가 있음)
--   · 습도: 고온(건열)·저온·온도 사이클은 습도를 제어하지 않는 시험이라 일부러 비워 둔다.
--     채우면 습도 제어가 없는 챔버가 매칭에서 빠지게 된다.
--   · 온습도 사이클(IEC 60068-2-30): 25 ↔ 55 °C, 상대습도 90~97 %RH 새 프리셋
--  2) 인장·압축: 필요 변위(스트로크, 크로스헤드 이동 거리). 시편 규격과 재료 연신으로 대략 정해짐
--     (매칭은 요구 ≤ 장비 이동 거리)
--  3) 성형·열처리 '판재 프레스 성형': 냉간 성형이라 공정 온도는 비움 (상온)
--  나머지 시험유형은 V26 에서 이미 정해지는 조건을 모두 채웠음 (검토 결과 docs/work-log-be-a.md 25번)
-- =====================================================================

INSERT INTO test_condition_preset_values (test_type_code, preset_code, condition_key, value_num) VALUES
    ('TEMPERATURE_HUMIDITY', 'HIGH_TEMP', 'temperature_change_rate', 1),
    ('TEMPERATURE_HUMIDITY', 'LOW_TEMP', 'temperature_change_rate', 1),
    ('TEMPERATURE_HUMIDITY', 'AUTOMOTIVE_WIDE', 'temperature_change_rate', 1);

UPDATE test_condition_presets SET display_order = display_order + 1
WHERE test_type_code = 'TEMPERATURE_HUMIDITY' AND display_order >= 3;

UPDATE test_condition_presets
SET description = '높은 온도에서 동작하거나 보관될 때 이상이 없는지 확인하는 기본 시험. 습도는 제어하지 않음(건열).'
WHERE test_type_code = 'TEMPERATURE_HUMIDITY' AND preset_code = 'HIGH_TEMP';

INSERT INTO test_condition_presets (test_type_code, preset_code, name, description, standard_ref, display_order) VALUES
    ('TEMPERATURE_HUMIDITY', 'HUMIDITY_CYCLE', '온습도 사이클 (결로)',
     '온도를 올리고 내리면서 높은 습도를 유지해 결로·흡습에 의한 부식·절연 불량을 확인. 실외·욕실·차량 실내 제품.',
     'IEC 60068-2-30', 3);

INSERT INTO test_condition_preset_values (test_type_code, preset_code, condition_key, min_num, max_num) VALUES
    ('TEMPERATURE_HUMIDITY', 'HUMIDITY_CYCLE', 'temperature', 25, 55),
    ('TEMPERATURE_HUMIDITY', 'HUMIDITY_CYCLE', 'humidity', 90, 97);

-- 인장: 크로스헤드 이동 거리 (고무는 V26 에서 800 mm)
INSERT INTO test_condition_preset_values (test_type_code, preset_code, condition_key, value_num) VALUES
    ('TENSILE', 'METAL_SHEET', 'stroke', 100),
    ('TENSILE', 'METAL_BAR', 'stroke', 100),
    ('TENSILE', 'PLASTIC', 'stroke', 500),
    ('TENSILE', 'COMPOSITE', 'stroke', 20);

-- 압축: 시편을 누르는 거리
INSERT INTO test_condition_preset_values (test_type_code, preset_code, condition_key, value_num) VALUES
    ('COMPRESSION', 'CONCRETE', 'stroke', 10),
    ('COMPRESSION', 'METAL', 'stroke', 20),
    ('COMPRESSION', 'PLASTIC', 'stroke', 25),
    ('COMPRESSION', 'PACKAGE', 'stroke', 50),
    ('COMPRESSION', 'FOAM', 'stroke', 50);
