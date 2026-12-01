-- =====================================================================
-- V24: 가용 상태가 비어 있는 시연용 장비(ASTRA-DEMO)에 시연 상태를 채움 (BE-A, 2026-12-01)
--  V8 시연 장비 268대 중 31대가 UNKNOWN 이라 장비 찾기에서 '정보 없음'으로 몰려 보였다.
--  external_id 끝자리 기준이라 DB 마다 같은 값: 0·5 → BUSY, 나머지 → AVAILABLE
--  · MAINTENANCE·UNAVAILABLE 은 넣지 않는다: 예약 제안·확정이 막혀 진행 중인 시연 의뢰가 일정 협의에서 멈춤
--  · 공개 장비 목록에서 가져온 ASTRA-CAND 장비는 건드리지 않는다 (실제 상태를 모르므로 UNKNOWN 유지)
--  · 기관 담당자가 직접 정한 상태(availability_updated_by)는 덮어쓰지 않는다
-- =====================================================================
UPDATE equipment
SET availability = CASE right(external_id, 1)
        WHEN '0' THEN 'BUSY' WHEN '5' THEN 'BUSY'
        ELSE 'AVAILABLE' END,
    availability_updated_at = now(),
    availability_note = 'DEMO: 시연용 가용 상태. 실제 이용 전 보유 조직 확인 필요.'
WHERE external_id LIKE 'ASTRA-DEMO-%'
  AND is_mock
  AND availability = 'UNKNOWN'
  AND availability_updated_by IS NULL;
