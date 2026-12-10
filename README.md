# 🛰️ ASTRA · 우주항공 시험장비 공동활용 플랫폼 (Backend)

> 장비 이름을 몰라도, 시험 조건만으로 맞는 시험장비를 찾고 의뢰부터 결과 수령까지 끝내는 플랫폼

![Project status](https://img.shields.io/badge/status-in%20progress-orange)
![Started](https://img.shields.io/badge/started-2026--11--07-blue)
![Java](https://img.shields.io/badge/Java-21-007396?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.2-6DB33F?logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql&logoColor=white)
![AI](https://img.shields.io/badge/AI-Gemini%20%2B%20Claude-8E75B2)

이 프로젝트는 **2026년 11월 7일에 시작한 AI 디자인 캡스톤 7조 팀 프로젝트**이며 현재 진행 중입니다. 지역에 흩어진 우주항공 시험장비를 한곳에 모으고, AI 상담으로 정리한 시험 조건을 규칙 기반으로 장비 사양과 대조한 뒤, 의뢰·검토·예약·결과 전달까지 하나의 흐름으로 잇습니다.

| 항목 | 내용 |
|---|---|
| 📅 프로젝트 기간 | **2026.11.07 ~ 진행 중** (백엔드 저장소 2026.11.07 시작, 프론트엔드 저장소 2026.11.19 시작) |
| 🧑‍💻 백엔드 | 윤준수 (BE-A 플랫폼 기반) · 허영재 (BE-B 의뢰 워크플로우) · 주현욱 (BE-C AI) |
| 🎨 프론트엔드 | 윤준수 · 주현욱 · 이연지 · 김홍인 ([Astra_Front](https://github.com/capstoneastra/Astra_Front)) |

## 📌 프로젝트 소개

### 왜 만들었는가

우주항공 부품을 개발하는 기업은 진동·열진공·EMC 같은 환경시험을 반드시 거쳐야 하지만, 시험장비는 테크노파크·연구원·대학 센터 등 여러 기관에 흩어져 있고 공개된 정보의 형식도 제각각입니다. 기업은 "시료 15kg, 20~2000Hz 진동시험"처럼 **조건은 알아도 어떤 장비가 맞는지는 모르는** 경우가 많습니다. ASTRA는 이 간극을 메우기 위해 만들었습니다.

### 해결하려는 문제

- **장비 정보가 흩어져 있다**: 기관마다 다른 형식의 장비 정보를 한곳에서 같은 기준으로 검색·비교
- **기업은 장비 이름보다 시험 조건을 안다**: 자연어로 말한 조건을 정리하고, 장비 사양과 조건별로 대조
- **의뢰 과정에서 정보와 상태가 엇갈린다**: 접수 → 보완 요청 → 재제출 → 일정 확정 동안 누가 무엇을 고쳤는지 추적

### ASTRA가 하는 일

**AI 상담으로 시험 조건 정리 → 조건에 맞는 장비를 근거와 함께 비교 → 의뢰서 초안 작성 → 장비 보유 조직의 검토·보완·일정 확정 → 시험 대행과 결과·성적서 전달**까지 하나의 흐름으로 잇습니다.

> **장비를 빌려주는 것이 아니라, 장비를 가진 조직이 대신 시험하고 결과값과 성적서를 보내 주는 방식입니다.**
> 기업·시험기관·대학 누구나 시험을 맡기거나 맡을 수 있고, 기업 ↔ 기관, 기업 ↔ 기업, 기관 ↔ 기관, 대학 ↔ 기업처럼 어느 조합이든 한 플랫폼에서 의뢰가 오갑니다. 한 조직이 어떤 의뢰에서는 의뢰자, 다른 의뢰에서는 장비 보유 조직이 됩니다.

### 핵심 가치

1. **근거 있는 매칭**: 조건-사양 비교는 규칙으로 판정하고, 조건마다 충족·미충족·미확인과 그 근거를 보여 줍니다.
2. **투명한 이력**: 의뢰의 현재 상태와 제출본 이력을 분리하고, 모든 상태 변경을 기록합니다.
3. **AI는 돕고, 판단은 사람이**: AI는 초안까지만 만들고, 제출과 시험 가능 여부 판단은 사람과 기관이 합니다.
4. **정직한 데이터**: 시연용 가상 데이터는 항상 시연 데이터라고 표시합니다.

### 기존 서비스와의 차이

국가 R&D 예산으로 구축된 연구시설·장비는 과학기술정보통신부의 **ZEUS(국가연구시설장비종합정보시스템, [zeus.go.kr](https://www.zeus.go.kr))** 에서 검색하고 공동활용을 신청할 수 있습니다. ZEUS는 2026년 7월 27일부터 연구 목적을 자연어로 입력하면 이용 가능한 장비를 추천하고 예약까지 이어 주는 AI 검색을 시범 운영하고 있고, 12월 정식 운영을 계획하고 있습니다 ([데일리안](https://www.dailian.co.kr/news/view/1671251/), [아시아경제](https://view.asiae.co.kr/en/article/2026072710481914291), 2026-07-27 보도).

자연어 장비 검색은 ZEUS도 제공하므로, ASTRA는 **장비를 찾은 다음 단계**에 집중합니다.

| | ZEUS AI 검색 (보도 기준) | ASTRA |
|---|---|---|
| 대상 | 국가 R&D 예산으로 구축된 연구시설·장비 | 우주항공 시험·생산 장비. 기업·시험기관·대학이 서로 시험을 맡기고 대행함 (시연 데이터: 가상 조직 16곳, 장비 339대) |
| 찾는 방식 | 연구 목적 입력 → 이용 가능 장비 추천 | 시험 조건(시료 질량, 주파수 범위 등)을 정리하고, 시험유형별 규칙으로 장비 사양과 조건마다 충족·미충족·미확인을 판정 |
| 결과에 담기는 것 | 추천 장비와 예약 | 조건별 근거 표(요구 20~2000Hz vs 장비 5~1800Hz → 미충족), 사양·요금·기간 비교표, 시연 데이터(MOCK)·기관 확인 여부 표시 |
| 이후 흐름 | 장비 예약 | 의뢰서 초안 → 제출 → 기관 기술 검토·보완 요청 → 재제출(제출본 이력 분리) → 일정 확정 → 결과·성적서 전달 |

- 보도에는 ZEUS AI 검색의 사양 대조·조건별 판정·시험 의뢰서·기관 검토 기능에 대한 언급이 없습니다. 위 표의 ZEUS 칸은 보도 내용만 옮긴 것이고, 실제 서비스와 다를 수 있습니다.
- 시험 실무자 의견(경남 지역 문의 답변)에서 공통으로 나온 어려움은 **상세 사양 부족, 공인시험(KOLAS) 성적서 필요 여부, 일정·비용 비교, 운용 인력 지원, 보안·수출통제 협의**입니다. ASTRA는 이 중 상세 사양 기반 비교와 일정·비용 비교를 다루고, 공인시험·운용 인력·보안 협의 정보는 보완을 검토하고 있습니다.

### 사용자

조직은 **기업**(`COMPANY`) · **시험기관**(`INSTITUTION`) · **대학**(`UNIVERSITY`) 세 유형이고, 어느 유형이든 아래 두 입장을 모두 가질 수 있습니다.

| 입장 | 하는 일 |
|---|---|
| **의뢰자** | AI 상담으로 조건 정리, 장비 검색·비교, 다른 조직 장비에 시험 의뢰, 보완 자료 제출 |
| **장비 보유 조직 구성원** | 소속 조직 장비 정보 등록·갱신, 들어온 의뢰 검토, 보완 요청, 예약 확정, 결과 등록 |
| **플랫폼 관리자** (`ADMIN`) | 전체 권한(마스터), 회원·조직 승인, 초기 데이터 관리 |

- 권한은 역할이 아니라 **소속 조직**으로 판단합니다. 장비·받은 의뢰는 `user.organization_id == equipment.institution_id`인 회원만 다룹니다.
- 역할 `COMPANY_USER`(기업 가입) / `INSTITUTION_MANAGER`(기관·대학 가입)는 가입 유형과 기본 화면만 정합니다.
- **자기 조직이 보유한 장비에는 의뢰할 수 없고**, 매칭 추천에서도 빠집니다.
- 의뢰 목록은 `?box=SENT|RECEIVED`, 대시보드는 `?view=REQUESTER|PROVIDER`로 두 입장을 오갑니다.
- 로그인하지 않은 사용자는 회원가입·로그인·계정 찾기 외에는 아무것도 볼 수 없습니다.
- 회원가입은 **이메일 인증(6자리 코드) → 가입 신청(승인 대기) → 플랫폼 관리자 승인** 순서입니다. 기업은 회사명·사업자등록번호, 기관·대학 담당자는 소속 기관·대학(목록 선택 또는 신규 입력)을 함께 입력합니다.

### 데이터 현황

- 초기 데이터는 **전부 시연용**(`isMock=true`)입니다. 조직 16곳(기관 8·대학 4·기업 4)은 모두 가상 이름이고, 장비는 339대입니다 (V22에서 숨긴 소프트웨어 4종을 빼면 목록에 보이는 장비는 335대).
  - **V2 장비 71대**: 공개자료로 모은 장비. 소속 기관 이름은 V8에서 가상 이름으로 바꿨고 원래 출처 링크는 지웠습니다.
  - **V8 장비 268대**: 열진공·진동·EMC·만능시험기·CT·CMM 등 **실제 판매 모델**(제조사·모델명·사양은 제조사 공개자료 기준). 보유 조직·요금·가동률·가용 상태는 가상입니다. 원본은 [`docs/design/tools/equipment_catalog.json`](docs/design/tools/equipment_catalog.json)(출처 링크 포함).
- 시험유형은 **20종**(V22)이고, 시험유형마다 대표 조건 묶음(**시험 조건 프리셋**, V25~V27)이 있습니다.
- 공개자료에서 확인한 사양은 `REAL`, 추정치는 `MOCK`(`DEMO_ONLY`)으로 나눠 저장하고, 화면에 "시연용 데이터"로 표시합니다. 회원이 직접 등록한 장비·사양은 실제 데이터로 우선 사용합니다.

---

## 🎬 시연

| 로그인 (체험 계정 바로 로그인) | 기업 대시보드 |
|---|---|
| ![로그인](docs/images/login.png) | ![기업 대시보드](docs/images/dashboard-company.png) |
| **시험장비 검색 (자연어 조건 검색)** | **시험 의뢰 관리** |
| ![시험장비 검색](docs/images/equipment-search.png) | ![시험 의뢰 관리](docs/images/requests.png) |
| **기관 대시보드** | **시험 예약 캘린더** |
| ![기관 대시보드](docs/images/dashboard-institution.png) | ![시험 예약 캘린더](docs/images/calendar.png) |
| **관리자 대시보드** | |
| ![관리자 대시보드](docs/images/dashboard-admin.png) | |

> 화면은 로컬 실행 기준이며, `docs/tools/seed_demo_requests.py`로 만든 시연 의뢰가 들어 있는 상태입니다. 프론트엔드는 [Astra_Front](https://github.com/capstoneastra/Astra_Front) 저장소에 있습니다.

---

## 🧰 기술 스택

| 영역 | 기술 | 사용 목적 |
|---|---|---|
| 언어 / 프레임워크 | Java 21 (LTS), Spring Boot 4.1.2 | REST API 서버 |
| 빌드 | Gradle 9.8.2 (Wrapper) | 빌드·테스트 실행 |
| DB | PostgreSQL 16, Spring Data JPA, JDBC | 장비·의뢰·예약 데이터 저장과 조회 |
| 마이그레이션 | Flyway (V1~V27) | 스키마·초기 데이터 버전 관리 |
| 보안 | Spring Security 7, JWT (jjwt 0.13.0) | 로그인, 토큰 인증, 조직 기준 권한 |
| API 문서 | springdoc-openapi 3.2.0 (Swagger UI) | 프론트 연동용 API 문서 |
| AI | Google Gemini (기본) + Anthropic Claude (Java SDK 3.6.0, 대체) | 상담, 조건 추출, 추천 이유, 의뢰서 초안, 사양서 읽기, 프리셋 추천 |
| 실시간 | SSE (`SseEmitter`) | AI 상담 답변 스트리밍 |
| 파일 | 서버 디스크 저장 (`astra.storage.dir`) | 첨부파일·성적서 업로드 (20MB까지) |
| 테스트 | JUnit 5, Testcontainers (PostgreSQL 16) | 실제 DB로 통합 테스트 |
| 인프라 | Docker, Docker Compose | 로컬 DB, 시연 서버 배포 구성 |
| CI | GitHub Actions | PR·`main` 푸시마다 빌드 + 테스트 |

---

## ✨ 주요 기능

### 🔍 장비 통합 검색·상세·비교

장비 이름, 시험유형, 지역, 기관, 가용 상태, 장비 유형, 외부 이용 가능 여부로 검색합니다. **"진동시험 15kg 20~2000Hz"처럼 문장으로 검색하면** 시험유형·질량·주파수를 해석해 조건으로 바꿉니다. 상세에서는 사양(REAL 먼저), 보유 기관, 이용 조건·요금, 가동률, 정보 갱신일을 보여 주고, 후보 장비를 나란히 비교하거나 유사·중복 장비를 찾을 수 있습니다.

### 💬 AI 상담과 시험 조건 정리

AI와 대화하면 시험 목적과 조건을 뽑아 `CONFIRMED / UNCONFIRMED / MISSING`으로 정리하고, 빠진 조건은 다시 묻습니다. 답변은 SSE로 실시간 전달되고, 상담 중에 DB에 있는 장비 후보를 함께 소개합니다(`suggestedEquipmentIds`). 이전 상담 목록을 보고 이어서 대화하거나 지울 수 있습니다.

### 🎯 규칙 기반 장비 매칭

정리된 조건을 `test_condition_rules`의 규칙(범위 포함, 최대값 이하 등)으로 장비 사양과 대조합니다. 장비마다 조건별 `MET / NOT_MET / UNKNOWN`과 근거(요구값 vs 장비값)를 남기고, AI는 추천 이유 문장만 씁니다. 결과에는 항상 "최종 시험 가능 여부는 기관 검토로 확정" 안내가 붙습니다.

### 📋 시험 조건 프리셋

처음 의뢰하는 사람도 조건을 고를 수 있도록 20개 시험유형마다 대표 조건 묶음(참고 규격 포함)을 둡니다. AI는 의뢰 내용을 보고 **이 목록 안에서만** 추천하고, 고르면 조건이 채워집니다. 시료마다 다른 값(질량·크기)은 프리셋에 넣지 않습니다.

### 📝 AI 의뢰서 초안과 자동 추진

상담 내용으로 의뢰서 초안(DRAFT)을 만들고, 사용자가 고친 뒤 직접 제출합니다. 버튼 하나로 **조건 분석 → 장비 검색 → 적합성 비교 → 의뢰서 초안**까지 단계별로 진행하는 자동 추진도 있습니다. 어느 경우든 제출은 사용자가 확인한 뒤에만 합니다.

### 🔄 의뢰 워크플로우와 기관 검토

의뢰 작성·제출 → 기관 검토 → 보완·추가 정보 요청 → 재제출 → 검토 통과·반려까지 상태머신으로 관리합니다. 제출본마다 이력이 남고 이전 제출본과의 차이(diff)를 볼 수 있으며, 기관은 예상 이용료를 직접 적습니다.

### 📅 예약과 시험 결과

검토를 통과하면 일정 제안·대안 제안·확정을 주고받고, 장비별 달력에서 확정·협의 중 일정을 봅니다. 시험이 끝나면 기관이 결과 요약·성적서 번호·성적서 파일을 등록하고, 의뢰자가 내려받습니다.

### 🏭 장비 등록과 사양서 AI 읽기

장비 보유 조직은 장비를 등록·수정하고 사양·시험유형·가용 상태를 관리합니다. **장비 사양서(PDF·한글·워드)를 올리면 AI가 읽어 등록 칸을 채워 주고**, 사람이 확인한 뒤 저장합니다. 모든 변경은 이력으로 남고, 90일 넘게 갱신하지 않은 장비는 알림을 보냅니다.

### 📊 역할별 대시보드와 알림

기업·기관·대학은 진행 중인 의뢰, 내 차례인 일, 다가오는 시험을, 관리자는 의뢰 분포·장비 정보 검증률·승인 대기를 한 화면에서 봅니다. 의뢰 상태가 바뀌면 상대방에게 알림이 갑니다.

### 🔐 회원·권한·관리자

이메일 인증 가입, 관리자 승인, JWT 로그인, 이메일(아이디) 찾기·비밀번호 재설정을 제공합니다. 관리자는 회원 승인·거절·정지, 조직 등록·승인, 장비 이관을 할 수 있습니다.

### 🧪 가상 시뮬레이션 (시연용)

장비 사양과 시험 조건으로 결과를 미리 가늠해 보는 시연용 시뮬레이션입니다(계산형 9종·규칙형 4종). 결과마다 DEMO 경고를 붙여 실제 장비 성능처럼 보이지 않게 합니다.

---

## 🏗️ 시스템 아키텍처

```mermaid
flowchart TD
    U[사용자 브라우저] --> F[React SPA · Astra_Front<br/>TanStack Query · Axios]
    F -->|HTTPS / JSON · SSE<br/>/api/v1 · JWT| S[Spring Boot REST API<br/>Controller → Service → Repository]
    S --> D[(PostgreSQL 16<br/>Flyway V1~V27)]
    S --> L{LLM 호출<br/>마감 시간·동시 호출 제한}
    L -->|기본| G[Google Gemini<br/>과부하 시 다음 모델로]
    L -.->|Gemini 모두 실패 시| C[Anthropic Claude]
    S --> FS[(서버 디스크<br/>첨부파일·성적서)]
    S --> M[SMTP<br/>가입·계정 찾기 인증 메일]
    J[스케줄 작업<br/>90일 갱신 알림 · 시연 예약 · 만료 기록 정리] --> S
```

브라우저는 DB와 AI에 직접 접근하지 않습니다. Spring Boot가 HTTP 계약과 도메인 규칙의 진입점이며, **조건-사양 판정은 코드(규칙)가, 문장 이해와 설명은 AI가** 맡습니다. AI 호출은 DB 트랜잭션 밖에서 하고, 메시지마다 전체 마감 시간(25초)을 두어 AI가 느려도 서버 전체가 멈추지 않게 했습니다.

---

## 🔄 핵심 흐름과 의뢰 상태

### 핵심 흐름

```mermaid
flowchart LR
    subgraph COMPANY["의뢰자 (기업·기관·대학)"]
        A["AI 상담<br/>시험 목적·조건 입력"] --> B["조건 정리<br/>확인 / 미확인 / 누락 구분"]
        B --> C["장비 매칭·비교<br/>조건별 충족 여부와 근거"]
        C --> D["의뢰서 초안<br/>AI 작성 → 사용자 수정·승인"]
        D --> E["의뢰 제출"]
        G["정보 보완<br/>재제출"]
    end
    subgraph INSTITUTION["장비 보유 조직 (기업·기관·대학)"]
        F["기술 검토"]
        H["일정 협의·예약 확정"]
        R["시험 수행<br/>결과·성적서 등록"]
    end
    E --> F
    F -- "보완·추가 정보 요청" --> G
    G --> F
    F -- "검토 통과" --> H
    H --> R
    R -- "결과·성적서 전달" --> COMPANY
```

### 의뢰 상태 흐름

```mermaid
stateDiagram-v2
    direction LR
    [*] --> DRAFT
    DRAFT --> SUBMITTED : 제출 (의뢰자)
    SUBMITTED --> UNDER_REVIEW : 검토 시작 (보유 조직)
    UNDER_REVIEW --> SUPPLEMENT_REQUESTED : 보완 요청 (보유 조직)
    SUPPLEMENT_REQUESTED --> RESUBMITTED : 보완 제출 (의뢰자)
    RESUBMITTED --> UNDER_REVIEW : 검토 시작 (보유 조직)
    UNDER_REVIEW --> SCHEDULING : 검토 통과 (보유 조직)
    UNDER_REVIEW --> REJECTED : 반려 (보유 조직)
    SCHEDULING --> CONFIRMED : 예약 확정 (보유 조직)
    CONFIRMED --> COMPLETED : 결과·성적서 등록 후 완료 (보유 조직)
    REJECTED --> [*]
    COMPLETED --> [*]
```

- `DRAFT`부터 `SCHEDULING`까지는 의뢰자가 언제든 취소(`CANCELED`)할 수 있습니다.
- 의뢰자·보유 조직은 조직 유형이 아니라 **그 의뢰에서의 입장**입니다 (기업이 보유 조직, 대학이 의뢰자일 수도 있음).
- 상태 변경은 모두 **상태 갱신 + 이력 저장 + 상대방 알림을 한 트랜잭션**으로 처리합니다.
- 제출할 때 실사용자·회계 담당자(이름 + 연락처)와 이용 희망 기간이 있어야 합니다. 검토 중에 보유 조직이 **추가 정보 요청**(`kind=ADDITIONAL_INFO`)으로 책임자명·성적서 종류·시료 처리·청구 방법을 한 번 더 받고, **예상 이용료**는 보유 조직이 직접 적습니다.
- 일정이 확정(`CONFIRMED`)된 뒤 보유 조직이 시험 결과(요약, 성적서 번호, 링크)를 등록해야 `COMPLETED`로 넘길 수 있습니다. 성적서 파일(pdf 등, 20MB까지)도 올릴 수 있고, 의뢰자가 내려받습니다.

---

## 🧭 설계 원칙

| 원칙 | 구현 방식 |
|---|---|
| **AI는 돕고, 판단은 기관이 한다** | 매칭 결과에는 항상 "최종 시험 가능 여부는 기관 검토로 확정" 안내. AI 의뢰서는 초안(DRAFT)까지만 만들고 자동 제출하지 않음 |
| **매칭은 규칙으로, 설명은 AI로** | 조건-사양 비교는 `test_condition_rules`의 규칙으로 코드가 판정. LLM은 문장에서 조건을 뽑고 추천 이유를 설명하는 데만 사용. 그래서 결과가 매번 같고 근거를 보여줄 수 있음 |
| **모르는 건 모른다고 표시한다** | 조건마다 `CONFIRMED / UNCONFIRMED / MISSING`, 매칭 결과마다 `MET / NOT_MET / UNKNOWN` |
| **누가 무엇을 바꿨는지 남긴다** | 의뢰의 현재 상태(`test_requests`)와 제출본 이력(`test_request_revisions`)을 분리하고, 상태 변경은 모두 `request_status_history`에 기록 |
| **장비 정보의 주인은 보유 조직이다** | 초기 데이터는 "보유 조직 미확인"으로 표시. 이후 등록·갱신은 그 장비를 가진 조직의 구성원이 직접 하고, 확인하면 `INSTITUTION_VERIFIED` |
| **시연 데이터는 시연 데이터라고 말한다** | 가상 사양은 `source_type = MOCK`, 가상 시뮬레이션은 결과마다 DEMO 경고. 실제 장비 성능처럼 표시하지 않음 |
| **중요한 규칙은 DB가 지킨다** | 같은 장비의 확정 예약 시간 겹침 금지, 의뢰당 확정 예약 1개, 의뢰당 답변 대기 보완 요청 1개를 DB 제약조건으로 강제 (동시에 요청해도 하나만 성공) |

---

## 👥 팀과 담당

### 백엔드 담당자

| 역할 | 담당자 | 맡는 것 |
|---|---|---|
| **BE-A** · 플랫폼 기반 | **윤준수** | 프로젝트 셋업, 공통 모듈(`global/`), 로그인·권한, 장비 데이터, 관리자, 대시보드, 시험 조건 프리셋 |
| **BE-B** · 의뢰 워크플로우 | **허영재** | 시험 의뢰·상태 관리, 기관 검토·보완, 예약, 알림, 가상 시뮬레이션 |
| **BE-C** · AI | **주현욱** | LLM 연동, AI 상담, 조건 분석, 매칭, 의뢰서 초안, 자동 추진, 사양서 AI 읽기 |

### 프론트엔드 담당자

프론트엔드는 **윤준수**, **주현욱**, **이연지**, **김홍인**이 맡고 [별도 저장소(Astra_Front)](https://github.com/capstoneastra/Astra_Front)에서 개발합니다. 백엔드 API는 Swagger UI와 [`docs/api-spec.md`](docs/api-spec.md)를 기준으로 연동합니다.

### 기능별 담당

| # | 기능 | 패키지 | 담당 |
|---|---|---|---|
| 1 | 장비 통합 검색 | `equipment` | BE-A |
| 2 | 장비 상세 정보 (사양, 보유기관, 이용조건, 가동률, 정보 갱신일) | `equipment` | BE-A |
| 3 | 시험항목·자연어 검색 | `testtype`, `equipment` | BE-A |
| 4 | 시험 정보 안내 (가능 기관, 예상 비용, 소요기간) | `testtype` | BE-A |
| 5 | AI 챗봇 상담 | `chat`, `llm` | BE-C |
| 6 | AI 시험조건 분석 (누락 정보 확인) | `requirement` | BE-C |
| 7 | AI 장비 매칭·비교 | `matching` | BE-C |
| 8 | AI 시험 의뢰서 초안 (생성은 `llm`, 저장은 `TestRequestService.createDraft`) | `llm`, `request` | BE-C (생성), BE-B (저장) |
| 9 | 온라인 시험 의뢰 | `request` | BE-B |
| 10 | 기관 검토·정보 보완 | `review` | BE-B |
| 11 | 시험 예약 검토·확정 | `reservation` | BE-B |
| 12 | 중복 장비 조회 | `equipment` | BE-A |
| 13 | AI 자동 추진 | `aipipeline` | BE-C |
| 14 | 메인 대시보드 | `dashboard`, `notification` | BE-A, BE-B |
| 15 | 가상 시뮬레이션 (시연용) | `simulation` | BE-B |
| 16 | 시험 조건 프리셋 (AI 추천 포함) | `testtype`, `requirement`, `llm` | BE-A |
| 17 | 장비 사양서 AI 읽기 | `llm` | BE-C |
| - | 회원가입·로그인·권한·계정 찾기, 관리자 승인, 기관 장비 관리 | `auth`, `user`, `organization`, `admin`, `equipment` | BE-A |

API 상세 명세와 우선순위(P0 시연 필수 / P1 / P2)는 [`docs/api-spec.md`](docs/api-spec.md), 담당자별 할 일은 [`docs/team-guide.md`](docs/team-guide.md) 5번에 있습니다.

---

## 🗃️ ERD

테이블 35개. 아래 그림은 [`docs/design/schema.sql`](docs/design/schema.sql)에서 자동 생성했습니다. 도메인별 상세는 펼쳐서 보세요 (`created_at`, `updated_at` 컬럼은 생략).

<!-- ERD:START (python docs/design/tools/schema_to_mermaid.py 출력으로 교체) -->
#### 전체 관계도

```mermaid
erDiagram
    organizations |o--o{ users : ""
    users ||--o{ refresh_tokens : ""
    users |o--o{ password_resets : ""
    test_types ||--o{ test_condition_rules : ""
    spec_definitions |o--o{ test_condition_rules : ""
    test_condition_rules ||--o{ condition_aliases : ""
    test_types ||--o{ test_condition_presets : ""
    test_condition_presets ||--o{ test_condition_preset_values : ""
    test_condition_rules ||--o{ test_condition_preset_values : ""
    organizations ||--o{ equipment : ""
    users |o--o{ equipment : ""
    equipment ||--o{ equipment_specs : ""
    spec_definitions ||--o{ equipment_specs : ""
    equipment ||--o{ equipment_change_logs : ""
    users ||--o{ equipment_change_logs : ""
    equipment ||--o{ equipment_test_types : ""
    test_types ||--o{ equipment_test_types : ""
    equipment ||--o{ equipment_downtimes : ""
    users ||--o{ equipment_downtimes : ""
    users ||--o{ chat_sessions : ""
    chat_sessions ||--o{ chat_messages : ""
    users ||--o{ test_requirements : ""
    chat_sessions |o--o{ test_requirements : ""
    test_types |o--o{ test_requirements : ""
    test_requirements ||--o{ requirement_conditions : ""
    test_requirements ||--o{ match_runs : ""
    users |o--o{ match_runs : ""
    match_runs ||--o{ match_results : ""
    equipment ||--o{ match_results : ""
    match_results ||--o{ match_condition_checks : ""
    users ||--o{ test_requests : ""
    organizations |o--o{ test_requests : ""
    equipment ||--o{ test_requests : ""
    test_requirements |o--o{ test_requests : ""
    match_results |o--o{ test_requests : ""
    test_requests ||--o{ test_request_revisions : ""
    users ||--o{ test_request_revisions : ""
    test_requests ||--o{ request_status_history : ""
    users ||--o{ request_status_history : ""
    test_requests ||--o{ supplement_requests : ""
    users ||--o{ supplement_requests : ""
    test_requests ||--o{ attachments : ""
    users ||--o{ attachments : ""
    test_requests ||--o{ reservations : ""
    equipment ||--o{ reservations : ""
    users ||--o{ reservations : ""
    users ||--o{ ai_pipeline_runs : ""
    chat_sessions |o--o{ ai_pipeline_runs : ""
    test_requirements |o--o{ ai_pipeline_runs : ""
    match_runs |o--o{ ai_pipeline_runs : ""
    test_requests |o--o{ ai_pipeline_runs : ""
    equipment ||--o{ simulation_presets : ""
    simulation_models ||--o{ simulation_presets : ""
    simulation_presets |o--o{ simulation_runs : ""
    equipment ||--o{ simulation_runs : ""
    users |o--o{ simulation_runs : ""
    test_requirements |o--o{ simulation_runs : ""
    simulation_models ||--o{ simulation_runs : ""
    users ||--o{ notifications : ""
    test_requests |o--o{ notifications : ""
    test_requests ||--o{ test_results : ""
    users ||--o{ test_results : ""
```

<details>
<summary><b>사용자 · 조직</b> (6개 테이블)</summary>

```mermaid
erDiagram
    organizations {
        bigint id PK
        varchar org_type "COMPANY / INSTITUTION / UNIVERSITY / ADMIN"
        varchar name
        varchar parent_name
        varchar business_reg_no
        varchar region
        varchar address
        varchar phone
        varchar email
        varchar homepage_url
        boolean has_secure_facility
        varchar security_note
        boolean is_verified
    }
    users {
        bigint id PK
        bigint organization_id FK
        varchar email UK
        varchar password_hash
        varchar name
        varchar phone
        varchar researcher_no
        varchar role "COMPANY_USER / INSTITUTION_MANAGER / ADMIN"
        varchar status "ACTIVE / PENDING / REJECTED / SUSPENDED"
        bigint approved_by FK
        timestamptz approved_at
        varchar reject_reason
        timestamptz last_login_at
        bigint version
    }
    refresh_tokens {
        bigint id PK
        bigint user_id FK
        varchar token_hash UK
        timestamptz expires_at
        timestamptz revoked_at
    }
    email_verifications {
        bigint id PK
        varchar email
        varchar code_hash
        timestamptz code_expires_at
        int attempt_count
        timestamptz verified_at
        varchar token_hash UK
        timestamptz token_expires_at
        timestamptz used_at
    }
    password_resets {
        bigint id PK
        varchar email
        bigint user_id FK
        varchar code_hash
        timestamptz code_expires_at
        int attempt_count
        timestamptz verified_at
        varchar token_hash UK
        timestamptz token_expires_at
        timestamptz used_at
    }
    notifications {
        bigint id PK
        bigint user_id FK
        varchar type
        varchar title
        varchar body
        varchar link_path
        bigint related_request_id FK
        timestamptz read_at
    }
    test_requests {
        bigint id PK
    }
    organizations |o--o{ users : "organization_id"
    users |o--o{ users : "approved_by"
    users ||--o{ refresh_tokens : "user_id"
    users |o--o{ password_resets : "user_id"
    users ||--o{ notifications : "user_id"
    test_requests |o--o{ notifications : "related_request_id"
```

</details>

<details>
<summary><b>장비 · 시험유형</b> (11개 테이블)</summary>

```mermaid
erDiagram
    equipment {
        bigint id PK
        varchar external_id UK
        bigint institution_id FK
        varchar name
        varchar model
        varchar manufacturer
        varchar category
        varchar equipment_type "MEASUREMENT / MANUFACTURING / TEST / SOFTWARE / SUPPORT"
        varchar region
        text description
        varchar image_url
        varchar access_scope "EXTERNAL_ALLOWED / INTERNAL_ONLY / UNKNOWN"
        varchar fee_text
        int fee_amount
        varchar fee_unit "HOUR / DAY / CASE / SAMPLE / NEGOTIABLE"
        boolean fee_vat_included
        varchar duration_text
        numeric utilization_rate
        varchar availability "AVAILABLE / BUSY / MAINTENANCE / UNAVAILABLE / UNKNOWN"
        timestamptz availability_updated_at
        bigint availability_updated_by FK
        varchar availability_note
        timestamptz availability_reminded_at
        int lead_time_days
        varchar operation_mode "INSTITUTION_OPERATED / SUPERVISED_SELF_SERVICE / SELF_SERVICE / UNKNOWN"
        varchar source_type "WEB / PDF / INSTITUTION / MANUAL"
        varchar source_url
        varchar source_file
        int source_page
        varchar verification_status "NEEDS_MANUAL_REVIEW / LISTING_CONFIRMED / INSTITUTION_VERIFIED"
        varchar spec_verification_status "NOT_VERIFIED / UNVERIFIED / VERIFIED"
        varchar aerospace_relevance
        boolean is_mock
        varchar simulation_capability "CALCULATED_DEMO / RULE_BASED_DEMO / VISUALIZATION_DEMO / WORKFLOW_DEMO"
        timestamptz info_updated_at
        boolean is_active
        bigint created_by FK
        bigint updated_by FK
    }
    equipment_specs {
        bigint id PK
        bigint equipment_id FK
        varchar spec_key FK
        varchar label
        numeric value_num
        numeric min_num
        numeric max_num
        varchar value_text
        varchar unit FK
        varchar original_unit
        varchar source_type "REAL / MOCK"
        varchar verification_status
        varchar usage_scope "GENERAL / DEMO_ONLY"
    }
    equipment_change_logs {
        bigint id PK
        bigint equipment_id FK
        bigint changed_by FK
        varchar action "CREATE / UPDATE / SPECS_UPDATE / TEST_TYPES_UPDATE / CONFIRM / DEACTIVATE / TRANSFER"
        jsonb changes
    }
    test_types {
        varchar code PK
        varchar name_ko
        text description
        text_array keywords
        int display_order
    }
    equipment_test_types {
        bigint equipment_id PK, FK
        varchar test_type_code PK, FK
        int est_cost_min
        int est_cost_max
        int est_duration_days
        varchar note
        boolean is_accredited
        varchar accreditation_no
        date accreditation_valid_until
    }
    test_condition_rules {
        varchar test_type_code PK, FK
        varchar condition_key PK
        varchar label
        varchar value_type "NUMBER / RANGE / TEXT"
        varchar unit FK
        boolean is_required
        varchar spec_key FK
        varchar comparator "RANGE_WITHIN / MAX_LIMIT / MIN_LIMIT / NONE"
        int display_order
    }
    test_condition_presets {
        varchar test_type_code PK, FK
        varchar preset_code PK
        varchar name
        varchar description
        varchar standard_ref
        int display_order
    }
    test_condition_preset_values {
        varchar test_type_code PK, FK
        varchar preset_code PK, FK
        varchar condition_key PK, FK
        numeric value_num
        numeric min_num
        numeric max_num
        varchar value_text
    }
    spec_definitions {
        varchar spec_key PK
        varchar name_ko
        varchar base_unit
        varchar value_type "NUMBER / RANGE / TEXT"
    }
    condition_aliases {
        varchar test_type_code PK, FK
        varchar condition_key PK, FK
        varchar alias PK
    }
    equipment_downtimes {
        bigint id PK
        bigint equipment_id FK
        timestamptz start_at
        timestamptz end_at
        varchar reason
        bigint created_by FK
    }
    organizations {
        bigint id PK
    }
    users {
        bigint id PK
    }
    organizations ||--o{ equipment : "institution_id"
    users |o--o{ equipment : "availability_updated_by"
    users |o--o{ equipment : "created_by"
    users |o--o{ equipment : "updated_by"
    equipment ||--o{ equipment_specs : "equipment_id"
    spec_definitions ||--o{ equipment_specs : "spec_key"
    spec_definitions ||--o{ equipment_specs : "spec_key, unit"
    equipment ||--o{ equipment_change_logs : "equipment_id"
    users ||--o{ equipment_change_logs : "changed_by"
    equipment ||--o{ equipment_test_types : "equipment_id"
    test_types ||--o{ equipment_test_types : "test_type_code"
    test_types ||--o{ test_condition_rules : "test_type_code"
    spec_definitions |o--o{ test_condition_rules : "spec_key"
    spec_definitions |o--o{ test_condition_rules : "spec_key, unit"
    test_types ||--o{ test_condition_presets : "test_type_code"
    test_condition_presets ||--o{ test_condition_preset_values : "test_type_code, preset_code"
    test_condition_rules ||--o{ test_condition_preset_values : "test_type_code, condition_key"
    test_condition_rules ||--o{ condition_aliases : "test_type_code, condition_key"
    equipment ||--o{ equipment_downtimes : "equipment_id"
    users ||--o{ equipment_downtimes : "created_by"
```

</details>

<details>
<summary><b>AI 상담 · 시험조건 · 매칭 · 자동 추진</b> (8개 테이블)</summary>

```mermaid
erDiagram
    chat_sessions {
        bigint id PK
        bigint user_id FK
        varchar title
        varchar status "ACTIVE / CLOSED"
    }
    chat_messages {
        bigint id PK
        bigint session_id FK
        varchar role "USER / ASSISTANT / SYSTEM"
        text content
        jsonb metadata
    }
    test_requirements {
        bigint id PK
        bigint user_id FK
        bigint chat_session_id FK
        varchar test_type_code FK
        varchar title
        text purpose
        varchar sample_name
        int sample_quantity
        varchar status "DRAFT / CONFIRMED / ARCHIVED"
    }
    requirement_conditions {
        bigint id PK
        bigint requirement_id FK
        varchar condition_key
        varchar label
        numeric value_num
        numeric min_num
        numeric max_num
        varchar value_text
        varchar unit
        varchar status "CONFIRMED / UNCONFIRMED / MISSING"
        varchar source "USER / AI_EXTRACTED / INSTITUTION"
        numeric confidence
        varchar note
    }
    match_runs {
        bigint id PK
        bigint requirement_id FK
        varchar algorithm_version
        jsonb requirement_snapshot
        bigint created_by FK
    }
    match_results {
        bigint id PK
        bigint match_run_id FK
        bigint equipment_id FK
        int rank
        numeric score
        varchar verdict "SUITABLE / PARTIAL / UNSUITABLE / UNKNOWN"
        text reason
        boolean used_mock_data
    }
    match_condition_checks {
        bigint id PK
        bigint match_result_id FK
        varchar condition_key
        varchar label
        varchar required_text
        varchar equipment_text
        varchar result "MET / NOT_MET / UNKNOWN"
        varchar note
    }
    ai_pipeline_runs {
        bigint id PK
        bigint user_id FK
        bigint chat_session_id FK
        text input_text
        bigint requirement_id FK
        bigint match_run_id FK
        bigint draft_request_id FK
        varchar status "PENDING / RUNNING / WAITING_USER / SUCCEEDED / FAILED / CANCELED"
        varchar current_step "ANALYZE / SEARCH / MATCH / DRAFT / DONE"
        jsonb steps_log
        text error_message
        timestamptz started_at
        timestamptz finished_at
    }
    equipment {
        bigint id PK
    }
    test_requests {
        bigint id PK
    }
    test_types {
        varchar code PK
    }
    users {
        bigint id PK
    }
    users ||--o{ chat_sessions : "user_id"
    chat_sessions ||--o{ chat_messages : "session_id"
    users ||--o{ test_requirements : "user_id"
    chat_sessions |o--o{ test_requirements : "chat_session_id"
    test_types |o--o{ test_requirements : "test_type_code"
    test_requirements ||--o{ requirement_conditions : "requirement_id"
    test_requirements ||--o{ match_runs : "requirement_id"
    users |o--o{ match_runs : "created_by"
    match_runs ||--o{ match_results : "match_run_id"
    equipment ||--o{ match_results : "equipment_id"
    match_results ||--o{ match_condition_checks : "match_result_id"
    users ||--o{ ai_pipeline_runs : "user_id"
    chat_sessions |o--o{ ai_pipeline_runs : "chat_session_id"
    test_requirements |o--o{ ai_pipeline_runs : "requirement_id"
    match_runs |o--o{ ai_pipeline_runs : "match_run_id"
    test_requests |o--o{ ai_pipeline_runs : "draft_request_id"
```

</details>

<details>
<summary><b>시험 의뢰 · 검토 · 보완 · 예약 · 결과</b> (7개 테이블)</summary>

```mermaid
erDiagram
    test_requests {
        bigint id PK
        varchar request_no UK
        bigint requester_id FK
        bigint company_org_id FK
        bigint institution_id FK
        bigint equipment_id FK
        bigint requirement_id FK
        bigint match_result_id FK
        bigint assignee_id FK
        varchar title
        varchar status "DRAFT / SUBMITTED / UNDER_REVIEW / SUPPLEMENT_REQUESTED / RESUBMITTED / SCHEDULING / CONFIRMED / COMPLETED / REJECTED / CANCELED"
        int current_revision_no
        date desired_start_date
        date desired_end_date
        timestamptz submitted_at
        timestamptz closed_at
        bigint estimated_fee
        varchar estimated_fee_note
        timestamptz estimated_fee_updated_at
        int version
    }
    test_request_revisions {
        bigint id PK
        bigint request_id FK
        int revision_no
        jsonb content
        boolean is_ai_generated
        boolean is_submitted
        varchar change_summary
        bigint author_id FK
        timestamptz submitted_at
    }
    request_status_history {
        bigint id PK
        bigint request_id FK
        varchar from_status
        varchar to_status
        bigint changed_by FK
        varchar reason
    }
    supplement_requests {
        bigint id PK
        bigint request_id FK
        int based_revision_no
        bigint requested_by FK
        text message
        jsonb items
        date due_date
        varchar kind "SUPPLEMENT / ADDITIONAL_INFO"
        varchar status "OPEN / RESPONDED / CLOSED"
        int response_revision_no
        text response_message
        timestamptz responded_at
    }
    attachments {
        bigint id PK
        bigint request_id FK
        int revision_no
        varchar file_name
        varchar storage_key
        varchar mime_type
        bigint size_bytes
        bigint uploaded_by FK
        varchar category "GENERAL / RESULT_REPORT"
    }
    reservations {
        bigint id PK
        bigint request_id FK
        bigint equipment_id FK
        timestamptz start_at
        timestamptz end_at
        varchar status "PROPOSED / COUNTER_PROPOSED / CONFIRMED / CANCELED"
        bigint proposed_by FK
        bigint confirmed_by FK
        timestamptz confirmed_at
        varchar external_system
        varchar external_ref
        varchar note
        bigint version
    }
    test_results {
        bigint id PK
        bigint request_id FK, UK
        text summary
        varchar report_no
        varchar report_url
        bigint registered_by FK
        timestamptz registered_at
    }
    equipment {
        bigint id PK
    }
    match_results {
        bigint id PK
    }
    organizations {
        bigint id PK
    }
    test_requirements {
        bigint id PK
    }
    users {
        bigint id PK
    }
    users ||--o{ test_requests : "requester_id"
    organizations |o--o{ test_requests : "company_org_id"
    organizations ||--o{ test_requests : "institution_id"
    equipment ||--o{ test_requests : "equipment_id"
    test_requirements |o--o{ test_requests : "requirement_id"
    match_results |o--o{ test_requests : "match_result_id"
    users |o--o{ test_requests : "assignee_id"
    test_requests ||--o{ test_request_revisions : "request_id"
    users ||--o{ test_request_revisions : "author_id"
    test_requests ||--o{ request_status_history : "request_id"
    users ||--o{ request_status_history : "changed_by"
    test_requests ||--o{ supplement_requests : "request_id"
    users ||--o{ supplement_requests : "requested_by"
    test_requests ||--o{ attachments : "request_id"
    users ||--o{ attachments : "uploaded_by"
    test_requests ||--o{ reservations : "request_id"
    equipment ||--o{ reservations : "equipment_id"
    users ||--o{ reservations : "proposed_by"
    users |o--o{ reservations : "confirmed_by"
    test_requests ||--o{ test_results : "request_id"
    users ||--o{ test_results : "registered_by"
```

</details>

<details>
<summary><b>가상 시뮬레이션</b> (3개 테이블)</summary>

```mermaid
erDiagram
    simulation_models {
        varchar model_type PK
        text description
        text_array required_input_fields
        text limitation
        varchar capability "CALCULATED_DEMO / RULE_BASED_DEMO / VISUALIZATION_DEMO / WORKFLOW_DEMO"
        varchar model_version
        boolean is_implemented
    }
    simulation_presets {
        varchar preset_id PK
        bigint equipment_id FK
        varchar model_type FK
        varchar simulation_type
        jsonb input_parameters
        jsonb specs_snapshot
        jsonb assumptions
        boolean is_mock
    }
    simulation_runs {
        bigint id PK
        varchar preset_id FK
        bigint equipment_id FK
        bigint user_id FK
        bigint requirement_id FK
        varchar model_type FK
        varchar model_version
        jsonb input_parameters
        jsonb output
        varchar status "NOT_EXECUTED / RUNNING / SUCCEEDED / FAILED"
        boolean is_mock
        text warning
    }
    equipment {
        bigint id PK
    }
    test_requirements {
        bigint id PK
    }
    users {
        bigint id PK
    }
    equipment ||--o{ simulation_presets : "equipment_id"
    simulation_models ||--o{ simulation_presets : "model_type"
    simulation_presets |o--o{ simulation_runs : "preset_id"
    equipment ||--o{ simulation_runs : "equipment_id"
    users |o--o{ simulation_runs : "user_id"
    test_requirements |o--o{ simulation_runs : "requirement_id"
    simulation_models ||--o{ simulation_runs : "model_type"
```

</details>
<!-- ERD:END -->

- 전체 컬럼·제약조건의 기준은 [`docs/design/schema.sql`](docs/design/schema.sql)입니다.
- dbdiagram.io용 ERD: [`docs/design/erd.dbml`](docs/design/erd.dbml)
- 스키마를 바꾸면 `python docs/design/tools/schema_to_mermaid.py`(필요 패키지 `pglast`)로 위 그림을 다시 만듭니다.

---

## 🗂️ 프로젝트 구조

```text
Astra_Back/
├─ src/main/java/kr/astra/
│  ├─ global/          # 공통: 응답 형식, 에러 코드, 예외 처리, 보안·Swagger 설정, 메일, 파일 저장   ← BE-A (모두 사용)
│  ├─ auth/ user/ organization/ admin/      # 가입·로그인·계정 찾기, 회원·조직, 관리자         ← BE-A
│  ├─ equipment/ testtype/ dashboard/       # 장비, 시험유형·프리셋, 대시보드                 ← BE-A
│  ├─ request/ review/ reservation/         # 의뢰 상태머신, 기관 검토·보완, 예약              ← BE-B
│  ├─ notification/ simulation/             # 알림, 가상 시뮬레이션                            ← BE-B
│  └─ chat/ requirement/ matching/ aipipeline/ llm/   # AI 상담, 조건 분석, 매칭, 자동 추진, LLM   ← BE-C
├─ src/main/resources/
│  ├─ db/migration/    # Flyway V1~V27
│  ├─ prompts/         # AI 프롬프트 (상담, 조건 추출, 프리셋 추천, 사양서 읽기 등)
│  └─ application*.yml # 기본·운영 설정
├─ src/test/java/      # 통합·단위 테스트 (Testcontainers)
├─ docs/               # API 명세, 설계(schema·ERD), 시연 시나리오, 작업 기록, 화면 캡처
│  ├─ design/          # schema.sql, erd.dbml, 데이터 사전, ERD·시드 생성 도구
│  └─ tools/           # 시연 의뢰 생성 스크립트, DB 점검 SQL
├─ compose.yaml        # 로컬 개발용 PostgreSQL
├─ compose.prod.yaml   # 시연 서버용 DB + 앱
├─ Dockerfile
└─ build.gradle
```

- 각 도메인은 `controller / service / repository / entity / dto`로 나뉩니다. 각 패키지의 `package-info.java`에 담당자와 역할이 적혀 있습니다.
- `*/entity/`에는 DB의 CHECK 제약과 값이 1:1로 맞는 enum이 들어 있습니다(상태 전이표 `RequestAction` 포함 34개). 새로 만들지 말고 이걸 씁니다.
- 담당자끼리 주고받는 내부 인터페이스:

| 인터페이스 | 구현 | 사용 |
|---|---|---|
| `equipment.service.EquipmentQueryService` | BE-A | BE-C (매칭) |
| `requirement.service.RequirementService` | BE-C | BE-B (의뢰서) |
| `request.service.TestRequestService` | BE-B | BE-C (AI 초안·자동 추진) |
| `notification.service.NotificationService` | BE-B | 전원 |
| `global.security.CurrentUser` | BE-A (JWT 필터에서 생성) | 전원 |
| `global.security.AccessGuard` | BE-A (권한 체크 유틸) | 전원 |

<details>
<summary>권한 체크 예시</summary>

ADMIN은 모두 통과하고, 실패하면 `403 FORBIDDEN`입니다.

```java
@GetMapping("/test-requests/{id}")
public ApiResponse<RequestDetail> detail(@AuthenticationPrincipal CurrentUser user, @PathVariable Long id) {
    TestRequest r = ...;
    AccessGuard.requireOwnerOrInstitution(user, r.getRequesterId(), r.getInstitutionId()); // 의뢰자 또는 장비 보유 조직 구성원
    ...
}
// AccessGuard.requireInstitution(user, equipment.getInstitutionId())  장비 보유 조직 구성원만 (기업·기관·대학, 역할 무관)
// AccessGuard.requireOwner(user, session.getUserId())                 본인 데이터만
// @PreAuthorize("hasRole('INSTITUTION_MANAGER')")                     역할만 확인 (ADMIN 자동 통과)
```

</details>

---

## 🚀 실행하기

**준비물**: JDK 21, Docker Desktop (켜져 있어야 함)

```bash
git clone https://github.com/capstoneastra/Astra_Back.git
cd Astra_Back
cp .env.example .env        # 필요한 값 채우기 (DB 는 기본값 그대로 두면 됨)
./gradlew bootRun           # Windows: gradlew.bat bootRun
```

- `bootRun`을 하면 `compose.yaml`의 PostgreSQL 16이 자동으로 뜨고, Flyway가 `src/main/resources/db/migration`의 **V1~V27**을 순서대로 적용합니다. V1 테이블, V2 초기 데이터, V3·V18 시연 계정, V4 가입 이메일 인증, V8 가상 조직·시연 장비 268대, V15·V16 시험 결과·성적서, V19 비밀번호 재설정, V22 시험유형 20종, V25~V27 시험 조건 프리셋 등 기능이 추가될 때마다 새 파일로 쌓았습니다.
- Swagger UI: http://localhost:8080/swagger-ui.html · 헬스체크: http://localhost:8080/actuator/health
- IntelliJ: **Project SDK와 Gradle JVM을 모두 21**로 맞춘 뒤 `AstraApplication`을 실행합니다.
- DB를 처음부터 다시 만들려면: `docker compose down -v` 후 다시 실행합니다.

### 환경 변수 (`.env`)

| 변수 | 기본값 | 설명 |
|---|---|---|
| `DB_URL` · `DB_USERNAME` · `DB_PASSWORD` | 로컬 compose 값 | 로컬은 그대로 두면 됨 |
| `JWT_SECRET` | (빈 값) | 비어 있으면 임시 키로 실행되어 재시작 시 로그인이 풀림. 32자 이상 아무 문자열 권장 |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173` | 브라우저에서 이 서버를 부를 수 있는 프론트 주소. 쉼표로 추가, `http://localhost:*` 패턴 가능 |
| `GEMINI_API_KEY` | (빈 값) | AI 기능을 쓰려면 필요 (기본 공급자) |
| `GEMINI_MODEL` · `GEMINI_MODELS` | `gemini-3.8-flash` · (빈 값) | `GEMINI_MODELS`에 쉼표로 순서를 적으면 과부하·한도 초과 시 다음 모델로 넘김 |
| `ANTHROPIC_API_KEY` | (빈 값) | 있으면 Gemini가 모두 막혔을 때 Claude로 마지막 시도 |
| `AI_PROVIDER` | `gemini` | `anthropic`이면 Claude만 사용 |
| `MAIL_HOST` 외 `MAIL_*` | (빈 값) | 비어 있으면 메일을 보내지 않고 **서버 로그에 인증 코드** 출력. `MAIL_LOG_CODE=true`면 메일을 보낸 뒤 로그에도 코드를 남김 (시연 날 비상용) |
| `ASTRA_RULES_STRICT` | `true` | 회의 결정 필수 검사 3가지. 프론트가 새 필수 칸을 만들기 전에 연동한다면 잠시 `false` |
| `ASTRA_DEMO_RESERVATIONS` | `true` | 서버가 뜰 때와 매일 0시 10분에 `lab1@astra.kr` 조직 장비에 오늘부터 14일 안의 시연 예약을 자동으로 맞춤. 실제 운영이면 `false` |
| `APP_PORT` · `SWAGGER_ENABLED` | `8080` · `true` | 시연 서버(`compose.prod.yaml`)용. Swagger를 외부에 공개하지 않으려면 `false` |

> `.env`에서 true/false 값(`SWAGGER_ENABLED`, `MAIL_LOG_CODE`)은 빈 값으로 두지 마세요. 빈 값이면 서버가 뜨지 않습니다.
> 첨부파일·성적서는 서버 디스크 `astra.storage.dir`(기본 `./data/uploads`, git 제외)에 저장합니다.

### 🐳 시연 서버 실행 (Docker)

시연 서버(VM)나 다른 PC에서 DB와 앱을 한 번에 띄울 때 씁니다. 로컬 개발은 위의 `./gradlew bootRun`을 그대로 씁니다.

```bash
cp .env.example .env      # DB_PASSWORD, JWT_SECRET(32자 이상) 꼭 채우기. MAIL_*, CORS_ALLOWED_ORIGINS, GEMINI_API_KEY 는 필요에 따라
docker compose -f compose.prod.yaml up -d --build     # 처음 또는 코드가 바뀌었을 때
docker compose -f compose.prod.yaml logs -f app       # 앱 로그
docker compose -f compose.prod.yaml down              # 중지 (DB 데이터 유지, 지우려면 -v)
```

- `Dockerfile`: JDK 21로 jar를 만들고 JRE 21 이미지에서 root가 아닌 사용자로 실행합니다. 테스트는 CI가 맡아서 이미지 빌드 때는 건너뜁니다.
- `compose.prod.yaml`: PostgreSQL 16(포트를 밖으로 열지 않음) + 앱(`prod` 프로필, 헬스체크). `DB_PASSWORD`·`JWT_SECRET`이 없으면 실행되지 않습니다. 업로드 파일은 `astra-prod-uploads` 볼륨에 저장해 재배포해도 남습니다.
- 운영 설정(`application-prod.yml`): 헬스체크 세부 정보 숨김, 인증 코드 로그 기본 끔, Swagger는 기본으로 켜 둠.
- 시연 순서와 점검표: [`docs/demo-scenario.md`](docs/demo-scenario.md)

### 🔑 시연 계정

`/auth/**`(로그아웃 제외), Swagger, 헬스체크 외에는 모두 로그인이 필요합니다. 시연 계정 비밀번호는 모두 **`1234`** 입니다 (V18에서 이메일 `@astra.kr`·비밀번호 변경, 시연 전용 계정이라 공개해도 되는 값). 실제 운영 계정에는 쓰지 마세요.

| 이메일 | 역할 | 소속 | 상태 |
|---|---|---|---|
| `admin@astra.kr` | ADMIN | ASTRA 플랫폼 운영 | ACTIVE |
| `company@astra.kr` | COMPANY_USER | 가상 A기업 (장비 없이 의뢰만 하는 기업) | ACTIVE |
| `company2@astra.kr` | COMPANY_USER | 미르항공정밀 (장비 44대 보유 기업) | ACTIVE |
| `lab1@astra.kr` | INSTITUTION_MANAGER | 미리내우주환경시험센터 (기관, 장비 13대, 시연 진동시험기 ASTRA-CAND-0048 보유) | ACTIVE |
| `lab2@astra.kr` | INSTITUTION_MANAGER | 다온신뢰성시험센터 (기관) | ACTIVE |
| `univ@astra.kr` | INSTITUTION_MANAGER | 늘해랑대학교 항공우주공동기기원 (대학, 장비 55대) | ACTIVE |
| `pending@astra.kr` | INSTITUTION_MANAGER | 가람재료시험연구원 (기관) | PENDING (로그인 시 403, 승인 시연용) |

- 조직 이름은 모두 가상입니다. `company`와 `company2`·`univ`로 기업 ↔ 대학 ↔ 기관 사이의 의뢰를 시연할 수 있습니다.
- 프론트 로그인 화면의 **체험 계정 바로 로그인** 버튼(기관·기업·관리자)은 각각 `lab1`·`company`·`admin` 계정으로 로그인합니다.
- Swagger에서 호출하기: `POST /api/v1/auth/login`으로 로그인 → 응답의 `accessToken`을 복사 → 오른쪽 위 **Authorize**에 붙여넣기.

### 🔗 프론트 연동·시연 데이터

- 연동 방법과 프론트가 맞춰야 할 점: [`docs/frontend-integration.md`](docs/frontend-integration.md)
- 새 DB로 서버를 띄운 뒤 `python docs/tools/seed_demo_requests.py`를 한 번 실행하면 여러 상태의 시연 의뢰가 실제 API로 만들어집니다 (80단계가 모두 성공하면 백엔드 전체 흐름 점검도 됨).
- 브라우저 콘솔에 "blocked by CORS policy"가 뜨면 `CORS_ALLOWED_ORIGINS`를 확인하세요.

---

## ✅ 테스트

```bash
./gradlew test
```

Testcontainers가 테스트 전용 PostgreSQL 16을 띄워 실제 DB로 검증합니다 (Docker 필요). 테스트 클래스 74개, 테스트 390개이며 아래는 주요 테스트입니다.

| 테스트 | 확인하는 것 |
|---|---|
| `DatabaseSchemaTest` | 마이그레이션 적용, 초기 데이터 개수(조직 유형별·V2/V8 장비·시연 데이터 표시), 조건 규칙의 사양 키 존재, 중복 예약 방지, 의뢰당 확정 예약 1개, 의뢰당 답변 대기 보완 요청 1개 |
| `ApiConventionTest` | 공통 실패 응답 형식, Swagger·헬스체크 접근 |
| `SecurityRequireLoginTest` | 비로그인 `401 AUTH_REQUIRED`, 만료 토큰 `401 TOKEN_EXPIRED`, 위조·refresh 토큰 거부, 로그아웃은 로그인 필요 |
| `AuthFlowTest` | 이메일 인증(코드 틀림·만료·재발송 제한·토큰 1회 사용) → 가입(모두 PENDING·관리자 불가·사업자번호 형식) → 승인 → 로그인 → 내 정보 → 재발급(쓴 토큰 폐기) → 로그아웃, 시연 계정 seed |
| `AccountRecoveryTest` | 이름·연락처로 가린 이메일 찾기, 코드 확인 후 비밀번호를 바꾸면 이전 refresh 토큰 폐기, 가입하지 않은 이메일도 같은 응답, 코드 5번 틀리면 다시 받기 |
| `EquipmentApiTest` | 장비 목록·검색(q·지역·기관·유형·외부이용·MOCK 필터, 정렬)·상세(REAL 먼저), 유사·중복·비교, 시험유형 목록·시험 정보 안내, 기관 목록·상세, BE-C용 `EquipmentQueryService` |
| `EquipmentManageTest` | 장비 등록·수정·REAL 사양 교체(MOCK 유지)·시험유형·확인·비활성화·변경 이력, 갱신 필요 표시, 다른 조직 403, 관리자 소속 변경, 기업의 장비 등록 |
| `AdminUserApprovalTest` | 관리자 회원 목록(필터·정렬·페이지), 승인·거절·정지/해제, 정지 즉시 403, 상태 오류 409, 권한 403·404 |
| `AdminOrganizationTest` | 관리자 조직 목록(필터·정렬)·기관·대학 직접 등록·승인·수정, 이름 중복 409, 권한 403 |
| `AccessGuardTest` | 권한 체크 유틸: ADMIN 마스터, 장비·받은 의뢰는 소속 조직만(역할 무관), 개인 데이터는 본인만 |
| `RequestWorkflowTest` | 의뢰 생성·작업본 저장(version 충돌 409)·제출 → 검토·보완 요청 → 보완 제출(제출본 2번·diff) → 통과 → 일정 제안·확정(중복 확정·시간 겹침 409) → 완료, 조직 간 의뢰(기관 → 기업, 대학 ↔ 기업), 자기 조직 장비 의뢰 차단 |
| `ConditionPresetApiTest` · `ConditionPresetServiceTest` | 모든 시험유형에 프리셋 3개 이상, 프리셋 값 검증, AI 추천(목록에 없는 코드면 첫 번째 프리셋으로 대신), 적용 시 프리셋 조건만 바꾸고 시료 질량은 유지 |
| `SpecExtractionApiTest` · `EquipmentSpecExtractionTest` | PDF·HWPX 사양서 → AI 읽기 → 그대로 등록 가능, 문서에 없는 숫자는 버리기, 단위 환산, 조직 구성원만 사용, 사용자별 호출 제한 |
| `GeminiLlmClientTest` · `LlmProviderSelectionTest` | Gemini 503·429·시간 초과 시 다음 모델로, Claude 대체, 전체 마감 시간, 공급자 선택 |
| `SseAsyncDispatchTest` | 로그인이 필요한 SSE(스트리밍) 응답이 끝까지 전달되는지, 비로그인 SSE는 401 |
| `CorsTest` · `CorsConfigTest` | 프론트 주소 사전 요청 허용·다른 주소 거절, 401 응답에도 CORS 헤더, `CORS_ALLOWED_ORIGINS` 해석 |
| `DemoScenarioTest` · `DemoReservationSeederTest` | 시연 시나리오(위성 전장품 15kg, 20~2000Hz 진동시험) 단계별 흐름, 시연 예약 자동 생성 |
| `DashboardSearchApiTest` | 대시보드 통계·요약(`view=REQUESTER\|PROVIDER` 전환), 시연 문장 자연어 검색 해석·지역 필터 |

---

## 🧠 기술적 도전

### 규칙으로 판정하고, AI로 설명하기

LLM에게 "이 장비로 시험할 수 있나?"를 바로 물으면 답이 매번 달라지고 근거를 보여줄 수 없습니다. 그래서 역할을 나눴습니다. LLM은 사용자의 문장에서 조건(질량 15kg, 주파수 20~2000Hz)을 뽑고, **판정은 시험유형별 규칙 테이블(`test_condition_rules`)로 코드가 합니다**. 조건마다 비교 방식(범위 포함·최대값 이하·최소값 이상)과 사양 키가 정해져 있어 같은 입력이면 항상 같은 결과가 나오고, 요구값과 장비값을 나란히 보여줄 수 있습니다. 단위(℃·GHz·"2,400" 같은 표기)는 환산기를 거쳐 비교합니다.

### 이중 예약을 DB가 막는다

같은 장비에 확정 예약이 겹치면 안 되는데, 애플리케이션에서 "조회 후 저장"으로 검사하면 동시 요청 두 개가 모두 통과할 수 있습니다. PostgreSQL `btree_gist` 확장으로 **확정 예약끼리 시간이 겹치지 못하게 하는 `EXCLUDE` 제약**을 걸고, 의뢰당 확정 예약 1개·답변 대기 보완 요청 1개는 **부분 유니크 인덱스**로 강제했습니다. 제약 위반은 `saveAndFlush()` 후 구분해서 409로 바꿉니다. 확정·취소가 동시에 일어나는 경우는 낙관적 잠금(`reservations.version`, V11)으로 막았습니다.

### 제출본 이력과 상태머신

의뢰는 여러 번 보완·재제출되므로, 현재 상태(`test_requests`)와 제출본(`test_request_revisions`)을 분리했습니다. 상태 전이는 `RequestAction` 전이표 한 곳에서 정의하고, **상태 갱신 + 이력 저장 + 상대방 알림을 한 트랜잭션**으로 묶어 "상태는 바뀌었는데 알림은 안 간" 상황이 생기지 않게 했습니다. 제출본끼리는 diff로 무엇이 바뀌었는지 보여 줍니다.

### 역할이 아니라 소속 조직으로 판단하는 권한

처음에는 "기업은 의뢰, 기관은 검토"로 역할을 나눴지만, 기업도 장비를 갖고 대학도 의뢰를 보내야 했습니다. 권한 판단을 **역할에서 소속 조직(`organization_id`)으로** 바꾸고(V7·V8), 같은 사용자가 보낸 의뢰·받은 의뢰를 `box`·`view` 파라미터로 오가게 했습니다. 권한 체크는 `AccessGuard` 한 곳에 모아 모든 담당자가 같은 규칙을 씁니다.

### 느린 AI가 서버 전체를 멈추지 않게

AI 호출은 길게는 수십 초가 걸립니다. 이 시간 동안 DB 연결을 쥐고 있으면 연결 풀이 바닥나 로그인까지 멈춥니다. AI 호출을 **트랜잭션 밖으로** 빼고, 상담·자동 추진 작업 스레드를 분리하고, 동시 AI 호출 수를 제한했습니다. 메시지마다 **전체 마감 시간**(`LlmDeadline`, 25초 중 조건 추출 10초)을 두어 조건 추출이 늦으면 이전 조건으로 답변을 이어갑니다.

---

## 🛠️ 트러블 슈팅

### 1. AI 상담 스트리밍(SSE)이 마지막에 끊김

#### 문제
로그인이 필요한 AI 상담 스트리밍이 답변 끝부분에서 연결이 끊겼고, 로그에는 `response is already committed`가 남았습니다.

#### 원인
`SseEmitter`는 응답을 마칠 때 비동기 재요청(ASYNC dispatch)을 하는데, JWT 필터는 이때 다시 돌지 않습니다. Spring Security가 이 재요청을 비로그인으로 보고 `Access Denied`를 냈고, 이미 응답이 나가는 중이라 연결이 끊겼습니다. 단위 테스트는 실제 서버의 비동기 재요청을 거치지 않아 드러나지 않았습니다.

#### 해결
원래 요청에서 이미 인증·권한을 통과했으므로 `dispatcherTypeMatchers(ASYNC, ERROR).permitAll()`로 재요청을 허용했습니다. LLM 없이 같은 구조의 SSE로 `SseAsyncDispatchTest`를 만들어 **수정 전 실패, 수정 후 통과**를 확인했습니다.

### 2. Gemini 과부하 때 AI 상담이 90초 넘게 멈춤

#### 문제
"안녕"만 보내도 답이 90초 넘게 오지 않았고, 프론트는 15초에 연결을 끊었습니다.

#### 원인
Gemini가 503(high demand)을 내면 같은 모델을 다시 부르고, 모델당 대기 시간이 45초였습니다. 조건 추출과 답변 생성이 각각 이 시간을 기다리면서 시간이 쌓였습니다.

#### 해결
503·429·504·시간 초과면 같은 모델을 다시 부르지 않고 **`GEMINI_MODELS`의 다음 모델로 바로 넘기고**, 모두 막히면 Claude로 마지막 시도를 하게 했습니다. 모델당 대기를 12초로 줄이고, 메시지 하나에 25초 전체 마감을 걸었습니다. 스트리밍은 글자를 한 번이라도 보낸 뒤에는 모델을 바꾸지 않아 답이 섞이지 않게 했습니다.

### 3. 동시 요청 10개면 로그인까지 멈출 수 있던 DB 연결 풀

#### 문제
전체 코드 점검 중, 의뢰 목록 조회와 AI 매칭이 몰리면 DB 연결이 바닥날 수 있는 구조를 발견했습니다.

#### 원인
의뢰 목록·상세가 장비마다 연결을 하나 더 열었고(`REQUIRES_NEW`), 매칭은 AI 호출(최대 45초) 동안 연결을 쥐고 있었습니다. 기본 풀이 10개라 동시 요청 10개 정도면 로그인 요청도 연결을 얻지 못했습니다.

#### 해결
같은 트랜잭션에서 필요한 데이터를 한 번에 조회하고, 매칭의 AI 호출을 트랜잭션 밖으로 뺐습니다. 연결 풀을 20개(`DB_POOL_SIZE`)로, 연결 대기를 10초로 정하고, 목록 크기 상한(100)을 두었습니다.

### 4. 아무도 로그인할 수 없던 시연 계정

#### 문제
프론트 연동과 시연 준비 중 시연 계정으로 로그인할 수 없었습니다.

#### 원인
V3·V8 마이그레이션에 BCrypt 해시만 넣고 원문 비밀번호를 공유하지 않아, 그 해시의 원문을 아는 사람이 없었습니다.

#### 해결
이미 병합된 마이그레이션은 고치지 않는다는 규칙에 따라 **새 마이그레이션(V9)으로 해시를 교체**하고, 시연 전용 계정이라 공개해도 되는 값으로 정해 문서에 적었습니다. 이후 V18에서 시연용으로 더 짧은 이메일(`@astra.kr`)과 비밀번호(`1234`)로 바꿨고, `AuthFlowTest`가 시연 계정 로그인을 계속 확인합니다.

---

## 📈 진행 현황

- ✅ 프로젝트 뼈대, 공통 모듈, DB 스키마·초기 데이터, 테스트, CI
- ✅ 각 도메인의 Entity·API 구현 (컨트롤러 29개, 엔드포인트 111개)
- ✅ 회원가입(이메일 인증)·관리자 승인·JWT 로그인·권한 체크(`AccessGuard`)·시연 계정, 이메일(아이디) 찾기·비밀번호 재설정 (V19) (BE-A)
- ✅ 장비 목록·검색·상세·비교, 유사·중복 장비, 시험유형·시험 정보 안내, 기관 목록·상세, 매칭용 `EquipmentQueryService` (BE-A)
- ✅ 기관 장비 관리(등록·수정·사양·시험유형·비활성화·확인·변경 이력), 관리자 회원 정지·조직 관리·장비 이관 (BE-A)
- ✅ 대시보드(장비 통계·역할별 요약), 자연어 검색, 90일 경과 장비 알림 (BE-A)
- ✅ 시험 조건 프리셋: 20개 시험유형의 대표 조건 묶음(V25~V27), AI가 목록 안에서만 추천, 진동시험 고정구 질량은 선택 입력 (BE-A)
- ✅ 시험 의뢰 상태머신·작성·제출·취소·제출본 이력/diff, 기관 검토·보완·추가 정보 요청·예상 이용료, 예약 제안·대안·확정·취소·장비 달력, 시험 결과·성적서·첨부파일 업로드, 알림, 가상 시뮬레이션 (BE-B)
- ✅ AI 상담(SSE)·조건 분석·장비 매칭·의뢰서 초안·자동 추진, 이전 상담 목록·삭제, 상담 답변에서 DB 장비 후보 소개(`suggestedEquipmentIds`), 장비 사양서 AI 읽기 (BE-C). Gemini 과부하 시 다음 모델·Claude로 넘기고 메시지당 25초 안에 응답
- ✅ 기업·기관·대학 간 장비 공유: 대학 유형, 조직 소속 기준 권한, 기업 장비 등록, 보낸/받은 의뢰·대시보드 전환, 가상 조직·실제 모델 시연 장비 268대 (V7·V8)
- ✅ CORS, Dockerfile·운영용 compose·운영 설정, 시연 시나리오 점검표, 시연 의뢰 생성 스크립트, 시연 예약 자동 생성
- ⏳ 배포(VM), 통합 테스트

---

## 📏 개발 규칙

자세한 내용은 [`docs/team-guide.md`](docs/team-guide.md)를 봅니다.

- **브랜치**: `main` 하나만 씁니다. `main`에서 `feature/#이슈번호-작업내용`으로 따서 작업하고 `main`으로 PR을 올립니다. CI 통과 + 리뷰 1명 승인 후 **Create a merge commit**(일반 병합)으로 병합합니다. Squash merge는 쓰지 않습니다. 병합 후 같은 브랜치를 계속 쓰려면 `git fetch origin && git merge origin/main`. 발표·중간점검 버전은 태그(`v0.1-midterm` 등)로 표시합니다.
- **커밋**: `타입: 내용` (예: `feat: 장비 목록 검색 API 추가`, `fix:`, `refactor:`, `docs:`, `chore:`)
- **API 경로**: 컨트롤러에는 [`docs/api-spec.md`](docs/api-spec.md)의 경로를 그대로 씁니다. `/api/v1`은 자동으로 붙습니다.
- **응답**: `ApiResponse.ok(data)`로 감싸서 반환하고, 실패는 `throw new BusinessException(ErrorCode.XXX)`로 던집니다. 에러 코드를 추가하면 api-spec.md §0-3도 같이 수정합니다.
- **DB 변경**: 이미 병합된 마이그레이션 파일은 절대 수정하지 않습니다. 새 파일 `V번호__설명.sql`을 추가하고, 번호는 채팅으로 먼저 선점합니다. `docs/design/schema.sql`과 README의 ERD도 같은 PR에서 갱신합니다.
- **Entity**: `ddl-auto=validate`라서 Entity와 테이블이 다르면 서버가 뜨지 않습니다. 컬럼은 `docs/design/schema.sql`과 정확히 맞춥니다.
- **제약 위반 처리**: 예약 겹침 같은 DB 제약 위반은 `saveAndFlush()` 후 `DbConstraints.violates(e, ...)`로 구분해서 409로 바꿉니다.
- **비밀값**: `.env`, API 키, 비밀번호는 절대 커밋하지 않습니다.

---

## 📚 문서

| 문서 | 내용 |
|---|---|
| [`docs/api-spec.md`](docs/api-spec.md) | API 명세, 에러 코드, 매칭 규칙, 의뢰 상태 전이표 |
| [`docs/frontend-integration.md`](docs/frontend-integration.md) | 프론트 연동 안내 (주소, 인증, 맞춰야 할 점) |
| [`docs/demo-scenario.md`](docs/demo-scenario.md) | 시연 시나리오 점검표 (단계별 담당·API·기대 결과·확인) |
| [`docs/team-guide.md`](docs/team-guide.md) | 기술 스택, 협업 규칙, 담당자별 API·주차별 계획 |
| [`docs/work-log-be-a.md`](docs/work-log-be-a.md) | BE-A 작업 기록 |
| [`docs/work-log-be-b.md`](docs/work-log-be-b.md) | BE-B 작업 기록 (구조, 다른 담당자에게 알릴 것, 정해야 할 것) |
| [`docs/work-log-be-c.md`](docs/work-log-be-c.md) | BE-C 작업 기록 |
| [`docs/design/schema.sql`](docs/design/schema.sql) | 전체 테이블 설계 (35개, V27까지 반영) |
| [`docs/design/data-dictionary.md`](docs/design/data-dictionary.md) | 컬럼·상태·단위의 의미와 변경 책임 |
| [`docs/design/erd.dbml`](docs/design/erd.dbml) | ERD (dbdiagram.io에 붙여넣기) |
| [`docs/design/seed.sql`](docs/design/seed.sql) | 초기 데이터 (`docs/design/tools/json_to_seed.py`로 생성) |
| [`docs/design/tools/equipment_catalog.json`](docs/design/tools/equipment_catalog.json) | V8 시연 장비 원본 (실제 모델·사양·출처). `gen_v8.py`로 V8 SQL 생성 |
| [`docs/backend-hardening-handoff.md`](docs/backend-hardening-handoff.md) | 보완 전 수치, V6 변경 계약, 팀 공지 필요 사항과 검증 결과 |
| [`docs/tools/`](docs/tools/) | 시연 의뢰 생성 스크립트(`seed_demo_requests.py`), DB 점검 SQL(`db_audit.sql`) |
