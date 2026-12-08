# BE-A 작업 기록 (윤준수)

플랫폼 기반(인증·권한, 장비 데이터, 관리자, 대시보드) 작업을 덩어리별로 기록합니다. 최신 작업이 위에 옵니다.
API 형식은 [`api-spec.md`](api-spec.md), 담당·일정은 [`team-guide.md`](team-guide.md) §5 를 봅니다.

| 덩어리 | 내용 | 상태 | main 반영 |
|---|---|---|---|
| 1 | 인증·권한 (회원가입·로그인·JWT·AccessGuard·시연 계정) | ✅ | PR #5 (2026-11-07) |
| 1-2 | 가입 이메일 인증 + 기업·기관 모두 관리자 승인 | ✅ | PR #5 |
| 2 | 장비 목록·검색·상세, 시험유형, 기관, EquipmentQueryService | ✅ | PR #5 |
| 3 | 기관 장비 관리, 유사·중복·비교, 관리자 정지·조직 관리·장비 이관 | ✅ | PR #6 (2026-11-08) |
| 4 | 대시보드, 자연어 검색, 90일 경과 장비 알림 | ✅ | PR #7 (2026-11-08) |
| 5 | 연동·배포 준비: CORS(PR #7) · Dockerfile · 운영 compose · 운영 설정 · 시연 점검표 (배포는 아직) | ✅ | PR #7 · PR #8 (2026-11-08) |
| 통합 1차 | BE-C 병합 후 통합 점검, SSE 끊김 수정 | ✅ | PR #10 (2026-11-09) |
| 추가 | 비교표 이용 조건(비용·기간), 정지 계정 즉시 차단, 기존 서비스(ZEUS)와의 차이 | ✅ | PR #11 (2026-11-09) |
| 6주차 | 배포, 통합 테스트, 시연 시나리오 확인 | 🔶 진행 중 | 배포는 VM 정해지면. BE-B 구현은 PR #13 (2026-11-10) 병합됨 |
| 안정화 | 인증·토큰·메일·장비 조회의 동시성·성능 수정 9건 (윤준수, 2026-11-16) | ✅ | PR #14 (2026-11-16) |
| 7 | 기업·기관·대학 간 장비 공유로 확장 (교수님 피드백) + 가상 조직·시연 장비 268대 (윤준수, 2026-11-17) | ✅ | PR #15 · PR #16 (2026-11-17) |
| 8 | 시연 계정 비밀번호 재설정 (V9, 모두 `12345678`), 2026-11-17 | ✅ | `957db90` |
| 통합 2차 | V8·V9 이후 시연 시나리오 전체를 실제 서버에서 재점검, 2026-11-18 | ✅ | `d3198ce` |
| 9 | 통합 2차에서 찾은 AI 초안·매칭·상담 문제 수정 (BE-C 코드, 윤준수가 수정), 2026-11-18 | ✅ | 41e12c0 |
| 10 | 전체 코드 점검 후 과부하·오류 위험 수정 (BE-A·B·C 전 영역), 2026-11-18 | ✅ | PR #17 |
| 11 | 회의 결정 반영: 시험 대행, 의뢰 항목 2단계, 예상 이용료, 결과·성적서, 연구자번호, 공동/단독활용 (BE-A·B·C), 2026-11-20 | ✅ | `8fe2e4f`~`acdaac3` (push, PR 전) |
| 12 | 이용 희망 기간 제출 필수, 성적서·첨부파일 업로드(서버 디스크), 2026-11-20 | ✅ | `d24cf5d`·`2af083b` |
| 13 | 연동 준비: 필수 검사 스위치, 시연 데이터 스크립트(실제 서버 점검), AI 상담에 DB 장비 소개, 프론트 연동 안내서, 2026-11-22 | ✅ | 커밋 전 |
| 14 | 프론트 화면 정리 요청 6건: 데모 문구, 이용료 형식 통일, 관리자 시험유형별 수요·공급, 비밀번호 변경, 데모 예약, 장비 목록 필드, 2026-11-24 | ✅ | `666e9da` |
| 15 | 시연 계정 이메일·비밀번호 짧게 (`@astra.kr`, `1234`), 2026-11-25 | ✅ | `37dc9e4` (PR #22) |
| 16 | 새 프론트 연동: 계정 찾기 API 4개, 기업 대시보드 확정 일정, 시연 확정 예약 7건, 장비 목록 `specs`, 2026-11-26 | ✅ | 커밋 전 |
| 17 | AI 상담: Gemini 붐빌 때 다음 모델·Claude 로 넘기기, 메시지당 25초 마감 (BE-C 코드), 2026-11-27 | ✅ | `9ae5d14` |
| 18 | 시험유형 없던 장비 50대 정리(V22), 매칭 판정 한글 이름·이유(V21), DB 점검 SQL, 2026-11-27 | ✅ | `531812e`, 시연 서버 배포 |
| 19 | 시연 서버 DB 점검 결과 반영: 이용료 빈 장비 '협의'(V23·등록 기본값), 시연 기업 지역, 2026-11-27 | ✅ | 커밋 전 |
| 20 | 장비 찾기 '일정 제한' 필터 400 오류·'확인 필요' 쏠림: FE 가용 상태 값을 BE 와 맞춤, 시연 장비 빈 상태 채움(V24), 2026-12-01 | ✅ | 커밋 전 |
| 21 | FE 받은 의뢰 목록: 열 간격 고르게, 신청 기업 '—'·희망 시험일 '협의'만 보이던 문제 (목록 응답 칸 이름 불일치), 2026-12-01 | ✅ | 커밋 전 |
| 22 | 코드 검토 반영: V24 점검 중 제외, 장비 PATCH 이용료 단위·상태 메모 보존, 시연 장비 캘린더, 예약 조회 366일 기준, FE 가용 상태 이름표 한 곳으로, 2026-12-01 | ✅ | 커밋 전 |
| 23 | 시험 조건 프리셋 + AI 추천 (V25): 시험 이름만 알아도 조건을 채울 수 있게, 진동시험 5개, 2026-12-08 | ✅ | PR #33, 시연 서버 배포 |
| 24 | 프리셋 20개 시험유형 전체로 (V26) + 진동시험 고정구 질량 선택 입력('모름 · 기관 고정구 사용'), 2026-12-08 | ✅ | `2fe98d5` (PR #34) |
| 25 | 프리셋 선택 조건 보강 (V27): 온습도 변화율·온습도 사이클, 인장·압축 스트로크, 전체 시험유형 점검 테스트, 2026-12-08 | ✅ | 커밋 전 |

## 2026-12-08 · 25번: 프리셋 선택 조건 보강 (V27)

V26 프리셋은 필수 조건만 채운 곳이 많았음 → 20개 시험유형의 선택 조건을 하나씩 보고, 규격·시험 방식으로 정해지는 값은 채움 (V26 은 이미 main 에 병합돼 새 마이그레이션 `V27__preset_details.sql`)

**채운 것**
- 온습도: 고온·저온·차량 넓은 범위에 온도 변화율 1 °C/min (IEC 60068-2-1·2 가 '1 °C/min 이하'). 새 프리셋 '온습도 사이클 (결로)' 25~55 °C · 90~97 %RH (IEC 60068-2-30) → 온습도 6개
- 인장 스트로크: 금속 판재·봉재 100 mm, 플라스틱 500 mm, 복합재 20 mm (고무 800 mm 는 V26)
- 압축 스트로크: 콘크리트 10, 금속 20, 플라스틱 25, 포장 상자 50, 폼 50 mm

**일부러 비운 것**
- 습도: 고온(건열)·저온·온도 사이클·차량 넓은 범위는 습도를 제어하지 않는 시험. 채우면 습도 제어 없는 챔버가 매칭에서 빠짐. 고온 설명에 '습도 제어 안 함(건열)'
- 온도 변화율: 고온고습·온습도 사이클 (온도 고정 또는 규격 사이클)
- 성형·열처리: 진공 열처리·HIP·오토클레이브의 가압력(프레스 공정 아님), 판재 프레스 성형의 공정 온도(냉간)
- 사용자 값: 시료·고정구 질량, 배터리·전원 전류, 하루 시료 수, 로봇 작업 반경, 가공물 질량, 공인성적서 여부, 온습도·성형 시료 크기

**나머지 시험유형**: 충격·경도·현미경·X선·RF·소음·공정 계측·치수·가공·적층·초음파·질량특성·재료 분석은 V26 에서 정해지는 조건을 이미 모두 채움

**테스트**: `ConditionPresetApiTest` 에 '프리셋은 사용자 값·일부러 비운 값을 뺀 모든 조건을 채운다' 추가. 위 목록을 코드로 적어 두고 81개 프리셋 × 조건 규칙 전체를 확인 (조건 규칙이나 프리셋이 바뀌어 빈 칸이 생기면 실패). 온습도 프리셋별 키 확인 포함 8개 통과

---

## 2026-12-08 · 24번: 프리셋 전체 시험유형 + 고정구 질량 선택

**DB** `V26__presets_all_test_types.sql`
- 진동시험 `fixture_mass` 필수 → 선택. 처음 의뢰하는 사람은 고정구를 모르고 실제로는 기관 고정구를 쓰는 경우가 많아, 필수면 다음으로 못 넘어감. 모르면 `MISSING` + note `모름 · 기관 고정구 사용` 으로 저장 → 분석의 missing 에서 빠지고 매칭은 비교하지 않음(선택 조건 빈 값은 점수에 영향 없음, 기존 RuleMatcher 동작). 값을 넣으면 지금처럼 장비 한도와 비교
  - 처음엔 매칭에 '기관 확인 필요'로 남기려 했으나, FE 조건 편집기가 빈 선택 조건을 모두 MISSING 으로 보내서 매칭 규칙을 바꾸면 다른 선택 조건까지 점수가 깎임 → 매칭 코드는 그대로 두고 메모로만 남김
- 나머지 19개 시험유형 프리셋 75개 (시험유형마다 3~5개). 원칙은 V25 와 같음: 규격 대표 조건만, 시료마다 다른 값(질량·배터리/전원 전류)은 안 넣음. 시료 크기가 필수인 가공·적층·치수 측정은 '크기 등급' 프리셋(대략적인 상한, 설명에 고쳐 쓰라고 적음)
  - 예: 온습도(고온·저온·85℃/85%RH·온도 사이클·차량 −40~125℃), 경도(HRC 150kgf·HRB·브리넬 3000kgf·HV10·HV0.1), 인장(금속 판재 100kN·봉재 300kN·플라스틱·복합재·고무), RF(2.4GHz·5G·X 대역·77GHz 레이더), X선(80·160·225·450kV), 초음파(용접부 2~5MHz 등)

**문서**: api-spec (`fixture_mass` isRequired false, 상담·분석·매칭 예시에서 고정구 MISSING 제거, presets 설명), demo-scenario 6번 메모

**테스트**: `ConditionPresetApiTest` 에 '모든 시험유형 프리셋 3개 이상·시료마다 다른 키 없음', '고정구 모름이어도 readyForMatching' 추가. 기존 '모든 프리셋 값이 조건 검증 통과' 테스트가 75개 전부 확인. `DemoScenarioTest` 필수 키 2개로

**확인**: BE 전체 404개 중 실패 3개 (`AuthFlowTest` 1·`RequestHardeningTest` 2, 로컬 `ASTRA_RULES_STRICT=false`, 무관). 나머지 통과

**배포 후**: 서버 `git pull` → `up -d --build` 로 V26 자동 적용

---

## 2026-12-08 · 23번: 시험 조건 프리셋 + AI 추천

처음 의뢰하는 사람은 "진동시험"이라는 이름만 알고 주파수·가진 축 같은 조건은 모름 → 자주 쓰는 조건 묶음(프리셋)을 두고, AI 가 의뢰 내용을 보고 그중 하나를 추천

**DB** `V25__test_condition_presets.sql`
- `test_condition_presets`(시험유형·코드·이름·설명·참고 규격·순서), `test_condition_preset_values`(조건 키별 값: 숫자/범위/텍스트 중 하나만, CHECK). 조건 키는 `test_condition_rules` FK 라 없는 키는 못 넣음
- 진동시험 5개: 일반 부품 정현파 소인(10~500Hz, IEC 60068-2-6) · 차량 탑재 전자부품 랜덤(10~1000Hz, ISO 16750-3) · 포장 화물 운송(1~200Hz, Z축, ASTM D4169) · 항공·우주 탑재품 랜덤(20~2000Hz, GEVS·MIL-STD-810) · 공진 탐색(5~2000Hz)
- 프리셋에는 주파수·가진 축만. 시료·고정구 질량은 시료마다 달라 사용자가 입력. 실제 시험 레벨(g·PSD)은 조건 규칙에 없어 넣지 않음 (기관 협의)

**API**
- `GET /test-types/{code}` 에 `presets` 추가 (없는 시험유형은 빈 배열)
- `POST /requirements/{id}/presets/recommend`: AI 가 제목·목적·시료명을 보고 프리셋 코드 enum 안에서만 하나 고름 + 이유. 시험조건은 안 바꿈. AI 실패(502·429·형식 오류)나 의뢰 내용이 비어 있으면 첫 번째 프리셋을 `aiRecommended:false` 로 (에러 아님)
- `POST /requirements/{id}/presets/{presetCode}/apply`: 프리셋 키만 덮어씀 (`CONFIRMED`, `source=USER`, note `프리셋: 이름`). 사용자가 직접 고른 값이라 USER. 다른 프리셋으로 바꿔 다시 적용 가능
- 조건 숫자는 언제나 DB 프리셋 값 (AI 는 코드만 고름). 프롬프트 `prompts/condition-preset.md`
- 새 파일: `ConditionPresetQuery`, `ConditionPresetResponse`, `ConditionPresetService`(llm), `ConditionPresetController`, `PresetRecommendationResponse`. `RequirementApplicationService.applyPreset` 추가 (BE-C 파일, 기존 메서드는 그대로)

**문서**: api-spec §2 예시·§3 표·흐름 설명, `docs/design/schema.sql`, ERD 재생성 (`schema_to_dbml.py` 그룹에 새 테이블 2개 + 빠져 있던 `password_resets` 추가 — 안 넣으면 스크립트가 멈춤)

**FE 에 할 일**: 조건 입력 화면에서 recommend 호출 → 추천 프리셋과 이유 표시, 다른 프리셋 선택 가능 → 고르면 apply → 남은 필수 조건(질량)만 입력

**남김**: 다른 시험유형(온습도 등) 프리셋, AI 자동 추진(`/ai/auto-runs`)이 조건 부족으로 멈출 때 프리셋 자동 적용

**확인**: BE 전체 402개 중 실패 3개 (`AuthFlowTest` 1·`RequestHardeningTest` 2) — 22번과 같은 로컬 `.env` `ASTRA_RULES_STRICT=false` 때문, 이번 변경과 무관. 새 `ConditionPresetServiceTest` 7개·`ConditionPresetApiTest` 4개(프리셋 조회·모든 프리셋 값 검증 통과·DB 제약·적용/교체/404/403)와 `EquipmentApiTest`·`DatabaseSchemaTest`·`BeCPersistenceTest` 통과

---

## 2026-12-01 · 22번: 코드 검토 반영 (BE + FE)

`/code-review` 로 BE `src/main/java` 전체, FE 최근 커밋을 검토. 후보 중 확인한 것만 고침

**BE**
- V24 (아직 main·서버 반영 전이라 수정): 끝자리 7 → MAINTENANCE 를 뺌. 점검 중·이용 불가 장비는 `requireReservable` 이 예약 제안·확정을 막아, 늘해랑대 진동시험기(DEMO-0057) 등 시연 의뢰가 일정 협의에서 멈출 수 있었음. 이제 0·5 → BUSY, 나머지 AVAILABLE. **로컬 DB 에 옛 V24 가 이미 적용됐다면 체크섬 오류 → `flyway repair` 또는 로컬 DB 초기화**
- `Equipment.apply`: 이용료 문구·금액이 없을 때 '협의' 기본값을 단위도 없을 때만 넣음 (이름만 바꾸는 PATCH 가 HOUR 단위를 NEGOTIABLE 로 바꾸고 부가세를 지우던 문제)
- `Equipment.updateUsage`: 상태만 바꾸고 메모를 안 보내면 기존 메모 유지 (null 로 지워지던 문제). 지우려면 빈 문자열
- `EquipmentScheduleService.availability`: 시연 장비(is_mock)는 담당자 확인 기록이 없어도 캘린더 구간을 목록과 같은 상태로 (AVAILABLE 이 UNKNOWN 으로 바뀌어 '확인 필요'로 보이던 문제). `needsConfirmation` 값은 그대로 내려 안내 유지
- `ReservationService.busy`: 마지막 날까지 포함 조회인데 `> 366` 이라 367일까지 허용 → `>= 366` (캘린더 `EquipmentScheduleServiceTest` 기준과 같게). 검토는 반대로 고치라 했으나 캘린더 쪽이 의도(테스트명 '마지막날을 포함하고 총 366일')
- `EquipmentFeeDefaultTest` 에 두 경우 추가

**FE** (`Astra_Front`)
- `domain/constants.ts` 에 `availabilityInfo`(label·short·tone)·`availabilityOptions`·`availabilityCode` 추가. 검색·비교·보유 장비 관리·대시보드 상태 차트·장비 상세·수정·등록 창이 모두 이 표를 씀 (같은 상태가 '제공 중단'/'이용 불가', '정비 중'/'점검 중', 상세 창에 'BUSY' 영문 그대로 등 제각각이던 것)
- 장비 찾기: 브라우저 기록에 저장된 예전 필터(LIMITED)는 버리고 시작 (400 방지). 문장 검색 필터와 행 표시가 같은 순서로 상태를 읽음
- 보유 장비 관리: 상태 탭에 이용 불가·정보 없음 추가 (탭 합 = 전체)
- 대시보드 상태 차트: `usage.availability` 도 읽음, BUSY 색 amber
- `RequestSummary.revision` 을 선택 값으로 (목록 응답에는 없음), `RequestDetail` 은 필수 유지
- 남김: `AdminInsights` 의 목록 기반 수요 계산 보조 경로(목록에 시험유형이 없어 늘 빔, 서버 요약이 있으면 안 씀), 정비·이용 불가로 막힐 때도 `RESERVATION_OVERLAP` 오류 코드를 쓰는 문제(오류 코드 추가는 FE 메시지와 같이 바꿔야 함), BUSY 장비 캘린더 전체가 사용 중으로 보이는 문제

**확인**: FE `npm run build` 통과 (eslint 는 기존 `EquipmentSearch` setPrompt 1건만). BE 전체 391개 중 실패 3개 (`AuthFlowTest` 1·`RequestHardeningTest` 2) — 18번에 적은 대로 로컬 `.env` 의 `ASTRA_RULES_STRICT=false` 때문이고 이번 변경과 무관. 나머지 모두 통과

---

## 2026-12-01 · 21번: 받은 의뢰 목록 표 (FE)

- **간격**: `requests.css` 받은 의뢰 표가 `의뢰 1fr + 나머지 고정폭`이라 넓은 화면에서 의뢰 열만 늘어나고 나머지가 오른쪽에 몰림 → `2fr / 1.3fr / .9fr ×2 / 1.2fr` 비율로 나눔 (최소 폭은 그대로)
- **신청 기업 '—'**: 목록 응답(`Summary`)은 `companyName`·`desiredStartDate` 를 맨 위에 주는데 FE 는 `revision.content.applicant.companyName`·`revision.content.schedule.desiredStartDate` 에서 읽음 (목록에는 revision 없음) → 항상 '—'·'협의'. `RequestSummary` 타입에 세 칸 추가, `ReservationCheck`(표·검색)·`Home`(일정 보드 상대 기관)에서 맨 위 값을 먼저 읽게 함
- BE 는 `RequestViews.summary` 에서 `companyName` 을 신청 조직 이름으로 채움 (변경 없음). `npm run build` 통과

---

## 2026-12-01 · 20번: 장비 찾기 가용 상태 정리 (FE + BE)

**문제 1**: 장비 찾기에서 가용 상태 '일정 제한'을 고르면 목록을 못 불러옴
- FE(`Astra_Front`) 가 `?availability=LIMITED` 를 보냄. BE `Availability` 에는 `LIMITED` 가 없음(`AVAILABLE·BUSY·MAINTENANCE·UNAVAILABLE·UNKNOWN`) → 형식 오류 400
- `LIMITED` 는 FE 전면 개선 커밋(`d5ec66d`, 11-25)에서 들어와 검색·비교·보유 장비 관리·대시보드 4곳에 쓰임

**문제 2**: 시드 장비 339대 중 약 136대가 상태 '확인 필요'로 보임
- FE 상태 칸이 `AVAILABLE·LIMITED·MAINTENANCE` 에만 이름을 붙이고 나머지는 전부 '확인 필요' → `BUSY`(약 33)·`UNAVAILABLE`(약 5)도 '확인 필요'
- 데이터: `UNKNOWN` 약 98대 = 공개 장비 목록(ASTRA-CAND, V2) 67 + 시연 장비(ASTRA-DEMO, V8) 31

**FE 수정** (`Astra_Front`, main)
- `EquipmentSearch.tsx`: 상태 이름표를 BE 값 5개로 (`BUSY` 사용 중 · 일정 협의, `UNAVAILABLE` 이용 불가, `UNKNOWN` 정보 없음 · 기관 문의). 필터 선택지도 같은 표에서 만들어져 400 이 안 남
- `EquipmentCompare.tsx`·`EquipmentManager.tsx`(상태 탭 '일정 제한' → '사용 중')·`dashboard/OpsStats.tsx`: `LIMITED` 제거, `BUSY` 로
- `npm run build` 통과. `eslint` 의 `EquipmentSearch.tsx` `setPrompt`(set-state-in-effect) 1건은 이번 변경 전부터 있던 것

**BE 수정**
- V24: `ASTRA-DEMO` 중 `UNKNOWN`·담당자 미지정 31대에 시연 상태 (external_id 끝자리 0·5 → BUSY, 7 → MAINTENANCE, 나머지 AVAILABLE), `availability_note` 에 DEMO 표시
- `ASTRA-CAND`(공개 목록, 시연 진동시험기 48 포함)는 실제 상태를 모르므로 `UNKNOWN` 유지 → FE 에서 '정보 없음 · 기관 문의'로 보임
- `DatabaseSchemaTest`: 시연 장비 UNKNOWN 0개, 48번은 UNKNOWN 유지 확인

**확인**: `DatabaseSchemaTest` 11·`EquipmentApiTest` 24·`EquipmentManageTest` 16 모두 통과 (Testcontainers PostgreSQL, Flyway V1~V24). 시연 서버는 `git pull` → `up -d --build` 하면 V24 자동 적용. FE 는 `Astra_Front` main 에 push 하면 Vercel 배포

---

**지금 남은 것** (2026-11-20 기준)
- FE 공지(11번): 기관·대학 가입에 `researcherNo` 필수, 의뢰서 `actualUser`·`accounting` 제출 필수, 추가 정보 요청(`kind`), 예상 이용료·결과 등록 화면, 매칭 결과 `accessScope` 배지, 완료 전 결과 등록
- ~~결과·성적서 파일 업로드~~ → 12번에서 서버 디스크 저장으로 구현
- FE 공지 추가(12번): 제출 때 이용 희망 기간 필수, 첨부 올리기·목록·내려받기·삭제 화면, 성적서 파일 내려받기
- 예상 이용료 입력 시 의뢰자 알림 없음 (필요하면 알림 종류 추가)
- 7번에서 고친 be-b(의뢰·검토·예약)·be-c(상담·매칭·AI) 코드는 해당 담당자에게 확인 요청
- AI: Gemini 무료 키 할당량(429)·과부하(503) → API 결제 연결 필요. 연결 후 `ConditionMappingEvaluationTest` 정식 모델로 재측정 (아래 8번 참고)
- BE-C 전달: 조건 추출 검증이 단위 환산(GHz→Hz 등) 응답을 통째로 거부, 실패 원인 로그 없음, AI 상담 답변에 DB 장비 정보 미포함
- Swagger 로 직접 호출 확인 (이번에는 자동 테스트만 함)
- FE 공지: `orgType` 필드, `?box=SENT|RECEIVED`, `?view=REQUESTER|PROVIDER`(응답 형식은 `view`로 구분), 가입 폼 대학 선택, 역할로 숨기던 의뢰·장비 관리 메뉴 노출
- 실제 VM 배포 (VM 정해지면), `POST /admin/equipment/import`(P2, 미구현)
- ~~BE-C 대화 → 시험조건 502·자동 추진 ANALYZE 실패~~ → 2026-11-18 재점검에서 둘 다 동작 확인
- ~~BE-C 전달 (통합 2차) 3건~~ → 9번에서 수정. BE-C 담당자에게 수정 내용 확인 요청 필요
- ~~자동 추진 DRAFT 단계 FAILED~~ → 10번에서 수정
- 10번에서 BE-B·BE-C 코드도 많이 바꿈: 두 담당자에게 바뀐 파일 목록(아래 10번) 확인 요청
- `findCandidateIds`(매칭 후보 목록)는 아직 상한 없음. 장비가 크게 늘면 LIMIT 검토
- `application.yml` 의 Gemini 기본 모델 `gemini-3.8-flash` 가 503 과부하 상태. 시연 서버 `.env` 에 `GEMINI_MODEL` 을 명시해 둘 것

11-09 에 남았던 것 중 끝난 것: `feature/be-a` PR(→ PR #11), 공인시험·운용 인력·보안 정보 필드(→ V6, BE-C 주현욱 2026-11-14), BE-B 의뢰·예약·알림 구현(→ PR #13)

---

## 2026-11-27 · 19번: 시연 서버 DB 점검 결과 반영

**배포**: 시연 서버(EC2 `~/astra-back`)에 `git pull` → `up -d --build`, Flyway V21·V22 적용 확인 (백업 `~/astra-backup-1127-0403.sql`)

**`db_audit.sql` 결과** (활성 장비 336)
- 시험유형 없는 장비 0, 한글 이름 없는 판정 0 → V21·V22 정상
- `sample_mass·fixture_mass·frequency` UNKNOWN 원인: 요구사항 11번이 필수 조건 세 개 모두 MISSING 인 채로 매칭됨 (장비 데이터 문제 아님). 요구사항 1번은 시험 입력값(12312 kg 등)
- 장비 340 '열진공'(11-26 앱 등록): 이용료 문구 빈 칸 → 이용료를 안 보낸 등록은 문구 생성 조건에 걸리지 않았음
- 지역 없는 조직 3곳: ADMIN 운영 조직(정상), 시연 '가상 A기업', 실제 가입 '준수'(그대로 둠). 관리자 계정 전화 없음(시연 계정, 그대로 둠)

**수정**
- `Equipment.apply`: 이용료 문구·금액이 모두 없으면 '협의' + `NEGOTIABLE` (V17 규칙과 같음). `EquipmentFeeDefaultTest`
- V23: 빈 이용료 문구 '협의'로, '가상 A기업' 지역 '사천'

**남은 것**: 이전 매칭 결과의 이유 문구는 옛 문구 그대로(새 매칭부터 구체적 이유). 조건을 채우지 않고 매칭하는 흐름은 FE 에서 `POST /requirements/{id}/analyze` 의 missing 을 먼저 안내하면 좋음

---

## 2026-11-27 · 18번: 시험유형 정리, 매칭 "sample_mass: UNKNOWN" 표시, DB 점검

**문제 1**: 가공기·로봇 등 50대가 "제작·가공 장비"로만 보이고 시험유형 검색·매칭에 안 나옴. V2·V8 시드에서 시험유형 연결이 없던 장비 (가공 39, 소프트웨어 4, 지원 장비 7)

**V22**: 장비 수를 지키려고 지우지 않고 시험유형 5개를 새로 만들어 46대 연결
- `MACHINING` 가공·시제품 제작 22대 (머시닝센터·가공기·툴프리세터·로봇), `ADDITIVE_MANUFACTURING` 적층제조 9대, `FORMING_HEAT_TREATMENT` 성형·열처리 8대, `NDT_ULTRASONIC` 비파괴검사(초음파) 4대, `MASS_PROPERTIES` 질량특성 측정 2대, 시편 준비기 1대는 기존 `MATERIAL_ANALYSIS`
- 조건 규칙 17개 (장비에 이미 있는 사양 키로: 작업영역·작업 반경·가압력·온도·주파수·최대 시료 질량)
- CAD/CAM 소프트웨어 4종은 `is_active=FALSE` (활성 장비 339 → 335). 행은 남김
- 원래 장비(`ASTRA-CAND`)의 사양은 처음부터 "예시 500mm" 같은 MOCK 값이라 화면에 '예시'로 계속 나옴

**문제 2**: 매칭 결과에 `sample_mass: UNKNOWN, fixture_mass: UNKNOWN, frequency: UNKNOWN` 처럼 영문이 그대로 보임. 진동시험 장비의 사양은 다 있음 → 의뢰 조건이 미확정(UNCONFIRMED)·값 없음(MISSING)일 때 비교하지 않아 UNKNOWN (매칭은 조건 확정 전에도 실행됨)

**V21 + 코드**
- `MatchResponse.Check` 에 `label`(시료 질량)·`resultText`(충족/미충족/확인 필요) 추가. 프론트는 `conditionKey`·`result` 대신 이 두 값을 표시
- 추천 사유 문구도 `시료 질량: 확인 필요` 형식. 확인 필요 이유를 4가지로 나눔 (조건 값 없음 / 조건 미확정 / 장비 사양 없음 / 단위 비교 불가)
- 비교 방식 문구 한글화 (`MAX_LIMIT: 규칙 단위 kg…` → `요청 값이 장비 최대치 이하인지 비교 (kg 기준)`), AI 설명 프롬프트도 label·resultText 를 쓰게 함
- V21: `match_condition_checks.label` 칸 추가, 이미 저장된 판정·사유 문구도 한글로 바꿈

**DB 점검**: `docs/tools/db_audit.sql` (SELECT 만). 장비·시험유형·조직·회원·의뢰·조건·매칭의 빈 값과 연결 누락 개수를 한 표로 보여 줌. 시연 서버 EC2 Instance Connect 접속이 실패(SSH 연결 설정 실패)해서 아직 서버에서는 못 돌림

**확인**: 전체 테스트 중 실패 3개뿐 (`AuthFlowTest`·`RequestHardeningTest`, 로컬 `.env` 의 `ASTRA_RULES_STRICT=false` 때문, 이번 변경 전에도 실패). 시험유형 수(15→20)·연결 수(320→366)·규칙 수(47→64)·진주 활성 장비 수(36→32) 등 테스트 기대값 갱신

**남은 것**: 시연 서버에 배포 후 `db_audit.sql` 실행, FE 에 `label`·`resultText` 표시 요청, 미확정 조건을 확정하지 않고 매칭하는 흐름은 그대로 (확인 필요로 표시됨)

---

## 2026-11-27 · 17번: AI 상담이 Gemini 과부하 때 90초 넘게 멈추는 문제

**문제**: "안녕"만 보내도 응답이 90초 넘게 안 옴. 로그상 `gemini-3.5-flash` 503(high demand) → 같은 모델 1회 재시도 → 30초 뒤 TimeoutException → 조건 추출 실패 → 답변 호출도 45초 뒤 TimeoutException. 프론트는 15초에 끊김

**바꾼 것** (BE-C 코드, 윤준수가 수정)
- `GeminiLlmClient`: 503·429·504·시간 초과면 같은 모델을 다시 부르지 않고 `GEMINI_MODELS` 의 다음 모델로 바로 넘김. 모두 막히면 `ANTHROPIC_API_KEY` 가 있을 때 Claude(`astra.ai.model`)로 마지막 시도. 다른 오류(500, 형식 오류)는 넘기지 않음
  - 스트리밍은 글자를 한 번이라도 보낸 뒤에는 넘기지 않음 (답이 섞이지 않게)
  - 모델 하나당 대기 45초 → 12초 (`AI_MODEL_TIMEOUT_SECONDS`)
  - 마지막까지 실패하면 429 도 `AI_UPSTREAM_ERROR`(502) 로 돌려줌 (프론트 "AI가 지금 붐벼요" 안내를 하나로)
  - 로그 한 줄: `AI 응답 완료 provider=gemini model=... attempt=2/3 elapsedMs=...`
- `LlmDeadline`(새 파일): 한 작업의 AI 전체 마감. `ChatService.send` 가 메시지 하나에 25초(`AI_CHAT_TIMEOUT_SECONDS`), 그중 조건 추출에 10초(`AI_CHAT_EXTRACTION_SECONDS`)를 걸고, 클라이언트는 남은 시간까지만 기다림. 남은 시간이 1초 미만이면 새 모델을 부르지 않고 바로 502
  - 조건 추출이 10초 안에 안 끝나면 지금처럼 이전 조건으로 답변을 이어감 → 답변에 최소 15초가 남음
  - `LlmConcurrencyLimiter` 대기, `AnthropicLlmClient` 요청 시간도 이 마감을 따름 (마감이 없으면 기존 45초 그대로)
- 설정: `.env` 에 `GEMINI_MODELS=gemini-3.5-flash,gemini-3.5-flash-lite` 처럼 순서를 적음. 비우면 `GEMINI_MODEL` 하나만

**확인**: `GeminiLlmClientTest`(503·429·시간 초과 넘기기, 스트리밍, Claude 대체, 전체 마감), `ChatServiceTest`(추출 10초·전체 25초 마감) 등 llm·chat 테스트 86개 통과. 전체 테스트 중 `AuthFlowTest`·`RequestHardeningTest` 3개 실패는 로컬 `.env` 의 `ASTRA_RULES_STRICT=false` 때문 (이번 변경 전 코드에서도 똑같이 실패). 실제 Gemini 호출로는 확인 안 함

**남은 것**: 자동 추진(파이프라인)·AI 초안 등 상담 외 호출은 전체 마감 없이 모델당 12초 × 모델 수만 기다림. 긴 답변이 25초를 넘으면 스트리밍 중에도 끊김

---

## 2026-11-26 · 16번: 새 프론트(capstoneastra/Astra_Front) 연동 요청

**1. 계정 찾기 API 4개** (로그인 불필요, api-spec §1-2)
- `POST /auth/find-email`: 이름+연락처(숫자만 비교)가 둘 다 맞는 계정의 이메일을 가려서 (`co*****@astra.kr`), 없으면 `[]`
- `POST /auth/password-resets` → `/confirm`(resetToken 15분·한 번만) → `/complete`(새 비밀번호, refresh 토큰 전부 폐기)
- 코드 규칙은 가입 이메일 인증과 같음 (6자리·10분·60초·5회). 가입 안 한 이메일도 같은 200 (행은 만들고 메일만 안 보냄 → 60초 제한도 똑같이 걸려 계정 유무가 안 드러남)
- 횟수 제한(IP): 이메일 찾기 10/분, 코드 발송 5/분(전체 60/분), 확인·저장 20/분 → 429 `retryAfter`
- `V19__password_resets.sql`, 에러 코드 `RESET_TOKEN_INVALID`(400) 추가, 만료 행은 매일 3시 정리에 포함

**2. 대시보드 확정 일정**
- 기업(REQUESTER) 요약에 `upcomingReservations` 추가 (기존엔 기관만 있었음)
- 기준을 "시작 전" → "아직 끝나지 않은 것"(`endAt > now`)으로, 개수 5 → 30 (캘린더용)
- 시연 예약(DemoReservationSeeder) 4건 → 9건: 확정 7(+1~+21일, 2~3일짜리 3건, 같은 날 다른 장비 2건) + 제안 2, 장비 3대. 1건(slot-5)은 결과까지 등록 → "시험 완료" 바로 가능
- 날짜 맞추기 방식 변경: 14일 창을 벗어날 때만 → **매번 오늘 기준으로** (늦은 일정부터 옮겨 시연 예약끼리 안 겹침). 완료된 칸을 다시 만들 때 이전 예약과 겹치면 하루씩 미뤄 최대 3번 재시도

**3. 장비 목록 사양**
- 원인: DB 장비 339대 중 334대는 사양이 있음. 목록 API 가 `keySpecs` 로만 주고 프론트는 `specs` 를 읽어서 "등록된 사양 없음"
- 목록 항목에 `specs`(상세 specs 와 같은 값·순서) 추가. `keySpecs` 는 그대로. 사양이 없는 5대는 CAD·소프트웨어·시편 준비 장비라 데이터는 채우지 않음

**확인**: 테스트 346개 통과 (`ASTRA_RULES_STRICT=true`). 새 테스트 `AccountRecoveryTest`(찾기·재설정·토큰 재사용·refresh 폐기·60초·5회), `AuthRateLimiterTest` 계정 찾기 한도, `DemoReservationSeederTest` 9건·하루 밀림·완료 후 재생성, `EquipmentApiTest` 목록 `specs`

**배포 후 할 일**: 서버에서 `git pull` → `docker compose -f compose.prod.yaml up -d --build` (V19 자동 적용, 시연 예약은 서버가 뜰 때 채워짐)

**추가 (같은 날): 시연 의뢰 제목을 장비에 맞게**
- 배포 후 확인해 보니 lab1 장비(3D 엑스레이·항온항습기·소자특성분석기)에 "위성 전장품 진동시험" 같은 제목이 붙어 있었음
- `DemoRequestThemes`: 장비 시험유형(진동·온습도·X선·전기RF)별 제목·목적·시료명·결과 문구 3가지씩, 그 외 유형은 장비 이름으로 만든 일반 문구
- 이미 만든 시연 의뢰도 다음 실행(서버 시작·매일 0시 10분) 때 제목·목적·시료명·결과 문구를 장비에 맞게 바꿈
- 테스트: 진동 제목은 진동 장비에만, 옛 제목·목적이 바뀌는지 확인. 전체 346개 통과

**추가 (같은 날): 시연 화면 다듬기 4건**
1. `V20__demo_request_titles.sql`: 시연 스크립트가 만든 의뢰 9건의 상태 설명 같은 제목("시험 일정 확정" 등)을 시험 이름으로 바꿈. `seed_demo_requests.py` 제목도 같게
2. 다가오는 일정에서 시험 완료된 의뢰 제외 (예약은 확정이지만 의뢰가 COMPLETED 인 것)
3. 시연 예약이 만든 알림은 읽음 처리 (company 읽지 않은 알림 35개 → 시연 스크립트 것만 남음)
4. 장비 목록: 정렬값이 같으면 이용 가능한 장비 먼저 (첫 화면이 '미확인' 가공기로 시작하던 것)
- 확인: 테스트 347개 통과. 로컬 서버에서 시연 계정 7개로 로그인해 대시보드·의뢰 목록·장비 첫 화면 확인 (company·lab1 다가오는 일정 8건, 완료 의뢰 빠짐, 장비 첫 화면 모두 AVAILABLE, pending 403)

---

## 2026-11-25 · 15번: 시연 계정 짧게

- `V18__simple_demo_accounts.sql`: 시연 계정 7개 이메일과 비밀번호를 바꿈 (다른 계정은 그대로)

| 전 | 후 |
|---|---|
| admin@astra.demo | admin@astra.kr |
| company@astra.demo | company@astra.kr |
| company2@astra.demo | company2@astra.kr |
| manager1@astra.demo | lab1@astra.kr |
| manager2@astra.demo | lab2@astra.kr |
| univ1@astra.demo | univ@astra.kr |
| pending@astra.demo | pending@astra.kr |

- 비밀번호는 모두 `1234`. 가입·비밀번호 변경 규칙(8자 이상)은 그대로라 시연 계정만 짧음
- 함께 바꾼 곳: `DemoReservationSeeder`(lab1 기준), 테스트 14개 파일의 이메일, `seed_demo_requests.py`(계정 이름·기본 비밀번호), README·api-spec·frontend-integration·demo-scenario
- 확인: 전체 테스트 341개 통과 (`AuthFlowTest` 가 6개 계정 `1234` 로그인 200, pending 403 확인)
- 주의: 이미 떠 있는 서버는 다시 시작해야 V18 이 적용됨. 프론트에 `@astra.demo` 를 쓰는 코드는 없음 (로그인 칸 길이 제한도 없음)

---

## 2026-11-24 · 14번: 프론트 화면 정리 요청 반영

FE 요청 6건. 기존 필드·주소는 그대로 두고 추가만 함. 용어: 장비를 가진 쪽 = "시험기관", 맡기는 쪽 = "기업".

**DB**: `V17__frontend_display_alignment.sql`
- `equipment.fee_vat_included` 추가. `fee_text` 를 `"12,000원/시간 (부가세 별도)"` / `"협의"` 한 형식으로 (KRW 원문 3대 포함 전부). 원문에 VAT 표시가 없던 장비는 부가세 별도로 둠
- 금액 없는 장비(71대 중 대부분)는 `협의` + `NEGOTIABLE`, 시연 장비(`is_mock`) 빈 가동률은 25~84% (external_id 해시라 DB 마다 같음)
- 이미 쌓인 의뢰 제목 `[시연] `, 알림 `[REQ-…] ` 말머리 제거, "장비 보유 조직" → "시험기관"

**API (추가만)**
- 알림 문구: 의뢰번호 말머리 제거, "시험기관에서 …" (RequestWorkflow·ReviewService·ReservationService·AttachmentService·RequestCommandService)
- `GET /equipment` 항목: `usage`{accessScope, feeText, feeAmount, feeUnit, vatIncluded, durationText}, `keySpecs`(상세 specs 순서에서 키가 다른 앞 2개), `simulation`{capability, presetIds}. 사양·프리셋은 페이지당 쿼리 1번씩
- 상세·비교 `usage.vatIncluded`, 장비 등록·수정 입력에 `usage.vatIncluded`. 문구가 없는 장비에 금액·단위만 보내면 서버가 형식대로 만듦 (기존 문구는 PATCH 규칙대로 보낸 경우에만 바뀜)
- `GET /dashboard/summary`(관리자) `byTestType[]` {code, nameKo, requestCount(DRAFT 제외), equipmentCount}. 의뢰 시험유형 = 현재 제출본 `content.test.testTypeCode`, 없으면 시험조건의 유형
- `PATCH /users/me/password` → 200, 현재 비밀번호 틀리면 400 `INVALID_PASSWORD`(새 에러 코드), 새 비밀번호 규칙은 가입과 같음
- 시연 예약 `DemoReservationSeeder`: 서버 시작·매일 0:10 에 manager1 기관 장비 앞 3대에 오늘+2·4·7·10일 예약 4건(확정 2, 제안 2). 처음엔 실제 서비스 흐름으로 만들고 `external_system='ASTRA_DEMO'` 표시, 이후엔 창 밖이면 날짜만 옮김. `ASTRA_DEMO_RESERVATIONS=false` 로 끔 (테스트에서는 꺼 둠)
- 시연 데이터 스크립트: 의뢰 제목 `[시연]` 말머리 제거

**확인**: 새 테스트 `UserPasswordTest`(3), `DemoReservationSeederTest`(만들기·재실행해도 안 늘어남·지난 예약 옮김), 기존 테스트에 목록 새 필드·이용료 형식·관리자 byTestType·알림 문구 검사 추가. 전체 341개 통과 (`ASTRA_RULES_STRICT=true ./gradlew test`)
- 주의: 로컬 `.env` 에 `ASTRA_RULES_STRICT=false` 가 있으면 테스트도 그 값을 읽어 필수 검사 테스트 3개(AuthFlowTest 연구자번호, RequestHardeningTest 2개)가 실패함. 테스트는 위처럼 true 로 돌리기

**남은 것·주의**
- 로컬 DB 에는 아직 V17 미적용 (서버를 띄우면 적용되고 시연 예약 4건이 생김)
- 비밀번호 변경 후에도 다른 기기의 refresh 토큰은 그대로 (필요하면 변경 시 전부 폐기로 바꿀 수 있음), 횟수 제한 없음 (로그인한 사용자만 호출 가능)
- FE 공지: 위 API 추가분 (frontend-integration.md 4-1)

**바뀐 파일**: V17, `equipment/`(FeeUnit·Equipment·EquipmentFields·입력·응답 DTO·EquipmentService·JdbcRepository·비교·변경 이력), `dashboard/`, `request/`(알림 문구·시험유형 집계), `reservation/`(DemoReservationSeeder, 엔티티·저장소), `review/`, `user/`(비밀번호 변경), `ErrorCode`, `application.yml`, `.env.example`, 테스트 5개, `docs/api-spec.md`·`frontend-integration.md`·`design/schema.sql`·`tools/seed_demo_requests.py`, 이 파일

---

## 2026-11-22 · 13번: 프론트 연동 준비

**왜**: 프론트 배포본(`astra-team-preview-hw1122`)을 대조해 보니 API 주소 62개는 모두 맞지만, 아직 백엔드에 연결되지 않은 미리보기 빌드이고 회의 이후 바뀐 필수 칸이 없음. 연동 전에 백엔드 쪽에서 할 수 있는 준비를 함(사용자 요청)

**한 것**
1. 필수 검사 스위치 `astra.rules.strict`(`ASTRA_RULES_STRICT`, 기본 true, `RulesProperties`): false 면 가입 국가연구자번호(보낸 값의 형식은 계속 검사), 제출·보완 제출 필수 칸, 결과 등록 후 완료 검사를 건너뜀. 프론트가 새 칸을 만들기 전 연동용
2. `docs/tools/seed_demo_requests.py`: 실제 API 로 시연 의뢰 11건(작성 중·제출·검토 중+이용료·추가 정보 요청·재제출·일정 조율·확정·완료(결과+성적서 파일)·반려·조직 간 2건)을 만듦. 표준 라이브러리만 사용
3. 실제 서버 점검: 새 DB(마이그레이션 16개)에서 위 스크립트 **78단계 모두 성공**. 오늘까지 추가한 흐름(추가 정보 요청 → 이용료 → 결과 → 성적서 파일 → 완료)을 실제 서버로 확인
4. AI 상담에 DB 장비 소개: 시험유형을 알면 그 유형 장비 최대 5대(내 조직 제외, 예약 가능 먼저)를 상담 AI 에 넘기고, 응답 메타데이터에 `suggestedEquipmentIds`. 프롬프트에 "소개만 하고 충족 여부는 매칭으로", "목록에 없는 장비·사양·비용을 만들지 않기", 예약 가능/사용 중·공동/단독활용·시연용 표시 규칙 추가. 장비 조회가 실패해도 상담은 이어감. 실제 Gemini(lite)로 장비 3대를 기관·지역·예약 가능·공동활용과 함께 소개하는 것 확인
5. `docs/frontend-integration.md`: 연결 방법(VITE_API_BASE_URL·CORS·스위치), 꼭 고칠 3곳, 새 화면 목록과 API, 순서 추천. README·api-spec(§0-2 스위치, §3 suggestedEquipmentIds)·`.env.example` 갱신

**확인**: 전체 테스트 336개 통과. 새 테스트 `LenientRulesTest` 2개(스위치를 끄면 가입·제출·완료 통과, 형식 검사는 유지), `ChatServiceTest` 2개(장비 후보 5대·내 조직 제외·예약 가능 먼저·메타데이터, 장비 조회 실패해도 답변)

**로컬 연동 서버 (2026-11-23)**: 이 PC 의 로컬 DB(V5 상태였음)에 V6~V16 이 자동 적용됨. 시연 데이터 스크립트를 돌리다 대학·기업 장비를 번호(77·86)로 고정해 둔 탓에 다른 조직 장비로 의뢰가 가는 문제를 발견(이 DB 는 장비 번호가 3씩 밀려 있었음) → 스크립트가 계정 소속 장비를 API(`/institutions/me/equipment`)로 찾도록 수정. 잘못 간 2건은 취소하고 올바르게 다시 만듦

**주의**: lite 모델은 용어를 어색하게 쓰는 경우가 있음(고정구 → "지치"). 정식 모델로 바꾸면 나아질 부분. Docker Desktop 이 자주 꺼져 있어 테스트 전 확인 필요

**바뀐 파일 (커밋 전)**: `global/config/RulesProperties`(새), `AuthService`, `RequestCommandService`, `ReviewService`, `ChatService`, `prompts/consultation.md`, `application.yml`, `.env.example`, 테스트(`LenientRulesTest` 새, `ChatServiceTest`, `RequestCommandServiceTest`), `docs/tools/seed_demo_requests.py`(새), `docs/frontend-integration.md`(새), README, api-spec, 이 파일

---

## 2026-11-20 · 12번: 이용 희망 기간 필수, 성적서·첨부파일 업로드

**왜**: 회의록을 다시 대조해 보니 두 가지가 일부만 반영됨. 이용 희망 기간은 칸만 있고 필수가 아니었고, 보고서는 링크만 받고 파일은 못 올렸음. 사용자가 추천 방식(필수화, 서버 디스크 저장)으로 결정

**한 것**
1. 제출할 때 `schedule.desiredStartDate`·`desiredEndDate` 필수 (없으면 400 `missingItems`)
2. 첨부파일 API: `POST /test-requests/{id}/attachments`(multipart, `category` = GENERAL / RESULT_REPORT), `GET .../attachments`, `GET /attachments/{id}/download`, `DELETE /attachments/{id}`
   - 기존 `attachments` 표에 `category` 추가(V16). 파일은 `LocalFileStorage`(서버 디스크, `astra.storage.dir`, 기본 `./data/uploads`)에, 표에는 저장 위치만
   - 성적서는 장비 보유 조직이 일정 확정(CONFIRMED·COMPLETED) 뒤에만, 올리면 의뢰자에게 `RESULT_REGISTERED` 알림. 일반 첨부는 의뢰 당사자 모두
   - 안전장치: 파일당 20MB(넘으면 400), 허용 확장자만, 저장 위치는 서버가 만든 이름(사용자 파일 이름은 경로에 안 씀), 내려받기는 항상 attachment + nosniff, 다른 조직 403, 지우기는 올린 사람만. DB 저장이 롤백되면 디스크 파일도 지우고, 삭제는 커밋 뒤에 파일을 지움
3. 시연 서버: `Dockerfile` 에 `/app/data/uploads` 생성, `compose.prod.yaml` 에 `ASTRA_STORAGE_DIR` + `astra-prod-uploads` 볼륨(재배포해도 파일 유지). 로컬 저장 폴더 `/data/` 는 `.gitignore`
4. 문서: api-spec §5, README(V16, 저장 위치), `schema.sql`·ERD, 시연 점검표

**확인**: 전체 테스트 332개 통과. 새 테스트 `RequestHardeningTest` 4개(성적서 올리기·목록·내려받기·권한, 확정 전·의뢰자 성적서 차단, 확장자·크기 400, 올린 사람만 삭제). 테스트는 `build/test-uploads` 에 저장하고 크기 상한을 1MB 로 낮춰 확인

**api-spec 대조 (2026-11-20)**: 컨트롤러 엔드포인트 101개와 api-spec 표를 스크립트로 비교해 모두 문서에 있음을 확인. 문서에만 있는 2개 중 `/ai/auto-runs/{id}/events` 에 미구현 표시 추가(`/admin/equipment/import` 는 원래 미구현 표시). §0-2 에 size 최대 100, §0-3 429 에 IP 제한·AI 한도 초과 설명 추가

**주의**: `compose.prod.yaml` 수정은 `docker compose config` 검증을 돌리지 못함(이 PC의 자동 모드 설정이 prod compose 명령을 막음). 시연 서버에 올릴 때 한 번 `docker compose -f compose.prod.yaml config` 로 확인 필요

**바뀐 파일 (커밋 전)**: `git status` 참고

---

## 2026-11-20 · 11번: 팀 회의 결정 반영

**왜**: 팀 회의(2026-11-20)에서 서비스 성격을 "장비 대여"가 아니라 "기관이 대신 시험하고 결과·성적서를 보내 주는 방식"으로 정하고, 의뢰 항목·가입 항목을 추가하기로 함. BE-B·BE-C 영역도 윤준수가 구현(사용자 결정)

**한 것** (단계마다 테스트 먼저 → 수정 → 전체 테스트)
1. 국가연구자번호: 기관·대학 담당자 가입에 `researcherNo` 필수, 숫자 8자리 형식만 확인(목). `users.researcher_no`(V12). 내 정보·관리자 회원 목록에 노출. 기업은 없음
2. 매칭 결과 장비에 `accessScope`(EXTERNAL_ALLOWED = 공동활용, INTERNAL_ONLY = 단독활용, UNKNOWN). 예약 가능/사용 중은 기존 `availability`
3. 의뢰서 `actualUser`(실사용자, 신청자로 미리 채움)·`accounting`(회계 담당자). 제출할 때 이름 + 연락처 필수, 없으면 400 `missingItems`. AI 초안도 같은 칸을 채움
4. 추가 정보 요청: 보완 요청에 `kind`(SUPPLEMENT / ADDITIONAL_INFO, V13). ADDITIONAL_INFO 는 책임자명·성적서 종류·시료 처리·청구 방법 4항목과 안내 문구가 기본, 알림 문구도 "추가 정보". 검토 중에만(기존 보완 흐름 그대로)
5. 예상 이용료: `PUT /test-requests/{id}/estimated-fee`, 장비 보유 조직만, 검토 중~일정 조율 중. 상세 `estimatedFee`(V14)
6. 시험 결과·성적서: `test_results` 표(V15), `PUT /test-requests/{id}/result`(일정 확정 뒤, 요약·성적서 번호·http(s) 링크, 다시 보내면 수정), 의뢰자 알림 `RESULT_REGISTERED`, 상세 `result`. **결과가 없으면 완료 409**
7. 문서: README(시험 대행 문구, 핵심 흐름·상태 설명, V9~V15, 테이블 32개), ERD(README·`erd.dbml`, 생성 도구에 `test_results` 등록), `schema.sql`(V10~V15), api-spec(§1·§4·§5·§6·§13), 시연 점검표(11-1·13-1·15-1)

**확인**: 전체 테스트 328개 통과(오늘 시작 317개, 실제 AI 평가 1개 기본 건너뜀). 새 테스트: `AuthFlowTest` 2개, `EquipmentApiTest` 1개, `RequestHardeningTest` 8개. 기존 테스트는 제출 전 회계 담당자 입력(`TestApi.submitRequest`), 완료 전 결과 등록을 거치게 수정

**주의**
- 화면 계약이 바뀜: 기관·대학 가입, 의뢰 제출, 의뢰 완료가 새 필수 항목 없이는 실패함 → FE 공지 필요
- 테스트하려면 Docker Desktop 이 켜져 있어야 함 (오늘 꺼져 있어서 처음에 전부 실패했음)

**바뀐 파일 (커밋 전)**: `git status` 참고. 마이그레이션 V12~V15, auth·user·admin(연구자번호), equipment·matching(accessScope), request·review·notification(의뢰 항목·추가 정보·이용료·결과), llm(AI 초안 칸), 테스트, README·api-spec·demo-scenario·schema.sql·erd.dbml·ERD 도구, 이 파일

---

## 2026-11-18 · 10번: 전체 코드 점검과 과부하·오류 위험 수정

**왜**: 시연·운영 중 서버가 멈추거나 500 이 나는 곳을 미리 찾으려고 전체 코드(약 15,000줄)를 영역별로 점검. 범위는 사용자가 "전부(규모 대비 항목 포함)"로 정함. BE-B·BE-C 코드도 윤준수가 수정

**가장 컸던 것**
- DB 연결 풀 고갈: 의뢰 목록·상세가 장비마다 연결을 하나 더 열었고(`REQUIRES_NEW`), 매칭은 AI 호출(최대 45초) 동안 연결을 쥐고 있었음. 기본 풀 10개라 동시 요청 10개쯤이면 로그인까지 멈출 수 있었음 → 같은 트랜잭션에서 한 번에 조회, 매칭은 AI 호출을 트랜잭션 밖으로
- 상담 한 번에 AI 3번 호출 → 시험유형을 알면 판별 생략, 조건 추출이 실패해도 답변은 이어감
- 조건 추출이 항목 하나만 틀려도 전체 502 → 항목별로 버리거나 UNCONFIRMED 로 낮춤, ℃·도·%·배·"2,400"·GHz 환산 허용

**영역별로 한 것**
- 설정(`application.yml`): DB 연결 풀 20(`DB_POOL_SIZE`), 연결 대기 10초, 목록 size 상한 100, 메일 서버 타임아웃 5초
- 인증·회원·공통: 로그인 기록이 관리자 정지를 덮어쓰던 문제(`users.version`, V10), 72바이트 넘는 비밀번호 500 → 400, 프레임워크 4xx·DB 제약 위반이 500 으로 나가던 것, JWT 필터의 DB 오류 응답 형식, 없는 이메일 로그인도 BCrypt 비교(가입 여부 노출 방지), 인증 메일·로그인 IP 제한(`astra.rate-limit.*`, 기본 메일 IP당 분당 5·전체 60, 로그인 IP당 20), 같은 이메일 동시 요청 잠금, 중복 코드(`Hashes`, `BusinessException.invalidField`) 정리
- 장비·대시보드: 90일 갱신 알림을 기관별 요약 1건·100대씩 나눠 처리, "갱신 필요" 기준을 한 곳으로(대시보드 수 = 목록 needsUpdate 수), 검색의 트랜잭션 제거, 관리자 이관 시 행 잠금, 공백 장비명 400, 시험유형·사양 사전 메모리 캐시
- 의뢰·예약·시뮬레이션: 일정 확정·취소 동시 처리 시 취소된 일정이 확정되던 문제(`reservations.version`, V11, 잠근 뒤 조회), 지난 시각 일정 확정 거부, 보완 항목 null 로 의뢰가 멈추던 문제, 대시보드·제출본 목록 반복 조회 제거, 시뮬레이션 넘침 입력 500 → 400·입력값 크기 제한
- AI·상담·자동 추진·매칭: AI 작업 스레드를 상담(16)·자동 추진(2)으로 분리, 동시 AI 호출 8개 제한(`astra.ai.*`), Gemini 429 는 "잠시 후 다시" 429 로·503 은 1회 재시도·상태 코드 로그, 조건 분석은 AI 실패 시 기본 질문, 상담 기록에 프롬프트 전체 대신 해시만 저장, 매칭 후보별 반복 조회를 한 번에, 자동 추진 초안 단계 성공 처리(`confirmReceipt`), 서버 종료 중이던 자동 추진은 재시작 후 이어서, 실패한 질문은 다음 대화에서 제외

**방법**: 영역별 에이전트 4개가 각자 별도 작업 폴더(git worktree)에서 테스트 먼저 쓰고(실패 확인) 수정 → 이 폴더로 합침 → 작업 폴더 삭제

**확인**
- 전체 테스트 317개 통과(실제 AI 평가 1개 기본 건너뜀). 오늘 아침 229개에서 88개 늘어남
- 새 DB 실제 서버: 1~18번·S1~S6 다시 통과, 상담 JSON·SSE 첫 시도 성공, AI 초안 201, 매칭 면책 문구 1번. Google 503·429 는 로그에 상태 코드가 남고 429 로 응답하는 것 확인

**주의**
- Flyway V10(`users.version`)·V11(`reservations.version`) 추가
- 테스트용 `src/test/resources/application.properties` 에서 IP 제한을 크게 풀어 둠(테스트는 모두 같은 IP)
- 시연 때 여러 명이 한 공유기(같은 IP)로 접속해 로그인을 반복하면 IP당 분당 20회 제한에 걸릴 수 있음. 필요하면 `.env` 에 `astra.rate-limit.login-per-ip-per-minute=100` 처럼 적어 올리기 (`.env` 는 속성 파일로 읽히므로 이 이름 그대로)

**커밋** (`feature/be-a` push 완료, PR 전): `9eea6e3` 설정 · `43bb3ac` 인증·회원·공통 · `a5c29eb` 장비·대시보드 · `28dbdab` 의뢰·예약·시뮬레이션 · `5c413c7` AI·상담·매칭 · `acb47d5` 문서

**바뀐 파일: BE-A (내 담당)**
- 설정: `src/main/resources/application.yml`, 테스트 `PageSizeLimitTest`
- 인증·회원·관리자·공통: `auth/controller/AuthController`, `auth/dto/SignupRequest`, `auth/repository/EmailVerificationRepository`, `auth/service/AuthService`·`EmailVerificationService`·`AuthRateLimiter`(새), `user/entity/User`, `user/repository/UserRepository`, `user/service/UserService`·`RefreshTokenService`, `admin/service/AdminOrganizationService`, `global/config/SecurityConfig`, `global/exception/BusinessException`·`GlobalExceptionHandler`, `global/security/JwtAuthenticationFilter`·`FilterErrorWriter`(새)·`Hashes`(새)·`TokenBucketRateLimiter`(새), `global/validation/PasswordPolicy`(새)·`BcryptPassword`(새), `db/migration/V10__user_version.sql`(새)
- 장비·대시보드·시험유형: `equipment/entity/Equipment`, `equipment/dto/EquipmentInputs`, `equipment/repository/EquipmentJdbcRepository`, `equipment/service/EquipmentCommandService`·`EquipmentUpdateReminder`·`SearchService`·`SpecDefinitionService`, `testtype/service/TestTypeService`, `dashboard/service/DashboardService`, `dashboard/dto/DashboardResponses`
- 테스트: `AuthHardeningTest`, `UserConcurrencyTest`, `auth/service/AuthRateLimiterTest`, `global/exception/GlobalExceptionHandlerTest`, `global/security/HashesTest`·`JwtAuthenticationFilterTest`·`TokenBucketRateLimiterTest`, `user/service/UserServiceAuthenticateTest`, `EquipmentManageTest`, `equipment/service/EquipmentUpdateReminderTest`·`SearchServiceTransactionTest`·`SpecDefinitionServiceTest`, `testtype/service/TestTypeServiceCacheTest`, `dashboard/service/DashboardServiceTest`, `src/test/resources/application.properties`(새)

**바뀐 파일: 다른 담당 영역 (담당자 확인 필요)**
- BE-A 파일이지만 BE-C 매칭용으로 추가: `equipment/service/EquipmentQueryService`·`EquipmentQueryServiceImpl`·`EquipmentService`(일괄 조회 메서드), `EquipmentJdbcRepository.countCandidates`
- BE-B: `request/`(`RequestViews`, `RequestCommandService`, `RequestQueryService`, `TestRequestServiceImpl`, `TestRequestRevisionRepository`), `review/`(`ReviewService`, `ReviewInputs`, `SupplementRequestRepository`), `reservation/`(`Reservation`, `ReservationRepository`, `ReservationService`), `simulation/`(`SimulationEngine`, `SimulationService`), `V11__reservation_version.sql`
- BE-C: `llm/`(`AiTaskExecutor`, `LlmConcurrencyLimiter`(새), `GeminiLlmClient`, `AnthropicLlmClient`, `PromptLoader`, `AiDraftService`, `AiFallback`(새), `ConditionExtractionService`, `RequirementAnalysisService`, `StructuredJson`), `chat/`(`ChatService`, `ChatPersistence`), `aipipeline/`(`PipelineRun`, `PipelineService`, `PipelineWorker`), `matching/MatchingService`, `requirement/`(`ConditionValidator`, `UnitConverter`)

---

## 2026-11-18 · 9번: AI 의뢰서 초안·매칭·상담 응답 수정

**왜**: 통합 2차 점검에서 ① AI 의뢰서 초안 API 가 항상 500 ② AI 설명이 실패하면 매칭 전체가 502 ③ 추천 이유 면책 문구 중복, 상담 응답에 프롬프트 노출. BE-C 담당 코드지만 시연 전이라 윤준수가 수정 (사용자 결정)

**한 것**
- `AiDraftService.createForApi`: BE-B 가 추가한 `getDraftReceipt` 로 응답을 채움. AI 호출은 트랜잭션 밖, 저장과 결과 조회만 한 트랜잭션(`TransactionOperations`)이라 AI 대기 중 DB 연결을 잡지 않고, 실패하면 고아 DRAFT 가 남지 않음
- 같은 곳: 의뢰서 `content.conditions` 를 Java 객체 대신 `key` 를 가진 JSON 객체로 저장. 그대로 두면 BE-B `RequestContent.validate` 가 400 으로 거부함 (점검 중 실제 서버에서 발견)
- `MatchingService`: `AI_UPSTREAM_ERROR` 면 경고 로그만 남기고 설명 없이 규칙 판정 결과로 응답. AI 설명에 면책 문구가 들어 있으면 지우고 끝에 한 번만 붙임
- `ChatResponse.Message`: `prompt`·`promptInput`·`rawResponse` 는 DB(감사용)에만 두고 API 응답에서 뺌 (최상위와 `conversation` 안 모두)
- Swagger: AI 의뢰 초안 설명을 실제 동작으로 고침

**확인**
- 새 테스트 7개(500 을 기대하던 기존 테스트 1개 대체): `AiDraftServiceTest` 3개(영수증 응답, AI 실패 시 저장 안 함, 조건 JSON 형식), `MatchingServiceTest` 2개(AI 실패 시 규칙 결과, 면책 문구 1번), `ChatMessageResponseTest` 2개. 모두 수정 전 실패를 확인한 뒤 고침
- 전체 테스트 235개 통과(실제 AI 평가 1개는 기본 건너뜀)
- 새 DB 실제 서버(`gemini-3.5-flash-lite`): 매칭 200·면책 문구 1번, AI 초안 201 `DRAFT`·`isAiGenerated=true` → 제출하면 manager1 접수함에 보임, AI 실패(502) 요청은 의뢰를 남기지 않음, 상담 응답에 `promptInput`·`rawResponse` 없음

**바뀐 파일 (`41e12c0`)**: `src/main/java/kr/astra/llm/service/AiDraftService.java`, `src/main/java/kr/astra/llm/controller/AiDraftController.java`, `src/main/java/kr/astra/matching/service/MatchingService.java`, `src/main/java/kr/astra/chat/dto/ChatResponse.java`, `src/test/java/kr/astra/llm/AiDraftServiceTest.java`, `src/test/java/kr/astra/matching/MatchingServiceTest.java`, `src/test/java/kr/astra/chat/ChatMessageResponseTest.java`(새), `docs/demo-scenario.md`, 이 파일

---

## 2026-11-18 · 문서 문장 정리 (humanizer)

**한 것**: 저장소의 md 문서 11개 중 10개에서 AI 문체(문장 잇는 대시 "—", 꾸밈용 굵은 글씨, 화살표로 문장 잇기, 같은 말 반복)를 걷어 냄. README, api-spec, team-guide, PR 템플릿, 작업 기록 3개(BE-A·B·C), demo-scenario, data-dictionary, backend-hardening-handoff. GLOSSARY 는 고칠 곳 없음

**안 바꾼 것**: 코드 블록·인라인 코드·경로·API·숫자·날짜·표 구조·상태 표시·제목(README 첫 줄 대시만 콜론으로). 상태 변화를 나타내는 화살표(DRAFT → SUBMITTED 등)와 실제 오해를 바로잡는 "X가 아니라 Y" 문장은 유지. `src/main/resources/prompts/*.md` 는 AI 프롬프트라 제외

**확인**: 바꾸기 전후의 인라인 코드·숫자·링크·코드 블록·제목을 스크립트로 비교해 차이 없음

**남은 것**: team-guide 표에 원래부터 글자가 빠진 칸 2곳(376행 `/revisions/{no}` "특정 제출본 ( 이면…", 432행 `/ai/auto-runs` "시작 또는 → 202"). 내용을 아는 사람이 채워야 함

---

## 2026-11-18 · 통합 2차: 시연 시나리오 실제 서버 재점검

**왜**: V8 에서 조직·장비 데이터가 바뀌고 V9 로 시연 계정 비밀번호가 생겨서, "백엔드는 이 순서로 된다"를 실제 서버로 다시 확인해 프론트 문제와 구분하려고

**방법**: 기존 로컬 DB 는 두고 임시 PostgreSQL(5433)에 새 DB 를 만들어 V1~V9 적용 → `bootRun` → 시연 계정 6개 `12345678` 로그인 → `demo-scenario.md` 1~18번과 S1~S6 을 실제 HTTP 로 호출 (메일은 `MAIL_HOST` 를 비워 서버 로그 코드로 가입). 끝나고 임시 DB 삭제

**결과** (자세한 건 `demo-scenario.md` 확인 칸)
- 로그인·가입·승인·대시보드·검색·장비 상세/비교/유사·시험 정보·의뢰 작성/제출/검토/보완/재제출/예약 확정/중복 예약 409·시뮬레이션·관리자 대시보드·조직 간 공유 S1~S6: 전부 기대대로
- AI 단계: 기본 모델 `gemini-3.8-flash` 503, `gemini-3.5-flash` 429 → `GEMINI_MODEL=gemini-3.5-flash-lite` 로 재실행. 상담(고정구 질량 되물음)·대화 → 시험조건·조건 분석·매칭·자동 추진(`WAITING_USER`) 동작. 상담·매칭은 가끔 502 (AI 응답 검증 실패, 재시도하면 성공)
- 10번 AI 의뢰서 초안: API 는 있지만 `AiDraftService.createForApi` 가 항상 500 을 던짐 → BE-C 전달
- 점검표 기대값을 V8 데이터에 맞게 고침: 검색 4대 → 20대(상한), 매칭 상위 5대에 다솜대학교 장비 2대 포함·0044 는 밖, 시험 정보 가능 조직 3곳 → 9곳, 주요 장비 소속 "대전TP" → 미리내우주환경시험센터

**점검하다 알게 된 것 (코드 수정 안 함)**
- 로컬 `.env` 의 `JWT_SECRET` 이 비어 있어 임시 키로 실행됨 (재시작하면 로그인 풀림)
- `POST /requirements` 조건마다 `status` 가 필수 (없으면 400). FE 공지가 필요할 수 있음
- `POST /ai/auto-runs` 본문 필드는 `inputText` 또는 `chatSessionId`

**바뀐 파일 (`d3198ce`)**: `docs/demo-scenario.md`, 이 파일

---

## 2026-11-17 · 8번: 시연 계정 비밀번호 재설정

**왜**: V3·V8 시연 계정 해시의 원문을 아는 사람이 없어 프론트·시연에서 로그인할 수 없었음

**한 것**
- `V9__demo_account_password.sql`: 시연 계정 7개(admin, company, company2, manager1, manager2, univ1, pending `@astra.demo`)의 비밀번호를 `12345678` 해시로 교체. V3·V8 은 그대로
- 시연 전용 계정이라 공개해도 되는 값으로 정함(윤준수). README 시연 계정, api-spec §1, demo-scenario 준비물에 비밀번호 표기
- `AuthFlowTest`: 시연 계정 6개 `12345678` 로그인 200, `pending` 은 403 `ACCOUNT_NOT_ACTIVE`

**확인**: 테스트 229개 통과(1개는 실제 AI 평가라 기본 건너뜀)

**같은 날 확인한 것 (코드 변경 없음)**
- 실제 AI 조건 매핑 평가(`ASTRA_RUN_LLM_EVAL=true`): `gemini-3.5-flash` 는 429·503 으로 25개 모두 호출 실패. 한도가 남은 `gemini-3.5-flash-lite` 로 19/25 완전 일치. 응답이 온 19개는 전부 정확, 나머지 6개(GHz 3건, -70°C, 중량 표현, 배터리 전압·전류)는 호출 오류. 조건 추출 검증이 환산된 값을 원문에서 못 찾아 거부했을 가능성이 큼 (로그가 없어 확정 못 함)
- Gemini 구독(앱)과 API 사용량은 결제가 별도라서 API 키 프로젝트에 Google Cloud 결제 연결 필요

**주의**: 운영 서버에 그대로 배포하면 관리자 계정도 `12345678` 로 로그인됨. 외부 공개 전에 관리자 비밀번호는 바꾸는 것을 권장

**바뀐 파일 (`957db90`, 문서는 `d3198ce`)**: `src/main/resources/db/migration/V9__demo_account_password.sql`(새), `src/test/java/kr/astra/AuthFlowTest.java`, `README.md`, `docs/api-spec.md`, `docs/demo-scenario.md`, 이 파일

---

## 2026-11-17 · 7번: 기업·기관·대학 간 장비 공유로 확장 + 시연 데이터 교체

**작업자**: 윤준수 (BE-A) · **작업일**: 2026-11-17 · **브랜치**: `test` (커밋 8개, 아래 1~8)

**배경**: 교수님 피드백. 기업 → 기관 한 방향이 아니라 기업 ↔ 기업, 기관 ↔ 기관, 대학 ↔ 기업처럼 누구나 장비를 빌려주고 빌리는 플랫폼으로 확장. 시연 데이터도 가상 조직 + 실제 판매 모델 장비로 교체

**설계**: 조직 유형과 권한을 분리. 역할(`COMPANY_USER`/`INSTITUTION_MANAGER`)과 DB 컬럼명(`institution_id`)은 그대로 두고(JWT·FE·테스트 영향 최소화), 권한은 소속 조직으로만 판단. 한 의뢰에서 누가 의뢰자이고 누가 보유 조직인지는 그 의뢰의 `requester_id`·`institution_id`로 정해짐

**1. 대학 유형** (V7, `da79be1`)
- `OrgType.UNIVERSITY` 추가. 대학은 기관과 같은 방식으로 가입·승인 (`organization.orgType`, 생략 시 INSTITUTION)
- `GET /auth/institutions`, `/institutions`, `/institutions/{id}` 응답에 `orgType` 추가. 관리자 직접 등록도 대학 가능

**2. 조직 소속 기준 권한 + 기업 장비 등록** (`18317e6`, `global/security` 변경 → 팀 공지 필요)
- `CurrentUser.belongsTo()`에서 역할 조건 제거 → 같은 조직이면 통과
- 기업도 자기 조직 장비 등록·수정·삭제. `GET /institutions`에 기업은 활성 장비 1대 이상일 때만 노출(없으면 상세 404)
- 장비 갱신·의뢰 접수 알림 대상: 기관 담당자 역할 → 보유 조직의 활성 구성원 전원

**3. 기관·대학도 의뢰** (`57a45b7`)
- 의뢰·AI 상담·시험조건·자동 추진의 기업 전용 제한(11곳) 해제. 본인 데이터만 보는 규칙은 그대로
- 자기 조직 보유 장비 의뢰 → 400 `VALIDATION_FAILED`(`details.field=equipmentId`), 매칭 추천에서도 제외

**4. 보낸/받은 의뢰** (`0a5cd63`): `GET /test-requests?box=SENT|RECEIVED`. 안 보내면 INSTITUTION_MANAGER 는 RECEIVED, 그 외 SENT(기존 동작). 검토 담당자 자동 지정도 보유 조직 구성원 전체로

**5. 대시보드 전환** (`607980f`): `GET /dashboard/summary?view=REQUESTER|PROVIDER`, 응답에 `view` 추가. FE 는 응답 형식을 `role`이 아니라 `view`로 구분해야 함

**6. 시연 데이터 교체** (V8, `9836ee5`)
- 기존 기관 9곳은 삭제하지 않고 가상 이름으로 변경(id 유지 → 기존 의뢰·계정 그대로). 대학 부설 2곳은 UNIVERSITY 로
- 새 가상 조직 6곳(기관 1·대학 2·기업 3, 사천·창원·고흥), 시연 계정 `univ1@astra.demo`(대학)·`company2@astra.demo`(장비 보유 기업)
- 새 장비 268대(`ASTRA-DEMO-xxxx`): 제조사·모델명·사양은 실제 판매 모델(제조사 페이지·데이터시트로 확인, 출처 링크 포함), 보유 조직·요금·가동률·가용 상태는 가상 → 전부 `isMock=true`. 확인한 사양 REAL, 추정치 MOCK/DEMO_ONLY
- 제외·조정: 주파수 사양이 없는 충격 시험기 4종 제외, 맞는 시험유형이 없는 질량특성 측정기·초음파 탐상기 6대는 SUPPORT
- 기존 장비 71대도 `isMock=true`로 바꾸고 실제 기관 출처 링크 삭제 → `includeMock=false`는 회원이 직접 등록한 장비만
- 생성: `docs/design/tools/gen_v8.py` + `equipment_catalog.json`. **V8 은 배포 후 다시 생성해서 덮어쓰면 안 됨**(Flyway 체크섬)

**7. 조합 시나리오 테스트·시연 문서** (`d10e8b5`): 대학 ↔ 기업 의뢰를 시연 계정으로 끝까지, 자기 조직 추천 제외 단위 테스트, `demo-scenario.md` §1-1(S1~S6)

**8. 문서 정리**: README(사용자·데이터 현황·흐름·시연 계정·테스트·ERD)와 이 작업 기록에 반영

**확인**
- 테스트 228개 통과 (Testcontainers. 실행 중 Docker Desktop 이 꺼지면 통합 테스트가 전부 실패하니 주의)
- seed 개수·기관 이름에 묶인 테스트 22개는 바뀔 수 있는 값을 DB 에서 세어 비교하도록 바꿈
- Swagger·실제 서버 호출은 아직 안 함

**바뀐 파일** (main 대비 56개. 다른 담당 영역 파일도 윤준수가 수정 → 해당 담당자 리뷰·공지 필요)

*BE-A 영역 (윤준수)*
- `global/security/CurrentUser`·`AccessGuard`: 소속 조직 기준 권한 (공통 코드 → 전원 공지)
- `organization/`: `OrgType`(UNIVERSITY, 유형 묶음), `Organization`, `OrganizationRepository`, `OrganizationService`, `InstitutionService`(기업은 장비 있을 때만 노출), DTO 4개(`orgType` 추가)
- `auth/dto/SignupRequest`, `auth/service/AuthService`: 대학 가입
- `admin/dto/AdminRequests`, `admin/service/AdminOrganizationService`: 대학 직접 등록
- `equipment/service/EquipmentCommandService`, `equipment/controller/EquipmentManageController`: 기업 장비 등록
- `user/service/UserService`, `user/repository/UserRepository`: 알림 대상 = 보유 조직 활성 구성원
- `dashboard/`: `DashboardView`(새), `DashboardService`, `DashboardController`, `DashboardResponses`
- 마이그레이션 `V7__university_org_type.sql`, `V8__mock_organizations_and_equipment.sql`
- 테스트: `AccessGuardTest`, `AuthFlowTest`, `AdminOrganizationTest`, `EquipmentManageTest`, `EquipmentApiTest`, `DashboardSearchApiTest`, `DatabaseSchemaTest`, `DemoScenarioTest`

*BE-B 영역 (허영재): 윤준수 수정*
- `request/dto/RequestBox`(새): 보낸/받은 의뢰 구분 enum
- `request/controller/TestRequestController`: 목록에 `box` 파라미터, 설명 문구
- `request/service/RequestQueryService`: 목록을 역할 대신 `box`로 분기 (기본값은 기존 동작)
- `request/service/RequestCommandService`: 의뢰 생성의 기업 전용 제한 해제
- `request/service/TestRequestServiceImpl`: 의뢰자 제한을 "관리자 불가"로 바꾸고 자기 조직 장비 의뢰 차단(400)
- `request/service/RequestWorkflow`: 주석·알림 문구("장비 보유 조직에서 보완을 요청했습니다")만. 로직 변경 없음
- `review/service/ReviewService`: 담당자 자동 지정을 기관 담당자 역할 → 보유 조직 구성원 전체로
- `review/dto/ReviewInputs`, `review/controller/ReviewController`, `reservation/controller/ReservationController`: 설명 문구만
- 테스트 `RequestWorkflowTest`: 기관 → 다른 기관 의뢰, 기관 → 기업 장비 의뢰 끝까지, 대학 ↔ 기업 시연 계정 시나리오 추가

*BE-C 영역 (주현욱): 윤준수 수정*
- `chat/service/ChatPersistence`, `chat/service/ChatSessionQueryService`: 상담의 기업 전용 제한 해제 (본인 데이터만 보는 규칙은 그대로)
- `requirement/service/RequirementApplicationService`: 시험조건의 기업 전용 제한 5곳 해제
- `aipipeline/service/PipelineStore`: 자동 추진의 기업 전용 제한 해제
- `aipipeline/service/PipelineRecovery`: 서버 재시작 시 기업·관리자 실행만 복구하던 조건 제거
- `matching/service/MatchingService`: 자기 소속 조직 장비를 추천 후보에서 제외
- 테스트: `PipelineStateTest`, `RequirementServiceTest`(기관 계정의 본인 데이터 허용으로 기대값 변경), `ChatSessionQueryTest`, `ChatSessionQueryIntegrationTest`(대시보드 시그니처 변경 반영), `MatchingServiceTest`(자기 조직 추천 제외 테스트 추가)

*문서*: `README.md`, `docs/api-spec.md`(권한·장비·의뢰·대시보드, BE-B·BE-C 절 포함), `docs/demo-scenario.md`(§1-1 추가, 기관 이름), `docs/design/schema.sql`, `docs/design/erd.dbml`, `docs/design/tools/gen_v8.py`·`equipment_catalog.json`(새), 이 파일

---

## 2026-11-17 기록 · 안정화: 인증·토큰·메일·장비 조회 수정 (PR #14)

**작업자**: 윤준수 (BE-A) · **작업일**: 2026-11-16 (커밋 9개, PR #14 로 main 병합) · **기록일**: 2026-11-17

**동시 요청 경합**
- 재발급 토큰 동시 사용 방지 (`6f64705`): 같은 refresh 토큰으로 동시에 재발급하면 둘 다 성공할 수 있던 문제 → 토큰 행을 잠그고(`PESSIMISTIC_WRITE`) 소비
- 인증 코드 동시 확인 시 실패 횟수 경합 방지 (`d45b605`): 최근 인증 행을 잠가 실패 횟수·인증 상태 갱신을 순서대로 처리
- 계정 상태 캐시에 옛 상태가 다시 저장되는 문제 (`fd57ee4`): 조회·저장을 `ConcurrentHashMap.compute` 한 번으로 묶음

**메일·정리 작업**
- 이메일 전송 방식 변경 (`eaf092c`): 인증 코드 저장은 짧은 트랜잭션으로 끝내고 메일은 트랜잭션 밖에서 발송 (메일 서버가 느려도 DB 연결을 붙잡지 않음)
- 만료된 인증 기록 정리 (`2d877d7`): `ExpiredAuthRecordCleanup`이 매일 만료된 이메일 인증·refresh 토큰 삭제
- 계정 상태 캐시 만료 항목 정리 (`60e15fc`): 1분마다 만료된 캐시 항목 제거 (조회되지 않는 계정이 메모리에 남지 않게)

**조회 성능**
- 장비 비교 사양 조회 (`329f79b`): 장비마다 사양을 따로 조회하던 것을 한 번에 조회 (N+1 제거)
- 유사 장비 검색 (`6f589b9`): 같은 시험유형 여부를 두 번 계산하던 서브쿼리를 `LATERAL` 조인 한 번으로
- 정비 일정 목록 (`c943af1`): 달력 전체를 만든 뒤 기간만 쓰던 불필요한 조회 제거

**바뀐 파일**: `auth/service/EmailVerificationService`, `auth/service/ExpiredAuthRecordCleanup`(새), `auth/repository/EmailVerificationRepository`, `user/service/UserAccountStatusCache`, `user/service/RefreshTokenService`, `user/repository/RefreshTokenRepository`, `equipment/service/EquipmentCompareService`, `equipment/service/EquipmentScheduleService`, `equipment/repository/EquipmentJdbcRepository`, 테스트 1개(`EmailVerificationLogCodeTest`)

---

## 2026-11-09 · 비교표 이용 조건 · 정지 계정 즉시 차단 · 기존 서비스와의 차이

**1. 비교표에 비용·기간·가용성 추가** (`POST /equipment/compare`): 시험 실무자 피드백 "일정과 비용을 사전에 비교하기 어렵다"
- 응답에 `usage`(장비별 접근 범위·요금 원문·금액·단위·소요 기간·가동률·가용 상태·기관 확인 상태·정보 갱신일) 추가. 기존 필드는 그대로 (추가만)
- 요청에 선택 `testType` → `usage[].testTypeEstimate`(그 시험의 예상 비용·소요일, 그 장비가 못 하면 `supported=false`), 없는 코드는 400
- seed 장비는 요금·예상 비용이 대부분 비어 있어 null(화면에 "정보 없음"), 기관이 입력하면 채워짐

**3. 정지 계정 즉시 차단** (`global/security` 변경 → 팀 공지 필요)
- `AccountStatusChecker`(global) + `UserAccountStatusCache`(user, 30초 캐시): JWT 필터가 요청마다 계정 상태 확인
- 승인·거절·정지·해제 시 DB 커밋 직후 캐시 삭제 (커밋 전에 지우면 다른 요청이 옛 상태를 다시 캐시할 수 있어서)
- 정지·거절·승인 대기 → 보호된 API 403 `ACCOUNT_NOT_ACTIVE`, 계정 없음 → 401 `AUTH_REQUIRED`, 공개 API 는 그대로. 새 에러 코드 없음
- 이전 기록(3번 덩어리)의 "정지해도 access 토큰은 최대 1시간 유효"는 해결됨. api-spec §0-4·§12, Swagger 설명도 고침

**4. 기존 서비스와의 차이** (README §1, 계획서 개요)
- ZEUS(과기정통부, 국가 R&D 장비)가 2026-07-27 부터 AI 검색 시범 운영(연구 목적 자연어 → 가까운 이용 가능 장비 추천 → 예약, 12월 정식 예정) → "자연어로 장비 찾기"는 차별점이 아님
- 보도(데일리안·아시아경제)에 없는 ZEUS 기능은 단정하지 않음. ASTRA 차별점은 조건별 충족·미충족 근거, 사양·요금·기간 비교, 의뢰서 → 기관 검토·보완 → 예약 흐름, 시연 데이터·기관 확인 표시
- 발표 때 "자연어 검색"보다 "조건별 근거 + 시험 의뢰 흐름"을 강조하는 게 좋음

**확인**
- 테스트 188개 통과 (새로 4개: 비교표 이용 조건 2, 즉시 차단 2), BE-C 88개 포함
- 실제 서버: 비교표 `usage`·`testTypeEstimate`(48 가능, 37 불가), 없는 testType 400 / 정지 직후 같은 토큰 403 (0.07초), 해제 직후 200, 공개 API 200, 계정 없는 토큰 401 (확인용 계정은 원래 상태로 되돌림)

**커밋**: `e627028`(비교표) `be1fa39`(즉시 차단) `406ef9e`(문서) · push 완료, PR 대기

**바뀐 파일**: `equipment/dto/EquipmentInputs.java`, `equipment/dto/EquipmentManageResponses.java`, `equipment/service/EquipmentCompareService.java`, `equipment/controller/EquipmentCompareController.java`, `global/security/AccountStatusChecker.java`(새), `global/security/JwtAuthenticationFilter.java`, `global/config/SecurityConfig.java`, `user/service/UserAccountStatusCache.java`(새), `user/service/UserService.java`, `user/repository/UserRepository.java`, `admin/controller/AdminUserController.java`, 테스트 3개(`EquipmentApiTest`, `EquipmentManageTest`, `AdminUserApprovalTest`), `README.md`, `docs/api-spec.md`, 이 파일

---

## 2026-11-09 · BE-C 병합 후 통합 점검 + SSE 끊김 버그 수정

**상황**: PR #9 (BE-C: AI 상담·시험조건·매칭·자동 추진) main 병합 → `feature/be-a` 에 fast-forward 로 받음. 합친 코드 전체 테스트 182개 통과 (BE-A 94 + BE-C 88)

**BE-C 가 BE-A·공통 파일에서 바꾼 것** (확인함, 문제 없음)
- `ChatSessionQuery` 주석 보충(시그니처 그대로), `DashboardSearchApiTest` 의 `chats` 기대값 true 로 (상담 연결됨)
- `application.yml`·`.env.example` 에 `AI_PROVIDER`(기본 gemini), `GEMINI_API_KEY`, `GEMINI_MODEL`(기본 `gemini-3.8-flash`). team-guide 는 Claude 기준이라 시연 때 어느 쪽을 쓸지 팀 합의 필요

**찾아서 고친 버그 (BE-A, `SecurityConfig`)**: 로그인이 필요한 SSE 스트림(AI 상담 스트리밍)이 마지막에 끊김
- 원인: `SseEmitter` 는 응답을 마칠 때 비동기 재요청(ASYNC dispatch)을 하는데 JWT 필터는 그때 다시 돌지 않음 → Spring Security 가 비로그인으로 보고 `Access Denied` → 응답이 이미 나가는 중이라 연결이 끊김 (로그: "response is already committed")
- 수정: `auth.dispatcherTypeMatchers(DispatcherType.ASYNC, DispatcherType.ERROR).permitAll()` (원래 요청에서 이미 인증·권한 통과)
- `SseAsyncDispatchTest` 추가: LLM 없이 같은 구조의 테스트용 SSE 로 확인. 수정 전 코드로는 실패, 수정 후 통과하는 것을 직접 확인
- BE-C 테스트는 실제 서버(비동기 재요청)를 거치지 않아 드러나지 않았던 것으로 보임

**실제 서버 통합 점검 (Gemini)**
- `gemini-3.8-flash`(기본값): Google 쪽 503 UNAVAILABLE "high demand" (일시적 과부하) → 모든 AI 단계 502. 키는 정상 (모델 목록 조회됨)
- 이번 실행에만 `--astra.ai.gemini-model=gemini-3.5-flash` 로 다시 확인 (`.env` 는 그대로)
  - ✅ AI 상담 JSON (약 10초): 진동시험 추천, 시료 15kg·주파수 20~2000Hz 추출, 고정구 무게 되물음
  - ✅ AI 상담 SSE: delta 이벤트 … `done` 까지 끝까지 수신 (보안 수정 후)
  - ✅ 조건 직접 입력 → 분석(누락 `fixture_mass` + 질문) → 보완 → 매칭: 0045·0047·0048 SUITABLE 100점, 0044 주파수 NOT_MET → UNSUITABLE, 추천 이유 문장
  - ✅ 대시보드 최근 상담 (BE-A ← BE-C `ChatSessionQuery`), `dataAvailable.chats=true`
  - ⚠️ 대화 → 시험조건(`POST /chat/sessions/{id}/requirement`) 계속 502 (약 2초), 자동 추진 ANALYZE 단계 실패. 같은 형식 스키마로 Gemini 를 직접 부르면 200 → BE-C 쪽 처리(요청 내용·응답 검증)에서 걸리는 것으로 보임. BE-C 클라이언트가 실패 원인을 로그에 안 남겨 더 좁히지 못함
  - ⏳ AI 의뢰서 초안 API(`/test-requests/ai-draft`) 없음 (BE-B 의뢰 저장 필요)
- `docs/demo-scenario.md` 확인 칸 갱신, 7번 기대 결과를 실제 매칭 결과로 수정

**BE-C(주현욱 님)께 전달할 것**
1. 대화 → 시험조건, 자동 추진 ANALYZE 가 `gemini-3.5-flash` 에서 2~3초 만에 502
2. Gemini 실패 시 HTTP 상태·오류 메시지를 로그에 남기기 (키 제외). 지금은 원인을 알 수 없음
3. 503(과부하)은 잠깐 뒤 재시도하거나 다른 모델로 바꾸는 처리 고려, 기본 모델 `gemini-3.8-flash` 는 현재 과부하가 잦음

**커밋**: `1cff75f`(SSE 수정) `704f385`(문서) · PR #10 병합

**바뀐 파일**: `src/main/java/kr/astra/global/config/SecurityConfig.java`, `src/test/java/kr/astra/SseAsyncDispatchTest.java`(새), `docs/demo-scenario.md`, `README.md`, 이 파일

**로컬 DB**: 점검하면서 상담 세션·시험조건·매칭 기록이 생김 (`docker compose down -v` 로 초기화 가능)

---

## 2026-11-08 · 5번 덩어리 ②~⑤: Dockerfile · 운영용 compose · 운영 설정 · 시연 점검표

**한 것**
- `Dockerfile`: 1단계 JDK 21 로 `bootJar` (테스트는 CI 담당이라 `-x test`, Testcontainers 는 이미지 빌드 안에서 못 돌림) → 2단계 JRE 21, root 아닌 `astra` 사용자, `MaxRAMPercentage=75`, 한국 시간대. `.dockerignore` 로 `.env`·`.git`·`build` 등 제외
- `compose.prod.yaml`: PostgreSQL 16(포트 외부 비공개, `pg_isready` 헬스체크) + 앱(`prod` 프로필, `curl /actuator/health` 헬스체크, `restart: unless-stopped`)
  - `DB_PASSWORD`·`JWT_SECRET` 없으면 실행 거부 (`${…:?}`), `.env` 의 `DB_URL`(localhost)은 컨테이너에서 `db:5432` 로 덮어씀, 나머지(`MAIL_*`, `CORS_*`, `ANTHROPIC_API_KEY`)는 `env_file`
- `application-prod.yml`: graceful 종료, 헬스체크 세부 숨김, Swagger `SWAGGER_ENABLED`(기본 true), 인증 코드 로그 끔
- `docs/demo-scenario.md`: 시연 18단계 (담당·계정·API·기대 결과·확인), 준비물, 문제 대처표. BE-A 단계 ✅, BE-B·BE-C 단계 ⏳ (각자 채움)
- `DemoScenarioTest`: 시연 BE-A 단계를 한 테스트에서 순서대로 (가입 → 승인 → 검색 → 상세·비교 → 기관 장비 확인 → 대시보드)

**검토하며 고친 것**
- `.env.example` 빈 값 함정: `SWAGGER_ENABLED=` 처럼 비우면 true/false 로 못 읽어 서버가 안 뜸 → 예시에 `APP_PORT=8080`, `SWAGGER_ENABLED=true` 를 직접 적음
- `MAIL_FROM=` 빈 값 + `MAIL_HOST` 설정 시 보낸 사람이 빈 값이 되어 발송 실패 → `MailConfig` 가 `MAIL_USERNAME` 을 보낸 사람으로 사용
- `DemoScenarioTest` 장비 수를 71 고정이 아니라 DB 활성 장비 수로 비교 (같은 DB 를 쓰는 `EquipmentManageTest` 가 장비를 등록하면 순서에 따라 깨질 수 있었음)
- team-guide 실행 환경의 "VM 에서 jar 실행" → compose 방식으로 통일 (6주차 계획 "VM + docker compose" 와 맞춤), 저장소 구조에 `Dockerfile`·`compose.prod.yaml` 추가
- README "API 명세 90개" → 92개 (이메일 인증 2개 추가분, 39 + 33 + 20 = 92 확인)

**확인**
- 테스트 94개 통과 (새로 `DemoScenarioTest` 1개), 처음부터 두 번 실행
- 이미지 빌드 확인 (682MB, `astra` 사용자, curl 있음)
- `compose.prod.yaml` 로컬 실행 (별도 프로젝트 `astra-prodcheck`, 확인 후 삭제): `JWT_SECRET` 없으면 실행 거부, prod 프로필, Flyway V1~V5, 헬스체크 UP(세부 숨김), 가입용 기관 9곳, 로그인 필요 API 401, Swagger 200, CORS, DB 포트 외부 비공개

**남은 것**: 실제 VM 배포 (VM 정해지면), BE-B·BE-C 단계 점검표 채우기·통합 테스트

**커밋**: `eba9e29` `b88ae2a` `fd61d1b` `65bfee6` · PR #8 병합 · 계획서 사이트에 "시연 시나리오" 탭 추가 (22번째 버전)

**바뀐 파일**: `Dockerfile`(새), `.dockerignore`(새), `compose.prod.yaml`(새), `src/main/resources/application-prod.yml`, `src/main/java/kr/astra/global/mail/MailConfig.java`, `.env.example`, `src/test/java/kr/astra/DemoScenarioTest.java`(새), `docs/demo-scenario.md`(새), `README.md`, `docs/team-guide.md`, 이 파일

---

## 2026-11-08 · 5번 덩어리 ①: CORS 설정

**왜**: FE 는 별도 저장소(React + Vite, 기본 `http://localhost:5173`)라 브라우저에서 백엔드(`localhost:8080`)를 부르면 CORS 설정이 없을 때 모든 요청이 막힘. 지금은 FE 가 MSW 목업이라 드러나지 않았음

**한 것**
- `global/config/CorsConfig`: 허용 주소 = 환경변수 `CORS_ALLOWED_ORIGINS` (쉼표로 여러 개, `http://localhost:*` 패턴 가능, 끝의 `/` 무시)
  - 기본 `http://localhost:5173`. `.env.example` 을 그대로 복사해 빈 값이 들어가도 기본 주소를 씀 (`${이름:기본값}` 은 빈 문자열일 때 기본값을 안 쓰기 때문)
  - 메서드 GET·POST·PUT·PATCH·DELETE·OPTIONS, 헤더 전부 허용, `Content-Disposition` 노출, credentials 안 씀(쿠키 없음, Bearer 헤더), 사전 요청 캐시 1시간
- `SecurityConfig`: `http.cors(...)` → Spring Security 앞단에서 처리되어 401·403 응답에도 CORS 헤더 (FE 가 401 을 읽고 로그인 화면으로 보낼 수 있음)
- `application.yml` `astra.cors.allowed-origins`, `.env.example` 에 `CORS_ALLOWED_ORIGINS` 설명

**검토한 것 (계획서 대조)**
- api-spec §0: 인증은 `Authorization: Bearer` 헤더 → 헤더 허용 필요, 쿠키 없음 → credentials 불필요
- team-guide: BE-C 상담은 SSE(`POST` + `Accept: text/event-stream`) → 같은 CORS 규칙으로 사전 요청 통과 확인
- BE-C 브랜치(`feature/be-c`)에 CORS 설정이 없음 → 중복·충돌 없음, `global/`·설정 파일도 안 건드림
- team-guide 실행 환경의 오래된 문구("Flyway가 V1·V2를 적용")를 고침

**확인**
- 테스트 93개 통과 (새로 6개: `CorsTest` 4, `CorsConfigTest` 2)
- 서버를 띄워 브라우저와 같은 요청으로 확인: 허용 주소 사전 요청 200(PATCH·Authorization 허용), 다른 주소 403(허용 헤더 없음), 토큰 없는 요청 401 + CORS 헤더, SSE 경로 사전 요청 200

**문서**: api-spec §0-2 규칙 표에 CORS 줄, team-guide 실행 환경, README 실행하기·테스트 표·현재 상태

**팀 공지**: (FE 대상) 실제 서버 연결 시 기본 허용 주소는 `http://localhost:5173`, 다른 주소면 알려 주거나 서버 `.env` 의 `CORS_ALLOWED_ORIGINS` 에 추가. 쿠키 없이 `Authorization` 헤더만 쓰면 됨

**커밋**: `a6c92da` `7cb3c2e` `82db710` · PR #7 병합

**바뀐 파일**: `src/main/java/kr/astra/global/config/CorsConfig.java`(새), `src/main/java/kr/astra/global/config/SecurityConfig.java`, `src/main/resources/application.yml`, `.env.example`, `src/test/java/kr/astra/CorsTest.java`(새), `src/test/java/kr/astra/global/config/CorsConfigTest.java`(새), `README.md`, `docs/api-spec.md`, `docs/team-guide.md`, 이 파일

---

## 2026-11-08 · 4번 덩어리: 대시보드 · 자연어 검색 · 90일 알림

**API**
- `GET /dashboard/equipment-stats`: 전체 수, 지역별(가나다순)·장비 유형별·시험유형별(15개) 장비 수, 기관별 보유·기관 확인 비율
- `GET /dashboard/summary` (역할별)
  - 기업: 의뢰 상태별 수(10개 항상), 처리할 의뢰, 최근 상담, 장비 요약
  - 기관 담당자: 소속 기관, 접수함 상태별 수, 검토 대기, 다가오는 예약, 갱신 필요 장비 수(기관 확인 전·90일 경과)
  - 관리자: 승인 대기 회원·기관 수, 전체 의뢰 상태별 수, 기관별 장비 확인 비율
  - 의뢰·예약(BE-B)·상담(BE-C) 칸은 구현 전까지 0·빈 목록 + `dataAvailable=false`
- `GET /search?q=`: 문장 → 시험유형·조건·지역 해석 + 장비 (최대 20대). `interpreter` = KEYWORD(지금) / AI(BE-C 추출기 연결 시)

**다른 담당자용 인터페이스 (계약 우선, 구현은 그쪽에서)**
- BE-B: `request/service/RequestDashboardQuery` (+ `RequestActionItem`, `UpcomingReservationItem`)
- BE-C: `chat/service/ChatSessionQuery` (+ `ChatSessionSummary`), `requirement/service/ConditionExtractor` (+ `ExtractedQuery`)
- BE-A 는 `ObjectProvider` 로 받아서 구현이 없으면 빈 값·키워드 해석으로 동작. 구현 클래스에 `@Service` 만 붙이면 자동 연결

**그 외**
- `EquipmentUpdateReminder`: 매일 오전 9시(한국 시간) 마지막 갱신이 막 90일을 넘긴 장비의 담당자에게 `EQUIPMENT_UPDATE_REQUIRED` (장비마다 한 번, BE-B 알림 구현이 있을 때만). `astra.equipment.update-reminder.enabled` 로 끔
- `global/config/SchedulingConfig` (`@EnableScheduling`) 추가
- 키워드 해석: 시험유형 이름·키워드 → 시험유형, "20~2000Hz" → 단위 같은 RANGE 조건, "15kg" → 단위 같은 NUMBER 조건, 결과는 조건 규칙 표시 순서

**확인**
- 테스트 87개 통과 (새로 9개: `DashboardSearchApiTest` 7, `EquipmentUpdateReminderTest` 2), 두 번 실행
- 서버를 띄워 HTTP 확인: 장비 통계(71대, 진주 36), 역할별 요약 3종, 시연 문장 검색이 api-spec 예시와 같음 (sample_mass 15kg, frequency 20~2000Hz, 진동시험 장비 4대)

**남은 것·주의**
- BE-B·BE-C 가 인터페이스를 구현해야 의뢰·상담 칸과 AI 해석이 채워짐 (구현 후 응답 형식은 api-spec §10 그대로)
  - (2026-11-09 현재) BE-C `ChatSessionQuery` 구현됨 → 최근 상담 연결, `dataAvailable.chats=true`
  - 아직 구현 없음: BE-B `RequestDashboardQuery`·`NotificationService`(의뢰·예약 칸, 90일 알림 발송), BE-C `ConditionExtractor`(검색은 키워드 해석으로 동작)
- 키워드 해석은 단위가 정확히 같을 때만 조건으로 잡음 (kHz→Hz 같은 환산 없음). AI 추출기로 바꾸면 해결

**커밋**: `e00b35b` `c6539b5` `dce3838` · PR #7 병합

**바뀐 파일**: `chat/`, `request/`, `requirement/` 인터페이스·DTO, `dashboard/`, `equipment/`(검색·알림·집계), `global/config/SchedulingConfig`, `user`·`organization` 서비스(집계 메서드), `application.yml`, 테스트 2개, `README.md`, `docs/api-spec.md`, `docs/team-guide.md`, 이 파일

---

## 2026-11-08 · 3번 덩어리: 기관 장비 관리 · 유사/중복/비교 · 관리자 기능

**API**
- 기관 장비 관리 (기관 담당자는 소속 기관 장비만, 아니면 403 / 관리자는 전부)
  - `GET /institutions/me/equipment`: 우리 기관 장비 + 갱신 필요(`NOT_CONFIRMED` 기관 확인 전, `OUTDATED` 90일 경과)
  - `POST /equipment`: 외부 id `ASTRA-EQ-{id 4자리}`, 바로 `INSTITUTION_VERIFIED`, 사양은 REAL. 관리자는 `institutionId` 필수
  - `PATCH /equipment/{id}`(보낸 값만), `PUT /equipment/{id}/specs`(REAL 만 교체, MOCK 유지), `PUT /equipment/{id}/test-types`,
    `DELETE /equipment/{id}`(비활성화), `POST /equipment/{id}/confirm`, `GET /equipment/{id}/change-logs`
  - 모든 변경을 `equipment_change_logs` 에 `action` + `{필드: {before, after}}` 로 기록
- 유사·중복·비교: `GET /equipment/{id}/similar`(최대 10개, 이유 포함), `GET /equipment/duplicates`(같은 지역+시험유형 2대 이상), `POST /equipment/compare`(2~5대, REAL 우선)
- 관리자: `PATCH /admin/users/{id}/status`(ACTIVE↔SUSPENDED, 정지 시 refresh 토큰 전부 폐기), `GET·POST /admin/organizations`, `POST /admin/organizations/{id}/verify`, `PATCH /admin/organizations/{id}`, `POST /admin/equipment/{id}/transfer`

**정한 것**
- 갱신 필요 = 기관 확인 전이거나 마지막 갱신 90일 경과
- 순환 의존 방지를 위해 서비스 분리: `EquipmentCommandService`(관리), `EquipmentCompareService`(유사·중복·비교)
- 회원 정지는 관리자 계정·자기 자신 불가 (409 `USER_INVALID_STATUS`)

**확인**
- 테스트 78개 통과 (새로 18개: `EquipmentManageTest`, `AdminOrganizationTest`, 기존 테스트에 유사·중복·비교·정지 추가), 두 번 실행해 순서 영향 없음
- 서버를 띄워 manager1 토큰으로 HTTP 확인: 등록 → `ASTRA-EQ-0072`, 다른 기관 수정 403, 이력 CREATE→UPDATE→SPECS_UPDATE→CONFIRM, 비활성화 후 404, 유사·중복·비교 정상

**남은 것·주의**
- ~~정지한 계정의 access 토큰은 만료(최대 1시간)까지 유효~~ → 2026-11-09 해결 (다음 요청부터 바로 403)
- `POST /admin/equipment/import`(P2) 미구현 (seed 로 적재돼 있음), 90일 경과 알림은 4번 덩어리에서 구현함
- 로컬 DB 에 확인용 비활성 장비 `ASTRA-EQ-0072` 가 남아 있음 (`docker compose down -v` 로 초기화 가능)

**커밋**: `beb1b22` `d5b3caf` `b341891` `3208007` · PR #6 병합

---

## 2026-11-07 · 저장소 정리: PR 병합 방식 변경

- PR #5 를 Squash 로 병합한 뒤 브랜치 기록이 main 과 어긋나, `feature/be-a` 를 main 으로 맞추고 `--force-with-lease` 로 정리 (내용 차이 0줄 확인)
- 앞으로 PR 병합은 **Create a merge commit** (team-guide §3, README §10 수정). 저장소 설정에서 Squash·Rebase 병합 끔
- 커밋: `d2b65f3`

---

## 2026-11-07 · 2번 덩어리: 장비 조회 · 시험유형 · 기관

**API**: `GET /equipment`(q·지역·기관·유형·시험유형·가용상태·외부이용·MOCK 필터, pg_trgm 유사도 순), `GET /equipment/{id}`(사양 REAL·MOCK 모두, 같은 키면 REAL 먼저), `GET /test-types`, `GET /test-types/{code}`(조건 규칙 + 가능 기관), `GET /institutions`, `GET /institutions/{id}`

**내부 인터페이스**: `EquipmentQueryService.findCandidates·getSpecs` 구현(BE-C), `TestTypeService.getConditionRules(code)`. `TestConditionRule` 엔티티는 BE-A 가 `testtype` 패키지에 읽기 전용으로 만듦(BE-C 와 합의)

**DB**: `V5__fill_institution_region.sql`: 원본에 지역이 없던 진주뿌리기술지원센터와 장비 31대에 '진주' 채움

**문서 수정**: api-spec 예시를 seed 실제 값으로 맞춤(장비 48 주파수 라벨, 진동시험 가능 기관에 기술지원센터 추가)

**확인**: 테스트 60개 통과, HTTP·Swagger 확인

---

## 2026-11-07 · 1-2번 덩어리: 가입 이메일 인증 + 관리자 승인

- 가입 흐름: 이메일 인증(6자리 코드, 10분·60초 재발송 제한·5회) → 가입(기업·기관 모두 `PENDING`) → 관리자 승인
- `V4__email_verifications.sql`, `POST /auth/email-verifications`, `.../confirm`, 관리자 `GET /admin/users`·approve·reject
- 에러 코드 5개 추가: `EMAIL_NOT_VERIFIED`, `VERIFICATION_CODE_INVALID`, `VERIFICATION_CODE_EXPIRED`, `USER_INVALID_STATUS`, `TOO_MANY_REQUESTS`
- 사업자등록번호는 형식(10자리)만 확인, 거절된 신청의 조직은 같은 이름으로 재가입 시 재사용
- 메일: Gmail SMTP (`.env` 의 `MAIL_*`), 없으면 서버 로그 출력. 시연 대비 `MAIL_LOG_CODE` 옵션(기본 꺼짐). 일회용 메일로 실제 수신 확인

---

## 2026-11-07 · 1번 덩어리: 인증 · 권한

- 회원가입·로그인·JWT(access 1시간, refresh 14일)·재발급·로그아웃, `GET/PATCH /users/me`
- `AccessGuard`(권한 체크 유틸), JWT 필터, 로그인 필수(`require-login=true`)
- `V3__demo_accounts.sql`: 시연 계정 5개 (admin, company, manager1, manager2, pending `@astra.demo`)
- 에러 코드 3개 추가: `INVALID_CREDENTIALS`, `EMAIL_ALREADY_EXISTS`, `ORGANIZATION_ALREADY_EXISTS`
