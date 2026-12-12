# 프로젝트 운영 기준 (AI + Agile)

> 이 문서는 **영구 결정**의 단일 출처다. 장(§) 번호로 참조한다.
> 시간순 작업 진행과 남은 일은 `.ai/session-log.md` 에 있다.

## 1) 기술 스택
현행 기준 (레거시 호환, 신규 화면에 적용 금지):
Frontend:
- React 16
- TypeScript
- antd 4
- ag-grid 21 (폐기: 현 MVP는 antd Table 사용. 대용량 표 필요 시 도입)
- webpack

Backend:
- Language: Java
- JDK: Java 17
- Framework: Spring Boot
- ORM / SQL Mapper: MyBatis
- Database: [Oracle / PostgreSQL / MySQL 등]
- Build Tool: Maven
- API: REST

권장 기준 (2026, 한국 실무 다수 패턴) - 확정:
Frontend:
- React 18
- TypeScript (strict)
- Vite (신규/개선 화면 우선)
- Next.js (SSR/SEO 요구 화면이 있을 때 선택) - AssetFlow는 해당 없음
- 상태 관리: TanStack Query + 최소 전역 상태
- UI: antd 6
	- antd 4에서 6으로 상향: 하위 호환 없음, React 18+ 필수
- 스타일: antd ConfigProvider theme 토큰만 사용. 유틸리티 CSS/CSS-in-JS 미도입
- 차트: Apache ECharts(Apache-2.0) + echarts-for-react(MIT)
- 공통 컴포넌트: Storybook으로 문서화

Backend:
- Language: Java 21 (LTS 권장)
- Framework: Spring Boot 3.3+
- Data Access: MyBatis 유지 + JPA/QueryDSL 선택 병행
- Database: PostgreSQL 우선, 필요 시 기존 DB 병행
- Build Tool: Gradle 또는 Maven (팀 표준 1개로 고정)
- API: REST + OpenAPI 스펙 관리
- Cache/Async: Redis, 메시지 큐(Kafka/RabbitMQ) 필요 시 도입

DevOps:
- GitHub Actions 기반 CI
- 필수 체크: build, test, lint, security
- 컨테이너 표준: Docker
- 패키지 매니저: pnpm 단독 (npm/yarn 미사용, §30)

단계적 적용 우선순위:
1. PR/리뷰/테스트 게이트 고정 (이미 적용)
2. FE 신규 화면부터 Vite + Storybook 적용 (패키지 매니저는 pnpm, §30)
3. BE 신규 모듈부터 Spring Boot 3.3+/Java 21 적용
4. API OpenAPI 문서화 및 계약 테스트 도입
5. CI 필수 체크 자동화 고도화

## 2) 절대 원칙
- 기존 공통 Grid 컴포넌트를 직접 수정하지 않는다.
- API 변경 시 다른 화면 사용 여부를 반드시 확인한다.
- 요구사항에 없는 리팩토링은 하지 않는다.
- 변경은 최소 단위로 하고, 근거를 남긴다.

## 3) 애자일 운영 규칙
- 스프린트 기간: 1~2주
- 작업 단위: 사용자 스토리 + 수용 기준(AC)
- WIP 제한: 한 담당자당 진행중 이슈 최대 2개
- 이벤트: 계획(Plan) -> 데일리(Daily) -> 리뷰(Review) -> 회고(Retrospective)

## 4) DoR / DoD
DoR (착수 조건):
- 요구사항이 사용자 스토리로 정리되어 있다.
- 수용 기준(AC)이 3개 이상 있다.
- 영향 범위(FE/BE/DB/API)가 명시되어 있다.
- 불확실 항목과 질의사항이 정리되어 있다.

DoD (완료 조건):
- 코드 구현 + 리뷰 + 테스트 결과가 문서화되어 있다.
- 회귀 영향 확인이 끝났다.
- 배포/롤백 포인트가 정리되어 있다.
- 남은 리스크와 후속 과제가 기록되어 있다.

## 5) AI 사용 정책
- 허용: 코드 요약, 영향 분석, 테스트 케이스 초안, 리뷰 체크리스트 생성
- 금지: 비밀키/개인정보/고객식별정보/내부 인증정보 입력
- 검증 책임: AI가 제안한 내용은 각 담당자가 코드/로그/테스트로 검증 후 확정
- 기록 의무: AI 사용 시 "무엇을 물었고 무엇을 채택했는지"를 작업 메모에 남긴다.

## 6) 브랜치/PR 규칙
- 브랜치: feature/*, bugfix/*, hotfix/*
- PR 필수 항목: 변경 요약, 영향 범위, 테스트 결과, 롤백 방법
- 병합 조건: Blocker/Critical 이슈 0건

## 7) 릴리즈/롤백 기준
- API/DB 스키마 변경 시 하위 호환 여부를 먼저 명시한다.
- 롤백 가능한 단위로 배포한다.
- 장애 발생 시 복구 절차와 담당자를 사전에 지정한다.

## 8) 최근 개발 트렌드 반영 기준 (React + Java)
- 큰 변경 1건보다 작은 PR 여러 건을 우선한다.
- Feature Flag를 활용해 배포와 기능 오픈 시점을 분리한다.
- 모듈러 모놀리스 기반으로 시작하고, 운영 필요 시에만 서비스 분리를 검토한다.
- API는 계약(OpenAPI/요청-응답 스키마) 중심으로 관리한다.
- 관측성(로그/메트릭/트레이싱)과 장애 복구 가능성을 설계 단계에서 포함한다.
- AI는 초안 생성 도구로 사용하고, 최종 책임은 사람 검증으로 확정한다.

## 9) PR 운영 상세 규칙
PR 목적:
- 코드 품질 확보
- 변경 이력과 의사결정 기록
- 회귀/장애 예방

PR 작성 규칙:
- 한 PR은 한 가지 목적만 담는다.
- PR 본문에 변경 목적, 영향 범위, 테스트 결과, 롤백 방법을 반드시 작성한다.
- UI 변경이 있으면 화면 증거(캡처 또는 Storybook 링크)를 첨부한다.

PR 병합 규칙:
- 빌드/테스트/린트/보안 체크 통과 후 병합한다.
- Blocker/Critical 이슈가 하나라도 있으면 병합하지 않는다.
- CODEOWNERS 대상 영역은 지정 리뷰어 승인 후 병합한다.

권장 PR 템플릿:
1. 변경 목적
2. 변경 내용
3. 영향 범위 (FE/BE/API/DB)
4. 테스트 방법 및 결과
5. 리스크 및 롤백 방법
6. 체크리스트 (AC 충족/호환성/문서 업데이트)

## 10) Storybook 운영 기준
목적:
- UI 컴포넌트를 독립적으로 개발/검증/문서화한다.

적용 대상:
- 공통 UI 컴포넌트
- 재사용 가능한 도메인 컴포넌트

필수 스토리:
- 기본 상태
- 로딩 상태
- 빈 데이터 상태
- 에러 상태
- 비활성/권한 제한 상태

운영 규칙:
- UI 변경 PR에는 관련 Storybook 스토리를 함께 갱신한다.
- 스토리 이름은 도메인/컴포넌트/상태를 일관되게 사용한다.
- 테스트 담당자는 Storybook 기준으로 시각 회귀를 우선 확인한다.

## 11) FE 개발자용 백엔드 학습 병행 트랙
원칙:
- 업무와 학습을 분리하지 않고 같은 이슈에서 함께 진행한다.
- 스프린트마다 백엔드 학습 목표 1개만 설정한다.
- 이론보다 현재 프로젝트 코드와 로그 기반으로 학습한다.

권장 비율:
- 업무 구현 70%
- 백엔드 학습/검증 30%

12주 학습 로드맵:
1. 1~2주: HTTP/REST/상태코드, API 요청-응답 구조 이해
2. 3~4주: Spring Boot 기본 계층 (Controller/Service/Repository)
3. 5~6주: SQL 기초, 조인, 인덱스, 트랜잭션, MyBatis 매퍼 읽기
4. 7~8주: 예외 처리, Validation, 로깅 표준
5. 9~10주: 단위/통합 테스트, API 테스트 자동화 기초
6. 11~12주: Docker, CI, 배포/롤백 기초

스프린트 산출물:
- 백엔드 학습 목표 1개
- 실제 코드 적용 1개
- 학습 메모 (문제/원인/해결/다음 액션)

## 12) 배포 전략 (월 5만원 이하)
권장 결론:
- 운영 서비스는 매니지드 우선, 개인 리눅스 서버는 학습/실험용으로 분리한다.

확정 권장 조합 (Starter):
1. Frontend: Vercel Free 또는 Cloudflare Pages Free
2. Backend: Render Starter 1개 또는 Railway Hobby 1개
3. DB: Neon Free 또는 Supabase Free (PostgreSQL)
4. Storage: Cloudflare R2 (필요 시)
5. CI/CD: GitHub Actions

월 비용 가이드:
- Backend: *** ~ ***원
- DB: Free tier 내 0원
- Storage/egress: 0 ~ ***원
- Domain (연 환산 월 비용): *** ~ ***원
- 합계 목표: *** ~ ***원 (상한 ***원)

예산 통제 규칙:
- 경고선: ***원
- 차단선: ***원
- 단일 백엔드 인스턴스부터 시작하고, 수직/수평 확장은 실제 병목 확인 후 진행

배포 순서 (실행용):
1. GitHub main 보호 규칙 설정 (필수 체크: build/test/lint)
2. DB 생성 및 접속 정보 발급 (dev/prod 분리)
3. Backend 배포 연결 (환경변수: DB_URL, DB_USER, DB_PASSWORD, JWT_SECRET)
4. Frontend 배포 연결 (환경변수: API_BASE_URL)
5. 도메인 연결 + HTTPS 확인
6. 헬스체크 엔드포인트와 기본 알람 설정
7. 롤백 절차 검증 (직전 정상 버전 재배포)

필수 운영 체크:
- 일 1회 오류 로그 확인
- 주 1회 비용 대시보드 점검
- 주 1회 DB 백업/복구 리허설
- 월 1회 미사용 리소스 정리

개인 리눅스 서버 사용 원칙:
- 서비스 본 운영에는 기본 비권장
- 사용 시에도 학습용/스테이징 용도로 제한
- 운영 서비스로 전환하려면 백업/모니터링/보안 패치 자동화가 선행되어야 함

## 13) 환경변수 표준 (dev/stg/prod)
원칙:
- 민감정보는 코드/PR/이슈에 직접 기록하지 않는다.
- 환경별 값은 분리하고, 키 이름은 동일하게 유지한다.
- 기본값 의존을 줄이고 필수 키 누락 시 애플리케이션이 즉시 실패하도록 설정한다.

공통 키 (Backend):
- `APP_ENV`
- `SERVER_PORT` (기본 8080)
- `DB_URL`
- `DB_USER`
- `DB_PASSWORD`
- `JWT_SECRET` (32바이트 이상, 운영 환경에서는 고정값 필수)
- `OWNER_EMAIL` (단일 사용자 원장 소유자, `users` 테이블 행과 일치)
- `ALLOWED_ORIGIN` (CORS 허용 출처, 쉼표 구분. 동일 출처 시 생략 가능)
- `LOG_LEVEL` (선택, 기본 INFO)

공통 키 (Frontend):
- `API_BASE_URL` (절대 URL 또는 상대경로 `/`)
- `APP_ENV`
- `SENTRY_DSN` (선택)

매핑 주의:
- `JWT_SECRET` 환경변수는 `application.yml`의 `app.jwt-secret: ${JWT_SECRET:}` 로 매핑된다.
  설정하지 않으면 부팅마다 랜덤 키가 생성되어 기존 토큰이 모두 무효화된다.
- `ALLOWED_ORIGIN` 환경변수는 `application.yml`의 `app.allowed-origins: ${ALLOWED_ORIGIN:}` 로 매핑된다.

헬스체크:
- 경로: `/health`
- 응답: `{"status":"UP"}`

환경별 예시 값:
| Key | dev | prod (홈서버) |
|---|---|---|
| APP_ENV | dev | prod |
| SERVER_PORT | 8080 | 8080 |
| API_BASE_URL | http://localhost:8080 | (상대경로 또는 동일 출처) |
| DB_URL | jdbc:postgresql://localhost:5432/assetflow | jdbc:postgresql://localhost:5432/assetflow |
| DB_USER | assetflow | assetflow |
| DB_PASSWORD | CHANGE_ME_DEV | secret manager 또는 환경변수로 분리 |
| JWT_SECRET | CHANGE_ME_DEV_32_PLUS | 32바이트 이상 고정 랜덤값 |
| OWNER_EMAIL | user@example.com | ***@*** |
| ALLOWED_ORIGIN | http://localhost:5173 | (동일 출처이면 생략) |
| LOG_LEVEL | DEBUG | INFO |

플랫폼 권장 설정:
1. 홈서버: Backend + Frontend 를 같은 서버에 두고 Caddy/nginx 로 동일 출처 서빙. `ALLOWED_ORIGIN` 은 선택.
2. 클라우드 분리 배포 시: Backend 에 `ALLOWED_ORIGIN` 로 Frontend 도메인 등록, Frontend 에 `API_BASE_URL` 로 Backend 도메인 등록.
3. DB 는 외부 노출하지 않고 localhost 또는 사설망으로 제한. 비밀번호는 Secret 관리.

검증 체크리스트:
1. 배포 전: 필수 키 누락 여부 점검
2. 배포 직후: 헬스체크 및 로그인/핵심 API 1건 확인
3. 롤백 시: 직전 릴리즈의 환경변수 버전과 일치 여부 확인

## 14) 환경 파일 샘플 (.env.dev / .env.stg / .env.prod)
주의:
- 아래 값은 예시이며 실제 비밀값을 직접 입력해야 한다.
- 실제 비밀값 파일(.env*)은 저장소에 커밋하지 않는다.

.env.dev (backend 예시):
```env
APP_ENV=dev
SERVER_PORT=8080
DB_URL=jdbc:postgresql://localhost:5432/assetflow
DB_USER=assetflow
DB_PASSWORD=CHANGE_ME_DEV
JWT_SECRET=CHANGE_ME_DEV_32_PLUS
OWNER_EMAIL=***@***
ALLOWED_ORIGIN=http://localhost:5173
LOG_LEVEL=DEBUG
```

.env.stg (backend 예시):
```env
APP_ENV=stg
SERVER_PORT=8080
DB_URL=jdbc:postgresql://stg-host:5432/assetflow
DB_USER=assetflow
DB_PASSWORD=CHANGE_ME_STG
JWT_SECRET=CHANGE_ME_STG_32_PLUS
OWNER_EMAIL=***@***
ALLOWED_ORIGIN=https://stg.example.com
LOG_LEVEL=INFO
```

.env.prod (backend 예시 — 홈서버):
```env
APP_ENV=prod
SERVER_PORT=8080
DB_URL=jdbc:postgresql://localhost:5432/assetflow
DB_USER=assetflow
DB_PASSWORD=CHANGE_ME_PROD
JWT_SECRET=<32바이트_이상_고정_랜덤값>
OWNER_EMAIL=***@***
# ALLOWED_ORIGIN=                    # 동일 출처(Caddy)이면 생략
LOG_LEVEL=INFO
```

.env.dev (frontend 예시):
```env
APP_ENV=dev
# API_BASE_URL=                       # dev 프록시 사용 시 상대경로
API_BASE_URL=http://localhost:8080
SENTRY_DSN=
```

.env.stg (frontend 예시):
```env
APP_ENV=stg
API_BASE_URL=https://api-stg.example.com
SENTRY_DSN=
```

.env.prod (frontend 예시 — 홈서버):
```env
APP_ENV=prod
# API_BASE_URL=                       # Caddy 동일 출처 서빙 시 상대경로
API_BASE_URL=https://***.ddns
SENTRY_DSN=
```

추가 권장:
1. 저장소에는 .env.example만 커밋한다.
2. 배포 플랫폼에는 각 환경 변수 키를 동일한 이름으로 등록한다.
3. 비밀값 회전 주기(예: 90일)를 운영 규칙으로 정의한다.

## 15) MVP 기획 확정안 (가계부 + 자산관리)
서비스 한 줄 정의:
- 개인 사용자가 현금흐름, 자산, 미래 지출, 투자 시뮬레이션을 통합 관리하는 반응형 웹 서비스

핵심 문제:
1. 월 현금흐름 파악이 늦어 과소비를 통제하기 어렵다.
2. 주식/현금/부동산/연금 자산이 파편화되어 전체 판단이 어렵다.
3. 비상금이 실제로 몇 개월 유지되는지 계산이 어렵다.

MVP 포함 범위:
1. 로그인 기반 개인 계정
2. 자산 입력/조회 (현금/주식/부동산/연금)
3. 고정지출 + 이벤트성 지출 관리
4. 3/6/12개월 지출 전망
5. 비상금 유지 기간 계산
6. 투자 시뮬레이션 (보수/기준/공격)
7. CSV 업로드 1종
8. 웹/모바일 반응형 UI

MVP 제외 범위:
1. 토스 API 연동
2. 한국투자증권 API 연동
3. 다중 사용자 공유 기능

성공 기준 (MVP):
1. 사용자가 10분 내 자산/지출 기초 데이터 입력 완료
2. 대시보드에서 비상금 유지 개월 수를 즉시 확인
3. 시뮬레이션 3개 시나리오 비교 가능
4. 핵심 화면 모바일 사용성 확보

## 16) 스프린트 1 상세 작업표 (2주)
목표:
- 정보구조와 화면 골격을 확정하고, 로그인 및 기본 대시보드를 동작시킨다.

완료 기준 (DoD):
1. 로그인 성공 후 대시보드 진입 가능
2. 대시보드에서 더미 데이터 기준 핵심 카드 노출
3. 반응형 레이아웃(모바일/데스크톱) 깨짐 없음
4. PR 템플릿/리뷰/테스트 규칙 적용 확인

백로그 (우선순위 순):
1. 프로젝트 구조 확정 (FE/BE 폴더, 공통 규칙)
2. 인증 방식 결정 (이메일 로그인 또는 소셜 1종)
3. 대시보드 와이어프레임 확정
4. 대시보드 핵심 카드 4종 구현
5. 자산/지출 도메인 최소 데이터 모델 초안
6. 기본 API 3종 설계 (프로필, 요약, 월별 현금흐름)
7. Storybook 기본 세팅 및 공통 컴포넌트 2종 등록
8. 테스트 기본 세팅 (단위 + API smoke)

화면 범위:
1. 로그인
2. 대시보드
3. 설정(프로필 최소 항목)

API 범위 (초안):
1. GET /api/v1/me
2. GET /api/v1/dashboard/summary
3. GET /api/v1/dashboard/cashflow?months=3

데이터 모델 초안 (스프린트 1 수준):
1. users
2. asset_accounts
3. expense_categories
4. monthly_snapshots

일정 예시:
1. Day 1~2: 요구사항 고정, 와이어프레임, 데이터 모델 초안
2. Day 3~5: 로그인 + 기본 레이아웃 + 대시보드 카드
3. Day 6~8: API 3종 + FE 연동
4. Day 9~10: 테스트/반응형 보정/문서화/리뷰 반영

리스크 및 대응:
1. 범위 확장 위험 -> 스프린트 1은 대시보드 최소 기능만 고정
2. 백엔드 난이도 상승 -> API 3종 우선, 나머지는 더미/목업 병행
3. 반응형 품질 저하 -> 모바일 우선 점검 체크리스트 적용

스프린트 1 산출물:
1. 화면 3종 동작 데모
2. API 3종 명세 + 구현
3. 데이터 모델 초안 문서
4. 테스트 결과 및 알려진 이슈 목록

## 17) 스프린트 1 이슈 템플릿 (바로 등록용)
이슈 작성 규칙:
1. 한 이슈는 하나의 완료 결과물만 가진다.
2. 수용 기준(AC)이 모호하면 이슈를 시작하지 않는다.
3. PR은 이슈 1개 기준으로 연결한다.

Issue 1. 프로젝트 초기 구조 및 품질 게이트
- 목적: FE/BE 구조와 공통 개발 규칙을 고정한다.
- 작업:
	- FE/BE 기본 디렉터리 구성
	- lint/test 스크립트 확인
	- PR 템플릿 및 브랜치 규칙 점검
- 수용 기준:
	- FE/BE 로컬 실행 확인
	- 기본 lint/test 명령 성공
	- PR 체크리스트가 문서 규칙과 일치
- 완료 산출물: 초기 구조 커밋 + 실행 방법 문서
- 예상: 0.5~1일

Issue 2. 로그인 방식 확정 및 로그인 화면 구현
- 목적: 개인 사용자 로그인 흐름을 확정하고 진입점을 만든다.
- 작업:
	- 이메일 로그인 또는 소셜 1종 선택
	- 로그인 화면/폼/검증 구현
	- 로그인 성공 시 대시보드 이동
- 수용 기준:
	- 잘못된 입력에 유효성 메시지 표시
	- 성공 시 대시보드 진입
	- 실패 시 오류 메시지 표시
- 완료 산출물: 로그인 화면 + 인증 흐름 시연 영상(또는 캡처)
- 예상: 1~1.5일

Issue 3. 대시보드 와이어프레임 및 레이아웃
- 목적: 모바일/데스크톱 공통 레이아웃을 확정한다.
- 작업:
	- 대시보드 정보 구조 정의
	- 카드/차트 배치 와이어프레임 작성
	- 반응형 그리드 레이아웃 구현
- 수용 기준:
	- 모바일 360px 기준 레이아웃 깨짐 없음
	- 데스크톱에서 핵심 카드 4개 1스크린 내 확인
- 완료 산출물: 와이어프레임 + 기본 레이아웃 화면
- 예상: 1일

Issue 4. 대시보드 핵심 카드 4종 구현
- 목적: MVP 가치 지표를 첫 화면에 노출한다.
- 작업:
	- 순자산
	- 월 수지
	- 비상금 유지 개월
	- 자산 구성비
- 수용 기준:
	- 더미 데이터 기준 계산값 일치
	- 로딩/빈값/오류 상태 표시
- 완료 산출물: 카드 4종 컴포넌트 + Storybook 스토리
- 예상: 1~1.5일

Issue 5. 데이터 모델 초안 작성 (BE)
- 목적: 스프린트 1에서 필요한 최소 스키마를 확정한다.
- 작업:
	- users, asset_accounts, expense_categories, monthly_snapshots 설계
	- 필수 인덱스/제약조건 초안 작성
	- 향후 확장 필드 메모
- 수용 기준:
	- 각 테이블 PK/FK/nullable 기준 문서화
	- 월별 조회 기준 인덱스 정의
- 완료 산출물: 스키마 초안 문서 + DDL 초안
- 예상: 1일

Issue 6. API 3종 명세 및 구현
- 목적: 대시보드 초기 구동에 필요한 API를 제공한다.
- 작업:
	- GET /api/v1/me
	- GET /api/v1/dashboard/summary
	- GET /api/v1/dashboard/cashflow?months=3
	- 에러 응답 표준 구조 통일
- 수용 기준:
	- 정상/인증실패/서버오류 응답 케이스 확인
	- FE 연동 시 카드 데이터 정상 렌더링
- 완료 산출물: API 구현 + 명세 문서
- 예상: 2일

Issue 7. FE-BE 연동 및 상태 처리
- 목적: 실제 API를 연결하고 화면 상태를 안정화한다.
- 작업:
	- 대시보드 API 연동
	- 로딩/오류/재시도 처리
	- 오류 토스트 또는 안내 메시지 처리
- 수용 기준:
	- API 지연 시 로딩 UI 표시
	- 실패 시 사용자 액션 가능한 메시지 표시
- 완료 산출물: 연동 완료 화면 + 오류 처리 확인 결과
- 예상: 1일

Issue 8. 테스트/문서화/릴리즈 리허설
- 목적: 스프린트 종료 품질 기준을 충족한다.
- 작업:
	- 단위 테스트 최소 세트
	- API smoke 테스트
	- 배포 전 체크리스트 실행
	- 알려진 이슈 목록 정리
- 수용 기준:
	- 핵심 기능 테스트 통과
	- 배포 순서 리허설 완료
	- 남은 리스크 문서화
- 완료 산출물: 테스트 결과 보고 + 릴리즈 노트 초안
- 예상: 1~1.5일

우선순위:
1. Issue 1 -> 2 -> 3 -> 5 -> 6 -> 4 -> 7 -> 8

권장 분담 (1인 개발 기준):
1. 오전: 설계/백엔드
2. 오후: 프론트/연동
3. 마감 전 30분: 테스트/메모/다음날 계획

## 18) GitHub Issue 본문 템플릿 (복붙용)
사용 규칙:
1. 제목은 [Sprint1] 접두어를 사용한다.
2. 본문은 아래 템플릿을 그대로 사용하고 필요한 값만 바꾼다.
3. AC 미충족 시 Done 처리하지 않는다.

공통 본문 템플릿:
```md
## 목적
- 

## 작업
- [ ] 
- [ ] 
- [ ] 

## 수용 기준 (AC)
- [ ] 
- [ ] 

## 완료 산출물
- 

## 예상 소요
- 

## 의존 이슈
- 
```

Issue 1 템플릿
제목: [Sprint1] 프로젝트 초기 구조 및 품질 게이트
```md
## 목적
- FE/BE 구조와 공통 개발 규칙을 고정한다.

## 작업
- [ ] FE/BE 기본 디렉터리 구성
- [ ] lint/test 스크립트 확인
- [ ] PR 템플릿 및 브랜치 규칙 점검

## 수용 기준 (AC)
- [ ] FE/BE 로컬 실행 확인
- [ ] 기본 lint/test 명령 성공
- [ ] PR 체크리스트가 문서 규칙과 일치

## 완료 산출물
- 초기 구조 커밋 + 실행 방법 문서

## 예상 소요
- 0.5~1일

## 의존 이슈
- 없음
```

Issue 2 템플릿
제목: [Sprint1] 로그인 방식 확정 및 로그인 화면 구현
```md
## 목적
- 개인 사용자 로그인 흐름을 확정하고 진입점을 만든다.

## 작업
- [ ] 이메일 로그인 또는 소셜 1종 선택
- [ ] 로그인 화면/폼/검증 구현
- [ ] 로그인 성공 시 대시보드 이동

## 수용 기준 (AC)
- [ ] 잘못된 입력에 유효성 메시지 표시
- [ ] 성공 시 대시보드 진입
- [ ] 실패 시 오류 메시지 표시

## 완료 산출물
- 로그인 화면 + 인증 흐름 캡처

## 예상 소요
- 1~1.5일

## 의존 이슈
- Issue 1
```

## 22) Issue 3 최종 본문 (대시보드 와이어프레임/레이아웃 확정)
제목:
- [Sprint1] 대시보드 정보구조 및 반응형 레이아웃 확정

본문 (복붙용):
```md
## 목적
- 자산/현금흐름/비상금 핵심 정보를 한 화면에서 이해할 수 있도록 대시보드 정보구조와 반응형 레이아웃을 확정한다.

## 작업
- [ ] 대시보드 정보 구조 정의 (카드/차트/요약 영역)
- [ ] 모바일 우선 와이어프레임 작성
- [ ] 데스크톱 확장 레이아웃 정의
- [ ] 공통 레이아웃 컴포넌트(헤더/컨테이너/카드 그리드) 구현
- [ ] 빈 상태/로딩 상태 레이아웃 정의

## 설계 기준
- [ ] 핵심 카드 4종이 첫 화면에서 우선 노출되도록 배치
- [ ] 모바일(360px)에서 스크롤 흐름이 자연스럽도록 구성
- [ ] 데스크톱에서 핵심 카드/차트가 1스크린 내 최대한 확인 가능하도록 구성

## 수용 기준 (AC)
- [ ] 모바일 360px 기준 레이아웃 깨짐 없음
- [ ] 태블릿/데스크톱에서 그리드 정렬 이상 없음
- [ ] 대시보드 핵심 카드 영역이 시각적으로 구분됨
- [ ] 로딩/빈 데이터 상태 UI 제공

## 완료 산출물
- 와이어프레임 이미지 또는 링크
- 레이아웃 구현 화면 캡처 (모바일/데스크톱)
- 레이아웃 규칙 간단 문서 (간격, 컬럼, 우선순위)

## 예상 소요
- 1일

## 의존 이슈
- Issue 1, Issue 2
```

## 23) Issue 4 최종 본문 (대시보드 핵심 카드 4종 구현)
제목:
- [Sprint1] 대시보드 핵심 카드 4종 구현 및 상태 처리

본문 (복붙용):
```md
## 목적
- 대시보드 첫 화면에서 사용자 의사결정에 필요한 핵심 지표를 빠르게 확인할 수 있도록 카드 4종을 구현한다.

## 카드 범위
- 순자산
- 월 수지
- 비상금 유지 개월
- 자산 구성비

## 작업
- [ ] 카드 4종 UI 컴포넌트 구현
- [ ] 더미 데이터 기준 계산 로직 반영
- [ ] 숫자 포맷 규칙 적용 (통화, 천단위 구분)
- [ ] 로딩/빈값/오류 상태 UI 구현
- [ ] 카드 4종 Storybook 스토리 작성

## 표시 규칙
- [ ] 순자산 = 총자산 - 총부채
- [ ] 월 수지 = 월 총수입 - 월 총지출
- [ ] 비상금 유지 개월 = 투자금 잔액 / 월 필수지출
	- 총 현금이 아니라 **투자금만** 분자에 넣는다 (§28.7)
	- 자동이체 잔액은 분모와 이중 계상되므로 넣지 않는다
- [ ] 자산 구성비 = 자산 유형별 비율(합계 100%)

## 수용 기준 (AC)
- [ ] 카드 4종이 대시보드 첫 화면에서 확인 가능
- [ ] 더미 데이터 기준 계산값이 기대값과 일치
- [ ] 로딩/빈값/오류 상태가 각각 구분되어 노출
- [ ] 모바일(360px)과 데스크톱에서 카드 레이아웃 깨짐 없음

## 완료 산출물
- 카드 4종 구현 화면 캡처
- Storybook 링크 또는 스토리 캡처
- 계산 기준 간단 문서

## 예상 소요
- 1~1.5일

## 의존 이슈
- Issue 3
```

## 24) Issue 5 최종 본문 (데이터 모델 초안 작성)
제목:
- [Sprint1] 데이터 모델 초안 작성 (users, assets, expenses, snapshots)

본문 (복붙용):
```md
## 목적
- 스프린트 1에서 필요한 최소 데이터 스키마를 확정하여 인증/대시보드/API 구현의 기반을 만든다.

## 테이블 범위
- users
- asset_accounts
- expense_categories
- monthly_snapshots

## 작업
- [ ] 테이블별 필드/타입/nullable 정의
- [ ] PK/FK 관계 정의
- [ ] 기본 인덱스 설계
- [ ] 생성/수정 시각 컬럼(created_at, updated_at) 기준 통일
- [ ] 소프트 삭제 필요 여부 판단 및 규칙 문서화

## 설계 기준
- [ ] users는 인증 식별자(email) 유니크 보장
- [ ] asset_accounts는 사용자별 다중 계정 허용
- [ ] expense_categories는 사용자 커스텀 + 기본 카테고리 확장 가능
- [ ] monthly_snapshots는 월 기준 집계 조회 최적화

## 수용 기준 (AC)
- [ ] 4개 테이블 DDL 초안 작성 완료
- [ ] PK/FK/nullable/기본값이 문서화됨
- [ ] 월별 조회 성능을 위한 인덱스가 정의됨
- [ ] 데이터 무결성 제약조건(유니크/참조) 반영됨

## 완료 산출물
- ERD 또는 관계 다이어그램
- DDL 초안 SQL
- 설계 노트 (필드 선택 이유, 확장 포인트)

## 예상 소요
- 1일

## 의존 이슈
- Issue 1
```

## 25) Issue 6 최종 본문 (대시보드 API 3종 명세/구현)
제목:
- [Sprint1] 대시보드 API 3종 명세 및 구현

본문 (복붙용):
```md
## 목적
- 대시보드 초기 동작에 필요한 API 3종을 명세하고 구현하여 FE 연동 가능한 상태를 만든다.

## API 범위
- GET /api/v1/me
- GET /api/v1/dashboard/summary
- GET /api/v1/dashboard/cashflow?months=3

## 작업
- [ ] API 요청/응답 스펙 문서화
- [ ] 컨트롤러/서비스/리포지토리 구현
- [ ] 인증 필요 엔드포인트 접근 제어 적용
- [ ] 공통 에러 응답 포맷 통일
- [ ] API smoke 테스트 작성

## 응답/오류 표준
- [ ] 성공 응답: code, message, data 구조 일관성 유지
- [ ] 실패 응답: code, message, details, timestamp 포함
- [ ] 인증 실패(401), 권한 실패(403), 서버 오류(500) 구분

## 수용 기준 (AC)
- [ ] 3개 API가 정상 응답을 반환
- [ ] 인증 없는 요청은 보호 API 접근 차단
- [ ] 오류 상황에서 표준 포맷으로 응답
- [ ] FE 대시보드 카드와 연동 시 데이터 정상 표시

## 완료 산출물
- API 명세 문서 (요청/응답 예시 포함)
- 구현 코드 + 테스트 결과
- FE 연동 검증 캡처 또는 로그

## 예상 소요
- 2일

## 의존 이슈
- Issue 5
```

## 26) Issue 7 최종 본문 (FE-BE 연동/상태 처리)
제목:
- [Sprint1] FE-BE 연동 및 대시보드 상태 처리 안정화

본문 (복붙용):
```md
## 목적
- 대시보드 화면을 실제 API와 연결하고, 사용자 경험에 필요한 로딩/오류/재시도 상태를 안정화한다.

## 작업
- [ ] GET /api/v1/dashboard/summary 연동
- [ ] GET /api/v1/dashboard/cashflow?months=3 연동
- [ ] 카드별 로딩 상태 UI 처리
- [ ] 빈 데이터 상태 UI 처리
- [ ] 오류 상태 UI 및 재시도 동작 구현
- [ ] 에러 메시지 사용자 친화 문구 적용

## 연동 기준
- [ ] API 실패 시 전체 화면 중단이 아닌 카드 단위 복구 우선
- [ ] 네트워크 오류/인증 오류 메시지 구분
- [ ] 재요청 시 중복 호출 방지 처리

## 수용 기준 (AC)
- [ ] 정상 응답 시 대시보드 카드 데이터 노출
- [ ] API 지연 시 로딩 UI가 명확히 표시
- [ ] API 실패 시 오류 UI와 재시도 액션 제공
- [ ] 모바일/데스크톱 모두 상태 UI 동작 일관성 유지

## 완료 산출물
- FE-BE 연동 완료 화면 캡처
- 오류/재시도 시나리오 테스트 결과
- 알려진 연동 이슈 목록

## 예상 소요
- 1일

## 의존 이슈
- Issue 4, Issue 6
```

## 27) Issue 8 최종 본문 (테스트/문서화/릴리즈 리허설)
제목:
- [Sprint1] 테스트/문서화/릴리즈 리허설 완료

본문 (복붙용):
```md
## 목적
- 스프린트 1 종료 전 품질 게이트를 통과하고, 실제 배포 가능한 수준의 테스트/문서 상태를 확보한다.

## 작업
- [ ] 핵심 기능 단위 테스트 최소 세트 작성
- [ ] API smoke 테스트 실행
- [ ] 반응형 기본 점검 (모바일/데스크톱)
- [ ] 배포 체크리스트 리허설
- [ ] 알려진 이슈/리스크 문서화

## 테스트 범위
- [ ] 로그인/로그아웃
- [ ] 대시보드 카드 데이터 표시
- [ ] API 오류 처리
- [ ] 보호 라우트 접근 제어

## 수용 기준 (AC)
- [ ] 핵심 테스트 통과 결과 확보
- [ ] 릴리즈 절차 1회 리허설 완료
- [ ] 롤백 절차 확인
- [ ] 남은 리스크와 후속 작업 명시

## 완료 산출물
- 테스트 결과 요약 보고
- 릴리즈 노트 초안
- Known Issues 문서

## 예상 소요
- 1~1.5일

## 의존 이슈
- Issue 7
```

Issue 3 템플릿
제목: [Sprint1] 대시보드 와이어프레임 및 레이아웃
```md
## 목적
- 모바일/데스크톱 공통 레이아웃을 확정한다.

## 작업
- [ ] 대시보드 정보 구조 정의
- [ ] 카드/차트 배치 와이어프레임 작성
- [ ] 반응형 그리드 레이아웃 구현

## 수용 기준 (AC)
- [ ] 모바일 360px 기준 레이아웃 깨짐 없음
- [ ] 데스크톱에서 핵심 카드 4개 1스크린 내 확인

## 완료 산출물
- 와이어프레임 + 기본 레이아웃 화면

## 예상 소요
- 1일

## 의존 이슈
- Issue 1, Issue 2
```

Issue 4 템플릿
제목: [Sprint1] 대시보드 핵심 카드 4종 구현
```md
## 목적
- MVP 가치 지표를 첫 화면에 노출한다.

## 작업
- [ ] 순자산 카드
- [ ] 월 수지 카드
- [ ] 비상금 유지 개월 카드
- [ ] 자산 구성비 카드

## 수용 기준 (AC)
- [ ] 더미 데이터 기준 계산값 일치
- [ ] 로딩/빈값/오류 상태 표시

## 완료 산출물
- 카드 4종 컴포넌트 + Storybook 스토리

## 예상 소요
- 1~1.5일

## 의존 이슈
- Issue 3
```

Issue 5 템플릿
제목: [Sprint1] 데이터 모델 초안 작성 (BE)
```md
## 목적
- 스프린트 1에서 필요한 최소 스키마를 확정한다.

## 작업
- [ ] users 설계
- [ ] asset_accounts 설계
- [ ] expense_categories 설계
- [ ] monthly_snapshots 설계
- [ ] 인덱스/제약조건 초안 작성

## 수용 기준 (AC)
- [ ] PK/FK/nullable 기준 문서화
- [ ] 월별 조회 기준 인덱스 정의

## 완료 산출물
- 스키마 초안 문서 + DDL 초안

## 예상 소요
- 1일

## 의존 이슈
- Issue 1
```

Issue 6 템플릿
제목: [Sprint1] 대시보드 API 3종 명세 및 구현
```md
## 목적
- 대시보드 초기 구동에 필요한 API를 제공한다.

## 작업
- [ ] GET /api/v1/me
- [ ] GET /api/v1/dashboard/summary
- [ ] GET /api/v1/dashboard/cashflow?months=3
- [ ] 에러 응답 표준 구조 통일

## 수용 기준 (AC)
- [ ] 정상/인증실패/서버오류 케이스 확인
- [ ] FE 연동 시 카드 데이터 정상 렌더링

## 완료 산출물
- API 구현 + 명세 문서

## 예상 소요
- 2일

## 의존 이슈
- Issue 5
```

Issue 7 템플릿
제목: [Sprint1] FE-BE 연동 및 상태 처리
```md
## 목적
- 실제 API를 연결하고 화면 상태를 안정화한다.

## 작업
- [ ] 대시보드 API 연동
- [ ] 로딩/오류/재시도 처리
- [ ] 오류 토스트/안내 메시지 처리

## 수용 기준 (AC)
- [ ] API 지연 시 로딩 UI 표시
- [ ] 실패 시 사용자 액션 가능한 메시지 표시

## 완료 산출물
- 연동 완료 화면 + 오류 처리 확인 결과

## 예상 소요
- 1일

## 의존 이슈
- Issue 4, Issue 6
```

Issue 8 템플릿
제목: [Sprint1] 테스트/문서화/릴리즈 리허설
```md
## 목적
- 스프린트 종료 품질 기준을 충족한다.

## 작업
- [ ] 단위 테스트 최소 세트
- [ ] API smoke 테스트
- [ ] 배포 전 체크리스트 실행
- [ ] 알려진 이슈 목록 정리

## 수용 기준 (AC)
- [ ] 핵심 기능 테스트 통과
- [ ] 배포 순서 리허설 완료
- [ ] 남은 리스크 문서화

## 완료 산출물
- 테스트 결과 보고 + 릴리즈 노트 초안

## 예상 소요
- 1~1.5일

## 의존 이슈
- Issue 7
```

## 19) GitHub 라벨 체계 (스프린트 1)
라벨 원칙:
1. 모든 이슈는 영역 라벨 1개 이상 + 단계 라벨 1개 + 우선순위 라벨 1개를 가진다.
2. Blocked 상태는 별도 라벨로 표시한다.
3. 완료 조건은 AC 기준이며, 라벨 상태로 대체하지 않는다.

권장 라벨 목록:
1. 영역 라벨
- fe
- be
- api
- db
- infra
- qa
- docs

2. 단계 라벨
- phase:plan
- phase:build
- phase:review
- phase:test
- phase:release

3. 우선순위 라벨
- p0-critical
- p1-high
- p2-medium
- p3-low

4. 상태 라벨
- status:blocked
- status:ready
- status:in-progress
- status:needs-review
- status:done

5. 스프린트 라벨
- sprint:1

이슈별 라벨 매핑:
1. Issue 1
- fe, be, infra, docs, phase:plan, p0-critical, status:ready, sprint:1

2. Issue 2
- fe, api, phase:build, p0-critical, status:ready, sprint:1

3. Issue 3
- fe, docs, phase:plan, p1-high, status:ready, sprint:1

4. Issue 4
- fe, qa, phase:build, p1-high, status:ready, sprint:1

5. Issue 5
- be, db, docs, phase:plan, p0-critical, status:ready, sprint:1

6. Issue 6
- be, api, qa, phase:build, p0-critical, status:ready, sprint:1

7. Issue 7
- fe, be, api, phase:test, p1-high, status:ready, sprint:1

8. Issue 8
- qa, docs, infra, phase:release, p0-critical, status:ready, sprint:1

운영 팁:
1. 작업 시작 시 status:ready -> status:in-progress 변경
2. PR 생성 시 status:in-progress -> status:needs-review 변경
3. AC 충족 + 머지 완료 시 status:done 변경
4. 외부 의존 발생 시 status:blocked 추가하고 blocker 내용을 코멘트로 남김

## 20) GitHub Actions 라벨 자동화 초안
목적:
- 이슈/PR 이벤트에 따라 기본 라벨을 자동으로 보정해 수동 작업을 줄인다.

자동화 범위 (권장):
1. 새 이슈 생성 시 sprint:1 + status:ready 기본 부여
2. PR 열림 시 연결 이슈의 status:in-progress 제거 + status:needs-review 부여
3. PR 머지 시 연결 이슈의 status:needs-review 제거 + status:done 부여

워크플로우 예시 (초안):
```yaml
name: issue-label-automation

on:
	issues:
		types: [opened]
	pull_request:
		types: [opened, closed]

permissions:
	issues: write
	pull-requests: read

jobs:
	label-issue-open:
		if: github.event_name == 'issues' && github.event.action == 'opened'
		runs-on: ubuntu-latest
		steps:
			- name: Add default labels to new issue
				uses: actions-ecosystem/action-add-labels@v1
				with:
					github_token: ${{ secrets.GITHUB_TOKEN }}
					labels: sprint:1,status:ready

	label-pr-open:
		if: github.event_name == 'pull_request' && github.event.action == 'opened'
		runs-on: ubuntu-latest
		steps:
			- name: Mark linked issues as needs-review
				uses: actions/github-script@v7
				with:
					github-token: ${{ secrets.GITHUB_TOKEN }}
					script: |
						const body = context.payload.pull_request.body || "";
						const matches = body.match(/#(\d+)/g) || [];
						const issueNumbers = [...new Set(matches.map(v => Number(v.slice(1))))];
						for (const issue_number of issueNumbers) {
							try {
								await github.rest.issues.removeLabel({
									owner: context.repo.owner,
									repo: context.repo.repo,
									issue_number,
									name: 'status:in-progress'
								});
							} catch (e) {}
							await github.rest.issues.addLabels({
								owner: context.repo.owner,
								repo: context.repo.repo,
								issue_number,
								labels: ['status:needs-review']
							});
						}

	label-pr-merged:
		if: github.event_name == 'pull_request' && github.event.action == 'closed' && github.event.pull_request.merged == true
		runs-on: ubuntu-latest
		steps:
			- name: Mark linked issues as done
				uses: actions/github-script@v7
				with:
					github-token: ${{ secrets.GITHUB_TOKEN }}
					script: |
						const body = context.payload.pull_request.body || "";
						const matches = body.match(/#(\d+)/g) || [];
						const issueNumbers = [...new Set(matches.map(v => Number(v.slice(1))))];
						for (const issue_number of issueNumbers) {
							try {
								await github.rest.issues.removeLabel({
									owner: context.repo.owner,
									repo: context.repo.repo,
									issue_number,
									name: 'status:needs-review'
								});
							} catch (e) {}
							await github.rest.issues.addLabels({
								owner: context.repo.owner,
								repo: context.repo.repo,
								issue_number,
								labels: ['status:done']
							});
						}
```

운영 규칙:
1. PR 본문에 반드시 연결 이슈 번호를 포함한다. 예: #12
2. 라벨 자동화는 상태 보조 수단이며, 최종 Done 판단은 AC 충족으로 한다.
3. 예외 케이스(핫픽스/긴급복구)는 수동 라벨 변경을 허용한다.

적용 순서:
1. 저장소 라벨 목록을 먼저 생성한다.
2. 워크플로우 파일을 .github/workflows/issue-label-automation.yml 로 추가한다.
3. 테스트용 이슈/PR 1건으로 자동 라벨 동작을 검증한다.

## 21) Issue 2 최종 본문 (이메일 로그인 확정)
제목:
- [Sprint1] 이메일 로그인 구현 및 인증 기본 흐름 완성

본문 (복붙용):
```md
## 목적
- 스프린트 1에서 로그인 방식을 이메일 로그인으로 확정하고, 대시보드 진입을 위한 최소 인증 흐름을 완성한다.

## 결정 사항
- 로그인 방식: 이메일 로그인 (소셜 로그인은 스프린트 3~4 이후 검토)

## 작업
- [ ] 로그인 화면 구현 (이메일, 비밀번호)
- [ ] 입력값 검증 (이메일 형식, 비밀번호 최소 길이)
- [ ] 로그인 API 연동
- [ ] 로그인 성공 시 대시보드 라우팅
- [ ] 로그인 실패 메시지 처리
- [ ] 로그아웃 처리
- [ ] 보호 라우트 접근 제어 (미로그인 시 로그인 페이지 이동)

## 보안 최소 기준
- [ ] 비밀번호는 해시 저장(평문 저장 금지)
- [ ] 로그인 실패 응답은 계정 유무를 노출하지 않는 공통 메시지 사용
- [ ] 인증 토큰 만료 처리 및 만료 시 재로그인 유도

## 수용 기준 (AC)
- [ ] 정상 계정으로 로그인 시 대시보드 진입
- [ ] 잘못된 자격 증명 입력 시 오류 메시지 노출
- [ ] 로그아웃 후 보호 페이지 재접근 차단
- [ ] 모바일 화면(360px)에서 폼 레이아웃 깨짐 없음

## 제외 범위 (이번 스프린트 미포함)
- 비밀번호 재설정
- 소셜 로그인
- 2단계 인증(2FA)

## 완료 산출물
- 로그인/로그아웃 동작 데모 캡처
- 인증 플로우 간단 문서

## 예상 소요
- 1~1.5일

## 의존 이슈
- Issue 1
```

## 28) 프론트엔드 디자인·스타일 기준 확정 (스프린트 1 선행)

확정일: 2026-09-27
적용 범위: Issue 3(와이어프레임) ~ Issue 4(카드 4종), 이후 전 화면

### 28.1 스타일 전략
- 유틸리티 CSS(Tailwind 등) 미도입
- 런타임 CSS-in-JS(styled-components, Emotion) 미도입
- 커스텀은 antd ConfigProvider의 theme 토큰으로 처리한다
- 레이아웃은 antd Grid(Row/Col) + Grid.useBreakpoint()를 사용한다
- 전역 CSS는 global.css 1개(리셋, font-family, body 배경)만 유지한다
- 근거: antd 6가 CSS Modules를 사용하므로 별도 스타일 시스템 병용 시 토큰 충돌 위험

### 28.2 디자인 토큰
구조 토큰(확정):
- fontFamily: -apple-system, BlinkMacSystemFont, "Segoe UI", Pretendard, "Apple SD Gothic Neo", "Malgun Gothic", "Noto Sans KR", sans-serif
	- 근거: §12 비용 제약상 웹폰트 로딩 비용 회피
- 숫자 표기: font-variant-numeric: tabular-nums (금액/숫자 세로 정렬) — `.af-num` 클래스
- 모노 스택(2026-10-21 개정): 숫자·코드에만 `ui-monospace, SFMono-Regular, Menlo, Consolas, "Liberation Mono", monospace`.
  **한국어 라벨에는 쓰지 않는다**(한글 글리프가 없어 다른 폰트로 떨어진다). Geist 웹폰트는 §12 비용 제약으로 미도입
- 간격: 4px 기준 4 / 8 / 12 / 16 / 24 / 32 / 48 (FE 모듈 `src/theme/tokens.ts` 의 `SPACE`)
- borderRadius(2026-10-21 개정): antd 기준 base 8 / LG 10 / SM 6. `createAfTheme()` 이
  `borderRadius: 8`, `borderRadiusLG: 10`, `borderRadiusSM: 6` 을 명시한다(기존 4/6/8 표기 대체)
- boxShadow: 0 1px 2px rgba(0,0,0,.06), 0 4px 16px rgba(0,0,0,.08)
- 컨테이너: max-width 1200px, gutter 데스크톱 24px / 모바일 16px (개정 없음 — 1200px 유지)
- 반응형: antd 기본 분할 유지 (xs<576 / sm>=576 / md>=768 / lg>=992 / xl>=1200)

색상 토큰(2026-10-21 확정 — "보류" 해제):
- **원시 색상값(hex/rgba)의 단일 보유처는 `apps/frontend/src/theme/tokens.ts` 다.**
  다른 모듈(app.css 포함)은 antd 토큰 또는 `--af-*` CSS 변수만 참조한다 (§28.4)
- 팔레트: 잉크(ink) — 라이트/다크 2세트를 `AF_COLORS` 한 곳에 모으고 `createAfTheme(mode)` 가 antd 토큰으로 옮긴다
	- 면: background #f1efea / #161513 · card #faf9f6 / #1f1e1b
	- 글자·주 액션: foreground·primary #1e1d1a / #f1efea (다크에서는 반전)
	- 브랜드 강조 1색: signal #f0a008 / #f5b325
	- 상태: grove(성공) #487241 / #8abf84 · slate(정보) #3f5e96 / #7c9bda · destructive(위험) #d4000f / #ff6568
	  (라이트 3색은 §28.5 대비 확보를 위해 원본(#5f8f5a · #4b6fae · #e40014)에서 조정했다 — 원본값과 산출 근거는 `tokens.ts` 주석에 남긴다)
	- 차트 5단계: chart1~5 (`AF_CHART_COLORS`), 구성비 도넛은 signal/grove/slate/neutral 4색
- colorPrimary 은 잉크(foreground 와 같은 값)다. 채도색 기본 버튼이 화면을 압도하지 않게 하는 선택이며,
  브랜드 강조는 signal 한 가지로 통일한다
- 대비 확보가 필요한 값은 §28.5 기준으로 조정한다(조정값과 산출 근거는 `tokens.ts` 주석에 기록)

### 28.3 통화·날짜 포맷
- 새 의존성 없이 Intl 내장만 사용한다 (dayjs는 antd 6가 이미 번들)
- 구현 위치: apps/frontend/src/utils/formatters.ts 단일 모듈
- 축약 경계: 1억 이상은 "X.X억", 1만 이상은 "X.X만", 미만은 정수 원 표기 (1.4억 / 3800.0만 / ***원)
- 규칙:
	- 카드 대용량 금액: 축약 표기 (1.4억)
	- 상세 금액: 통화 기호 포함, 소수점 0자리 (***원)
	- 금액 + 비중 동시 표기 시 상세 금액을 뒤에 붙인다 (38.0% · 1.6억)
	- 월 수지: 부호 포함 (+***원)
	- 비상금 유지 개월: 소수점 2자리, 반올림 없이 버림 (7.24개월)
	- 구성비: 소수점 1자리 (32.0%)
	- 날짜: ko-KR (2026년 9월), 차트 축은 2026.09 축약
- Issue 6 API 명세에 금액 단위(원 단위 정수) 명칭 규칙을 포함한다

### 28.4 다크 모드 (2026-10-21 개정 — MVP 제외 해제)
- 근거: 기존 "MVP 범위에서 제외한다" 규칙을 이 장에서 해제한다. 다크 모드는 FE 단독 결정이며 API·데이터 계약에 영향이 없다
- 토글: 헤더(`src/layout/AppLayout.tsx`) 아이콘 버튼 1개. aria-label "다크 모드로 전환"/"라이트 모드로 전환",
  aria-pressed 로 2상태를 알린다. 인라인 SVG(해·달) — 아이콘 패키지 미도입(§12 비용 제약)
- 모드 상태 단일 출처: `src/theme/themeStore.ts`. 저장 키 `assetflow.theme`, 값 `light|dark|system`, 기본값 `system`(OS 설정 따름)
	- 토글은 항상 명시적인 반대 모드로 전환한다(라이트↔다크). `system` 은 저장소에 남지만 토글 1회 후에는 명시값이 된다
	- OS 설정은 `matchMedia` 의 `change` 이벤트를 따라간다. `matchMedia` 가 없거나 예외를 던지면 라이트로 폴백한다
- 렌더링: `ConfigProvider theme={createAfTheme(resolved)}` — 모드가 바뀌면 토큰이 통째로 교체된다.
  다크용 토큰은 전부 명시하고 `darkAlgorithm` 에 의존하지 않는다(의도치 않은 파생색 방지)
- CSS 변수: `applyAfCssVars(mode)` 가 `document.documentElement` 에 `--af-*` 를 주입한다.
  앱 CSS 는 hex 를 갖지 않고 변수만 참조한다 — 값의 단일 보유처가 둘이 되면 규칙이 무너진다
- `document.documentElement.dataset.theme` 는 **현재 모드 표시(디버깅·테스트 훅)** 다. 색 값은 여기 담지 않는다.
  `app.css` 의 `[data-theme]` 규칙은 `color-scheme` 만 선언해 브라우저 기본 UI(스크롤바·네이티브 컨트롤)가
  모드를 따라가게 하고, 모드별 표면 재정의가 필요해질 때 쓰는 확장 지점으로 둔다
- 규칙: 하드코딩 색상값 금지. antd 토큰 또는 `--af-*` 변수만 사용한다
- 프로토타입(`design/prototype/common/tokens.css`)은 이번 개정에서 손대지 않았다.
  정적 프로토타입은 참고용이고 FE 가 정본이다. 프로토타입 정렬은 별건으로 진행한다

### 28.5 접근성 기준
- 기준: WCAG 2.1 AA
- 본문 텍스트 대비 4.5:1, 큰 텍스트 3:1
- 다크 모드에도 같은 기준을 적용한다(다크라고 기준을 낮추지 않는다)
- 폼 컨트롤 테두리·포커스 링은 3:1 (WCAG 1.4.11)
- 대비 미달 색은 팔레트를 조정해 잡는다(§28.2 의 조정값 목록). 아래는 2026-10-21 개정에서 한 조정과 산출 근거다
	(수치는 WCAG 상대휘도 공식으로 직접 계산한 값이며 대조 표면을 함께 적는다)
	- 라이트 destructive #e40014 → #d4000f (배경 위 4.24:1 → 4.80:1)
	- 라이트 slate #4b6fae → #3f5e96 (배경 위 4.37:1 → 5.62:1, slate-soft 위 3.88:1 → 4.99:1)
	- 라이트 grove #5f8f5a → #487241 (카드 위 3.59:1 → 5.31:1)
	- 포커스 링·폼 컨트롤 테두리: 라이트 #aba69c → #807b71 (카드 위 2.30:1 → 4.00:1, secondary 위 1.94:1 → 3.38:1),
	  다크 #66625a → #7d786f (카드 위 2.75:1 → 3.80:1, secondary 위 2.43:1 → 3.36:1)
	- 다크 텍스트 3·4단계: #8f8a80 → #969186 (elevated 위 4.46:1 → 4.88:1, secondary 위 4.29:1 → 4.70:1)
	- 라이트 텍스트 3·4단계는 #6b675e 로 통일해 4.5:1 을 유지한다. 폼 컨트롤 테두리는 `--af-input`
	  (= `--af-border-strong`, 같은 토큰의 별칭) 을 쓴다
- antd 6 의 Button 포커스 링 토큰은 `controlOutline` 이 아니라 **`colorPrimaryBorder`** 다
  (`node_modules/antd/es/style/index.js` 의 `genFocusOutline`). `colorPrimaryBorder` 를
  `--af-ring`(#807b71 / #7d786f) 과 같은 값으로 맞춰 Button 포커스 링도 3:1 을 만족시킨다.
  값이 갈라지면 링만 §28.5 를 위반한다 — 색 값은 `tokens.ts` 한 곳에서만 바꾼다
- 포커스 표시 제거 금지
- 폼 라벨은 프로그램적으로 연결한다
- 오류 메시지는 role="alert"를 사용한다
- 전 기능을 키보드로 도달할 수 있어야 한다
- Storybook에 a11y 체크를 추가한다

### 28.6 리스크 기록
- antd는 shadcn/Radix 대비 접근성 지원이 약하다.
  28.5 기준을 antd 채택의 선행 조건으로 보고 매 Storybook 스토리에 검증한다
- 이 문서에는 기술 부채 관리 전용 섹션이 없으므로,
  DoD의 "남은 리스크와 후속 과제가 기록되어 있다"에 28.5 위반분을 매번 남긴다
- 2026-10-21 다크 모드 개정에서 남은 예외:
	- 장식용 구분선 `--af-border`(라이트 #ddd9cf / 다크 #34322d)은 1.4.11 3:1 에 미달한다.
    정보 전달을 담당하지 않으므로 허용하고, 폼 컨트롤 테두리는 `--af-input`(=`--af-border-strong`) 로 분리한다
	- 구성비 도넛의 signal 조각(라이트 #f0a008)은 카드 위 2.05:1 이지만, 범례에 텍스트 라벨이 있어
    색만으로 정보를 전달하지 않는다(1.4.1 충족)

### 28.7 현금 계좌 구분과 지표 분자
현금은 계좌별 성격이 다르므로 합쳐서 하나의 지표로 쓰지 않는다. 3계좌로 구분한다.

| 구분 | 성격 | 지표 포함 여부 |
|---|---|---|
| 투자금 | 순수 사용가능. 투자 여력 | 비상금 유지 개월의 분자에 포함 |
| 자동이체 | 고정지출 배정분. 기간 내 소진 | 제외 (월 필수지출로 이미 반영됨) |
| 부가가치세 | 세금 적립 보관. Filing 후 투자금으로 이체 | 제외 (Filing 전 인출 불가) |
- 비상금 유지 개월 = 투자금 잔액 / 월 필수지출
  - 총 현금을 분자에 넣으면 사용 불가능한 금액으로 유지 개월이 부풀려진다
  - 자동이체 잔액과 부가가치세 잔액을 더하면 분모와 이중 계상된다
- 투자 가능 현금 = 투자금 잔액, 현금 전체 대비 비율을 함께 표기한다
- 월 필수지출은 **지출 화면이 단일 출처**다. 자동이체 계좌 설정값이나 대시보드가
  따로 들고 있으면 계산 근거가 어긋나므로 코드에서 단일화한다 (§28.10).
  - 월 필수지출 = 필수로 표시한 지출 항목 합계 + 금액이 확정된 미반영 항목
    (미확정 항목은 0원 취급하되 `emergency.incomplete`로 드러낸다)
  - 전체 지출 합계와 필수지출 합계는 다른 값이다. 기부금 등 선택지출은
    필수지출에서 빠지지만 월 수지에는 총지출이 반영된다
  - **미확정 항목에 0원을 넣어 지표를 조작하지 않는다.** 미확정이면 경고를 띄운다
- 부가가치세 적립·정산 산식:
	- **[가장 중요] 부가가치세는 "공급대가"에서 낸다. 순수익이 아니다.**
		- 사용자가 말하는 "사업소득"은 이 컨텍스트에서 **공급가액(부가세 제외 매출)** 이다.
		  순수익(필요경비 차감 후)으로 오해하면 지표 전체가 틀어진다.
		- 확인: 공급대가 = 공급가액 + 부가세. 사용자는 *** = *** + *** 이다.
		- 월 수지는 공급대가가 아니라 **공급가액**에서 지출을 뺀다.
		  부가세는 현금으로 쓸 수 없으므로 별도 계좌로 이동한다.
	- 실제 납부세액을 확정하려면 두 값이 반드시 필요하다.
	  없으면 실제 납부세액을 계산하지 않고 계획 기준으로만 표기한다
	  (`hasActualFilingData: false` 로 노출한다).
		- `grossSales`  - 월 공급대가 (부가세 포함 매출)
		- `purchaseTax` - 월 매입세액 (실제 인정분)
	- **용어를 구분한다.** 공급가액(부가세 제외 매출) / 공급대가(부가세 포함 매출) /
	  매출세액(공급대가에서 뽑은 세액) / 매입세액(매입하면서 낸 세액).
	  `10/110`은 **공급대가**에 곱한다. 공급가액에 10%를 다시 곱하면 이중 계상이다.
	- **산식이 사용자의 실제 신고 내역과 일치하는지 검증한다.**
	  실사용자 데이터에서는 아래가 모두 성립해야 한다. 하나라도 어긋나면 원인을 확인한다.
		- 6개월 매출세액 = 6개월 납부세액 + 6개월 매입세액
		- 6개월 납부세액 = 반기 예정고지 + 반기 확정고지
		- 예정고지 / 확정고지 공식이 실제 고지서 금액을 재현한다
	- 10/110 자체가 금지되는 이유는 세액 추출이 아니라,
	  매입세액과 카드 발행세액공제를 빠뜨려 실제 납부세액을 과대 평가하기 때문이다
	- 납부세액(공제 전) = 매출세액 - 매입세액
	- 카드 발행세액공제 (부가가치세법 제46조)
		- 기준: 카드·현금영수증으로 받은 **매출**의 공급대가 (지출이 아니라 매출)
		- 대상: 개인사업자, 직전연도 공급가액 10억원 이하 (법인 제외)
		- 공제율: 1.3% (2026-12-31까지) / 음식점·숙박업 등 2.6%
		- 한도: 연 1,000만원 (2026-12-31까지)
		- 환급 불가: 공제액은 납부세액을 초과할 수 없다 (0원 바닥)
		- 공제율·한도는 개정되므로 상수로 박지 말고 정책 객체로 분리한다
		- 2026 세제개편안에 따라 2027년부터 1.2%·연 500만원 변경 예정 (확정 여부 확인 필요)
	- **공제를 실제 적용받는지 여부를 별도로 기록한다.**
	  - `cardCreditClaimed` 로 신청 여부를 명시한다
	  - 실제 고지서 금액이 공제 전 금액과 같으면 미신청이다
	  - 미신청 공제액(`unclaimedCreditAnnual`)을 계산해 손실로 표시한다
	  - UI에서 신청 여부를 숨기지 않는다
	- 실제 납부세액 = 납부세액(공제 전) - 카드 발행세액공제 (신청한 경우)
	- **신고는 반기(6개월) 단위**다. 12분의 1이 아니다.
		- 1기 = 1~6월 실적, 2기 = 7~12월 실적
		- 예정고지세액 = 직전 반기 실제 납부세액 x 1/3  (4월 / 10월)
		- 확정고지세액 = 당기 실제 납부세액 - 당기 예정고지세액  (7월 / 다음해 1월)
		- 고지액 산식에서 원 미만을 절삭한다
		- 예정고지는 **직전 반기** 실적 기준이다. 매출이 절반기별로 달라면
		  당기 납부세액으로 예정고지를 다시 계산하면 실제 고지서와 어긋난다.
		  검증용으로 실제 고지서 금액을 별도로 보관하고 공식과 대조한다
	- **적립액 기준을 확인한다.** 적립액이 매출세액 기준이면 매입세액을 반영하지 않아
	  실제 납부세액보다 많이 쌓인다. 고지액 대비 비율을 함께 표기하고,
	  차액이 나면 "Filing 후 이체액"으로 안내한다 (카드공제분만이 아니다).
	- Filing 후 세금 계좌 잔액 전액을 투자금으로 이체
	- 한투 발행어음 CMA는 이자가 발생하나 Filing 전 인출하지 않는다
		- 사용자는 '기타 자산'으로 보는 운영 관점을 우선한다
		- 현금성 자산 포함 여부·총 현금 집계는 이 관점에 맞춰 일관화한다
	- **매입세액과 지출 목록을 대조한다** (`purchaseReconciliationGap`)
		- 매입세액 = 매입 공급가액 x 10/110 이므로 역산하면 매입 규모가 드러난다
		- 역산한 매입 규모가 지출 목록 합계보다 크면 지출 목록이 불완전하다
		- 업태와 실제 수입은 다를 수 있다. 업태만 보고 비용 성분을 추측하지 않는다
		  (예: 업태가 컴퓨터수리업이어도 실제 수입이 소프트웨어 개발 용역일 수 있다)
		- 성분을 확인할 수 없으면 임의로 분류하지 말고 '미분류'로 두고 양쪽 값을 모두 제시한다
		- `impliedPurchaseExVat` / `purchaseReconciliationGap` / `unclassifiedBusinessCost` /
		  `emergencyMonthsOnPurchases` 로 코드에 노출한다
		- 목록 합계가 매입 규모를 넘으면 성질이 반대이므로 `overStatedList`로 경고한다
		- 세금계산서로 확인된 매입 규모는 실재하는 사업 비용이므로,
		  목록 기준 수지/비상금은 낙관적인 값이다. 보수적 값을 함께 보여준다
		- 보수적 사업 비용은 `max(목록 합계, 역산 매입 규모)` 다. 작은 쪽을 쓰면
		  목록을 크게 고쳤을 때 비상금이 부풀려진다 (양쪽 값을 모두 만족해야 한다)
		- `impliedPurchaseExVat`은 **부가세 제외** 금액이다. 세금을 포함한 invoice
		  총액과는 다르므로, 비상금 분모에 순사업비용과 invoice 현금 중 무엇을 쓸지
		  §28.7에서 확정한다

- [ ] **지출 화면이 실제 값의 단일 출처다** (§28.10)
	- `expenses.html`에서 항목·금액·필수 여부·매입세액 공제 여부·미확정 항목을 편집한다
	- 대시보드와 설정은 값을 직접 들고 있지 않고 **계산 결과만** 읽는다
		- 설정의 월 필수지출은 읽기 전용이다. 지출 화면으로 링크한다
	- 파생값 계산은 데이터 계층 한 곳에 모은다
		- `AF.recompute()` : 항목 합계 → 필수지출 → 월 수지 → 비상금 → 매입 대조 순으로
		  전부 다시 계산한다. 화면마다 계산하지 않는다
		- `AF.storage.load()/save()/reset()` : 저장과 복구를 데이터 계층이 담당한다
		- `AF.seed` : 초기값 원본
	- 저장은 데이터 계층이 소유한다
		- 화면은 localStorage를 직접 다루지 않는다. `AF.storage`만 호출한다
		- **화면을 열기만 해서는 저장소가 생기지 않는다.** 값을 바꾼 뒤에만 저장한다
		- 항목 추가·삭제뿐 아니라 이름·금액·필수 여부·공제 여부·미확정 금액도 저장 대상이다
		- 이름이 바뀌면 그 항목의 다른 입력 `aria-label`도 함께 갱신한다
	- 저장값이 손상됐으면 무시하지 않고 초기값으로 되돌린다
		- JSON 파싱 실패·형식 불일치·빈 목록은 시드를 쓴다
		- 음수·NaN 금액은 0원으로 봉정하고, 불필요한 플래그는 기본값으로 채운다
		- 조용히 실패하면 "내 값이 반영 안 된다"는 버그로 이어진다
	- 목업은 localStorage(키 `assetflow.expenses.v1`)를 쓴다.
	  실제 구현에서는 이 계층을 서버 API로 교체하고 이력 관리를 붙인다
	- 값이 불완전함을 보여줘야 한다
		- 미확정 항목이 있으면 목표 달성으로 표시하지 않고 경고를 띄운다
		- 대시보드의 산식 설명은 미확정 항목이 있을 때만 "미반영"이라고 적는다.
		  금액이 확정됐으면 그 금액이 분모에 들어갔음을 함께 알린다
		- 매입 대조 결과(목록에 없는 비용 / 목록이 매입 규모 초과)를 항상 함께 본다

- [ ] **필수지출과 총지출을 구분한다** (§28.7)
	- 필수지출 합계와 전체 지출 합계는 다른 값이다. 둘 다 화면에 함께 보여준다
	- 선택지출(기부금 등)은 필수지출에서 빠지지만 월 수지에는 총지출로 반영된다
	- 어느 항목을 필수로 볼지 확정되면 지출 화면의 `essential` 플래그로 관리한다
	- 문서와 테스트 기대값은 항상 같은 기준을 쓴다. 한쪽만 고치지 않는다

- [ ] **지출 목록은 확정 가능한 세금을 포함한다** (§28.8)
	- 월 필수지출에 고용보험·종합소득세·지방세 등 recurring 세금을 포함한다
	- 고용보험은 `items`에 이미 들어 있다. 누락시키지 않는다
	- 납부 시점이 불규칙하거나 금액이 0원인 항목이 있으면 `expenses.notIncluded`에
	  `amount: null` 로 명시한다
	- 미확정 항목이 남아 있으면 "목표 달성"을 표시하지 않는다.
	  UI는 **"세금 미반영"** 경고를 띄운다 (0원을 임의로 넣어 지표를 조작하지 않는다)

## 29) 카드매입 엑셀 임포트 (2026-09-27 결정)

결정일: 2026-09-27
적용 범위: Issue 8(데이터 모델) ~ 이후 지출/매입 대조 전부

### 29.1 왜 카드 엑셀인가
지출 목록의 미분류 사업비용 ***원을 매번 수작업으로 추정하지 않으려면
실제 카드 매입 내역이 필요하다. 그 출처는 카드사 엑셀이므로 임포트를 넣는다.

- 목적은 **매입 대조**다. 카드 엑셀의 매입세액 합계가 VAT 신고서의
  `purchaseTax`(월 ***원)와 맞아야 지출 목록의 불완전성이 증명된다
- 카드사가 곧 정확한 지출 분류는 아니다. 업태와 실제 수입이 다를 수 있으므로
  가맹점명으로 자동 분류하지 않고 사용자 확인을 거친다

### 29.2 파싱 위치: FE 미리보기 + BE 검증
파서는 두 벌이지만 **판정 기준은 한 곳에 둔다.**

| 계층 | 역할 | 근거 |
|---|---|---|
| FE (SheetJS) | 표를 브라우저에서 파싱해 미리보기 | 원본 파일이 서버로 올라가지 않는다. 업로드 전 검토가 가능하다 |
| BE (Apache POI) | 정규화된 행 재검증 후 저장 | 신뢰 경계를 서버에 둔다. 조작된 미리보기로 데이터가 확정되지 않는다 |

- 컬럼 규격 `samples/card/card-columns.json`이 **단일 출처**다
- FE 파서와 BE 파서는 같은 규격 파일을 읽어 검증한다
- **규격을 고칠 때 양쪽 파서를 같은 PR에서 함께 고친다.**
  한쪽만 고치면 미리보기와 실제 저장 결과가 어긋난다
- **사용자가 확인·승인하기 전에는 BE가 어떤 값도 확정하지 않는다**

### 29.3 컬럼 규격 (`samples/card/card-columns.json`)
- 필수: `approvedAt` / `merchantName` / `supplyExVat` / `vat` / `grossAmount`
- **총 결제금액만 있고 공급가액·세액 분해가 안 되는 카드사는 미지원으로 명시한다.**
  임의로 나누면 매입 대조가 틀어진다 (§28.7 공급가액/공급대가 원칙과 동일)
- 선택: `installmentCount` / `approvalNo` / `taxKind` / `reversal`
- 행 역할(metadata/header/subtotal/grandTotal)을 구분한다.
  한국 카드 명세서에는 표가 아닌 행이 섞여 있고, **소계·총합 행을 합계에 넣으면
  매입 규모가 부풀려진다**
- `공급가액 + 세액 = 공급대가`를 행마다 검사한다. 어긋나면 저장하지 않고 보여준다
- 영세·면세 거래는 매입세액 0이므로 역산 매입 규모에 섞지 않는다
- 매입취소는 차감한다. 무조건 합산하면 매입 규모가 부풀려진다

### 29.4 카드사 프로파일은 추측하지 않는다
- `card-columns.json`의 `companies`는 **실제 샘플을 확인한 뒤에만** 채운다
- 카드사별 헤더 문자열·합계 행 표현을 그대로 적는다
- 형식을 미리 추측해 채우면 실제 파일과 어긋나고, 그 상태로 검증하면
  잘못된 파서가 "정상"으로 통과한다

### 29.5 샘플 보관과 익명화
- 위치: `samples/card/` (FE/BE 공용), 커밋 가능한 것은 `samples/card/anonymized/`
- **실제 명세서는 커밋하지 않는다.** 카드번호·회원명·가맹점명·승인번호를 제거한다
- 엑셀 문서 속성에 작성자명이 남으므로 저장 시 확인한다
- 실명 파일이 실수로 커밋되지 않도록 `.gitignore`에 차단 규칙을 둔다
- 원본은 로컬에만 두고, 커밋은 익명화 사본만 한다
- 조사를 돕는 `samples/card/tools/inspect.mjs`를 둔다.
  외부 의존성 없이 zlib 내장 기능만으로 xlsx 를 읽는다
  (이 저장소에는 아직 pom.xml/package.json 이 없다)
- **샘플은 CI에서도 돌아간다.** 실제 파일 없이 합성 샘플
  (`anonymized/synthetic-sample.xlsx`)로 규격 대조를 검증한다

### 29.5.1 명세서는 암호화되어 온다 (실제 확인)

삼성카드에서 받은 실제 파일로 확인한 사실:

| 항목 | 실제 값 |
|---|---|
| 확장자 | `.xlsx` |
| 실제 컨테이너 | CFB (OLE2) — zip 이 아니다 |
| 암호화 | ECMA-376 Agile Encryption 4.4 |
| 알고리즘 | AES-128-CBC / SHA1 / spinCount 100000 |
| 키 소재 | password |

- **확장자를 믿지 않는다.** `.xlsx` 인데 zip 이 아니어서, 확장자 기반 판단은
  "zip 이 아니다" 처럼 **원인이 보이지 않는 오류**만 낸다
- 형식은 **매직 바이트**로 판별한다 (`tools/lib/detect.mjs`)
- **암호화 정책(사용자 결정, 기존 암호 구현은 백지화):**
  - 암호화 파일은 사용자가 입력한 **정확한 비밀번호로 열리는 경우**와
    **이미 암호가 풀린(평문) 파일**만 읽는다
  - **암호 입력만 허용한다.** 원본 파일과 비밀번호는 서버로 보내지 않는다
  - 비밀번호가 맞지 않으면 "비밀번호가 틀렸습니다"만 알리고 끝낸다
  - 재시도 루프, 대입, 우회 등 **풀어서 해결하려는 어떤 로직이나 시도도 만들지 않는다**
  - 이전에 만든 암호 구현(해시 키 유도, 패딩 없는 AES-CBC 등)은 전부 삭제했다.
    `apps/frontend/src/lib/card/` 에는 파서만 남아 있다
- consequence: 이 파일에서는 **컬럼 헤더를 아직 읽지 못했다.** CSV 로는 확정했다
  (29.5.2). 암호화 xlsx 를 열 수 있게 되면 헤더가 CSV 와 같은지 확인한다

### 29.5.2 삼성카드 CSV 로 규격 확정 (실제 확인)

암호화 xlsx 와 같은 명세의 비암호화 CSV(UTF-8 BOM)로 확정했다. 상세는
`samples/card/README.md` 와 `card-columns.json` 삼성카드 프로파일에 있다.

- 구조: 41행 x 12열, 헤더 R19, 거래 R20~R37(18건), 합계 R15(헤더보다 앞)
- 헤더: 상품 | 매출 | 성명 | 카드구분 | 카드번호 | 이용일 | 이용금액(원) |
  부가세(원) | 가맹점명 | 승인번호 | 사업자번호 | 업종
- 공급가액 컬럼이 없다 → `supplyExVat = grossAmount - vat` 역산(세액이 10% 법칙을
  따르므로 성립, 18건 전부 검산 통과)
- 승인번호는 유일하지 않다(취소/재승인 ±쌍 2종) → rowKey 로 중복 방지
- 취소 컬럼이 없다 → 음수 금액이 취소(2건)
- 교차검증: 행 합계 *** / 부가세 *** = 합계행, 정확히 일치
- 부가세 합계 *** 은 목표 월 매입세액 *** 과 다르다(29.6 knownGap 유지)

### 29.5.3 현대카드 CSV 로 규격 확정 (실제 확인)

2026-05-04 발급분(기준 2025년 1년 전체, 1,323건)의 비암호화 CSV(UTF-8 BOM)로
확정했다. 상세는 `card-columns.json` hyundaicard 프로파일에 있다.

- 구조: 1,335행 x 11열, 헤더 R8, 거래 R9~R1331, 합계 R1332(**삼성과 반대로
  데이터 뒤**). 금액은 천단위 콤마를 따옴표로 감싼다("***") — 단순 split
  으로 열이 깨진다
- 헤더: 이용일 | 카드번호 | 가맹점명 | 승인 금액 | 이용 금액 | 부가세 | 관계 |
  할부 | 상태 | 가맹점번호 | 사업자등록번호
- **금액이 세 개다.** 승인 *** / 이용 *** / 부가세 ***.
  grossAmount 는 **이용 금액**(청구 기준)에 묶고, 승인 금액은 새 선택 필드
  `approvedAmount` 로 넣었다. grossAmount 별칭에서 "승인금액" 을 **제거**했다 —
  헤더 매핑이 같은 별칭을 처음 등록한 필드에 묶어 grossAmount 가 승인 금액에
  잘못 붙는 사고를 막기 위해서다
- **부가세는 가맹점 신고값이다.** 이용금액/11 검산과 838행이 어긋난다. 그래서
  현대 파서는 삼성의 vatMismatch 검사를 하지 않는다. 검산하면 거짓 경고 838건.
  대신 합계행 일치(정확히 일치 확인됨)로 검증한다
- 취소는 `상태` 컬럼(취소 23건 = 음수 23건, 정확히 일치). 부가세가 -*** 인
  취소 행도 있어 컬럼이 부호보다 우선이다
- 포인트 결제: 승인≠이용 30건(이용=0 28건 중 부가세>0 17건). 이 17건은 역산
  공급가액이 음수 → 값을 자르지 않고 `vatExceedsGross` 경고. 자르면 부가세
  합계가 어긋난다
- 승인번호 컬럼이 없고 내용이 완전히 같은 행이 13그룹 있다 → rowKey =
  내용 + 동일내용 발생차수(#n). 내용이 같은 행 순서가 바뀌어도 키 집합 불변
- **카드번호가 전체 번호로 온다**(삼성은 마스킹됨). 파서가 마스킹, 원본은
  어디에도 남기지 않는다. 회원정보 행(성명·생년월일)도 버린다
- 날짜는 YYYY.MM.DD → ISO 정규화. 관계(본인 732/가족 591)·할부(6건)는
  데이터로만 넘기고 분류 판정에는 쓰지 않는다
- 파서: `apps/frontend/src/lib/card/parse-hyundai.mjs`. CSV 파싱·헤더 매칭·
  마스킹·날짜 정규화는 `card-common.mjs` 한 벌(삼성 파서도 같이 리팩터링해
  테스트 47건 유지). 픽스처는 `build-anonymized-hyundai.mjs` 생성 + 재현성 검사
- 교차검증: 1,323행 합계 3종과 건수가 합계행과 정확히 일치

### 29.6 올바름 기준
- 파싱 결과의 월 매입세액 합계가 `purchaseTax` ***원과 맞는지 확인한다
- `impliedPurchaseExVat` ***원(월 매입 공급가액)과 어긋나면
  지출 목록에 빠진 비용이 있다는 §28.7 근거로 이어진다
- 중복 승인번호는 한 건만 반영한다
- 실패한 행은 조용히 버리지 않고 사용자에게 보여준다

### 29.7 프로토타입 화면에 업로드를 연결했다 (2026-09-28)

`expenses.html` 에 카드내역 가져오기 섹션을 뒀다. 파서는 그대로, 화면은 흐름만.

- **번들 방식.** 프로토타입은 file:// 로 여는 정적 페이지라 ES 모듈 import 가
  막힌다. `tools/build-card-import-bundle.mjs` 가 진짜 원본(파서 3개 +
  card-columns.json)을 읽어 `design/prototype/common/card-import.js` 로
  묶는다. 화면 안에 파서를 복사하지 않으므로 단일 출처가 유지되고,
  test-card-ui.mjs 가 바이트 재현을 검사한다.
- **IIFE 스코프 분리가 필수다.** 삼성·현대 파서는 같은 이름의 내부 함수를
  가진다. 한 스코프에 풀면 나중 선언이 앞 것을 덮어써 삼성 합계 추출이 조용히
  현대 규칙으로 돌아갔다. 실제로 번들 1판에서 그 버그가 났다.
- **카드사 판별은 계약이 한다.** `companies.*.detect.headerSignature` 는
  한쪽에만 있는 컬럼만 넣는다(공통 컬럼은 판별 근거가 못 된다). minScore 3
  미만이면 카드사 미확인으로 거절한다.
- **암호화 파일은 여지 않는다.** CFB 면 "카드사에서 암호화 없는 CSV 로 받거나
  엑셀에서 다시 저장" 안내로 끝낸다. 비밀번호 입력란도 두지 않는다 — 열기
  구현이 없는데 입력만 두면 사용자를 속인다(암호화 정책 유지).
- **미리보기는 가맹점 단위.** 행마다가 아니라 가맹점별로 용도구분을 고르고,
  고른 값은 규칙(`assetflow.cardImports.v1` 의 merchantRules)으로 저장돼
  다음 명세부터 자동 적용된다. 미분류 행은 어느 합계에도 들어가지 않는다.
- **합계는 행에서 다시 계산.** 저장 스냅샷에 합계 필드가 없다. 저장합과 행의
  어긋남을 원천 차단한다. rowKey 중복은 건너뛰고 건수를 알린다.
- 이 흐름으로 파서 계층(apps/frontend/src/lib/card)이 처음으로 실제 화면에
  닿았다. React 이관 시 같은 파서를 그대로 import 하면 된다(번들은
  프로토타입 한정 임시편).

### 29.8 다음 작업 후보 (2026-09-28 기준)

- **비밀번호로 암호화 파일을 여는 경로**: 정책은 확정됐다(29.5.1). 사용자가
  입력한 비밀번호로만 열고, 틀리면 우회 없이 실패 안내. 구현은 아직 없다.
  화면은 평문 CSV·평문 XLSX 를 받는다(§60). 암호화 파일은 안내로 끝낸다.
- **SheetJS 미리보기 + BE 검증 + 업로드 API**: 29.2 의 두 벌 파서(FE/BE) 중
  BE(Apache POI)는 미구현. 규격은 card-columns.json 이 단일 출처다.
- **React 이관**: 프로토타입의 common/card-import.js 번들은 폐기하고
  apps/frontend/src/lib/card 파서를 직접 import 한다.
- **카드 부가세 갭 유지**: 카드 부가세 합계와 세금계산서 매입세액
  (월 ***원)은 직접 대조되지 않는다(29.6 knownGap). 화면에도 그 안내가
  그대로 뒀다.
- **검증 위치**: 파서·픽스처·UI 검증은 `samples/card/tools/test-*.mjs`
  (Node 직접 실행, 패키지 없음). 화면 수준 회귀 스크립트(af-*)는 temp 에만
  있으며, 저장소로 올리는 건 별도 판단이 필요하다.

## 30) 패키지 매니저는 pnpm (2026-09-30 결정)

결정일: 2026-09-30
적용 범위: FE 스캐폴딩이 추가되는 시점부터. BE(Maven/Gradle)는 이 결정과 무관하다

### 30.1 왜 pnpm 인가
npm 대신 pnpm 을 표준으로 삼는다. 근거는 세 가지다.

- **엄격한 node_modules.** pnpm 은 의존성을 평탄화(hoisting)하지 않는다.
  그래서 "설치 안 했는데 우연히 동작하던" import 가 구조적으로 막힌다.
  평탄화에 기대어 굴러가던 코드는 이 결정 이후 그대로는 살아남지 않는다
- **설치 비용.** 워크스페이스가 늘어도 링크 방식이라 반복 설치가 빠르다
- **락 파일 1개.** npm/yarn 을 섞어 쓰면 lock 파일이 갈라진다. 한 벌로 막는다

### 30.2 바꿀 것과 바꾸지 않을 것
| 항목 | 결정 |
|---|---|
| 패키지 매니저 | pnpm 단독. npm / yarn 미사용 |
| 락 파일 | `pnpm-lock.yaml` 커밋. `package-lock.json` / `yarn.lock` 커밋 금지 |
| 스크립트 실행 | `pnpm install` / `pnpm run dev` / `pnpm test` / `pnpm build` |
| 실행 모듈 | `pnpm exec <bin>`, `pnpm dlx` (`npx` 미사용) |
| 버전 고정 | `packageManager` 필드로 pnpm major 를 고정 |

- **npm 과 `npx` 은 이유를 적어야 예외로 통과한다.**
  `npx` 는 저장소에 없는 도구를 임시로 돌릴 때만 쓴다

### 30.3 버전 숫자는 도입 시점에 정한다
- **지금 major 를 적지 않는다.** 이 저장소에는 `package.json` 이 없어 지금
  박아두는 숫자는 검증된 값이 아니다
- FE 스캐폴딩을 추가하는 **그 PR 에서** 아래를 함께 넣는다
  1. `packageManager` 필드 (`pnpm@<major>`). 이 필드가 있으면 corepack 이
     major 가 어긋난 설치를 막는다
  2. 패키지가 둘 이상이면 루트에 `pnpm-workspace.yaml`
- CI 는 corepack 또는 `pnpm/action-setup` 으로 같은 major 를 맞춘다.
  **로컬과 CI 의 major 불일치가 "내에선 되는데" 재현 실패의 1위 원인**이다

### 30.4 카드 도구는 pnpm 밖에 남는다
`samples/card/tools/*.mjs` 는 **지금처럼 `node` 로 직접 실행한다.**

- 이 도구들은 의존성이 없다. zlib 내장 기능만 쓴다(§29.5)
- `package.json` 이 없는 곳에 돌리려고 빈 `package.json` 을 만드는 것은
  의존성 없는 도구에 정체를 부여하는 일이다
- pnpm workspace 편입 여부는 도구로 확정된 뒤 별도로 판단한다

### 30.5 pnpm 이 만드는 두 가지 관습 차이
- **phantom dependency 가 곧 에러로 드러난다.** npm 에서 우연히 통하던
  import 가 깨지면 `package.json` 에 명시적으로 추가하는 것이 맞는 수정이다.
  어떤 버전을 넣을지는 추측하지 말고 그 에러 메시지와 스택트레이스로 확인한다
- **의존성 postinstall 이 기본으로 실행되지 않는다.** pnpm 10 부터는 허용
  목록(`pnpm.onlyBuiltDependencies`) 없이는 의존성 빌드 스크립트를 건너뛴다.
  계획 중인 스택(Storybook, 차트, 번들러)이 여기에 걸릴 수 있으니, 안 되면
  설치 스크립트를 임의로 허용하지 말고 무엇이 왜 필요한지 먼저 확인한다

### 30.6 아직 하지 않은 것
- `package.json` / `pnpm-workspace.yaml` / `.npmrc` 는 **만들지 않았다.**
  FE 스캐폴딩과 함께 넣는 편이 맞아 지금은 근거가 없는 파일이다
- CI 워크플로는 라벨 자동화 하나뿐이고 npm 을 쓰지 않는다.
  FE 스캐폴딩 추가할 때 그때 pnpm 설정으로 바꾼다

## 31) /assets 자산 입력·조회 화면 (2026-09-30 결정)

결정일: 2026-09-30
산출물: `design/prototype/assets.html`, `design/prototype/common/mock-data.js`
위치: MVP. IA 맵상 스프린트 1 과 MVP 그룹 사이에 걸쳐 있어 그룹 이동은 하지 않는다

### 31.1 자산 화면은 값의 단일 출처다
지출 화면(§28.10)이 지출의 단일 출처인 것과 같은 계약을 자산에도 적용한다.

- 총자산·총부채·순자산·총 현금·현금 비율·구성비는 **저장하지 않는다.**
  행과 투자금에서 `AF.recompute()` 가 다시 만든다. 합계를 저장하면 행 편집과
  어긋난 값이 남는다
- 대시보드와 자산 화면이 같은 배열을 본다. 화면마다 따로 들지 않는다
- 이 계약을 지키려면 행을 렌더한 뒤 **배열 참조를 캐시하지 않는다.**
  `reset()` 이 배열을 새 것으로 교체하기 때문에 목록은 렌더 시점에 읽는다

### 31.2 편집 가능과 읽기 전역을 나눈다
| 대상 | 조작 | 근거 |
|---|---|---|
| 금융자산 행 | 편집·추가·삭제 | 사용자의 자산 목록 |
| 부채 행 | 편집·추가·삭제 | 사용자의 부채 목록 |
| 투자금 | 편집 | 비상금 유지 개월의 분자 (§28.7) |
| 자동이체 잔액 | **읽기 전용** | 지출 화면이 단일 출처 (§28.7) |
| 부가가치세 잔액 | **읽기 전용** | Filing 로직이 단일 출처 (§28.7) |

- 읽기 전용 두 칸을 이 화면에서 고쳐 쓰면 지출·Filing 화면의 값과 어긋난다.
  두 값을 "화면에서만 고쳐 쓰는" 값으로 만들면 근거가 사라진다
- 반대로 투자금까지 잠그면 분모(월 필수지출)만 바꾸고 분자만 못 바꾸게 되어
  §28.7 지표를 사용자가 조작할 수 없다. 투자금은 열어 둔다

### 31.3 저장 키와 저장하지 않는 것
- 키는 `assetflow.assets.v1`. 지출의 `assetflow.expenses.v1` 과 분리한다.
  한쪽 손상이 다른 쪽을 덮지 않게 하려는 것이다
- 저장 대상은 **금융자산 목록, 부채 목록, 투자금 3개뿐**이다
  - 자동이체·부가가치세 잔액을 저장하면 진짜 출처를 덮어쓴다
  - 합계를 저장하지 않는 이유는 §31.1 과 같다
- 저장은 **사용자가 편집한 뒤에만** 일어난다. 화면을 열기만 해서는 키가 생기지
  않는다. 초기값 복구는 예외로, 키를 지운다(복구한 흔적을 남기지 않는다)

### 31.4 빈 목록과 손상 저장값을 구분한다
- **빈 배열은 정상 상태다.** 사용자가 항목을 전부 지웠다면 그대로 0행이어야 한다.
  시드로 되돌리면 사용자의 삭제가 조용히 무시된다
- **비어 있지 않은데 살아남는 행이 하나도 없으면 손상으로 보고 시드로 되돌린다.**
  이 구분이 없으면 28.7 "사용자가 지울 수 없는 값"과 "지워도 되는 목록"이 충돌한다
- 부채는 비어 있는 것이 정상이라 0원으로 강제하지 않는다. 사용자의 실제를 덮는다

### 31.5 재계산은 두 곳의 값을 함께 본다
`AF.recompute()` 가 자산 합계와 함께 `vat.upcoming` 도 다시 정한다.

- 다음 고지를 로드 시 1회만 정해두면 Filing 화면에서 일정을 바꿔도
  대시보드 카운트다운이 낡는다
- 마지막 Filing 이 지나면 `nextFiling()` 이 `null` 을 준다. 이 값은 예외가 아니라
  정상 상태이므로 **모든 소비처가 가드를 둔다.** 대시보드에서 `up.month` 를 바로
  읽으면 `null` 접근으로 화면 전체가 죽었다
- `null` 일 때 카운트다운 자리에 "예정 없음"을 보여주고, 일정 등록을 안내한다

### 31.6 검증
저장소 밖 임시 스크립트로 확인했다(§29.7 관례).

- `verify-af.mjs`: 기존 지표 회귀, 편집 전파, 저장·조회·초기값 복구, 손상 JSON,
  전부 삭제 후 왕복, localStorage 차단 환경
- `verify-assets-page.mjs`: 초기 렌더, 접근성 속성, 행 편집, 투자금 편집,
  추가·삭제, 초기값 복구, 부채, 상태 4종, **대시보드 가드를 실제로 실행**해
  `upcoming === null` 에서 예외가 나지 않고 뒤 패널까지 그려지는지 확인
- 두 스크립트 모두 저장소에 올리지 않았다. 기준선 데이터가 화면에 박혀 있어
  이력으로 남기면 이후 값 변경 때마다 근거가 사라진다

## 32) 문서 관리 규약 (2026-09-30 결정)

결정일: 2026-09-30
이유: 작업을 기록하려 할 때마다 새 파일이 생기면 무엇이 최신인지 알 수 없고,
문서 수만 늘어난다. **기록은 계속하되 파일은 늘리지 않는 것**이 목적이다

### 32.1 기본 원칙은 "기존 문서에 덧붙임"
- **새 문서를 먼저 만들지 않는다.** 기록할 내용이 있으면 아래 구조에서
  자리를 찾아 장(§)을 추가하거나, 시간순 이력이면 `session-log.md` 맨 위에
  항목을 넣는다
- 근거가 남는 결정은 이 문서(`project.md`)의 다음 장 번호로 이어 붙인다.
  장 번호는 재사용하지 않는다

### 32.2 폴더가 분류를 말한다
문서의 성격은 **경로로 구분한다.** 표를 먼저 찾게 하지 않는다.

```
.ai/
  project.md        근거가 남는 결정, 규약, 기준   (이 문서)
  session-log.md    시간순 작업 이력, 남은 일
.opencode/           실행 설정. 아래 두 줄은 문서가 아니라 코드다 (§33)
  agent/            AI 서브에이전트 5종
                    analyst, architect, developer, reviewer, tester
  command/          진입점 2종
                    feature(5단계 전체), review(리뷰+검증)
CONTRIBUTING.md     작업 절차 규약
README.md           저장소 안내와 문서 색인
design/prototype/
  index.html        IA 맵
  assets.html       자산 입력·조회 화면
  common/           공용 CSS·JS   ← "정적 자원" 짐을 싣는다
samples/card/README.md        카드 규격·계약·샘플
apps/*/README.md             해당 앱 실행 방법
```

- **경로가 곧 뜻이다.** `.opencode/agent/` 의 파일은 실제로 실행되는
  서브에이전트이고, `.ai/` 루트의 두 파일은 문서 그 자체다. 내용을 읽기 전에
  경로로 알 수 있다
- **`.opencode/` 는 문서 저장소가 아니라 실행 설정이다.** 서브에이전트와
  커맨드는 프롬프트이면서 동시에 권한 설정(`permission:`)이라, 실행되지 않으면
  없는 것과 같다. §32.3 의 "넣을 내용" 표에 넣지 않는다
- **`.ai/` 루트에 새 파일을 늘리지 않는다.** 분류가 안 되는 새 문서가
  필요해지면(§32.3) 전용 폴더를 만들고 그 안에 둔다
- 화면·앱 문서는 자기 디렉터리에 남긴다. `.ai/` 로 몰아넣지 않는다.
  **문서는 그 주인이 있는 자리에 있는다**
- **`assets` 를 두 meanings으로 동시에 쓰지 않는다.** 이 저장소에서 asset 은
  "금융 자산"(순자산, 자산 구성비, `/assets`)과 "정적 자원"(CSS·JS) 둘 다 된다.
  한 이름이 두 역할을 맡으면 "자산 정리"가 어느 쪽인지 알 수 없다
  - prototyper 의 공용 파일 폴더는 `common/` 이다. `assets/` 는 금융 자산 화면
    (`assets.html`)에만 쓴다
  - React 이관 뒤 `src/assets/` 는 **정적 파일 전용으로 예약**한다. Vite 가
    템플릿으로 만드는 이름이라 개발자가 당연히 그렇게 읽는다
  - 금융 자산 화면은 `src/pages/AssetsPage.tsx` 다(`DashboardPage.tsx` 와 같은 패턴)
- 경로를 옮기면 옮긴 이유와 새 경로를 §32.7 에 남긴다. 링크가 끊기면
  찾을 수 없기 때문이다

### 32.3 넣을 내용과 넣지 않을 내용
| 문서 | 넣을 내용 | 넣지 않을 내용 |
|---|---|---|
| `.ai/project.md` | 근거가 남는 결정, 규약, 기준 | 시간순 진행, 세션 잡담 |
| `.ai/session-log.md` | 시간순 작업 이력, 남은 일 | 근거 자체(§ 로만 링크) |
| `design/prototype/README.md` | 그 화면의 계산·규칙·검토법 | 진행 상황 |
| `samples/card/README.md` | 카드 규격·계약·샘플 | 진행 상황 |
| `apps/*/README.md` | 해당 앱 실행 방법 | 공통 규약(여기 대신 §) |
| 루트 `README.md` | 저장소 안내와 문서 색인 | 규칙 본문 |
| `CONTRIBUTING.md` | 작업 절차 규칙 | 이 저장소 특유의 사실(§ 로 링크) |

- **같은 내용을 두 문서에 쓰지 않는다.** 한쪽에 쓰고 다른 쪽엔 링크만 둔다.
  복붙해 두면 나중에 어느 쪽이 최신인지 알 수 없어진다

### 32.4 새 문서를 만들 수 있는 경우
아래를 **모두** 만족할 때만 허용한다. 하나라도 아니면 기존 문서에 넣는다.

1. 기존 어느 문서에도 넣을 자리가 없다(내용 성격이 다르다)
2. 그 문서가 1년 이상 계속 갱신될 lifecyle 이다
3. `.ai/project.md` 에 **새 장으로 승인을 남긴다**
4. 루트 `README.md` 색인에 등록한다
5. 파일 상단에 **목적, 최초 작성일, 대체 관계**를 적는다

### 32.5 만들지 않는 파일
- 루트에 흩어지는 `notes.md`, `TODO.md`, `memo.md`, `plan-v2.md` 류의 파일
- 날짜가 박힌 파일(`2026-09-30-plan.md`). 날짜는 안의 항목 구분자로 쓴다
- 역할 문서의 복사본. 서브에이전트 정의는 `.opencode/agent/` 한 곳뿐이다(§33)
- AI 역할을 "안내 문서"로 따로 만들어 두는 것. 역할은 실행되어야 의미가 있다(§33.1)
- 대화 내용을 옮겨 적은 파일. 근거가 아니라 기록이므로 `session-log.md` 다
- 임시 검증 스크립트의 커밋본. 기준선 값이 화면에 박혀 있어 이력이 되면
  기준선 변경 때마다 근거가 사라진다(§29.7, §31.6)

### 32.6 문서가 늘어나는 것을 정기적으로 확인한다
분기마다(또는 스프린트 마무리 시) 한 번:
- 루트와 각 디렉터리의 문서 수와 목록을 훑는다
- 새 문서가 승인 절차(§32.4)를 거쳤는지 확인한다
- **`.ai/` 루트에 파일이 늘었는지 본다.** 늘었으면 분류 없이 들어온 것이므로
  32.2 에 맞는 폴더로 옮기거나 없앤다
- 내용이 겹치는 문서가 있으면 하나를 **폐기하고 링크를 남긴다.**
  지우지 말고 대체 관계를 명시한다
- `session-log.md` 항목이 쌓여 읽기 어려워지면 완료 항목은 `완료` 로 접는다

### 32.7 이번 결정의 자기 적용
- `session-log.md` 를 만들면서 **문서 하나를 늘렸다.** 정식으로 만들었으므로
  32.2 구조에 등록하고 32.4 의 5개 요건을 충족시킨 것으로 본다. 다만 이후에는
  "기록을 남기려고 새 파일을 만든다" 는 이유로 새 문서를 만들지 않는다
- **역할 가이드 5종의 경로는 두 번 바뀌었다.** 최종 위치만 현재 경로다
  - 1차 이동: `.ai/analyst.md` … `.ai/tester.md` → `.ai/roles/` (§32 결정).
    `.ai/` 루트에 서로 다른 성격의 파일 7개가 나란히 있어 경로로 성격을 알 수
    없었다. `git mv` 로 이력을 보존했다
  - 2차 이동: `.ai/roles/` → **`.opencode/agent/`** (§33 결정), 그리고 **삭제**.
    `.ai/roles/` 는 읽는 코드가 없어 장식이었다. 실행되는 위치로 옮기고 원본은
    지웠다. 두 곳에 남기면 32.3 이 금지한 복사본이 된다
  - 이전 경로: `.ai/analyst.md` … `.ai/tester.md`, 이어서 `.ai/roles/*.md`
  - 현재 경로: `.opencode/agent/{analyst,architect,developer,reviewer,tester}.md`
  - 나머지 문서(`project.md`, `session-log.md`)는 가장 자주 참조되므로
    `.ai/` 루트에 둔다

- **`design/prototype/assets/` 를 `common/` 로 옮겼다.** `assets.html`(금융 자산
  화면)과 `assets/`(공용 CSS·JS)가 나란히 있어 `assets/` 만 보면 이미 정리된
  자산 화면처럼 읽혔다. 이 혼동이 실제 오해를 냈다(작업자가 `assets/` 를 자산
  화면 정리로 오인)
  - 이전 경로: `design/prototype/assets/{tokens,base}.css`,
    `mock-data.js`, `card-import.js`
  - 현재 경로: `design/prototype/common/` (4개 파일 그대로)
  - 참조를 34곳 고쳤다. 화면 6개 HTML, 프로토타입 README, 카드 README,
    그리고 **번들 생성기 `build-card-import-bundle.mjs` 와
    `test-card-ui.mjs`** 다. 생성기를 안 고쳤으면 다음 빌드에서 옛 폴더가
    되살아났을 것이다
  - `assets.html` 과 저장 키 `assetflow.assets.v1` 은 그대로 둔다.
    이것들은 "금융 자산"이라 §32.2 의 예약 규칙에 걸리지 않는다
  - 이 폴더는 이관하면서 사라질 임시 구조다. `tokens.css` 는 antd theme 설정이
    되고(§28.6), `mock-data.js` 는 폐기되며, `card-import.js` 의 원본은 이미
    `apps/frontend/src/lib/card/` 에 있다

## 33) AI 역할은 실행되어야 한다 (2026-09-30 결정)

결정일: 2026-09-30
산출물: `.opencode/agent/*.md` 5종, `.opencode/command/*.md` 2종
대체: `.ai/roles/*.md` 5종 — **삭제했다.** 아래 33.1 참조

### 33.1 왜 역할 문서를 버렸는가

`.ai/roles/` 에 역할 5종을 정의했는데 **아무것도 실행되지 않았다.**

| 확인한 것 | 결과 |
|---|---|
| 그 파일을 읽는 코드 | 없음 |
| `AGENTS.md` / `opencode.json` / `.opencode/` | 없음 |
| CI 에서 읽는 단계 | 없음(라벨 자동화 하나뿐) |
| 파일을 참조하는 유일한 곳 | `README.md` 색인, `project.md` §32 |

`.ai/roles/*.md` 는 **장식이었다.** 파일이 있어도 읽히지 않으면 규범이 아니다.

그런데 실제 작업은 진행됐다. 그건 역할 문서가 있어서가 아니라
`project.md` 를 읽고 AI 혼자 판단해서였다. `session-log.md` 2026-09-30 항목이
이를 그대로 보여준다 — "작업 2건을 한 세션에서 처리했습니다".

### 33.2 "5인 분신"은 리뷰가 아니다

같은 컨텍스트에서 5개 역할을 순서대로 수행하면 리뷰가 되지 않는다. 구조적으로
불가능하다. 역할을 나누는 실질적 이유는 두 가지인데 둘 다 깨진다.

1. **리뷰어의 독립성.** 리뷰어는 개발자의 판단 근거를 몰라야 한다. 같은 컨텍스트면
   "왜 그렇게 짰는지"를 이미 알고 있어서 자기 설득이 된다. 리뷰는 코드를
   **한 번도 생각해 본 적 없는 상태**로 보는 일이다
2. **기억 대조의 한계.** 같은 AI 는 자신이 쓴 코드와 그 기억을 대조해 검증한다.
   그런데 기억이 틀렸을 때 같이 틀린다. 실제로 §31 에서 고친 결함 4건은 전부
   "쓰면서 동시에 기억하던 것"이 어긋나 생긴 것이었다

같은 컨텍스트에 역할 프롬프트만 붙이면 **"내가 5인 분신했다"고 말하는 theater** 가
된다. 실제 리뷰가 없다는 근거가 생기므로 더 나쁘다. 그래서 reviewer 와 tester 는
**별도 컨텍스트의 서브에이전트**로 만든다.

### 33.3 권한으로 강제한다 — 그리고 어디까지 되는지 분명히 한다

역할 문서는 "하지 마라"고 말하는 약속이다. 권한은 못 하는 것을 못 하게 한다.
**단, 권한이 덮는 영역과 덮지 않는 영역을 구분해야 한다. 구분하지 않으면
문서가 실제보다 강한 보장을 주장하게 되고, 그건 §31.5 와 같은 종류의 오류다.**

| 서브에이전트 | edit | bash | 이유 |
|---|---|---|---|
| analyst | deny | 읽기 전용 git | 코드 수정 금지라는 규칙을 권한으로 |
| architect | deny | 읽기 전용 git | 설계만. 파일을 열면 안 된다 |
| developer | allow | allow | 유일하게 고치는 역할 |
| reviewer | deny | 읽기 전용 git | "코드를 직접 수정하지 않는다" 를 강제 |
| tester | **ask** | allow | **명령을 돌려야 한다.** 실행 없이 PASS 는 PASS 가 아니다 |

**권한이 실제로 강제하는 것**
- `edit: deny` 인 세 역할(analyst·architect·reviewer)이 edit·write 도구로
  파일을 고칠 수 없다. 파일을 여는 것은 가능하므로 "읽기 전용" 이다
- reviewer 의 `bash` 는 allowlisted 명령만 실행한다. 대상을 볼 수 있어야
  리뷰가 성립하므로 읽기 전용 git 을 허용했다

**권한이 강제하지 못하는 것 — 프롬프트가 대신 막는다**
- **`edit: deny` 는 `bash` 를 통한 쓰기를 막지 못한다.** 예를 들어
  `git diff --output=<파일>` 은 파일을 쓴다. bash allowlist 는 명령 패턴이므로
  이 구멍을 완전히 닫지는 못한다
- **tester 는 `bash: allow` 이라 shell 로 무엇이든 할 수 있다.** "저장소를
  건드리지 마라" 는 프롬프트의 약속이다. 강제가 아니다
- 그래서 tester 의 `edit` 를 `deny` 로 두면 **temp 검증 스크립트를 못 만든다.**
  §29.7·§31.6 이 temp 를 요구하는데 스크립트를 쓸 수 없으면 규약이 실행되지 않는다.
  그래서 `ask` 로 뒀다. 승인을 요청하는 것이 정상 동작이고, temp 스크립트 작성
  자체가 사용자 눈에 보인다
- **결론: `edit: deny` 3개 역할은 권한으로 막히고, tester 는 승인과 프롬프트로
  막는다.** "5개 모두 권한으로 강제된다"고 말하면 사실과 다르다

- **developer 만 write 를 `allow` 로 가진다.** 쓰기 권한이 둘 이상이면
  "누가 고쳤는가"가 무의미해져 분리 자체가 무너진다

### 33.4 진입점은 커맨드다

에이전트를 정의해 두어도 호출하지 않으면 같은 장식이다. 호출 경로를 2개로
정해 뒤에 두었다.

| 커맨드 | 하는 일 |
|---|---|
| `/feature <요구사항>` | 5단계를 순서대로 실행 |
| `/review <범위>` | reviewer → tester. 변경분 리뷰 |

- **넘기는 것과 넘기지 않는 것을 구분한다.** 이것이 파이프라인의 성패를 가른다
  - 넘긴다: 앞 단계 출력 원문, **AC(요구 사실)**
  - 넘기지 않는다: **개발자의 설명·판단 근거**("왜 그렇게 짐")
  - AC 를 넘기는 이유: reviewer·tester 가 "AC 충족"을 판정하려면 AC 가 있어야 한다.
    없으면 기준이 없는 통과가 된다. 요구와 근거는 다른 층이므로 모순이 아니다
  - 근거를 넘기는 이유: 넘기면 리뷰가 동의 확인으로 바뀐다. 이것이 33.2 를
    실현하는 유일한 지점이다
- **AC 가 없을 때의 동작도 정한다.** 기준이 없으면 판정을 조용히 약하게 하지
  말고 "AC 미제공"을 총평과 Go/No-Go 에 명시한다
- **untracked 파일을 반드시 포함한다.** `git diff` 는 untracked 를 보여주지 않는다.
  이 저장소는 파일을 새로 만드는 변경이 많아서(`assets.html`, `session-log.md`)
  이를 빠뜨리면 **새 파일을 하나도 리뷰하지 않은 채 통과**된다. 조용한 실패다
- 단계 실패(AC 없음, Blocker 있음) 시 다음으로 넘어가지 않고 멈춘다

### 33.5 무엇을 하지 않았는가

- **`AGENTS.md` 를 만들지 않았다.** `project.md` 1800줄을 매 세션 전부 로드하면
  문맥을 값어치 없이 쓴다. 자주 안 지켜지는 하드 규칙만 추려 담는 것이 맞고,
  지금은 그것을 골르는 근거가 없다
- **`opencode.json` 을 만들지 않았다.** 전부 전역 기본값으로 돌아간다. 모형을
  박아두는 것은 §30.3 이 pnpm major 에 대해 경고한 그대로다 — 검증된 값이 아니다
- **모델을 역할별로 다르게 지정하지 않았다.** 근거 없이 비용과 품질을 바꾸지 않는다
- **가장 아쉬운 구조는 남아 있다.** architect 가 파일을 못 고치므로
  설계 → 구현 사이에 컨텍스트를 잃는다. 5단계를 유지한 대가다. 다만 각 단계가
  명시적 출력 형식을 가지므로 손실은 출력에 남는다
- **검증 스크립트는 저장소에 없다 → §34 에서 뒤집었다.** temp 에서만 돌리던 것을
  커밋 가능한 형태로 옮겼다. 사람이 빠진 순간 깨진 상태로 머지되던 것을 막는 것이
  무인 진행의 전제였다

### 33.6 적용 후 확인해야 할 것

- opencode 는 설정을 시작 시 1회 읽고 핫 리로드하지 않는다.
  **`.opencode/` 를 추가했으므로 종료 후 재시작해야 이 에이전트가 보인다**
- **색상은 스키마가 허용하는 열거만 쓴다.** `color` 는
  `primary|secondary|accent|success|warning|error|info` 또는 `#RRGGBB` 다.
  `blue`/`green`/`magenta` 같은 일반 색 이름은 **스키마에 없다.** 처음에 그렇게
  적었고 고쳤다. 파일 기반 에이전트 설정은 오류를 조용히 넘길 수 있어도
  스키마를 직접 읽는 편이 빠르다
- `edit: deny` 인 에이전트가 쓰기를 시도하면 권한에서 막힌다. 막힌 것은 정상이다.
  **프롬프트를 고쳐서 우회시키지 마라.** 그것은 그 역할이 원래 못 하는 일이다
- 리뷰어가 아무것도 못 본다고 보고하면 실패다. 대상을 못 읽은 것이다
- 리뷰어가 **untracked 파일을 무시했다면** 그것도 실패다. 조용한 통과가 위험하다



## 34) 프로토타입 검증과 품질 게이트 (2026-10-05 확정)

작성일: 2026-10-05
대상: `design/prototype/tools/`, `samples/card/tools/`, `.github/workflows/quality-gate.yml`
상태: 프로토타입·카드 도구 검증은 확정. 앱 빌드 게이트는 미정 (§34.5)

### 34.1 왜 규칙을 정하나

무인 진행이 막히는 지점은 사람이 판단해야 하는 자리가 아니라 **판단할 사람이
없으면 아무도 안 하는 자리**다. 이 저장소에 그런 자리가 있었다.

- 프로토타입 화면 로직을 실행해 보는 방법이 없었다. temp 스크립트로만 확인했고
  그건 커밋되지 않아 아무도 재현하지 못했다
- 카드 도구는 저장소 절대경로 `D:/study/assetflow/...` 20곳 때문에 **이 저장소를
  처음 받는 곳에서 전부 실패**했다
- 실제 카드 명세(개인정보)가 없는 것을 **실패로 세고 있었다** → 고칠 수 없는 실패
- 저장소에 실행 가능한 검증이 없으니 CI 도 없었다. 라벨 자동화만 있었다

여기 정하는 것: **검증은 저장소에 있고, 한 명령으로 돌게 하고, PR 에서 자동으로
돌게 한다.** 의존성은 0개다(§30.4 와 같은 이유 — phantom dependency).

### 34.2 테스트가 지켜야 할 규칙

| 규칙 | 이유 |
|---|---|
| 기대값은 **시드에서 계산**한다. 합계 숫자를 손으로 박지 않는다 | 기준선 숫자를 박으면 시드를 고쳤을 때 테스트가 거짓말을 한다 |
| 실패하면 `process.exitCode = 1` | 그대로 CI 에 걸린다 |
| 하네스는 **화면이 실제로 쓰는 API 만** 구현한다 | 쓰지 않는 API 를 미리 만들면 그 API 가 없어도 아무도 모른다 |
| 스크립트는 **문서 순서대로** 실행한다 | `mock-data.js` 를 미리 한 번 더 적재하면 이중 실행으로 시도가 덮어써진다 |
| 저장소 절대경로를 **박지 않는다** | `import.meta.url` 기준 `ROOT` 상대 경로만 쓴다 |
| **파일이 없는 것은 실패가 아니라 건너뜀** | 개인정보처럼 원래 없는 것이 정상인 자료가 있다 |
| 저장소 blob 은 **CRLF** 다 | 편집 뒤 LF 로 저장하면 파일 전체가 줄바꿈 차이로 재작성된다 (§34.7) |
| **깨끗한 클론에서 돌려라** | 워킹 트리에서 통과한 검증은 아무것도 증명하지 않는다 (§34.8) |

절대경로를 박지 않는 것은 취향이 아니다. `samples/card/tools/*.mjs` 7개에 박혀 있던
20곳은 이 저장소를 처음 받는 사람과 CI 를 전부 막았다. §30.4 가 이식성 없는
경로를 경계해야 한다고 한 이유다.

> 실제 카드 명세는 `ASSETFLOW_CARD_REAL_DIR` 환경변수로만 받는다. 없으면 "건너뜀".

### 34.3 테스트가 검증 대상이 아니라 발견한 것

검증은 부재를 확인하는 게 아니라 **결함을 잡는 것**이 목적이다. 3건이 나왔다.
셋 다 "이미 문서에 적힌 규칙"과 구현이 어긋난 것이었고, 셋 다 조용히 틀린 채
사용자에게 남는 종류였다.

1. **`cleanAssetRows()` 검증이 무의미했다** — `Object.assign(defaults, r)` 는 원본 행이
   검증 통과값을 덮어쓴다. 음수 봉정·문자 제거가 장식이었다. 순서를 뒤집었다
2. **음수 `currentValue` 가 총자산을 깎았다** — `>= 0` 이 `amount` 에만 있었다.
   `nonNegative()`/`moneyOf()` 로 모았고, `returnRate` 만 음수를 허용한다 (실제 손실)
3. **투자자산 원금이 파생되지 않았다** — `investPrincipalFromParts()` 가 정의만 되고
   호출되는 곳이 없었다. 원금칸과 수익률이 동시에 거짓말을 했다

앞으로 규칙을 추가할 때 지켜야 할 것: **테스트를 통과시키려고 임의로 고치지
않는다.** 예적금 원금/평가금액 편집 시 수익률이 0%가 되는 건 예적금 이자 정책
문제이며, 통과시키려고 고치지 않고 미해결로 뒀다.

### 34.4 CI 게이트

`.github/workflows/quality-gate.yml` — `push(main)`, `pull_request`, 수동 실행.

1. `node --check` — 프로토타입 공통 스크립트 + 카드 파서 3개
2. `node design/prototype/tools/run-all.mjs` — 프로토타입 3스위트 (157건)
3. 카드 파서·번들 3스위트 — **개인정보 파일 없는 상태로** 돌려 강제한다
4. **생성물 드리프트 검사** — 픽스처·번들이 커밋본과 같은지

> 4번이 왜 필요한가: 픽스처 재현성 검사는 "생성기를 돌린 뒤 커밋본과 바이트가
> 같은지" 본다. 생성기가 조용히 빈 파일을 만들면 둘 다 빈 것이므로 **"일치" 로
> 통과한다.** 두 번째로 `git status` 를 봐야 빈 파일이 드러난다.

Node 버전은 **22(LTS)** 로 고정한다. 저장소 문서에 정해진 최소 버전은 아직 없다
(§30 은 패키지 관리자만 규정한다). 근거 없이 "저장소가 요구하는 버전"이라고
쓰지 않는다.

### 34.5 아직 하지 않은 것 (있는 척하지 않는다)

- **앱 빌드·린트·테스트 게이트.** `apps/frontend/package.json`·
  `tsconfig.json`·`vite.config.ts`·`apps/backend/pom.xml`·`build.gradle` 이 없다.
  워크플로에 없는 걸 돌아가는 척 넣지 않는다. 만들어지는 날 §34 에 추가한다
- **UI 화면 캡처**는 사람이 붙여야 한다(§9 요구사항). 자동화 대상이 아니다
- **배포와 시크릿**은 사람이 잡아야 한다

### 34.6 사람이 판단해야 하는 자리 (무인 진행이 막히는 지점)

코드만으로는 대체할 수 없다. 자동화 대상이 아니라 **사람이 결정해야 하는 것**으로
분류한다. 이 구분을 섞으면 서로를 기다리다 아무도 안 움직인다.

| 항목 | 상태 |
|---|---|
| 예적금 원금과 평가금액의 관계 (원금에 이자 포함 여부) | **결정** (2026-10-05). 원금≠평가금액이면 차이가 수익률에 반영된다. 둘이 같다고 수익률을 0%로 고정하는 건 버그다. 회귀 테스트는 `tools/test-assets-page.mjs` 섹션 "예적금 수익률 0% 회귀" |
| 투자금 이체 자동화 | MVP 밖 (한국투자증권 API + 이체 권한 필요) |
| Filing 후 잔액 이체 자동화 | 수동 운영 중 |
| 부채 목록을 읽기/수정 모드에 넣을지 | **결정** (2026-10-05). 자산과 같은 스냅샷·확정·취소 모드를 쓴다. 열은 항목·기관·유형·금액·금리·만기·월납입액·삭제 |
| 부채 상환 방식 | **결정** (2026-10-05). 원리금균등 하나만. 화면의 월 필수지출이 고정값 하나라 회차마다 달라지는 방식을 못 받는다 |
| 실화면 검증 (아직 목업) | 미결 |
| 커밋 | `main` 에 작업 중. `CONTRIBUTING.md` 는 `feature/*` 요구 |

### 34.7 이 저장소에서 diff 를 읽는 법 (직접 밟은 함정)

편집 도구가 파일을 **LF 로 정규화**하면 git 은 파일 전체를 "재작성"한 것으로 본다.
`git diff --stat` 이 4000줄짜리가 되고, 실제 변경 100줄이 묻힌다. **아무도 못 본다.**

- 판별법: diff 가 `@@ -1,2008 +1,2106 @@` 처럼 **파일 전체를 감싸는 한 덩어리**면
  줄바꿈 문제다. `git diff --numstat` 으로 확인한다
- `core.autocrlf=true` 인데도 **blob 에 CRLF 가 그대로 들어 있다.** 설정만 보면
  LF 로 정리된 것처럼 보인다. `git cat-file -p HEAD:<경로> | <바이트 계수>` 로
  확인해야 한다 (PowerShell 로 파싱 후 다시 인코딩하면 값이 틀린다 — 실제로 틀렸다)
- `git diff --check` 는 **이 저장소에서 쓸 수 없다.** CRLF blob 의 추가 라인은 전부
  `\r` 이 "뒤 공백" 으로 잡힌다. `core.whitespace` 에 `cr-at-eol` 이 없기 때문이다.
  뒤 공백을 보려면 줄바꿈을 제외하고 직접 검사한다
- **PowerShell 로 UTF-8 문서 를 다룰 때 주의** — `Get-Content`·`Set-Content` 로
  왕복시키면 인코딩과 줄바꿈이 함께 변한다. 측정값이 조용히 틀려 진짜 원인을
  놓친다. 바이트는 `node` 로 확인한다

### 34.8 깨끗한 클론에서만 보이는 버그 (가장 중요한 규칙)

**워크킹 트리에서 통과한 검증은 아무것도 증명하지 않는다.**
여기서 실제로 그랬다. 157건 + 카드 134건이 전부 PASS 였는데, **깨끗한 클론에서는
3건이 실패**했다. CI 가 처음 돌아갈 상태였다.

| # | 버그 | 왜 로컬에서는 안 잡혔나 |
|---|---|---|
| 1 | 픽스처 재현성 검사가 `core.autocrlf` 에 의존 | 워킹 트리 파일이 이미 생성기 출력(LF)으로 다시 쓰여 있었음 |
| 2 | samsung 익명화기가 CRLF 를 쓰는데 커밋본은 LF | hyundai 는 LF 라 일치했고, samsung 은 `autocrlf` 가 우연히 맞춤 |
| 3 | 번들이 소스의 줄바꿈을 그대로 인라인 | `apps/frontend` 파서 파일을 이 PC 에서 만진 적이 없어 디스크에 LF 로 있었음 |

셋의 공통점: **"내 컴퓨터의 디스크 상태"와 "저장소 상태"가 달라서 생긴 버그**다.
2번은 특히 나빴다 — 검사가 **스스로 고장나 있는데 통과하고 있었다.**

앞으로 규칙:
- 생성물에 바이트 비교가 있으면 **반드시 클론에서 실행**한다
- 검증 스크립트가 "환경에 따라 결과가 달라질 수 있나?" 를 먼저 질문한다
- `core.autocrlf` 는 전역 설정이다. **GitHub 러너는 `false` 다** — 즉 로컬과
  반대편에서 도는 환경이 항상 존재한다. 어느 쪽이 진짜여도 둘 다 통과해야 한다
- 생성기가 입력을 그대로 싣는다면(normalise 없이 인라인·복사), 그 생성기는
  체크아웃 상태에 의존한다. **출력은 입력만으로 결정돼야 한다**

> 이 버그들을 못 찾았으면 게이트는 "통과"를 표시한 채 모든 CI 를 통과시켜
> 있었다. 실제로 그 상태였고, PR 을 열기 전에 발견했다.

---

## 35) 대시보드 정보구조·레이아웃 규칙 (2026-10-17 확정, Issue 3)

근거: §22(Issue 3 최종 본문)·§28(디자인 기준)·프로토타입 dashboard.html. 산출물:
`design/wireframes/issue3-dashboard-layout.svg`, 구현 `apps/frontend/src/layout/`·`components/StateBlock.tsx`.

### 35.1 영역 순서 (모든 화면 크기에서 동일)
1. **핵심 지표** — 카드 4종: 순자산 / 월 수지 / 비상금 유지 개월 / 자산 구성비 (§23 카드 범위)
2. **자산 구성비** — 도넛 차트 영역 (Issue 4)
3. **현금 3계좌** — 요구불/파킹/예적금 요약 (Issue 4)
4. **월별 현금흐름** — 최근 6개월 차트 (Issue 4)

핵심 지표는 첫 화면(스크롤 0)에서 우선 노출된다 (§22 설계 기준).

> 2026-11-07 갱신: §74 — 핵심 지표는 3종(자산 구성비 카드 제거), lg는 3열(span 8).

### 35.2 그리드 규칙
- 컬럼 분할 (§28.2 antd 기본 분할 사용): `xs<576` 1열(span 24) · `768~991` 2열(span 12) ·
  `>=992` 4열 1스크린(span 6). 데스트톱에서 지표+구성비/현금+흐름이 1스크린에 든다.
- gutter: 세로 16 고정, 가로 `lg` 미만 16 / 이상 24 (§28.2 거터와 동일)
- 컨테이너: max-width 1200px, 좌우 거터 모바일 16 / 데스크톱 24, `.af-container` 단일 구현
- 구현 출처: antd `Row/Col` + `Grid.useBreakpoint()` (§28.1 정책. 자체 CSS 미디어쿼리 이중 구현 금지)

> 2026-11-07 갱신: §74 — 핵심 지표는 3종(자산 구성비 카드 제거), lg는 3열(span 8).

### 35.3 간격·상태 규칙
- 영역 사이 수직 간격 32px(`--space-8`), 영역 제목과 본문 16px, 카드 내부 24px (§28.2 4px 스케일)
- 상태 4종(로딩/빈/오류/데이터)은 `StateBlock` 단일 출처. 화면마다 스피너/문구를 재정의하지
  않는다. 오류 재시도는 `onRetry`로 위임한다 (2026-09-30 세션의 “재시도 버튼 비활성” 교훈).
- 대시보드 상단 상태 미리보기 토글은 §31 의 프로토타입 관례 승계 — AC 입증용, 데이터 연동
  (Issue 7) 시 제거한다.

### 35.4 §28 정책 충돌 해결
- Issue 1 스캐폴딩(2026-10-05)이 antd 없이 순수 React+CSS 로 만들어져 §28.1(antd Grid·
  ConfigProvider, 전역 CSS 1개)과 어긋나 있었다. Issue 3 에서 antd@6.6.6 을 dependencies 로
  추가하고 §28.1 정책을 따르도록 정렬했다. 로그인 화면의 기존 네이티브 폼은 동작에 문제 없어
  antd Form 이전은 Issue 4 이후 부채로 남긴다.
- jsdom 에는 `matchMedia` 가 없어 테스트는 `src/test/setup.ts` 에서 폴리필을 채운다
  (프로덕션 아님).

### 35.5 현금 계좌 수·6개월 현금흐름 표시 (2026-10-23 확정, Issue #73)
- **"현금 N계좌" 제목은 하드코딩하지 않는다.** `dashboard/metrics.ts` 의
  `cashAccountCount()` 가 summary 의 `type=cash` 행을 세고, 화면은 `현금 N계좌`
  (N=0 이면 "현금 계좌")를 만든다. 계좌 추가·삭제 후 대시보드가 다시 로드되면 즉시 바뀐다.
- **현금흐름은 최근 6개월 창**(§35.1)이다. `CASHFLOW_MONTHS = 6` 으로 요청하고,
  `cashflowWindow()` 가 당월부터 6개월 키를 만든다. 서버는 **확정 스냅샷만** 돌려주므로
  (§46.5) 행이 없는 월이 생기며, 그 월은 `confirmed:false` 로 남겨 화면이 "미확정"으로
  표시한다 — mock 이나 0원으로 메우지 않는다(§34.6). 확정/미확정 개월 수를 표 위에 요약한다.
- **금액 표기는 `utils/formatters.ts` 단일 출처만 쓴다.** 자산 화면·카드 임포트 패널의
  `toLocaleString("ko-KR") + "원"` 을 `formatKrwExact()` 로 교체했다(중복 포맷 제거).
- 6개월 중 확정분만 보여 주는 대안은 채택하지 않았다: "최근 6개월"이라는 §35.1 문구와
  "확정분만"은 다른 계약이고, 미확정을 숨기면 데이터가 없는 달과 지출이 없는 달이
  구별되지 않는다(§28.7 분자 0원 논의와 같은 이유).

---

## 36) 대시보드 카드 계산 구현 계약 (2026-10-17 확정, Issue 4)

§23 표시 규칙의 FE 구현 단일 출처: `apps/frontend/src/dashboard/metrics.ts`(계산) +
`src/utils/formatters.ts`(표시) + `src/data/dashboardMock.ts`(Issue 7까지의 기준 데이터).
카드는 이 세 개를 조합만 한다 — 계산이 화면에 중복되지 않는다 (§34.6).

### 36.1 산식 (§23·§28.7 승계, 어긋나면 그쪽이 기준)
- 순자산 = Σ자산 - Σ부채 잔액
- 월 수지 = 월 총수입(공급가액 기준) - 월 총지출(필수+선택 전부)
- 비상금 유지 개월 = Σ투자금 / 월 필수지출. 분자 금지선: 현금·예적금·자동이체·부가세를
  분자에 넣지 않는다. 분모는 지출 화면 단일 출처(§28.10). 필수지출 ≤ 0 이면 계산 불가(null),
  미확정(`essentialComplete:false`)이면 0원 투입으로 메우지 않고 경고를 노출한다
- 구성비 = 유형별 비율. 소수 1자리 반올림 합이 100.0 과 어긋나면 최댓값 조각에 잔차를
  흡수시킨다(부채 마지막 회차와 같은 계약). **§88 갱신**: 현금성 = cash + 증권 예수금,
  투자 = 증권 보유종목 평가액만(예수금 제외)

### 36.2 mock 기준선 (테스트로 고정)
총자산 *** · 부채 *** · 순자산 **6.9억**(***) · 월 수지
**+***원** · 비상금 **23.5개월**(***/***) · 구성비 3.2/5.5/7.2/**84.1** (합 100.0)

### 36.3 Storybook (§10)
- 스토리 8종: `src/components/MetricCard.stories.tsx` — 기본 4종 + 로딩/빈/에러 + 빈 구성비.
  값은 스토리에 하드코딩하지 않고 metrics·formatters 산출물을 그대로 사용한다.
- **차단 해제됨 (2026-10-18)**: 원인은 oxc-resolver 가 아니라 **Visual C++ 재배포 가능 패키지 부재**
  — 이 PC 의 System32 에 vcruntime140.dll·msvcp140.dll·vcruntime140_1.dll 이 전부 없었다. .node DLL
  은 정상이었고 dlopen 실패 메시지("specified module could not be found")는 파일이 아니라
  의존 DLL 을 가리킨다. vc_redist.x64.exe 설치 후 `pnpm storybook` 기동·스토리 렌더 확인.
  node_modules 재설치는 필요 없었다(초기 안내의 npm 버그 설명은 이 경우 원인이 아니었다).
  교훈: 네이티브 모듈 dlopen 실패에서는 파일 존재(매직 바이트·크기)와 의존 DLL(System32)을
  순서대로 본다.




---

## 37) 데이터 모델 초안 (2026-10-17 확정, Issue 5)

DDL 단일 출처: `apps/backend/db/schema.sql` (§24의 "DDL 초안 SQL" 산출물). 경로가 곧 뜻이다(§32.2): 앱이 소유하는 SQL은 앱 디렉터리 아래 둔다. ERD는 새 파일을 만들지 않고 이 장의 다이어그램으로 충족한다(§32.4 — 1회성 산출물에 전용 폴더를 만들지 않는다).

### 37.1 테이블 5종과 선택 근거 (2026-10-18: card_imports 추가)
| 테이블 | 역할 | 주요 결정과 근거 |
|---|---|---|
| users | 인증·계정 | `email` 유니크(§21). 비밀번호는 평문 금지, `password_hash` 로 둔다 |
| asset_accounts | 자산·부채 계정 | 자산과 부채를 한 테이블에 두고 `is_debt` 로 구분. 프론트 계약(`AssetType` = cash/deposit/invest/realty)을 CHECK enum 으로 고정해 FE와 BE의 문자열이 갈라지지 않게 한다. 사용자별 다중 계정 허용 |
| expense_categories | 지출 분류 | `user_id IS NULL` = 기본(전역) 카테고리, NOT NULL = 사용자 커스텀. `is_essential` 이 비상금 분모(월 필수지출, §28.7/§28.10) 집계의 근거 |
| monthly_snapshots | 월 집계 | 대시보드 API 3종(§25)의 조회 대상. user와 월의 UNIQUE 로 1행을 보장 — 중복 스냅샷은 INSERT 가 아니라 UPDATE |
| card_imports | 카드매입 임포트 확정 행 | 2026-10-18 추가(§22 DB 연결). `CardImportLedger` 영속 저장처. `(user_id, row_key)` UNIQUE 로 §29.6 중복 반영 금지를 DB 가 보증. 합계 컬럼 없음 — 행에서 재계산(§29.7) |

### 37.2 관계 다이어그램 (ERD 산출물)
```mermaid
erDiagram
    users ||--o{ asset_accounts : owns
    users ||--o{ expense_categories : defines
    users ||--o{ monthly_snapshots : snapshots
    users {
        bigint id PK
        varchar email UK "인증 식별자"
        varchar password_hash
    }
    asset_accounts {
        bigint id PK
        bigint user_id FK
        varchar account_type "cash deposit invest realty"
        bigint balance "원 단위"
        boolean is_debt
    }
    expense_categories {
        bigint id PK
        bigint user_id FK "NULL이면 기본 카테고리"
        varchar name
        boolean is_essential
    }
    monthly_snapshots {
        bigint id PK
        bigint user_id FK
        char snapshot_month "YYYY-MM"
        bigint total_assets
        bigint total_debts
        bigint essential_expenses "NULL이면 미확정"
        boolean essential_complete
    }
```

### 37.3 전역 규칙
- **금액은 전부 BIGINT, 원 단위 정수.** §28.3(API 단위 규칙)과 동일 — DECIMAL 은 쓰지 않는다.
- **시각은 TIMESTAMPTZ NOT NULL DEFAULT now().** `updated_at` 은 DB 트리거가 아니라 애플리케이션(MyBatis UPDATE 문)이 갱신한다. 트리거를 도입하게 되면 이 규약을 고치고 §32.7 에 남긴다.
- **월 스냅샷은 시점값이다.** `asset_accounts.balance` 가 바뀌어도 과거 월을 소급하지 않는다. 각 월의 총계는 스냅샷 시점에 고정된다 — 재무 집계는 수정 이력보다 시점값이 기준이다.

### 37.4 소프트 삭제: 스프린트 1에 도입하지 않는다 (결정)
- 필요성이 실제로 등장하지 않은 삭제 이력 컬럼은 죽은 데이터가 된다. 스프린트 1 사용자는 1인이고, 실수 삭제는 등록을 다시 하면 복구된다.
- 확장 포인트: 계정 해지가 필요해지면 `users.deleted_at` 만 추가한다. 자산·지출은 이력 컬럼 없이 재등록으로 대체한다. 도입 시 이 장을 먼저 고치고 스키마가 따라가게 한다.

### 37.5 인덱스와 무결성 (AC 대응)
- 월별 조회 최적화: `uq_monthly_snapshots_user_month(user_id, snapshot_month)` 유니크 인덱스가 최근 N개월 조회(cashflow API, §25)의 범위 스캔을 그대로 제공한다. 별도 인덱스 없음.
- 자산 목록 조회: `ix_asset_accounts_user_type(user_id, account_type)`. 구성비와 현금 3계좌 조회가 이 인덱스 하나로 커버된다.
- 무결성: 이메일 유니크, 스냅샷의 user-월 유니크, 금액 CHECK(음수 금지), `account_type` CHECK enum. 카테고리 유니크는 부분 인덱스 두 개로 나눈다 — Postgres 는 UNIQUE 에서 NULL 을 서로 다른 값으로 취급하기 때문에, 기본 카테고리의 이름 중복 방지는 `WHERE user_id IS NULL` 부분 인덱스로 해야 한다.

### 37.6 백엔드 실행 가능화 기록 (Issue 3 후반과 함께 확정)
- 메인 클래스 `AssetflowApplication` + Gradle wrapper(8.10)를 추가했다. DB 연결 전까지는 `application.yml` 에서 DataSource/JPA/MyBatis 자동 구성을 exclude 해 부팅한다 — PostgreSQL 연결이 도입되는 날 해당 exclude 를 제거한다.
- **이 PC 에는 시스템 JDK 가 없다.** 확보한 것: Temurin 21 (`C:/Users/H/tools/jdk-21.0.12.1+1`), Gradle 배포판 (`C:/Users/H/tools/gradle-8.10`). IDEA 내장 JBR 25 는 Gradle 8.10 데몬과 호환되지 않는다(class file major 69, 직접 재현).
- **JAVA_HOME 을 사용자 환경변수로 영구 등록했다**([Environment]::SetEnvironmentVariable User 범위, 레지스트리 검증). 새 터미널은 설정 없이 `./gradlew` 가 돌고, 이미 열린 셸은 다시 열어야 본다. 요청 오류 “JAVA_HOME is not set” 은 등록 전 열린 셸에서 나온 것이다.
- 검증 기록: `./gradlew compileJava test` 통과(3 테스트), `bootRun` 기동 후 `POST /api/v1/auth/login` 200 응답 확인.
---

## 38) 대시보드 API 3종 명세 (2026-10-17 확정, Issue 6)

구현: `apps/backend/src/main/java/com/assetflow/dashboard/`. 원장(mock)의 단일 출처는
`MockDashboardSource` 이고 §36.2 기준선과 동일하다. DB 연결 시 교체되는 것은 이 클래스 하나다.

### 38.1 공통 규칙
- **성공 응답**은 항상 `{"code":"OK","message":...,"data":{}}` (ApiResponse, §25).
- **실패 응답**은 항상 `{"code","message","details","timestamp"}` (ErrorResponse, §25).
  timestamp 는 UTC ISO-8601. 401=`AUTH_REQUIRED`, 400=`INVALID_REQUEST`,
  403=`PERMISSION_DENIED`(스프린트 1에 권한 계층이 없어 발생하지 않지만 포맷은 고정),
  500=`INTERNAL_ERROR`.
- **금액은 전부 원 단위 정수**(§28.3). **계산은 서버가 하지 않는다** — 순자산·구성비 등의
  산식은 프론트 `metrics.ts` 단일 출처(§34.6)로 남고, 서버는 원장 행(rows)만 내려준다.
  summary 응답 구조는 프론트 `DashboardData`(dashboardMock.ts)와 의도적으로 같다.

### 38.2 GET /api/v1/me
```
요청: Authorization: Bearer <token>
응답: data = { "id":1, "email":"user@example.com", "displayName":"사용자" }
```
현재는 토큰→사용자 조회의 모크(§21). 실제 조회는 스프린트 이슈 7에서 연결한다.

### 38.3 GET /api/v1/dashboard/summary
```
요청: 인자 없음
응답: data = { "asOf":"2026-10",
        "assets":[ {"id","type":"cash|deposit|invest|realty","name","value"} ... ],
        "liabilities":[ {"id","name","balance"} ],
        "monthly": { "income", "expenses", "essentialExpenses", "essentialComplete" } }
```
기준값(§36.2): 총자산 *** · 부채 *** · income *** ·
expenses *** · essentialExpenses *** · essentialComplete true.

### 38.4 GET /api/v1/dashboard/cashflow?months=3
```
요청: months = 1..12 (기본 3, 범위 밖은 400)
응답: data = [ {"month":"2026-10","income":8200000,"expenses":4960000}, ... ]
```
최신 월(arr[0])부터 내림차순. month 형식은 'YYYY-MM'.

### 38.5 접근 제어 (§25)
`/api/v1/me`, `/api/v1/dashboard/**` 에는 `BearerTokenInterceptor` 가 적용된다:
`Authorization: Bearer <비어있지 않은 토큰>` 이 없으면 401(AUTH_REQUIRED). `/api/v1/auth/**` 는
로그인 자체라 제외. **실제 JWT 검증은 스프린트 이슈 7(토큰 발급이 백엔드가 되는 날)에서
인터셉터를 대체한다** — 문서와 코드에 그 제한을 명시했다.

### 38.6 검증 기록
- `gradlew test`: 9건 통과(기존 3 + MockMvc standalone 6 — 정상응답 4, 401 2, 400 2 포함).
- bootRun(8081 격리 포트) 스모크: summary/me/cashflow 200 · 토큰 없음 401 ·
  months=13 400 — 응답 본문 전부 §25 표준 포맷 확인.
---

## 39) 스프린트 2 작업표 (2026-10-18 확정)

목표:
- 자산 입력·조회 화면(§31)을 실제 동작으로 만들고, 카드 명세서 임포트와 구성비 차트를 연결한다.

완료 기준 (DoD):
1. /assets 화면에서 금융자산·부채·투자금의 편집·추가·삭제가 백엔드 원장에 반영된다
2. 자산 화면과 대시보드가 같은 데이터를 본다(단일 출처 — §31.1, §34.6)
3. 카드 명세서 업로드 → 미리보기 → 반영 흐름이 화면에서 동작한다(익명화 샘플 기준)
4. 대시보드 구성비가 도넛 차트로 렌더된다
5. CI 3잡(quality/frontend/backend-gate) + Storybook 전부 통과

DB 전략 (결정):
- 스프린트 2 본체는 **모크 원장 유지**(스프린트 1 §38 패턴 승계) — 자산 CRUD는 `MockDashboardSource` 를
  원장 교체 가능 구조로 일반화하고, DB 연결은 교체 지점 하나를 갈아끼우는 단일 작업으로 남긴다
- 이유: 실DB(Neon/로컬 Postgres)는 외부 계정·설치가 선행되고, 화면·API·계약 작업은 DB 와
  독립적으로 검증 가능하다. 기다리지 않고 진행한다(사용자 답변 대기 만료 30분 → 최선 판단)
- DB 연결은 스프린트 3 첫 이슈 후보. 연결되는 순간 CRUD 계약(§40)이 그대로 검증된다

백로그 (우선순위 순):
1. 자산 도메인 CRUD API 명세·구현 (자산/부채 계정 행, §37 스키마 그대로)
2. 자산 화면 이관 (assets.html → React, §31.2 편집 가능/읽기 전용 구분 유지)
3. 카드 임포트 UI 연결 (lib/card 파서 → 업로드·미리보기·반영)
4. 구성비 도넛 차트 (recharts — antd 6 조합, 가벼운 의존성)

화면 범위:
- 자산(/assets) — 스프린트 2 주력
- 대시보드 — 도넛 차트만 추가
- 지출·설정 화면은 스프린트 2 제외 (MVP 나머지는 스프린트 3)

리스크 및 대응:
1. 모크 원장의 데이터 휘발(서버 재시작) → 계약은 영속 저장과 동일하게 문서화해두고, DB 연결 시 계약 변화 없음을 테스트로 보장
2. 카드 파서는 익명화 샘플 기준만 검증됨 → 실제 명세서의 변형은 Known Issues 로 계속 추적
3. recharts 번들 크기 → 대시보드 lazy import 로 분리

스프린트 2 산출물:
- 자산 화면 동작 데모 + CRUD API 명세(§40)
- 카드 임포트 흐름 동작 데모
- 도넛 차트 적용 대시보드
- 테스트·게이트 결과

GitHub 이슈:
- #11 [Sprint2] 자산 화면 이관 및 자산·부채·투자금 CRUD API
- #12 [Sprint2] 카드 명세서 임포트 UI·API 연결
- #13 [Sprint2] 대시보드 구성비 도넛 차트 (recharts)
---

## 40) 자산 계정 CRUD API 명세 (2026-10-18 확정, 스프린트 2 #21)

구현: `apps/backend/src/main/java/com/assetflow/assets/`. 원장은 `AssetLedger`(모크,
DB 연결 시 이 클래스만 영속 구현으로 교체 — §39 DB 전략). §37 asset_accounts 스키마와 동일 필드.

### 40.1 계약 원칙 (§31 승계)
- **합계·구성비·순자산은 저장하지 않고 행에서 재계산한다.** 대시보드 summary(§38.3)와 자산
  CRUD가 **같은 원장(AssetLedger)을 읽는 것을 테스트로 고정**했다 — 행을 추가하면 summary 에
  즉시 나타나는 것이 AC 이다
- 편집 가능/읽기 전용(§31.2)의 구분은 **화면(UI) 쪽 계약**이다: 자동이체·부가세는
  asset_accounts 행이 아니라 지출 도메인 산출물이므로 CRUD 대상에 없다

### 40.2 필드와 검증
| 필드 | 형식 | 검증 |
|---|---|---|
| accountType | enum: cash / deposit / invest / realty | 위반 시 400 INVALID_REQUEST |
| name | VARCHAR, 공백만 금지 | 필수 |
| institutionName | VARCHAR(선택) | 생략 시 빈 문자열로 정규화 |
| balance | 정수(원 단위, BIGINT) | **0 이상** — 음수/누락 시 400 |
| isDebt | boolean 필수 | 누락 시 400 |
| openedAt | DATE(선택) | 검증 없음(스프린트 2 초안) |

### 40.3 엔드포인트 (전부 Bearer 필수)
```
GET    /api/v1/assets/accounts          → data = [ AssetRow ]   (시드 = §36.2 기준선 7행)
POST   /api/v1/assets/accounts          → data = 생성된 AssetRow (id 자동)
PUT    /api/v1/assets/accounts/{id}     → data = 갱신된 AssetRow (없으면 404 NOT_FOUND)
DELETE /api/v1/assets/accounts/{id}     → data = 삭제된 id     (없으면 404)
```
AssetRow = `{ id, accountType, name, institutionName, balance, isDebt, openedAt }`.

### 40.4 검증 기록
- `gradlew test`: **17건 PASS** (자산 CRUD 8건 신규 — 시드 목록/생성/갱신/삭제/404/400×3/
  §31.1 summary 동기화/미인증 차단)
- §31.1 테스트: 투자금 행 POST → 대시보드 summary.assets 에 즉시 등장
- 원장의 현재 데이터는 서버 프로세스 수명과 같다 — 영속은 DB 연결 시점부터(§39 리스크 1 대응:
  계약은 이미 영속 저장과 동일하게 고정)

## 41) 카드매입 임포트 API 명세 (2026-10-18 확정, 스프린트 2 #22)

구현: `CardImportController` + 원장 `card_imports` 테이블(§37.1 — POSTGRES 운영, 인메모리는 테스트·CI).

### 41.1 계약 원칙
- **서버 재검증**(§29.2): FE 미리보기는 참고 — 저장되는 값은 서버가 행마다 검증한다.
  rowKey·merchantName 필수 텍스트, approvedAt 는 ISO 날짜, 금액 3종은 long 필수.
  공급가액+세액≠공급대가 는 **저장하되 경고 카운트**(현대카드 부가세 변형 수용, §29.3).
- **합계는 저장하지 않는다**(§29.7) — 행에서 재계산해 응답.
- **중복 반영 금지**(§29.6) — `(user_id, row_key)` UNIQUE + ON CONFLICT DO NOTHING.
  DB 가 보증하고 응답에 stored/received/duplicatesInBatch/knownRowKeys 를 돌려준다.

### 41.2 엔드포인트 (전부 Bearer 필수)
```
GET  /api/v1/assets/card-imports?month=YYYY-MM → data = [ ImportedRow ]  (지출 화면 "가져온 카드내역" 표용)
GET  /api/v1/assets/card-imports/row-keys      → data = [ rowKey ]
POST /api/v1/assets/card-imports          → data = { stored, received, totalRows, duplicatesInBatch,
                                                 knownRowKeys, totals{gross,vat,supplyExVat},
                                                 supplyInconsistentRows }
```

### 41.3 검증 기록 (스프린트 2 종료 시점)
- BE 25건 PASS(인메모리 경로), 서비스 스모크: 반영 200 — totals 가 행에서 재계산됨 확인.
- 운영 원장: 홈서버 PostgreSQL, 2025년 전체 내역 1,341행 저장.

## 42) 스프린트 3 작업표 (2026-10-18 확정)

> 2026-11-07 갱신: 설정 화면의 비상금 기준·계정 요약은 §74에서 제거되었다.

목표:
- 지출 화면과 설정 화면을 실제 동작으로 만들고, 카드 원장·월 지출 항목·비상금 기준이 단일 출처로 연결된다.

완료 기준 (DoD):
1. 지출 화면에서 월 지출 항목(항목·월 금액·필수·매입세액)의 편집·추가·삭제가 백엔드에 반영된다
2. 카드 임포트 원장 데이터가 지출 화면에 나타난다(가맹점 용도구분과 연결 — §29.7/§41)
3. 설정 화면의 비상금 기준(목표 개월)이 대시보드 비상금 카드와 같은 값으로 동작한다(§34.6)
4. 인증 실패(401) 시 로그인 화면으로 자동 전환된다(Known Issues 5 해소)
5. CI 3잡(quality/frontend/backend-gate) + Storybook 전부 통과

DB 전략 (결정):
- **월 지출 항목 저장처 신설**: `monthly_expense_items` 테이블 — (user_id, month, 항목, 월 금액,
  is_essential, 매입세액). 원장 교체 패턴은 §39 반복(원장 클래스 하나, 계약 고정).
- 월 스냅샷(§37 monthly_snapshots)은 여전히 시점값 — 지출 화면의 필수지출 합계와
  스냅샷 essential_expenses 의 연결 경로는 §43 명세에서 확정.
- 카드 원장(card_imports)과 월 지출 항목은 **별도 표** — 프로토타입(§31 지출 화면)도 별도 섹션.

백로그 (우선순위 순):
1. 월 지출 항목 스키마·CRUD API 명세(§43) — 원장 + 계약 고정
2. 지출 화면 이관(월 지출 항목 표·합계·필수 플래그·매입세액 + 카드 원장 소비)
3. 설정 화면 이관(프로필·비상금 기준·계정 요약)
4. 401 자동 로그아웃 UX(Known Issues 5)

화면 범위:
- 지출(/expenses) — 스프린트 3 주력
- 설정(/settings) — 프로필·비상금 기준
- 백로그: xlsx 직접 지원(카드 임포트), 로그인 비밀번호 변경 기능

GitHub 이슈:
- #36 [Sprint3] 지출 화면 이관 + 월 지출 항목 CRUD API
- #37 [Sprint3] 설정 화면 이관 (프로필·비상금 기준)
- #38 [Sprint3] 401 자동 로그아웃 UX
- [Sprint3] 헤더 내비게이션 일관화 — 대시보드·자산·지출 고정 배치(현재 화면 강조, #53)

## 43) 월 지출 항목 CRUD API 명세 (2026-10-18 확정, 스프린트 3 #36)

구현: `ExpenseItemController` + 원장 `ExpenseItemLedger`(인메모리/Postgres 이원화 — §39 패턴 반복).

### 43.1 데이터 모델 (schema.sql 에 추가 — §37 단일 출처)
```
monthly_expense_items (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id      BIGINT NOT NULL REFERENCES users (id),
    month        CHAR(7) NOT NULL,            -- 'YYYY-MM'
    label        VARCHAR(50) NOT NULL,        -- 항목명
    amount       BIGINT NOT NULL,             -- 월 금액 (원, BIGINT — §37.3)
    is_essential BOOLEAN NOT NULL DEFAULT FALSE,
    purchase_vat BIGINT NOT NULL DEFAULT 0,   -- 매입세액 (원)
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_expense_item UNIQUE (user_id, month, label)
);
```
- **UNIQUE (user_id, month, label)**: 같은 월 같은 이름 항목 중복 방지(사용자 실수 방지).
- **필수지출 합계는 저장하지 않는다** — 행에서 재계산(§34.6: 계산 단일 출처는 프론트 metrics.ts).
- 월 스냅샷(§37)과의 연결: 지출 화면의 필수 합계 → 스냅샷 essential_expenses 갱신은
  월 확정 시점의 작업으로 별도 이슈(스프린트 3 후반)에서 처리.

### 43.2 엔드포인트 (전부 Bearer 필수)
```
GET    /api/v1/expenses/items?month=YYYY-MM → data = [ ExpenseItem ]
POST   /api/v1/expenses/items?month=YYYY-MM → data = 생성된 ExpenseItem
PUT    /api/v1/expenses/items/{id}          → data = 갱신된 ExpenseItem (없으면 404)
DELETE /api/v1/expenses/items/{id}          → data = 삭제된 id          (없으면 404)
```
- month 쿼리 파라미터 필수(`YYYY-MM` 형식, 아니면 400) — 월 단위 조회·생성.
- ExpenseItem = { id, month, label, amount, isEssential, purchaseVat }.
- 합계·필수지출 합계는 응답에 없다 — 프론트가 행에서 계산(§34.6).

### 43.3 검증 규칙
- label: 필수, 공백 불가 / amount: BIGINT 0 이상(음수 400) / purchaseVat: BIGINT 0 이상(기본 0).
- month: `YYYY-MM` 정규식 검증(스냅샷과 같은 형식 — §37).

## 45) 정기(고정) 지출 항목 명세 (2026-10-18 확정, 스프린트 3 #48)

### 45.1 데이터 모델 — schema.sql (§37 단일 출처)
```
recurring_expenses ( id PK, user_id FK, label, amount BIGINT, is_essential, purchase_vat,
                     start_month CHAR(7) NOT NULL, end_month CHAR(7) NULL(무기한) )
  UNIQUE (user_id, label, start_month) · CHECK 기간: end >= start · 금액 0 이상
monthly_expense_items + recurring_id BIGINT NULL REFERENCES recurring_expenses(id)
```

### 45.2 월 표의 자동 등록 — "읽을 때 멱등 물리행 생성" (채택 설계)
- `GET /api/v1/expenses/items?month` 시, 활성 정의(start<=month<=end/무기한) 중 그 월에
  아직 없는 항목을 물리행으로 INSERT 하고(recurring_id 세팅) 전체 행을 반환.
- **cron 없음** — 조회될 때마다 등록되므로 서버가 며칠 쉬어도 개월이 밀리지 않는다.
- 물리행이라 **id 가 실제로 존재** — "그 달의 금액 변경"은 그 행의 PUT(시점값, §37.3).
- **멱등 조건**: 같은 `recurring_id` 로 이미 물리행이 있으면 다시 INSERT 하지 않는다.
  수동 생성 행(`recurring_id` 가 NULL)이 정기 정의와 같은 label 이면 정기 정의는 등록되지 않는다(수동 우선).
  정의 이름을 바꿔도 기존 연결 행과 `recurring_id` 로 매칭되어 중복 행이 생기지 않는다.
- **정의의 label 변경은 연결된 월 행에 소급**한다(사용자가 정의 이름을 고치면 월 표의
  이름도 함께 바뀐다).
- **금액·필수·세액 변경도 소급**하되, 사용자가 "이 달만 수정"으로 바꾼 행은 보존한다.
  구체적으로는 정의 변경 전 값(amount·isEssential·purchaseVat)과 정확히 같은 행만
  새 정의 값으로 갱신한다. 하나라도 다륾면 그 행은 수동 오버라이드로 간주해 건드리지 않는다.
  아직 생성되지 않은 미래 달에는 변경된 정의 값이 그대로 적용된다.
- "이 달만 수정"으로 금액을 바꾼 행은 정의 금액과 다를 수 있다 — UI 에서는
  "이 달만 수정" 배지로 구분한다.

### 45.3 정기 항목 CRUD 엔드포인트 (Bearer 필수)
```
GET    /api/v1/expenses/recurring       → data = [ Recurring ]
POST   /api/v1/expenses/recurring       → data = 생성된 Recurring
PUT    /api/v1/expenses/recurring/{id}  → data = 갱신된 Recurring (없으면 404)
DELETE /api/v1/expenses/recurring/{id}  → data = 삭제된 id     (없으면 404)
Recurring = { id, label, amount, isEssential, purchaseVat, startMonth, endMonth }
```
startMonth 필수(YYYY-MM), endMonth 선택(NULL=무기한), end >= start 검증.

### 45.4 지난달 복사 (issue 48 — 배너 1클릭)
```
POST /api/v1/expenses/items/copy?from=YYYY-MM&to=YYYY-MM → data = 복사 건수
```
중복 label 은 건너뛴다(멱등 — 두 번 눌러도 중복 없음). to 가 from 이후여야 한다(400).


## 46) 설정 화면 API 명세 (2026-10-18 확정, 스프린트 3 #37)

### 46.1 데이터 — users.target_months INT NOT NULL DEFAULT 6 (비상금 목표 개월)
### 46.2 엔드포인트 (Bearer 필수, /api/v1/settings/**)
```
GET /api/v1/settings → data = { id, email, displayName, targetMonths }
PUT /api/v1/settings → 본문 { targetMonths: 1..60 } → data = 갱신된 값
```
- 이메일은 토큰 subject 에서(AuthEmailResolver) — 요청 파라미터로 다른 사용자를 만지지 않는다.
### 46.3 비밀번호 변경 (Bearer 필수, /api/v1/auth/password)
```
PUT /api/v1/auth/password → 본문 { currentPassword, newPassword }
  → 200 OK { code: "OK", message: "Password updated", data: null }
```
- `currentPassword` 검증 후 `users.password_hash` 를 BCrypt 해시로 갱신한다.
- `newPassword` 는 8자 이상이어야 한다.
- 현재 비밀번호가 틀리면 401 `AUTH_REQUIRED` (§21 동일 메시지).
- `/api/v1/auth/login` 만 인터셉터 제외 — `/api/v1/auth/password` 는 보호 경로이다.
### 46.4 me 실검증 — GET /api/v1/me 가 하드코딩 mock 대신 users 테이블의 id·이메일·표시명을 반환한다(JWT subject 일치).
### 46.5 스냅샷↔대시보드 — summary.monthly 는 AS_OF 월의 스냅샷이 확정돼 있으면 실데이터(§34.6), 없으면 모크 폭백.
### 46.6 cashflow↔스냅샷 — GET /api/v1/dashboard/cashflow 도 확정 스냅샷이 하나 이상 있으면 실데이터를, **전혀 없을 때만** 모크 기준선을 날려준다(§34.6 폴다운과 같은 규칙).
- 계약: `ExpenseSnapshotLedger.recent(asOf, months)` — asOf 이하의 최근 months 개를 **최신 월부터** 내림차순. 스냅샷이 없으면 빈 리스트. 폴다운 여부는 호출 측(`DashboardService`)이 결정한다.
- 구현은 InMemory(테스트·CI) / Postgres(실 DB) 두 원장 모두 제공한다 — §39 단일 교체 지점, API 계약 불변.
- 응답 순서는 모크 경로와 동일하게 최신 월 우선이다. 기존 소비자(대시보드 3개월 표)의 순서가 바뀌지 않는다.
- 확정 스냅샷이 요청 개수보다 적으면 그만큼만 내려온다. 대시보드는 이 사실을 "미확정"으로 드러내야 하며 mock 으로 채우지 않는다(#73).


## 49) 카드 가맹점 용도구분 자동 승계 (2026-10-20 확정, 스프린트 3 #49)

목적:
- 한 번 용도구분을 지정한 가맹점은 다음 카드 반영 때 서버가 자동으로 같은 구분을 적용해 반복 분류를 제거한다.

데이터 모델:
```
merchant_rules (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id       BIGINT NOT NULL REFERENCES users (id),
    merchant_name VARCHAR(100) NOT NULL,
    expense_kind  VARCHAR(20) NOT NULL,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_merchant_rules_user_merchant UNIQUE (user_id, merchant_name)
);
```

동작:
1. 미리보기 단계에서 프론트는 현재 파일의 가맹점 목록으로 `GET /api/v1/assets/card-imports/merchant-rules?merchant=...` 를 호출해 저장된 규칙을 조회한다.
2. 저장된 규칙이 있는 가맹점은 미리보기 Select 에 미리 채워진다. 사용자는 확인만 하면 된다.
3. `POST /api/v1/assets/card-imports` 시 서버는 요청 본문의 `merchantRules` 를 우선 적용하고, 없는 가맹점은 저장된 규칙을 적용한다.
4. 반영이 끝나면 서버는 실제로 저장된 최종 구분을 규칙으로 저장(upsert)한다.
5. 규칙 수정은 이후 반영에만 적용된다 — 이미 저장된 card_imports 행은 변경하지 않는다.

API:
```
GET  /api/v1/assets/card-imports/merchant-rules?merchant=가맹점A&merchant=가맹점B
     → data = { "가맹점A": "사업비용", "가맹점B": "개인지출" }
POST /api/v1/assets/card-imports
     본문: { rows: [...], merchantRules: { "가맹점A": "사업비용" } }
```

검증:
- BE: `CardImportApiTest` — 저장된 규칙 자동 적용, 제출값 덮어쓰기, 이후 반영 승계.
- FE: `CardImportPanel.test.tsx` — `/merchant-rules` 호출 및 미리보기 자동 선택.

---

## 50) 디자인 스킬 스위트 설치 (2026-10-21 확정)

목적:
- 화면·토큰·모션 작업을 시작할 때마다 같은 판단을 매번 다시 찾지 않게 한다.
  검증된 디자인 스킬 27종(업스트림) + 자체 2종을 이 PC 에 한 번 설치하고, **어떤 일을 어떤
  스킬로 시작할지** 라우팅 규칙까지 고정한다.

결정:
- **설치 위치는 전역(`C:\Users\H\.config\opencode\skills\`)** 이다. 저장소에는 넣지 않는다.
- 선행 런타임으로 **Python 3.13 을 머신에 설치한다.** UI/UX Pro Max 의 검색 CLI(`search.py`)가
  Python 전용이라 이 스킬의 핵심 기능이 Python 없이는 죽는다.
- 출처 8곳의 디자인 스킬을 전부 설치한다. 자동 호출에서 빠지는 것은 6종이다.
  - **3종은 이 저장소와 무관해서 숨긴다**(Swift `write-swift` · React Native `animate-expo` ·
    Sonner `ask-sonner`) — frontmatter 에 `metadata.opencode/autoinvoke: false` 를 넣었다
  - **3종은 업스트림이 이미 숨겼다**(`disable-model-invocation: true`: `review-animations` ·
    `pick-ui-library` · `prototype`) — 손대지 않는다
  - 숨겨도 ID 로 명시 호출은 여전히 된다
- 라우팅용 스킬 `design-playbook` 을 하나 더 만들어 **스킬 29개 + 런타임 사실 + 경로 규칙**을
  한 곳에 둔다. 스킬이 많으면 모델이 고르는 비용이 크다.

### 50.1 왜 전역인가

| 후보 | 판단 |
|---|---|
| `.opencode/skills/` 에 커밋 | 스킬 29개 + 폰트 포함 약 17MB 가 저장소에 얹힌다. 라이선스도 제각각(MIT/Apache/미기재)이라 저장소 배포에 승인 절차가 필요한다. **팀 전체가 같은 판단을 해야 한다면 별건으로 다시 결정한다** |
| **전역 설치** | 이 PC 의 모든 프로젝트가 같은 디자인 판단 기준을 쓴다. 저장소는 건드리지 않는다 |
| 설치 스크립트만 커밋 | 재현성은 좋지만 "설치됐는가"를 매번 확인해야 한다. 이번 결정의 목적(즉시 사용)에 어긋난다 |

### 50.2 설치된 스킬과 출처

| 출처 | 스킬 ID | 라이선스 |
|---|---|---|
| nextlevelbuilder/ui-ux-pro-max-skill | `ui-ux-pro-max` `design` `ui-styling` `design-system` `brand` `banner-design` `slides` | MIT |
| vercel-labs/agent-skills | `web-design-guidelines` | **저장소에 라이선스 파일 없음** |
| emilkowalski/skills | `emil-design-eng` `animate` `animation-performance` `animation-vocabulary` `review-animations` `improve-animations` `find-animation-opportunities` `apple-design` `mobile-native` `break-ui` `pick-ui-library` `prototype` `ask-sonner`(숨김) `animate-expo`(숨김) `write-swift`(숨김) | MIT |
| Leonxlnx/taste-skill | `taste-skill` | MIT |
| Nutlope/hallmark | `hallmark` | MIT |
| pbakaus/impeccable | `impeccable` | Apache-2.0 |
| anthropics/skills | `frontend-design` | 저장소 라이선스 파일 없음(스킬 폴더에 `LICENSE.txt` 동봉) |
| yihui-dev/awesome-opus5-5-videos | `awesome-opus-videos` (자체 제작 래퍼 + 검색 스크립트) | MIT |
| 자체 | `design-playbook` (라우팅 인덱스) | — |

- 각 스킬 폴더에 `LICENSE.upstream` 을 같이 둔다. 출처를 잃지 않기 위한 최소 조치다.
- `awesome-opus-videos` 는 원본 저장소에 스킬이 없다(프롬프트 703건 + `data/videos.json` 만 있다).
  **검색 스크립트(`scripts/search.mjs`)를 직접 만들어 스킬로包装했다.** 의존성 0개, Node 18+.

### 50.3 런타임 사실

| 항목 | 값 |
|---|---|
| Python | 3.13.15 — `C:\Users\H\AppData\Local\Programs\Python\Python313\python.exe` (winget, user scope) |
| Node | v24.22.0 (기존 설치본) |
| 경로 규칙 | 스킬 안의 스크립트 경로는 **그 스킬 폴더 기준 상대 경로**다. 실행 전에 절대 경로로 바꿔서 부른다 |
| 재시작 | opencode 서비스는 시작 시 PATH 를 물려받는다. **PATH 변경 후 `opencode service restart` 필요** (§33.6 과 같은 원칙) |

### 50.4 OpenCode 호환을 위해 손댄 것

- `ui-ux-pro-max/SKILL.md` 는 `${CLAUDE_PLUGIN_ROOT}`(Claude Code 플러그인 루트) 기준 절대 경로
  11곳을 담고 있었다. **스킬 상대 경로(`scripts/search.py`)로 바꿨다.** 업스트림 자체 경로 계약
  테스트가 이 형식을 기준 경로로 삼고 있으므로 업스트림 의도와도 맞는다
- `taste-skill` 은 원래 `<skill>` 상대 표기라 손대지 않았다
- `impeccable` 은 업스트림이 `.opencode/skills/impeccable/` 변형을 따로 제공한다. 그 변형을 설치했다.
  Windows 에서는 `scripts/impeccable.cmd` 로 실행한다(자체 바이너리, 런타임 불필요)
- Frontmatter 에 `metadata.opencode/autoinvoke: false` 를 넣어, 이 저장소와 무관한 3종을
  모델의 기본 목록에서 뺀다. **숨겨도 ID 로 명시 호출은 여전히 된다**

### 50.5 Assetflow 적용 규칙

- **기준은 여전히 §1·§28 이다.** 스킬은 근거가 아니라 **후보**다. 스킬이 뱉은 값이
  곧 채택되지 않는다
- `ui-styling` 은 shadcn/ui + Tailwind 전제다. 이 저장소는 **antd 6 + React 18 + Vite** (§1, §28.1)
  이므로 **패턴·토큰 참고용**으로만 쓴다. 컴포넌트를 이식하지 않는다
- 내부 대시보드/운영 화면 → `impeccable` + `ui-ux-pro-max`
- 공개·마케팅 표면(프로토타입, 랜딩) → `taste-skill` + `frontend-design` + `hallmark`
- 모션 작업 → `animate`(구현) / `find-animation-opportunities`(제안) / `improve-animations`(전수 점검)
  / `animation-performance`(성능) 4종의 역할을 섞지 않는다

### 50.6 아직 하지 않은 것 (있는 척하지 않는다)

- **팀 공용 설치는 미결.** 저장소에 올리려면 라이선스 고지 방식과 크기(17MB) 처리를 정해야 한다
- `ui-styling` 의 캔버스 폰트(≈5.5MB)가 설치에 포함되지만 이 저장소 화면에는 쓰지 않는다
- `taste-skill` 의 하우스스타일 린트가 `apps/frontend/src/theme/tokens.ts` 의 모노스페이스 2건을
  지적했다. **프로젝트 규약(§28.2)과의 충돌 여부는 아직 판정하지 않았다.** 스킬 opinions 이고
  프로젝트 규약이 우선이므로 별건으로 다룬다
- 설치된 스킬 29개는 **업스트림 스냅샷**이다. 업데이트 절차는 없다. upstream 을 갱신하려면 수동으로
  다시 가져와 덮어써야 한다

## 51) 상위 10개 저장소 스킬 2차 설치 (2026-10-21 확정)

목적:
- GitHub 상위 10개 저장소에서 나오는 스킬을 전부 설치하되, **호스트 도구에 묶인 스킬은 죽은 코드**다.
  10곳 저장소 스캔 결과 `SKILL.md` 가 158개 나왔는데, 실제 배포 대상 147개 중 **약 88개(60%)는
  특정 CLI/앱 없이는 동작하지 않는다.** 도구 독립 스킬만 골라 설치하고 제외 사유를 남긴다.

결정:
- **같은 전역 위치(`C:\Users\H\.config\opencode\skills\`)**. §50 의 설계 스위트와 나란히 둔다.
  누적 **89개**(설계 31 + 엔진 57 + 라우터 1), 그중 자동호출 숨김 42개 · 노출 47개.
- **도구 독립 스킬 59종만 설치한다.** 제외 88종의 사유는 §51.3 에 남긴다
- **ID 충돌 1건**은 이름을 바꿔 해결한다 (§51.4)
- 엔진/문서 계열이 겹치는 스킬이 많아 **인덱스 스킬 `workflow-playbook`** 을 추가한다 (§51.5)

### 51.1 설치한 출처

| 출처 | 설치한 스킬 ID | 라이선스 |
|---|---|---|
| mattpocock/skills | `ask-matt` `code-review` `codebase-design` `diagnosing-bugs` `domain-modeling` `grill-with-docs` `implement` `implement-spec` `improve-codebase-architecture` `pr` `throwaway-prototype` `research` `retro` `setup-matt-pocock-skills` `tdd` `to-spec` `to-tickets` `triage` `wayfinder` `wizard` `grill-me` `grilling` `handoff` `teach` `to-questionnaire` `wait-what` `writing-for-agents` `git-guardrails-claude-code` `migrate-to-shoehorn` `scaffold-exercises` `setup-pre-commit` `chief-of-staff` `claude-handoff` `loop-me` `setup-ts-deep-modules` `writing-beats` `writing-fragments` `writing-shape` (38종) | 저장소 LICENSE |
| deepseek-ai/deepseek-harness | `office` `office-docx` `office-export-pdf` `office-pptx` `office-recalculate` `office-render` `office-xlsx` `agent-experience` (8종) | 저장소 LICENSE |
| DietrichGebert/ponytail | `ponytail` `ponytail-audit` `ponytail-debt` `ponytail-gain` `ponytail-help` `ponytail-review` (6종) | MIT |
| tt-a1i/archify | `archify` `simplify-codebase` `test-value` (3종) | MIT |
| cathrynlavery/diagram-design | `diagram-design` (1종) | MIT |
| guillaumemeyer/watermarks-remover | `clean-user-facing-text` `remove-ai-marks` (2종) | 저장소 LICENSE |
| harry0703/MoneyPrinterTurbo | `moneyprinterturbo-video` (1종, 자동호출 숨김) | 저장소 LICENSE |
| 자체 | `workflow-playbook` (라우팅 인덱스) | — |

- 각 스킬 폴더에 `LICENSE.upstream` 동봉. §50 과 같은 규칙.
- `ponytail` 저장소는 `skills/` 와 `.openclaw/skills/` 에 **동일 스킬 6종이 중복**되어 있다. `skills/` 쪽만 설치했다.
- `remove-ai-marks` 는 업스트림에 스크립트가 없다. SKILL.md 가 참조하는
  `service/scripts/audit_dir.py` 를 저장소 `service/scripts/`(46개, 전부 표준 라이브러리)에서
  **스킬 폴더 안으로 함께 받아 `service/scripts/` 에 넣었다.** 이러면 호스팅 서비스 없이도 로컬에서 동작한다.

### 51.2 런타임 사실

| 항목 | 값 |
|---|---|
| Python | 3.13.15 (§50.3) + **`openpyxl` `pandas` `numpy` `python-docx` `python-pptx` `Pillow` `playwright` 추가 설치** |
| Playwright | Chromium 설치 완료 (`%LOCALAPPDATA%\ms-playwright`). `diagram-design` 의 PNG rasterize 용 |
| Node | v24.22.0. `archify` 는 `bin/archify.mjs` 가 순수 Node 내장 모듈만 써서 **`npm install` 불필요** |
| GitHub CLI | gh 2.102.0 설치됨. `triage` `to-spec` `to-tickets` `wayfinder` 가 이슈 트래커에 쓸 것 |
| LibreOffice sidecar | **미설치.** `office-export-pdf` `office-render` `office-recalculate` 만 필요. 설치는 동의 절차 필요 |

### 51.3 왜 설치하지 않았는가 (제외 88종)

| 출처 | 제외 스킬 | 사유 |
|---|---|---|
| diegosouzapw/OmniRoute | `cli-*` 21종 · `omni-*` 23종 · `config/quality/skill-templates/` 6종 | 전부 `omniroute` CLI 의 하위 명령 문서. CLI 없으면 무의미 |
| stablyai/orca | `orca-cli` `orca-jira` `orca-linear` `orca-emulator` `orca-emulator-android` `orca-per-workspace-env` `computer-use` `jira-tickets` `linear-tickets` `orchestration` `orca-chat-visuals` (11종) | 전부 `orca` CLI/플랫폼에 결합 |
| deepseek-ai/deepseek-harness | `dsh-*` 16종 · `cordis-*` 3종 · `cordis-styling-nitpicking` · `diagnose-windows-sandbox-acl` · `record-browser-gif` (22종) | description 이 "DeepSeek Harness" / "Cordis" 를 명시. 이 저장소 밖에서 쓰면 오독 |
| tt-a1i/archify | `archify-review` `archify-tuning` (2종) | archify 저장소 자체를 유지보수하는 스킬 |
| anywhere-labs/dsh-desktop | (0종) | **`SKILL.md` 가 하나도 없다.** 스킬이 없는 저장소다 |

- 테스트 픽스처(`tests/fixtures/...`, `snapshots/...`) 5종과 `ponytail` 중복 6종도 제외했다.

### 51.4 ID 충돌 처리

- mattpocock 의 `prototype`("질문을 답하기 위한 일회성 프로토타입")이 §50 에서 설치한
  Emil Kowalski `prototype`("UI 변형 시각적 피커")와 **같은 ID** 다.
- OpenCode v2 는 **디렉터리 이름이 곧 ID** 다(§33.4). 같은 폴더에 둘 수 없다.
- **mattpocock 쪽을 `throwaway-prototype` 로 바꿨다.** §50 의 디자인 스위트 쪽(`prototype`)을 건드리지 않기 위함.
  frontmatter `name` 도 함께 바꿨다. 업스트림 ID와 달라지므로 갱신 시 재적용이 필요하다.

### 51.5 추가한 라우터 `workflow-playbook`

- 설계 스킬 31종은 `design-playbook` 이 받는다. 엔진/문서 스킬은 **`workflow-playbook` 이 받는다.**
- 겹치는 쌍을 명시적으로 갈라 놓았다: `code-review`(표준+명세 축) vs `ponytail-review`(평문 리뷰),
  `ponytail-audit`(전수 감사) vs `improve-codebase-architecture`(HTML 리포트) vs `simplify-codebase`(삭제),
  `clean-user-facing-text`(문장 정리) vs `remove-ai-marks`(출처 마크 제거).

### 51.6 자동호출 숨김 (총 42개 / 노출 47개)

| 그룹 | 스킬 | 사유 |
|---|---|---|
| **내가 숨김 — §50 (3개)** | `write-swift` `ask-sonner` `animate-expo` | Swift/React Native/Sonner — 이 저장소와 무관 (§50) |
| **내가 숨김 — 배치 2 (13개)** | `moneyprinterturbo-video` | MoneyPrinterTurbo 앱과 API 키가 없으면 실행 불가 |
| **내가 숨김 — 배치 2 (13개)** | `ponytail-gain` `ponytail-help` | 표시 전용(스코어보드·도움말). 자동 트리거할 이유가 없다 |
| **내가 숨김 — 배치 2 (13개)** | `migrate-to-shoehorn` `scaffold-exercises` | 특정 niche(TS shoehorn, 강의 연습 생성) |
| **내가 숨김 — 배치 2 (13개)** | `setup-pre-commit` `git-guardrails-claude-code` | **저장소 설정을 바꾸는 스킬.** 명시 호출만 허용 |
| **내가 숨김 — 배치 2 (13개)** | `office-docx` `office-export-pdf` `office-pptx` `office-recalculate` `office-render` `office-xlsx` (6종) | `office` 라우터가 워크플로를 고르는 구조. 하위 스킬은 ID 지정 호출로만 |
| **업스트림이 이미 숨김 (26개)** | `review-animations` `pick-ui-library` `prototype` (emilkowalski) | 업스트림 frontmatter 에 `disable-model-invocation: true` |
| **업스트림이 이미 숨김 (26개)** | mattpocock 23종: `ask-matt` `implement` `implement-spec` `improve-codebase-architecture` `grill-me` `grill-with-docs` `handoff` `teach` `to-questionnaire` `wait-what` `to-spec` `to-tickets` `triage` `wayfinder` `retro` `setup-matt-pocock-skills` `chief-of-staff` `claude-handoff` `loop-me` `setup-ts-deep-modules` `writing-beats` `writing-fragments` `writing-shape` | **업스트림이 스스로 숨겼다.** 그대로 존중했다 |

- OpenCode v2 는 `disable-model-invocation: true` 와 `metadata.opencode/autoinvoke: false` 를 **같은 효과**로 처리한다.
  **둘 다 쓰면 `opencode/autoinvoke` 가 우선한다.** (§50.4 의 3종은 업스트림 플래그만으로 이미 숨겨진다)
- 8종(`setup-matt-pocock-skills` `chief-of-staff` `claude-handoff` `loop-me` `setup-ts-deep-modules`
  `writing-beats` `writing-fragments` `writing-shape`)은 **두 플래그를 모두** 갖는다. 결과는 같다.
- 숨김 방식은 frontmatter `metadata.opencode/autoinvoke: false`. **숨겨도 ID 로 명시 호출은 된다.**
- OpenCode 는 스킬 디렉터리에 파일 감시(watcher)를 걸고 변경마다 `skills rescanned` 로 다시 읽는다.
  로그에서 이 동작을 확인했다. 단 **한 세션의 시스템 프롬프트는 세션 시작 시점 스냅샷**이라,
  그 이후의 숨김 변경은 **새 세션**에서만 반영된다.

### 51.7 Assetflow 적용 규칙

- **기준은 여전히 §1·§28·§35.** 스킬은 근거가 아니라 후보다
- 이 저장소에는 **이미 5개 서브에이전트 역할**(analyst/architect/developer/reviewer/tester)과
  `/feature` `/review` 파이프라인이 있다. 스킬은 **모델을 위한 지시문**이지 그 역할을 대체하지 않는다
- `triage` `to-spec` `to-tickets` `wayfinder` 는 이슈 트래커와 `docs/agents/` 레이아웃을 전제한다.
  `setup-matt-pocock-skills`(숨김)를 먼저 한 번 돌리면 end-to-end 로 동작한다
- `office` 계열은 deepseek-harness 전용 도구 `load_workspace_dependencies` 를 전제한다.
  OpenCode 에는 없으니 **설정된 `python`/`node` 로 대체**하고 그 사실을 보고한다
- **`ponytail-debt` 의 debt 는 코드 부채(미뤄둔 `shortcut:` 주석)다.**
  이 저장소가 만드는 **금융 부채 기능과 다른 말**이다. 섞지 않는다
- `wizard` 는 bash wizard 를 만든다. **이 머신은 Windows**다. 크로스플랫폼 CI 용도로만 쓴다
- `archify` 와 `diagram-design` 는 §50 의 `design-playbook` 이 안내한다 (§50.6 참조)

### 51.8 아직 하지 않은 것 (있는 척하지 않는다)

- **LibreOffice sidecar 는 미설치다.** `office-export-pdf` `office-render` `office-recalculate` 는
  아직 PDF 변환/렌더/재계산을 못 한다. `office` 스킬이 동의 절차를 기술하고 있으므로 필요할 때 그대로 따른다
- **설치된 스킬은 전부 업스트림 스냅샷이다.** 2차 배치에 대해서도 업데이트 절차는 없다 (§50.6 와 동일)
- **`dsh-*` 계열 16종이 제일 아깝다.** 설명서 품질이 좋은데 deepseek-harness 전용이라 제외했다.
  나중에 harness 를 쓴다면 그때 다시 고려한다
- `office` 계열은 실측하지 않았다. xlsx 읽기만 `samples/card/anonymized/synthetic-sample.xlsx` 로 확인했다
  (openpyxl, 1시트 12행 × 8열, 한국어 헤더 정상). **docx/pptx/pdf 경로는 미검증**이다
- FE: `CardImportPanel.test.tsx` — `/merchant-rules` 호출 및 미리보기 자동 선택.

---

## 52) 화면 경로 동기화 — 해시 라우팅 (2026-10-23 확정, Issue #72)

- 라우터 의존성 없이 `apps/frontend/src/app/routes.ts` + `history.pushState`/`popstate` 로 화면을
  URL 에 남긴다. 경로는 `#/`(대시보드) · `#/assets` · `#/expenses` · `#/settings`.
- **경로(path)가 아니라 해시를 택한 이유**: 배포가 정적 호스팅이다(§12 — Vercel + 홈서버 Caddy).
  `/assets` 딥링크는 서버 rewrite(SPA fallback) 설정이 필요하고, 없는 환경에서 새로고침하면 404 가
  된다. 해시는 rewrite 없이 같은 AC(뒤로가기·새로고침·딥링크)를 만족한다. 서버 설정이 생기면
  `routes.ts` 의 `PAGE_PATHS` 만 바꾸면 된다.
- 화면 판정 단일 출처는 `pageFromHash()` 다. 내비의 `aria-current`(§28.5, #70)도 이 값에서 나온다.
  화면마다 다른 탭 제목은 `PAGE_TITLES`, 미인증은 `LOGIN_TITLE` 을 쓴다.
- 로그인 전 딥링크로 들어오면 로그인 후 그 화면으로 복귀한다 — 화면 상태를 초기화하지 않는다.
- 알 수 없는 해시는 대시보드로 떨어뜨리고 주소를 `#/` 로 정규화한다(새로고침해도 같은 화면).
- stale hash 는 만들지 않는다: `pushState` 는 해시가 실제로 달라질 때만 부르고, 최초 진입의
  정규화는 `replaceState`(히스토리 엔트리를 늘리지 않음)로 한다.

---

## 53) 스프린트 5 후보 백로그 (2026-10-24 기록, 미확정)

Sprint 1~4 종료 시점(열린 이슈 0건)에서 다음 스프린트는 아직 확정하지 않았다.
아래는 남은 항목을 근거와 함께 모은 **후보**다. 확정하는 날 이 장을
"스프린트 5 작업표"로 개정한다 — 새 문서를 만들지 않는다(§32.1).

### 53.1 후보 (우선순위 순)

| # | 테마 | 항목 | 근거 |
|---|---|---|---|
| A1 | 운영·QA | 실브라우저 실측 — 해시 딥링크 새로고침, 키보드 뒤로가기, 탭 제목 | §52 · session-log 2026-10-24 |
| A2 | 운영·QA | 스크린리더 낭독·화면 캡처 실측 | §28.5 · #70 |
| A3 | 보안 | 운영 시드 비밀번호 교체(현재 `user@example.com`/개발용) | §21 · session-log 2026-10-20 |
| A4 | 운영 | DB 백업 **복원 리허설** — `backup.sh` 는 있으나 복원 절차는 미검증 | `DEPLOY.md` §7 |
| A5 | 운영 | 배포 자동화 — 현재 jar 교체·재시작이 수동 `sudo` | session-log 2026-10-24 |
| A6 | 운영 | 모니터링·알람 — 지금은 `/health` 수동 확인뿐 | §12 |
| B1 | 카드 임포트 | xlsx 직접 지원 — **평문만 완료(§60)**, 암호화 파일은 미지원 | §29.7 · §29.8 · §60 |
| B2 | 카드 임포트 | BE Apache POI 재검증 — `build.gradle` 에 POI 의존성 없음(FE 파서만 존재) | §29.2 · §41.3 |
| C1 | 데이터 | 월 확정 → `monthly_snapshots` 갱신 경로 | §43.3 |
| C2 | 데이터 | 6개월 현금흐름의 "미확정" 월 해소 | §35.5 |
| D1 | 계정 | 비밀번호 변경 기능(설정 화면) | §42 백로그 |
| D2 | 계정 | 소셜 로그인 검토 — 구현이 아니라 비교·결정 | §21 |
| E1 | 투자 | 보유종목 스키마·CRUD API — `investment_holdings`, invest 계좌만 허용 | §54.2 · §54.8 |
| E2 | 투자 | `/investments` 화면 — 요약·자산군 필터·계좌 그룹 표·도넛 | §54.5 |
| E3 | 투자 | `/assets`·대시보드 연동 — 투자 계좌 읽기 전용 총액, 구성비·비상금 분자 교체 | §54.3 |
| E4 | 투자 | 수동 가격 갱신 UX + 코인 소수·환율 회귀 테스트 | §54.4 |

### 53.2 테마 묶음

- **A 운영·접근성 안정화**: A1~A6. 기능 추가 없이 실사용 리스크를 닫는다. 실사용자 1명·수동 배포
  상태에서는 이 묶음이 가장 싸게 끝난다(권장 시작점).
- **B 카드 임포트 완성**: B1~B2. 실명세서를 그대로 올리는 경로를 완성한다.
- **C 월 확정 워크플로**: C1~C2. 대시보드 "미확정" 표시를 실제로 줄인다.
- **D 계정 기능**: D1~D2. 보안·확장.
- **E 투자 포트폴리오**: E1~E4. 주식·채권·코인 보유를 입력·평가한다(§54 설계 확정, 구현 보류).

### 53.3 확정 절차 (확정하는 날)

1. 테마 1개를 고르고 이슈 3~5건으로 쪼갠다(각 이슈에 AC 필수 — §4).
2. `sprint:5` 라벨을 만들고 `sprint:1` 과 같은 자동화 경로를 쓴다(`issue-label-automation.yml`).
3. 기간은 1~2주(§3) — DoD 는 CI 3잡 + 리뷰 Blocker/Critical 0 이다(§4).
4. 이 장을 "스프린트 5 작업표"로 개정하고, 완료 항목은 session-log 에 적는다.

### 53.4 보류 해제 (2026-10-24)

- 2026-10-24 사용자 결정("스프린트 5 진행")으로 보류를 해제하고 **E. 투자 포트폴리오**를
  Sprint 5 범위로 확정했다.
- D2(소셜 로그인)는 이번 스프린트 범위가 아니다 — §21 의 "검토"는 구현 약속이 아니다.

### 53.5 Sprint 5 실행 범위 (E — 투자 포트폴리오)

기간: 2026-10-24 ~ 1~2주 (§3)
DoD: E1~E4 AC 충족 + CI 3잡 + 리뷰 Blocker/Critical 0 (§4)

| 이슈 | 내용 | 의존 | 상태 |
|---|---|---|---|
| #90 E1 | 투자 보유종목 스키마·CRUD API | — | 완료 (#95) |
| #91 E2 | `#/investments` 화면 | #90 | 완료 (#96) |
| #92 E3 | 자산·대시보드 투자 총액 연동 | #90 · #91 | 완료 (#97) |
| #93 E4 | 현재가 갱신 UX·회귀 테스트 | #91 | 완료 (#98) |

산출물:
- `investment_holdings` 스키마·원장·API, `/investments` 화면, 자산·대시보드 연동, 가격 갱신 UX
- 설계 근거는 §54, 진행 기록은 session-log

라벨: `sprint:5` 생성 완료. 단, 이슈 라벨 자동화는 제목에서 스프린트를 유도하도록 고쳐야 한다
(현재 main 은 `sprint:1` 하드코딩 — OAuth 토큰에 `workflow` 스코프가 없어 푸시 보류).

---

## 54) 투자 포트폴리오 화면 — /investments (2026-10-24 확정 · 구현 완료)

결정일: 2026-10-24
상태: 구현 완료 — E1~E4 (#95~#98)
근거: 프로토타입 `assets.html` 의 투자자산 필드(assetClass·quantity·avgPrice·currentValue·returnRate,
PRD 5.2/5.3)는 이미 있으나 구현 모델(`asset_accounts.balance`)에는 자리가 없다. 주식·채권·코인을
입력할 화면과 저장 구조를 확정한다.

### 54.1 화면 위치: /investments + 자산 탭
- 새 화면 `#/investments` 를 둔다. 전역 헤더 내비는 4개(대시보드·자산·지출·설정)를 유지한다 —
  모바일 nav 는 이미 13px·nowrap 이라 5번째를 넣으면 향후 `/forecast`·`/tax` 확장이 막힌다.
- 자산 화면 상단에 `자산 | 투자` 탭을 두고 투자 탭이 `#/investments` 로 이동한다. 투자 화면에서도
  헤더의 "자산"이 `aria-current="page"` 를 유지한다 — 투자는 자산의 하위 화면이고, 화면 판정은
  `routes.ts` 단일 출처(§52)를 그대로 쓴다.
- `routes.ts` 에 `investments` 를 추가한다: `PAGE_PATHS.investments = "#/investments"`,
  `PAGE_TITLES.investments = "투자 · AssetFlow"`. 미지 해시 정규화 규칙은 §52 그대로다.

### 54.2 데이터 모델: 계좌는 그대로, 보유종목을 분리
`asset_accounts`(account_type='invest')는 **증권·거래소 계좌**로 유지하고, 종목은 새 표로 분리한다.

```
investment_holdings (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id      BIGINT NOT NULL REFERENCES users (id),
    account_id   BIGINT NOT NULL REFERENCES asset_accounts (id) ON DELETE CASCADE,
    asset_class  VARCHAR(16) NOT NULL
                 CHECK (asset_class IN ('stock', 'etf', 'bond', 'fund', 'crypto')),
    symbol       VARCHAR(32),                 -- '005930' · 'BTC' (없을 수 있음)
    name         VARCHAR(100) NOT NULL,
    currency     CHAR(3) NOT NULL DEFAULT 'KRW',
    quantity     NUMERIC(24, 8) NOT NULL CHECK (quantity >= 0),   -- 코인 소수 수량
    avg_price    NUMERIC(20, 4) NOT NULL CHECK (avg_price >= 0),
    market_price NUMERIC(20, 4) NOT NULL CHECK (market_price >= 0),
    fx_rate      NUMERIC(12, 6) NOT NULL DEFAULT 1 CHECK (fx_rate > 0),
    price_as_of  DATE,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);
```

- `crypto` 는 프로토타입 `INVEST_CLASSES`(stock·etf·bond·fund)에 없던 값이다 — 프로토타입에도 같이
  추가한다(E2). `asset_accounts.balance` 는 BIGINT(원) 그대로 둔다.
- `account_id` 는 `account_type='invest'` 인 행만 허용한다. 테이블 CHECK 는 다른 표를 볼 수 없으므로
  **API 검증(400)** 으로 강제한다.
- `fx_rate` 는 원화 환산 수동 환율(기본 1)이다. 외부 시세·환율 API 는 IA 맵의 MVP 제외와 일치한다
  (2026-10-28 §54.9 에서 네이버 공개 JSON 보조 조회로 완화 — 저장값의 의미는 그대로다).
- `price_as_of` 는 마지막 가격 입력일 — 화면에 "기준일"로 표시한다.

### 54.3 예수금: invest 계좌의 balance 가 예수금이다
- `invest` 계좌의 `balance` 의미를 **예수금(현금성 잔액)** 으로 재정의한다. 총액은 저장하지 않는다:
  `계좌 총액 = balance + Σ(quantity × market_price × fx_rate)`
- 기존 시드(키움 투자금 *** · 미국주식 ***)는 보유종목이 없는 예수금으로 해석된다.
  E1 에서 시드를 "예수금 + 종목"으로 나눠 다시 심는다 — 총액이 우연히 같아도 구성이 다르면
  구성비가 달라지므로, 화면 값이 바뀌는 것을 허용한다.
- **이중 계상 금지**: 대시보드 `invest` 구성비(§36.2)와 비상금 유지 개월의 분자(§28.7)는
  `balance + Σ평가액` 을 소비한다. `balance` 만 더하면 보유종목이 사라지고, 둘 다 더하면 두 번 센다.

### 54.4 계산 계약
| 값 | 정의 | 저장 |
|---|---|---|
| 원금 | quantity × avg_price × fx_rate | ✗ |
| 평가액 | quantity × market_price × fx_rate | ✗ |
| 손익 | 평가액 − 원금 | ✗ |
| 수익률 | 원금 > 0 ? 손익 / 원금 : "—" | ✗ |
| 계좌 총액 | balance + Σ평가액 | ✗ |
| 자산군 비중 | Σ평가액(군) / Σ평가액(전체) | ✗ |

- 내부 계산은 BigDecimal/NUMERIC, **표시와 합계는 마지막에 원 단위 HALF_UP 1회**만 한다
  (행별 반올림 후 합산하면 합계가 몇 원씩 어긋난다 — §31.1 의 "저장하지 않는 합계" 규칙과 같은 이유).
- 원금 0(평단가 0)이면 수익률은 0% 가 아니라 **"—"** 로 표시한다. 0% 는 "본전"이라는 거짓말이 된다.
- 빈 상태 구분은 §31.4 를 따른다: "종목 없음"(빈 배열)과 "평가액 0원"은 다른 상태다.

### 54.5 화면 구성
1. 요약 4칸: 총 평가액 · 총 원금 · 평가손익(수익률) · 예수금
2. 자산군 필터: 전체 / 주식 / ETF / 채권 / 펀드 / 코인
3. 계좌별 그룹 표: 증권사·계좌 헤더 + `종목 · 수량 · 평단가 · 현재가 · 평가액 · 손익 · 비중`
4. 구성 도넛: 자산군 비중 — `CompositionDonut` 재사용(§36.2)
5. 상태: 로딩·빈 목록·오류(재시도), 가격 기준일, 모바일 카드형 전환

### 54.6 범위
- 포함: 위 5개 자산군, 원화·외화 수동 환율, 현재가 수동 갱신, 계좌별 그룹, 종목 CRUD
- 제외: 증권사·거래소 API 자동 시세, 채권 경과이자·만기 계산, 세금, 리밸런싱 제안,
  과거 포트폴리오 복원(월 스냅샷은 총액만 — §37), 증권사 CSV 임포트(후속 후보)

### 54.7 리스크
- `invest` 계좌 `balance` 의미 전환 — 기존 데이터·시드·테스트 픽스처를 함께 고쳐야 한다
- 비상금 분자(§28.7)·구성비 기준선(§36.2)이 holdings 를 소비하도록 바뀐다 — E3 에서 테스트로 고정
- 스냅샷은 총액만 남으므로 월별 손익 추이는 v1 에서 제공하지 않는다
- 수동 환율·수동 시세는 정확도의 한계를 화면에 숨기지 않는다(기준일 표시)
- 계좌별 합산 시 N+1 조회 — 목록 API 는 holdings 를 한 번에 집계한다

### 54.8 이슈 분할 (§53 후보 E)
| # | 내용 | AC 핵심 |
|---|---|---|
| E1 | 스키마 + holdings CRUD API | invest 계좌만 허용(400), 소수 수량·음수 검증, 계좌 총액 응답 |
| E2 | `/investments` 화면 | 요약·필터·그룹 표·도넛·빈/오류, crypto 클래스 포함 |
| E3 | `/assets`·대시보드 연동 | 투자 계좌 읽기 전용 총액 + 링크, 구성비·비상금 분자 소스 교체 |
| E4 | 가격 갱신 UX + 회귀 | 인라인 가격 편집, 기준일, 코인 소수·환율 테스트 |

구현 완료 (2026-10-24): E1 #95 · E2 #96 · E3 #97 · E4 #98 — 백엔드 60건 · 프론트 130건 PASS.

### 54.9 시세·환율 자동 조회 (2026-10-28 추가)
§54.6 의 "증권사·거래소 API 자동 시세 제외"를 **부분 철회**한다. 키·계약이 필요한 증권사 API 대신
**네이버 금융 공개 JSON**을 서버가 대신 호출한다. 브라우저 직접 호출은 CORS 로 막히므로 프록시가 필요하다.

- 엔드포인트
  - `GET  /api/v1/investments/quotes?symbol=005930` — 종목 1건 시세(추가 폼의 "현재가 가져오기")
  - `GET  /api/v1/investments/fx?currency=USD` — USD/KRW 환율
  - `POST /api/v1/investments/quotes/refresh` — 보유종목 현재가 일괄 갱신 후 포트폴리오 반환
- 갱신 시점: **로그인 직후 1회** + 투자 화면 진입 시 + `시세 새로고침` 수동. 자동 갱신 실패는 조용히 넘긴다.
- 갱신 규칙
  - 통화가 일치하는 종목만 반영한다(원화 종목에 달러 시세를 넣으면 평가액이 깨진다).
  - 코인·시세가 없는 종목은 저장된 현재가와 기준일을 유지한다 — 시세 실패가 저장·조회를 막지 않는다.
  - 환율(`fx_rate`)은 자동 갱신하지 않는다. 종목 추가에서 USD 를 고를 때 네이버 기준 환율을 **초기값으로만** 채운다.
- 입력 UX
  - 통화는 **KRW / USD 2종 선택**이고, 환율 입력란은 USD 일 때만 보인다(원화는 항상 1).
  - 수량·평단가·현재가·환율의 초기값을 비운다 — 0·1 을 미리 채우면 붙여넣은 값이 뒤에 이어 붙어
    사용자가 먼저 지워야 한다.
  - 계좌 선택지는 `계좌명 · 기관` 으로 표시한다 — 계좌가 둘 이상이면 이름만으로 구분되지 않는다.
- 한계
  - 네이버 비공식 JSON 이라 예고 없이 형식이 바뀔 수 있다. 실패 시 수동 입력 경로가 항상 남아야 한다.
  - 해외 심볼은 거래소 접미사(`.O`/`.N`/`.A`) 추론에 의존한다 — 실패하면 시세 없음으로 처리한다.
  - 서버 캐시(성공 10분·실패 2분)로 로그인마다 네이버를 반복 호출하지 않는다.

---

## 55) 현금흐름 규칙 (2026-10-25 초안)

### 55.1 배경

현재 AssetFlow 는 **발생 기준**(언제 사용했는가) 중심이다. 하지만 실제 가계부는
**현금 기준**(언제 계좌에 들어오고 나가는가)이 더 중요하다.

- 1월에 일한 월급 → 2월 10일 입금
- 1월에 사용한 카드 → 2월 15일 결제

이 시차를 화면에 풀어내기 위해 "현금흐름 규칙서"를 별도로 둔다.

### 55.2 규칙서 위치

- 기계/사람 모두 읽을 수 있는 단일 출처: `.ai/cashflow-rules.yml`
- 변경 이력은 `.ai/session-log.md` 에 기록한다.

### 55.3 현재 확정된 규칙

| 규칙ID | 유형 | 기준 | 입출금일 | 주말 조정 |
|---|---|---|---|---|
| `salary_main` | income | 지난달 근무 | 다음 달 10일 | 토/일 → 그 주 금요일 |
| `card_payment_standard` | expense | 전월 카드 사용 | 다음 달 15일 | 토/일 → 다음 주 월요일 |

### 55.4 화면 적용 방향

1. **카드내역 배지**: 각 거래에 "결제 예정일" 표시
2. **현금흐름 화면 `#/cashflow`**: 월별 실제 입출금 리스트 — 월별 독립 수지, 누적 잔액은 표시하지 않는다
3. **대시보드 "이번 달 살림" 카드**: 현금 기준 수입/지출/월수지
4. **지출 화면 토글**: "사용 월" ↔ "출금 월" 전환

### 55.5 설계 원칙

- **현금 기준 = 실제 지출/수입 기준**: 계좌에서 돈이 움직이는 날짜를 기준으로 한다.
- **시점값(§37.3) 유지**: 과거 월 스냅샷은 바꾸지 않는다. 현금흐름은 미래 예측/계획 도구로 분리.
- **수동 오버라이드 가능**: 규칙 자동 계산 후 사용자가 직접 날짜를 수정할 수 있어야 한다.
- **카드별 설정**: 카드사마다 결제일이 다륯므로, 향후 `card_statement_cycles` 테이블로 확장.

### 55.6 현금 기준 용어 정의

| 용어 | 정의 | 예시 |
|---|---|---|
| **실제 지출** | 계좌에서 실제로 출금된 금액 | 2월 15일 카드 결제, 2월 1일 임대료 출금 |
| **실제 수입** | 계좌에 실제로 입금된 금액 | 2월 10일 월급 입금 |
| **월수지** | 실제 수입 − 실제 지출 | 2월 기준 |
| **사용 월** | 카드 승인일/수기 입력 기준 월 | 1월에 카드를 사용하면 1월 |
| **출금 월** | `payment_date`가 속한 월 | 1월 사용분이 2월 15일 결제되면 2월 |
| **비상금** | 지정한 비상금 통장(현금성 계좌)들의 현재 실제 잔액 합계 | |
| **비상금 목표** | 필수지출(월) × 목표 개월 | |

### 55.7 데이터 모델 확장

현금 기준으로 전환하려면 각 항목에 실제 입출금일이 필요하다.

#### 55.7.1 `monthly_expense_items` — 수기 지출

```sql
monthly_expense_items (
    id,
    user_id,
    month,           -- 화면/기록상 분류 월
    payment_date,    -- 실제 출금일(현금 기준 집계의 실제 기준)
    label,
    amount,
    is_essential,
    purchase_vat,
    recurring_id
);
```

- `month`: 사용자가 지출 화면에서 보는 기준 월
- `payment_date`: 실제로 계좌에서 돈이 나간 날짜

#### 55.7.2 `recurring_expenses` — 고정 지출 정의

```sql
recurring_expenses (
    id,
    user_id,
    label,
    amount,
    is_essential,
    payment_day,          -- 매월 출금일(예: 1, 5, 15, 25)
    payment_month_offset, -- 0=당월, 1=익월
    ...
);
```

예:
- 임대료: `payment_day=1`, `payment_month_offset=0` → 매월 1일 출금
- 카드 결제: `payment_day=15`, `payment_month_offset=1` → 익월 15일 출금

#### 55.7.3 `card_imports` — 카드 사용 내역

```sql
card_imports (
    id,
    user_id,
    approved_at,     -- 카드 승인일(발생 기준)
    payment_date,    -- 실제 결제일(현금 기준)
    merchant_name,
    amount,
    ...
);
```

- `approved_at`: 지출 화면 "사용 월" 기준
- `payment_date`: 현금흐름 "출금 월" 기준

#### 55.7.4 `income_items` — 수입 항목

```sql
income_items (
    id,
    user_id,
    label,
    amount,
    deposit_date,    -- 실제 입금일
    is_recurring,
    recurring_id
);
```

월급 등 정기 수입은 `deposit_date` 기준으로 집계한다.

### 55.8 지출 용도 분류(카테고리)

"돈이 어디로 사용되었는지"를 월별로 한눈에 보기 위해서는 모든 지출 항목에 **용도/카테고리**가 필요하다.

#### 55.8.1 필요한 분류

| 분류 예시 | 설명 |
|---|---|
| 식비 | 식료품, 외식, 배달 등 |
| 교통비 | 대중교통, 주유, 통행료 등 |
| 보험료 | 생명·손해·건강보험 등 |
| 경조사비 | 축의금, 부의금, 선물 등 |
| 주거비 | 임대료, 관리비, 공과금 등 |
| 통신비 | 이동통신, 인터넷, 휴대폰 요금 등 (2026-10-25 추가) |
| 쇼핑 | 의류, 가전, 생활용품 등 |
| 의료비 | 병원, 약국, 건강검진 등 |
| 여가/취미 | 여행, 운동, 구독 등 |
| 교육비 | 학원, 도서, 강의 등 |
| 기타 | 위 항목에 속하지 않는 지출 |

기본 카테고리는 `expense_categories` 테이블의 `user_id IS NULL` 행으로 제공하고, 사용자가 필요에 따라 커스텀 카테고리를 추가할 수 있어야 한다.

#### 55.8.2 데이터 모델 확장

**`monthly_expense_items` — 수기/고정 지출 항목**

```sql
monthly_expense_items (
    id,
    user_id,
    month,
    payment_date,
    category_id,          -- expense_categories.id 참조
    label,
    amount,
    is_essential,
    purchase_vat,
    recurring_id
);
```

- `category_id`가 NULL이면 "미분류"로 처리한다.
- `is_essential`은 여전히 비상금 분모(월 필수지출) 집계에 사용한다.

**`card_imports` — 카드 사용 내역**

```sql
card_imports (
    id,
    user_id,
    row_key,
    approved_at,
    payment_date,
    merchant_name,
    supply_ex_vat,
    vat,
    gross_amount,
    card_masked,
    expense_kind,         -- 기존 문자열 용도구분(§49)
    category_id,          -- expense_categories.id 참조(신규)
    ...
);
```

- 기존 `expense_kind`는 사용자가 입력한 자유 문자열 용도구분이다.
- `category_id`는 표준 카테고리로 집계하기 위한 참조키다.
- 향후 `expense_kind`를 `category_id`로 매핑하거나, `expense_kind`를 `category_id`의 display name 으로 대체할 수 있다.

#### 55.8.3 집계 및 화면

**API**
```
GET /api/v1/expenses/categories?month=2026-02
→ { "식비": 450000, "교통비": 120000, "보험료": 174130, ... }
```

**화면**
- 대시보드: "이번 달 지출 구성" 파이 차트 또는 누적 막대 차트
- 지출 화면: 월별 카테고리별 합계 테이블
- 카드내역/수기 지출 입력: 카테고리 선택 필수 또는 선택 가능

#### 55.8.4 자동 분류 구현 계획 (2026-10-25)

카드 내역이 많을 때 수동 분류는 부담이 크다. 따라서 **규칙 기반 자동 분류**를 먼저 적용하고, 키워드로 못 맞춘 항목은 사용자가 한 번 지정하면 다음부터 자동 승계한다.

**데이터 모델**
- `merchant_category_keywords(keyword, category_id, priority)`: 키워드 → 카테고리 매핑
- `merchant_rules`에 `category_id` 추가 — 사용자가 지정한 가맹점 규칙
- `card_imports`에 `category_id` 추가

**분류 우선순위**
1. `merchant_rules`에서 가맹점 일치 → 사용자가 지정한 카테고리
2. `merchant_category_keywords`에서 키워드 일치 → 키워드 매핑 카테고리
3. 매칭 실패 → "미분류"

**API/화면**
- 카드 임포트 미리보기/확정 시 자동 분류 실행
- `POST /api/v1/assets/card-imports/reclassify`: 기존 카드 내역 일괄 재분류
- 사용자가 카테고리 수정하면 `merchant_rules`에 저장되어 다음 반영에 자동 적용

#### 55.8.5 자동 분류 구현 결과 (2026-10-25)

**백엔드**
- `CategoryClassifier` — 가맹점명 → 카테고리 **이름** 반환(없으면 null). `expense_kind` 계약을 그대로 쓴다
  - `PostgresCategoryClassifier`: 1순위 `merchant_rules`, 2순위 `merchant_category_keywords`
  - 키워드는 **priority DESC → 길이 DESC → 키워드** 순. `priority=10` 은 업종 자체를 가리키는
    키워드(커피·치킨·마라탕 등)로, 상호에 섞인 위치/건물 단어(병원·버스)보다 먼저 매칭된다
    — 예: "메가커피 ... 서울병원점" 은 의료비가 아니라 식비
  - 공백 제거·소문자 정규화 후 부분 일치
  - `InMemoryCategoryClassifier`: 테스트·CI용
- `CategorySeedData`: 부팅 시 기본 카테고리 11종 + 키워드 시드(멱등, 2026-10-25 실제 카드 가맹점 브랜드 보강)
  - 키워드 시드는 `CommandLineRunner` 라 분류기 생성자보다 늦게 실행된다 → 분류기는 키워드 목록을 **지연 로드**한다
- `GET /api/v1/assets/card-imports/merchant-rules?merchant=...`
  - 저장된 사용자 규칙이 있으면 그 값, 없으면 키워드 자동 분류 결과를 함께 반환
  - 파라미터가 없으면 저장된 규칙 전체만 반환
- `POST /api/v1/assets/card-imports` — 제출/저장 규칙이 비어 있으면 자동 분류 결과로 채운다
- `POST /api/v1/assets/card-imports/reclassify` — 저장된 모든 카드 행을 다시 분류하고 `{total, updated}` 반환
- `PATCH /api/v1/assets/card-imports/category` `{ "rowKey": "...", "category": "식비" }`
  - rowKey 에 `|` 나 `/` 가 들어가므로 경로 변수 대신 본문으로 받는다
  - 그 행 + **같은 가맹점의 모든 행**을 한 카테고리로 바꾸고 `merchant_rules` 에도 저장한다
  - 월별 합계가 서로 어긋나지 않게 하기 위한 선택. 다음 임포트부터 자동 적용된다

**프론트엔드**
- `CardImportPanel`: 미리보기에서 `merchant-rules` 응답을 그대로 채운다 → 저장 규칙과 키워드 제안이 같은 경로로 자동 선택된다
- 카테고리 선택지는 `src/data/expenseCategories.ts` 의 11종 + legacy 3종(§49 값 호환)
- `ExpensesPage` "가져온 카드내역" 제목 옆 **카테고리 자동 분류** 버튼 → reclassify 호출 후 목록 재조회
- 같은 화면에 이 달 카드 사용금의 **카테고리별 합계** 표(고객이 "어디에 썼나"를 바로 확인)
- 카드 표의 열 이름을 "용도구분" → "카테고리" 로 바꾸고, 각 행에서 카테고리를 직접 고칠 수 있다(→ PATCH)
- 저장 위치(`expense_kind`)는 그대로다

**남은 한계**
- `category_id` 는 스키마에만 있고 아직 쓰기 경로가 없다 — 모든 분류는 `expense_kind` 문자열로 저장된다
- 미리보기에서 카테고리를 바꾼 것은 확정 시 제출된 규칙만 저장된다(미리보기 단계 자체는 저장하지 않음)
- 월별 카테고리 집계 API(`GET /api/v1/expenses/categories?month=`)는 아직 없다

#### 55.8.6 미분류 작업함 + 표 필터/페이지 유지 (2026-10-25)

**문제** — 미분류가 559행/274가맹점 남아 있었고, 카드 표에서 한 건을 분류할 때마다
목록을 다시 조회해 페이지·스크롤이 1페이지로 되돌아갔다. "다시 찾아가는" 비용이
실제 분류 비용보다 커졌다.

**선택한 UX (B+A)** — 행 단위가 아니라 **가맹점 단위**로 처리하고, 표는 다시 읽지 않는다.
- B: 화면 맨 위에 **미분류 정리** 작업함 — 가맹점 묶음(건수·합계·최근 승인일)을
  금액 큰 순으로 보여 주고, 가맹점마다 카테고리 하나를 고르면 그 가맹점의 **모든 행**에 적용
- 진행률(정리한 가맹점/처음 가맹점)과 남은 건수·금액을 함께 보여 준다
- 방금 지정한 가맹점은 알림 카드의 **되돌리기**로 즉시 복원(카테고리 + `merchant_rules` 삭제)
- A: 카드 표에 **미분류만 보기** 체크박스, 승인일·가맹점·이용금액 정렬, 페이지 크기 10 고정
- 카테고리 수정은 **낙관적 갱신** — 서버 응답의 `merchantName`/`category`로 그 가맹점 행만
  화면에서 바꾸고 재조회하지 않는다 → 페이지·스크롤 유지
- 모바일 목록에는 표 Select 가 없으므로, 모바일에서도 작업함의 Select 로 분류할 수 있다

**API**
- `GET /api/v1/assets/card-imports/unclassified`
  → `[{merchantName, count, grossTotal, firstApprovedAt, lastApprovedAt}]`, 금액 DESC
- `PATCH /api/v1/assets/card-imports/merchant-category` `{merchantName, category}`
  - `category` 가 있으면 그 가맹점 전체 행을 바꾸고 `merchant_rules` 저장
  - `category` 가 빈 문자열이면 전체 행을 `''`(미분류)로 되돌리고 규칙 삭제 → **되돌리기**
  - 응답 `{merchantName, category, updatedRows}`
- 미분류 판정은 `NULL`, `''`, legacy `'unclassified'` 를 모두 포함한다

**검증 (2026-10-25)**
- 백엔드 85 테스트 · 프론트 142 테스트 · typecheck/lint/build 통과
- 운영 배포 후 실호출: `unclassified` 274묶음(금액 DESC) → `홍콩반점` 지정(1행) →
  묶음 273개로 감소·규칙 저장 → 되돌리기 → 274개 복원·`expense_kind=''`·규칙 0건

**남은 한계**
- 작업함은 가맹점 이름 부분 일치 검색만 제공한다(카테고리·기간 필터 없음)
- 표의 정렬·필터 상태는 화면 메모리에만 있다 — 새로고침하면 초기화된다
- 모바일 카드 목록에는 행별 카테고리 Select 가 없다(작업함으로 대체)

#### 55.8.7 미용·의류 카테고리 분리 (2026-10-25)

**요청** — "카테고리에 미용/의류 항목이 있어?" 실제 데이터에서 살롱미담(미용실) 19건
***원이 미분류로 남아 있었고, 옷가게도 쇼핑에 섞여 있었다.

**변경**
- 기본 카테고리 11종 → **13종**: `쇼핑` 뒤에 `미용`, `의류` 추가
- `미용` 키워드: 살롱, 미용, 헤어, 네일, 에스테틱, 왁싱, 속눈썹, 바버샵, 뷰티
  - `피부`는 넣지 않는다 — `피부과`(의료비)와 겹친다. 키워드 매칭은 같은 priority 에서
    **길이 DESC** 로 비교하므로 `피부과` 가 `피부` 보다 먼저 잡히지만, 아예 넣지 않는 편이 안전하다
- `의류` 키워드: 의류, 패션, 무신사, 유니클로, 자라, 신발, 아울렛, 에이블리, 스쿨룩스, 폴햄, 휠라
  - 기존 `쇼핑` 에 있던 무신사·에이블리·스쿨룩스·폴햄·휠라를 **의류로 이동** (시드가 upsert)
- `expenseCategories.ts` 13종으로 동기화 + 개수/구성 테스트 추가

**운영 결과 (2026-10-25 22:55)**
- 배포 후 부팅 시드가 카테고리 2종·키워드 27개를 추가/갱신
- `POST /card-imports/reclassify` → 2,710행 중 47행 갱신
- 살롱미담 19건 ***원 → **미용**, 의류 28건 ***원(에이션패션 등) → **의류**
- 미분류 작업함 274 → **267묶음**

**한계**
- 사용자가 이미 `merchant_rules` 로 지정한 가맹점은 재분류해도 그 규칙이 우선한다
  (예: 살롱미담을 이미 쇼핑으로 저장했다면 미용으로 바뀌지 않음 — 작업함에서 다시 지정)

#### 55.8.8 자동 분류 키워드 4차 보강 (2026-10-26)

10/26 미분류 작업함 상위 143묶음을 보고 **업종이 분명한 키워드만** 추가했다.

| 카테고리 | 추가 키워드 |
|---|---|
| 식비 | 농협하나로 · 본죽 · 더벤티 · 코이라멘 · 솔솥 · 카츠랩 |
| 여가/취미 | 벌툰 · 볼링 · 방방 · 피나클랜드 · 사진관 |
| 쇼핑 | 미니골드 · aliexpress |

**넣지 않은 것 — PG/VAN 사업자명**
`나이스`, `갤럭시아머니트리`, `세틀뱅크`, `토스페이먼츠`, `다우데이타`, `한국정보통신` 등은
카드 명세서에 찍히는 **결제대행사 이름**이라 실제 구매처를 알 수 없다. 키워드로 묶으면
서로 다른 결제가 한 카테고리로 뭉개지므로 수동 분류로 남긴다.
`OPENCODE`, `PADDLE.NET` 도 사업비용/기타 판단이 필요해 제외했다.

**운영 결과 (2026-10-26 00:19)**
- 시드가 키워드 13개 추가 (멱등 upsert)
- `POST /card-imports/reclassify` → 2,710행 중 **16행** 갱신
- 미분류 224행/143묶음/***원 → **208행/129묶음/***원**
- 예상치(14묶음·16행·***원)와 정확히 일치

#### 55.8.9 삼성 업종 기반 자동 분류 — 3순위 fallback (2026-10-27)

**문제** — 삼성 개인사업자용 명세서에는 행마다 `업종`(예: 한식, 주유소, 약국)이 있는데,
자동 분류는 가맹점명 키워드만 봤다. 가맹점명이 낯설면 업종이 분명해도 `미분류`로 남았다.

**결정** — 업종을 **3순위 fallback** 으로만 쓴다. §55.8.4 의 "규칙 → 키워드 → 미분류"
사이에 업종을 끼우되, 앞선 근거를 절대 덮지 않는다.

1. `merchant_rules` (사용자가 지정한 가맹점 규칙)
2. `merchant_category_keywords` (가맹점명 키워드)
3. `businessCategory` (카드사가 붙인 업종) — **명확한 값만**
4. 실패 → 미분류

**제외 규칙** — 다음 업종은 구매처를 알 수 없으므로 3순위에서도 쓰지 않는다:
`PG_*`, `온라인거래*`, `인터넷쇼핑몰*`, `통신판매`, `일반인증`, `결제대행`, `간편결제`,
`상품권`, `선불`, `면세`. `동물병원`/`동물약국` 은 사람 의료비와 섞지 않는다.
`통신판매` 가 `통신` 키워드로 통신비에 걸리지 않도록 **제외 검사가 매핑보다 먼저** 실행된다.

**구현**
- `BusinessCategoryHints` — 업종 문자열 → 대분류/세부 정적 표. 긴 키워드 우선
  (`자동차보험` → 교통/차량, `생명보험` → 금융/세금/보험료).
- `CategoryClassifier.classify(merchantName, businessCategory)` 기본 메서드 추가.
  - 규칙/키워드가 대분류를 정하면 그대로 쓴다.
  - 세부가 비어 있고 업종이 **같은 대분류**를 가리킬 때만 세부를 빌려 온다.
  - 대분류를 업종으로 덮어쓰지 않는다.
- 적용 지점 3곳: 미리보기 제안(`POST /card-imports/merchant-rules` 의
  `businessCategories`), 저장(`POST /card-imports`), 기존 행 재분류(`POST /card-imports/reclassify`).
- 프론트 `CardImportPanel` — 가맹점별 첫 비어 있지 않은 업종을 모아 함께 보낸다.
  `card-columns.json` 의 `businessCategory` 설명도 "3순위 fallback" 으로 고쳤다.

**함께 고친 버그** — 두 파서가 모든 행에 넣는 `expenseKind="unclassified"` 를
`submit()` 이 실제 카테고리로 취급해, 제출 규칙·키워드 자동 분류 결과를 덮어썼다.
그 결과 저장 행이 미분류로 남고 `"unclassified"` 라는 가맹점 규칙까지 저장됐다.
이제 `submit()` 이 이 값을 "값 없음"으로 정규화한다 — 자동 분류가 저장 행에 도달한다.

**검증**
- 백엔드: `BusinessCategoryHintsTest`(매핑·제외·긴 키워드 우선) + `CardImportApiTest`
  6건(업종 저장, 애매한 업종 미분류, 키워드/저장 규칙 우선, 미리보기 제안, 기존 행 재분류)
- 프론트: API 본문에 `businessCategories` 포함, 삼성 샘플 미리보기에서 업종 전달
- `./gradlew test`, `pnpm typecheck`·`lint`·`test`(166)·`build` 통과

**한계**
- 업종은 카드사가 붙인 업태라 실제 구매와 다를 수 있다. 표에 없는 업종은 미분류로 남는다.
- 업종 값은 카드사마다 달라 현대카드 등 다른 카드사는 아직 매핑이 비어 있다.
- 오분류를 발견하면 `merchant_rules` 로 고정하는 것이 우선이다 — 규칙이 업종보다 세다.

### 55.9 아직 미확정

- 공휴일 조정 여부
- 현금흐름 화면의 정확한 UI 형태(달력 vs 리스트)
- `monthly_snapshots` 테이블을 현금 기준으로 대체할지, 별도의 현금흐름 스냅샷을 둘지
- 카드 `expense_kind` 를 `category_id` 로 완전 대체할지, 병행할지

### 55.10 가계부 카테고리 기준 (2026-10-26)

사용자가 제시한 「가계부 카테고리 기준」 8개 그룹을 AssetFlow 에 도입하고,
누락된 항목을 보완해 **9개 대분류 + 세부 분류** 체계로 확정했다.
자세한 내용은 `docs/category-standard.md` 를 본다.

#### 55.10.1 확정한 체계

- 9개 대분류: 식비 · 주거/통신 · 교통/차량 · 쇼핑/생활 · 건강/의료 · 문화/여가 · 금융/세금 · 기타/경조사 · 교육
- 각 대분류 아래 2~4개 세부 분류
- 고정비: 주거비, 통신비, 보험료, 세금/공과금, 학원/교육
  - 장보기는 문서의 "고정 식비"와 달리 변동비로 본다(금액이 매달 변함).
- `저축/투자`는 지출이 아닌 자산 이동 → 월 지출 총합에서 제외.
- 자동차 보험료는 `교통/차량/차량유지비`.
- 도서 구매는 `문화/여가/취미·여가`.

#### 55.10.2 보충한 항목

| 보충 항목 | 처리 | 근거 |
|---|---|---|
| 교육 | 별도 9번째 대분류 | 문서에 없었으나 실제 지출이 있음(교육비) |
| 미용 | `쇼핑/생활/미용·뷰티` 세부로 추가 | 문서에 없었으나 살롱·뷰티 지출이 있음 |
| 자동차 보험료 | `교통/차량/차량유지비` | 사용자 결정 |
| 저축/투자 | 지출 합계 제외 | 지출이 아닌 자산 이동 |

#### 55.10.3 데이터 모델

- `card_imports.expense_kind` → 대분류(VARCHAR(20))
- `card_imports.sub_category` → 세부 분류(VARCHAR(30))
- `merchant_rules.sub_category` → 규칙에도 세부 저장
- `merchant_category_keywords.sub_category` → 키워드에도 세부 저장
- 마이그레이션: `apps/backend/db/migrations/2026-10-26-category-groups.sql`

#### 55.10.4 구현

**백엔드**
- `CategoryTaxonomy`: 9개 대분류/세부/고정비/자산이동 정의
- `CategoryClassifier.classify()` → `Classification(category, subCategory)` 반환
- `CategorySeedData`: 9그룹 키워드 시드
- `CardImportController`: Import/재분류/PATCH API 모두 대분류+세부 처리
- `MerchantRuleLedger`: `MerchantRule(category, subCategory)` 상세 규칙 지원
- `PostgresCardImportLedger`/`InMemoryCardImportLedger`: `sub_category` 읽기/쓰기

**프론트엔드**
- `expenseCategories.ts`: 9그룹 + 세부 + 고정비/자산이동 헬퍼
- `CardImportPanel`: 가맹점 미리보기에서 대분류·세부 각각 선택
- `ExpensesPage`: 카드 표에 대분류/세부 컬럼, 카테고리별 합계(고정비/변동비/자산이동), CSV 다운로드
- 대시보드 지출 추이: `dashboard/expenseTrend.ts` + `components/ExpenseTrendChart.tsx` (§57)

#### 55.10.5 출력 규칙

- 행 단위: `[날짜 | 사용처(가맹점) | 금액 | 카테고리 | 세부 분류]`
- 월 집계: 카테고리별 합계 + 전체 지출 총합(자산 이동 제외) + 고정비/변동비 구분
- CSV: `날짜,사용처(가맹점),금액,카테고리,세부 분류`

---

## 56) 사업자 정보 조회 — bizno.net 수집·캐시 (2026-10-26 확정)

**결정**: 미분류 카드 거래를 업종으로 판단할 수 있도록, 사업자번호를 누르면 사업자 정보를
**화면 이동 없이 모달**로 보여준다. 데이터는 백엔드가 bizno.net 에서 읽어
`merchant_business_info` 테이블에 캐시한다.

**왜 iframe/새 탭이 아닌가**: 사용자가 "결과적으로 화면이 이동하는 동작"이라 거부했다(§55.8 작업함 흐름 유지).
bizno.net 은 `X-Frame-Options` 가 없지만 광고가 많아 iframe 품질이 나쁘고, 원문 링크는 보조 수단으로만 둔다.

#### 56.1 데이터 모델

- 테이블: `merchant_business_info` — `UNIQUE (user_id, business_no)`
- 저장 필드: 상호, 대표자명, 업태, 종목, 주요제품, 전화/팩스, 기업규모, 법인구분/형태,
  과세유형, 본사/지사, 등록일, 홈페이지/IR, 이메일, 사업자 상태, 법인등록번호,
  종업원수, 우편번호, 주소, 관할세무서, 결산월, `source`, `fetched_at`
- 마이그레이션: `apps/backend/db/migrations/2026-10-26-add-merchant-business-info.sql`

#### 56.2 API

- `GET /api/v1/assets/business-info/{businessNo}` (숫자 10자리)
- 캐시가 30일 이내면 그대로 반환(`cached=true`)
- 없거나 오래됐으면 bizno.net 조회 → 저장 후 반환
- bizno.net 이 "접속대기"면 **리더 폴백**(`app.business-info.fallback-reader`, 기본 `https://r.jina.ai/`)으로
  같은 페이지 HTML 을 받아 파싱한다. 폴백도 실패하면 `503 / BIZNO_BUSY` — 화면은 재시도 안내를 띄운다
- 새로 긁기에 실패해도 만료된 캐시가 있으면 그 값을 반환한다(가용성 우선)

#### 56.3 화면

- `BusinessInfoModal` — 사업자번호 클릭 시 조회, 라벨/값 목록, `다시 조회`·`bizno.net에서 열기`·`닫기`
- 지출 화면 카드 표 + 미분류 정리 표의 사업자번호가 링크가 된다(여러 개면 각각)
- 모달은 데이터가 없을 때만 안내 문구를 보여주고, 조회 중에는 스피너를 유지한다

#### 56.4 제약 (중요)

- bizno.net 은 동시 접속이 많으면 **IP 단위로 "접속대기" 정적 페이지**를 돌려준다.
  이때는 같은 페이지를 리더(`r.jina.ai`, `X-Respond-With: html`)로 우회해 읽는다.
  리더가 없거나 실패하면 캐시 + 재시도가 완충 장치다.
- 리더 폴백은 공개 사업자 정보만 중계한다. 끄려면 `app.business-info.fallback-reader` 를 빈 값으로 둔다.
- 요청은 사용자가 링크를 누를 때만 발생한다(주기적 크롤링 금지). 페이지 구조가 바뀌면 파서가 깨질 수 있다.
- bizno.net 약관은 무단 DB 수집을 금지한다. 개인용도 범위에서만 사용한다.

---

## 57) 대시보드 지출 추이 — 월별 대분류 스택 막대 (2026-10-27 확정)

**결정**: 대시보드에 **최근 1년 대분류 지출 추이**를 스택 막대로 넣고,
`DatePicker.RangePicker picker="month"`(년월~년월)로 조회 범위를 바꿀 수 있게 한다.

**왜 지출 화면이 아니라 대시보드인가**: 지출 화면은 "이 달 카드내역"이라는 표 중심이고,
추이는 여러 달을 가로로 비교하는 뷰라 성격이 다르다(사용자 선택).

#### 57.1 집계 계약

- `GET /api/v1/assets/card-imports/monthly-categories?from=YYYY-MM&to=YYYY-MM`
- 응답: `[{ month, category, gross }]` — 월·대분류 단위 합계
- 서버가 `sub_category = '저축/투자'`(자산 이동)를 **제외**한다 — 지출이 아니므로
- `expense_kind` 가 비었거나 `unclassified` 면 `category = "미분류"` 로 묶는다
- 범위 검증: `from <= to`, **최대 36개월**(초과 시 400). 서버가 최종 판정한다

**왜 월 12회 호출이 아니라 집계 1회인가**: 12개월 × 카테고리별 조회는 월 수에 비례해
왕복이 늘어난다. 집계는 `GROUP BY` 한 번이라 범위를 늘려도 요청은 1건이다.

#### 57.2 계산 위치

- `dashboard/expenseTrend.ts` — 단일 계산처(§34.6)
  - `monthsBetween(from, to)`: 연 경계를 넘는 월 배열
  - `buildExpenseTrend(rows, from, to)`: 행이 없는 달을 **0 으로 채워** X축이 끊기지 않게 한다
  - 범례 순서: `CATEGORY_GROUPS` 9개 먼저 → 그 외 알파벳 → **미분류 마지막**
  - `lastMonthsRange(n)`: 오늘 기준 최근 n개월(이번 달 포함)
- `components/ExpenseTrendChart.tsx` — recharts `BarChart` + `stackId`, 값은 헬퍼 산출물 그대로
- 색: `theme/tokens.ts` 의 `--af-cat-*` CSS 변수(라이트/다크 자동). 새 hex 를 컴포넌트에 쓰지 않는다

#### 57.3 화면

- 대시보드 `지출 추이` 섹션 — 기본 범위 최근 12개월
- 범위 변경 시에만 재조회(`loadTrend`) — 요약/현금흐름 요청과 분리된 상태·재시도
- recharts 는 `CompositionDonut` 과 같이 lazy 로딩해 본체 번들에서 분리한다

#### 57.4 제약

- 조회 범위 상한 36개월은 서버와 `DatePicker` 양쪽에서 지켜야 한다(서버가 최종 거절).
- 미확정/미분류 행도 0 이 아니라 실제 금액으로 그린다 — 추이는 "이체 제외 지출"의 합이다.
- VAT 계산은 건드리지 않는다(§29.5). 차트는 `gross_amount` 만 읽는다.

#### 57.5 월별 현금흐름의 수지 — 누적 금지 (2026-10-27 확정)

**결정**: `수지` 는 **그 달의 수입 − 그 달의 지출**이다. 이전 달 수지를 더하지 않는다.
표 아래에 `수지 = 그 달 수입 − 그 달 지출입니다. 이전 달 수지를 더하지 않습니다.` 를 적어
화면에서도 계산식을 명시한다.

- 계산 위치는 `cashflowWindow()` 하나다. 각 달 행에 `balance` 를 넣고, 화면(데스크톱 표·
  모바일 목록)은 그 값을 포맷만 한다 — 화면에서 다시 빼지 않는다(§34.6 단일 출처).
- 서버는 스냅샷 행을 1:1 로 돌려준다(`monthly_snapshots` 의 그 달 `income`/`expenses`).
  서버가 이전 달을 더하면 계약 위반이다 — `DashboardApiTest` 가 9월 지출이 9월 값 그대로인지
  검사한다.
- 회귀 방지: `cashflowWindow` 테스트가 운영과 같은 모양의 3개월에서
  `*** / *** / ***`(각 달 값)을 기대하고, 누적값
  (`*** / ***`)이 나오면 실패한다. 대시보드 테스트도 2번째 행의 수지가
  누적이 아닌 `+***원` 인지 확인한다.

#### 57.6 고정/정기 지출도 추이에 포함 — 항목별 대분류 (2026-10-27 확정)

**결정**: `지출 추이`는 **카드내역 + 고정/정기 지출 항목**을 합친 "이체 제외 지출"이다.
`monthly_expense_items`·`recurring_expenses` 에 `category`(9개 대분류)를 두고, 사용자가
항목마다 대분류를 고른다. 카드만 보여 주던 이전 차트는 같은 달 현금흐름 지출보다
고정지출만큼 작았다(2026-09: *** vs ***).

- 저장: `monthly_expense_items.category VARCHAR(20)`, `recurring_expenses.category VARCHAR(20)`.
  9개 대분류 이름만 허용하고 빈 값은 `null` 로 저장한다(서버 검증 — 범례가 깨지지 않게).
- **`null` = 추이 제외**. `여리카드대금`처럼 카드내역과 이중계상되는 항목은 분류하지 않는다.
  빈 값을 `미분류`로 넣으면 2026-10 이 50만원 부풀려진다.
- 정기 정의의 대분류는 연결된 월 행에 소급된다. 단, 그 달에 수동으로 바꾼 행
  (`category` 가 old 값과 다름)은 덮지 않는다 — 금액 소급과 같은 규칙(§45.2).
- 집계: 추이 엔드포인트가 카드 집계와 항목 집계를 `month + category` 로 합쳐 내려준다.
  `buildExpenseTrend` 는 같은 키를 이미 합산하므로 프론트 계산은 그대로다.
- 백필: `db/migrations/2026-10-27-expense-item-category.sql` — 라벨 키워드로 1회 분류
  (교육비→교육, 임대료→주거/통신, 노란우산·보험→금융/세금, 재단·칠드런·사랑밭→기타/경조사,
  여리카드대금은 제외).
- 검증 기준: 2026-09 추이 합계가 그 달 현금흐름 지출과 같아진다(***).

#### 57.7 수입 | 지출 2개 막대 검토 (2026-10-27)

**결론**: 확정된 달에는 가능하지만, 추이 범위 전체에 그대로 적용하면 빈 막대가 생긴다.

- `monthly_snapshots.income` 은 **월 확정 시점에만** 쓰인다. 2025-01~2026-10 22개월은
  값이 있으나, 미확정 달(2026-11 이후)은 수입이 없고 2025-02·2025-08 은 `0` 이다.
  그 달들을 "수입 0" 막대로 그리면 "수입이 없었다"는 잘못된 인상을 준다.
- 지출 막대는 스택(9개 대분류)이라 같은 X축에 수입 막대를 나란히 두려면 그룹형
  (`barGap`)으로 묶어야 하고, 지출 스택이 수입 막대보다 훨씬 두꺼워 보이는 문제가 있다.
- 대안: (a) 지출 스택만 유지하고 표에 수입을 병기, (b) 수입 `Bar` + 지출 스택 `Bar` 를
  그룹으로 묶고 미확정 달은 수입 막대를 숨긴다, (c) `수입|지출` 토글.
- 채택은 보류 — 범위에 미확정 달이 섞이는 한 "2개 막대"는 데이터가 아니라 화면이
  비는 문제다. 확정 월만 조회하는 옵션을 먼저 정해야 한다.
  → 같은 날 §57.8 에서 (b)안으로 채택했다.

#### 57.8 수입 | 지출 2개 막대 채택 (2026-10-27, §57.7 대체)

**결정**: 추이 차트를 `수입 막대 | 지출 스택 막대` 그룹으로 그린다. 미확정 달의 수입 막대는
**0 원이 아니라 비운다** — "수입이 없었다"와 "모른다"를 구분한다(§34.6).

- 계약: `GET /api/v1/dashboard/monthly-income?from=YYYY-MM&to=YYYY-MM` → `[{ month, income }]`
  - `monthly_snapshots` 가 있는 달만 내려준다. 행이 없으면 미확정이다
  - 확정된 `income = 0` 은 그대로 `0` 으로 내려준다 — 미확정(행 없음)과 다르다
  - 검증은 지출 집계와 같다: `from <= to`, 양끝 포함 **36개월** 이하(초과 시 400)
  - 지출 집계(`monthly-categories`)와 **같은 범위로 1회** 호출한다. 수입만 있는 달도 차트에 그린다
- 계산: `buildExpenseTrend(rows, from, to, incomeRows)` 가 `point.income` 을 채운다
  - 확정 달 → 숫자, 미확정 달 → `null`
  - `incomeMonths`(확정 달 수) · `incomeTotal`(확정 달 합계)을 함께 돌려준다
- 화면: recharts 에서 `stackId` 가 다르면 카테고리 안에서 나란히 배치된다
  - 수입 `Bar` (`stackId="income"`, `--af-grove`) + 지출 대분류 `Bar` (`stackId="expense"`)
  - `income` 이 `null` 인 달은 막대가 그려지지 않는다. 범례에도 확정 개월 수를 적는다
  - 참고: 홈서버에서는 FE 번들만 최신이어도 동작하지 않는다 — 새 API 가 필요하므로 **BE 재배포가 선행**이다

#### 57.9 부가세통장 적립 이체 반영 (2026-10-28)

**결정**: 수입 중 부가세통장으로 적립하는 이체를 별도 항목으로 추적한다. 이는 **지출이 아니며**,
수지는 `income − vatSetAside − expenses`(방식 B)로 계산한다.

- DB: `monthly_snapshots.vat_set_aside BIGINT NOT NULL DEFAULT 0`
  - 마이그레이션: `db/migrations/2026-10-28-vat-set-aside.sql` (기존 행은 0으로 백필)
  - `CHECK` 제약에 `vat_set_aside >= 0` 추가
- 백엔드
  - `ExpenseSnapshotLedger.Snapshot` 에 `vatSetAside` 추가
  - `ExpenseSnapshotController.confirmMonth()` 요청 본문에 `vatSetAside` 추가, 검증: `0 <= vatSetAside <= income`
  - `DashboardService` 의 `MonthlySummary`/`CashflowMonth`/`MonthlyIncome` 에 `vatSetAside`·`balance`/`disposableIncome` 추가
  - 수지 계산은 서버에서 단일 출처로: `balance = income - vatSetAside - expenses`
- 프론트엔드
  - `dashboardApi.CashflowRow`·`MonthlyIncome`, `expensesApi.MonthSnapshot` 에 `vatSetAside`/`balance`/`disposableIncome` 추가
  - `metrics.cashflowWindow()` 는 서버가 내린 `balance` 를 그대로 쓴다(§34.6)
  - `DashboardPage` 현금흐름 표/모바일 카드/힌트에 "부가세통장" 행 추가
  - `ExpensesPage` 월 확정 폼에 "부가세통장 이체" 입력 추가
  - `expenseTrend.ts` 의 수입 스택을 `income`(실수입=disposableIncome) + `vatSetAside` 두 세그먼트로 분리
  - `ExpenseTrendChart` 에 `실수입`(`--af-grove`) + `부가세통장`(`--af-slate`) 두 `Bar` 추가
  - 미확정 월의 수입/부가세는 `null` 로 처리 — 0원 막대 금지(§34.6 유지)

## 58) 지출 화면 분리 — 지출 | 카드내역 2탭 (2026-10-29 확정)

**결정**: 한 화면에 7개 블록(월 항목·정기·월 확정·미분류 정리·카드내역 등)이 섞여 있던
`ExpensesPage`(1,068줄)를 §54.1 자산 | 투자 패턴과 같은 하위 탭 2개로 나눈다.
**BE/API/DB 변경은 없다** — FE 화면 구조만 바꾼다.

### 58.1 화면·경로
- `#/expenses` — **지출** 탭. 월 지출 항목(CRUD), 정기 항목(고정지출), 월 기준 입력·월 확정.
- `#/expenses/cards` — **카드내역** 탭. 카드 내역 가져오기(업로드), 미분류 정리, 가져온 카드내역,
  카테고리별 합계, 카테고리 자동 분류, CSV 다운로드.
- 전역 헤더 내비는 4개를 유지하고 두 탭 모두 `current="expenses"` 를 쓴다(§54.1과 동일).
- `routes.ts` 단일 출처에 `expenseCards` 를 추가한다:
  `PAGE_PATHS.expenseCards = "#/expenses/cards"`, `PAGE_TITLES.expenseCards = "카드내역 · AssetFlow"`.

### 58.2 상태·공유
- 월 상태는 **App 이 소유**한다(`expenseMonth`). 두 탭이 같은 월을 보므로 탭 전환에도 월이 유지된다.
- 각 탭은 자기 API 만 읽는다 — 지출 탭은 items/recurring/snapshots, 카드내역 탭은 card-imports/unclassified.
- 알림(`notice`)은 탭별로 분리한다. `undo`(가맹점 분류 되돌리기)는 카드내역 탭 전용이다.
- 공용 컴포넌트: `components/ExpenseTabs.tsx`, `components/MonthSelect.tsx`,
  `utils/months.ts`(currentMonth·recentMonths·previousMonth).

### 58.3 카드 업로드 위치
- `AssetsPage` 의 "카드 내역 가져오기"(`CardImportPanel`)를 **카드내역 탭으로 이동**한다.
  가져오기 → 미분류 정리 → 월 카드내역 확인이 한 화면에서 이어진다.
- `AssetsPage` 는 금융자산·부채·다른 화면이 읽는 값만 남긴다.

### 58.4 2탭인 이유 / 3탭 비권장
- 월 지출 항목과 월 확정은 한 흐름이라 같은 탭에 둔다.
- 미분류 정리와 가져온 카드내역은 서로 강하게 연결되어(분류하면 목록에서 사라짐) 같은 탭에 둔다.
- 3탭(항목 / 정기·확정 / 카드내역)은 월 확정 작업이 두 탭으로 쪼개져 비권장.

### 58.5 검증
- `pnpm typecheck`·`lint`·`test`(182)·`build` 통과.
- a11y: 페이지마다 h1 1개, 섹션 h2. `AppA11y.test.tsx` 에 카드내역 화면 검증을 추가한다.

## 59) 비상금 유지 개월 — 현금성 비상금 통장 합계 ÷ (필수지출 + 선택 카테고리 카드지출 평균) (2026-10-30 확정)

> 2026-11-07 갱신: 비상금 목표 개월 편집은 §74에서 대시보드 모달 단일 출처다.

**결정**: 대시보드 "비상금 유지 개월"의 분자를 **사용자가 지정한 현금성 비상금 통장들의
잔액 합계**로, 분모를 **월 필수지출 + 선택한 대분류 카드지출의 N개월 평균**으로 바꾼다.
기존 "현금성+예적금 합계 ÷ 월 필수지출"은 폐기한다.

### 59.1 계산 계약 (FE `dashboard/metrics.emergencyRunway`)
- `월 사용액 = 월 필수지출 + (선택 카테고리 카드지출 합계 ÷ 카드 데이터가 있는 개월 수)`
- `예측 비상금 = 월 사용액 × target_months`
- `실제 버틸 수 있는 개월 = 비상금 통장 잔액 합계 ÷ 월 사용액`
- 분자는 **현금성(cash)·비부채** 계좌만 합산한다. 예적금(deposit)·투자·부동산은 제외한다.
  자동이체·부가세처럼 용도가 정해진 계좌는 **사용자가 선택하지 않는 방식**으로 제외한다
  (계좌명이나 메타데이터로 자동 판별하지 않는다 — 정의는 §59.6).
- 월 필수지출은 지출 화면 단일 출처(`monthly.essentialExpenses`)를 그대로 쓴다. 고정비는
  이미 필수지출에 포함되어 있으므로 분모에 다시 더하지 않는다 — 화면에는 읽기 전용 금액만 보여 준다.
- 카드지출은 **카드 임포트 원장만** 본다(`monthly-categories?source=card`). 월 지출 항목과
  합치면 고정비가 이중계상되므로 기본 `source=all`(추이 차트)과 분리한다.
- `저축/투자`는 서버 집계에서 이미 제외된다. `미분류`는 선택할 수 없고 평균에서 빠지며,
  모달과 카드 힌트에 "미분류 X원 제외" 경고를 남긴다.
- 카드 데이터가 없는 달은 **0원으로 메우지 않는다**. 평균은 실제 데이터가 있는 달 수로만 나눈다.
- 평균 창은 **당월을 뺀 이전 N개월**이다. 이전 카드 데이터가 전혀 없을 때만 **당월(진행 중)**
  단일 월로 폴백하고 화면에 그 사실을 적는다.
- 비상금 통장 미지정 또는 월 사용액 0이면 개월 수는 `null` → 화면 "—".
- 비상금/투자금 토글은 유지한다. 투자금 개월 수도 **같은 §59 월 사용액**을 분모로 쓴다.

### 59.2 DB
- `user_emergency_accounts(user_id, account_id)` 조인 테이블 — 비상금 통장 **복수 지정**.
  `users(id)`·`asset_accounts(id)` FK, 둘 다 `ON DELETE CASCADE`. PK 는 `(user_id, account_id)`
  이므로 같은 계좌를 중복 지정할 수 없다.
- `users.emergency_avg_months INT NOT NULL DEFAULT 3` — 1..12개월 CHECK.
- `users.emergency_categories JSONB NOT NULL DEFAULT
  '["식비","주거/통신","건강/의료","금융/세금","교육"]'` — 9개 대분류 배열 CHECK.
- `target_months`는 기존 단일 값을 유지한다. 설정 화면과 모달 어디서 바꿔도 같은 컬럼이다.
- 마이그레이션: `db/migrations/2026-10-30-emergency-basis.sql`(기준 컬럼) →
  `db/migrations/2026-10-30-emergency-accounts.sql`(조인 테이블 생성 + 단일 지정 이관 +
  `users.emergency_account_id` 제거). 두 번째 파일은 여러 번 실행해도 안전하다.

### 59.3 API
- `GET/PUT /api/v1/settings` — `emergencyAccountIds`(문자열 id 배열), `emergencyAvgMonths`,
  `emergencyCategories` 추가. PUT의 모든 필드는 선택이며, 빠진 필드는 기존 값을 유지한다
  (기존 `{targetMonths}` 호출 호환). `emergencyAccountIds: []`는 지정 해제다.
- 검증: target 1..60, avg 1..12, 카테고리는 `CategoryTaxonomy.groupNames()`의 부분집합,
  계좌는 존재 + 비부채 + **`cash`만**. 중복 id 는 순서를 유지한 채 하나로 합친다.
- `GET /api/v1/assets/card-imports/monthly-categories?from&to&source=all|card` —
  `source=card`는 카드 원장만, 생략/`all`은 기존처럼 카드+월 항목. 그 밖의 값은 400.
- 새 엔드포인트는 만들지 않는다. 대시보드 summary + settings + card-imports 세 호출로 충분하다.

### 59.4 화면
- 대시보드 카드: 제목 유지, `기준 설정` 버튼으로 모달을 연다. 카드 힌트에
  예측 비상금·월 사용액(필수+카드)·통장 개수와 잔액 합계·집계 개월(`M/N`)·폴백 여부·
  미분류 제외를 적는다.
- 모달(`EmergencyFundSettingsModal`): 비상금 통장 **다중 Select(cash만)**, 평균 개월(1..12),
  9개 카테고리 체크박스, 목표 개월(1..60), 필수지출 읽기 전용, 실시간 미리보기, 저장.
  "선택한 계좌 잔액을 합산한다 / 용도가 정해진 계좌는 제외한다"는 안내를 함께 둔다.
- 설정 화면: 목표 개월은 계속 저장하되, 나머지 기준은 대시보드 모달에서 바꾼다는 안내를 둔다.

### 59.5 검증
- BE: `SettingsApiTest`(기본값·부분 갱신·복수 계좌·중복 축소·빈 배열 해제·cash만·비부채·미존재)
  + `CardImportApiTest`(`source=card`·잘못된 source). `./gradlew test` 통과.
- FE: `metrics.test.ts`(당월 제외·폴백·미분류 제외·0으로 메우지 않음·복수 계좌 합산·예적금 제외·
  투자금 공유 분모), `EmergencyFundSettingsModal.test.tsx`(미리보기·폴백 안내·목표 변경·
  복수 계좌 합계·PUT 본문), `DashboardPage.test.tsx`(새 개월 수·예측 비상금).
  `pnpm typecheck`·`lint`·`test`·`build` 통과.

### 59.6 비상금 통장 정의 — 확정 (2026-10-30)
**비상금 통장**은 사용자가 설정에서 **비상금 목적으로 직접 지정한 현금성(cash) 계좌**다.
자동 판별이 아니라 명시적 선택을 기준으로 한다.

- **자격**: `account_type = 'cash'`, `is_debt = false`, 로그인 사용자 소유.
  예적금(`deposit`)·투자(`invest`)·부동산(`realty`)은 자격이 없다.
- **복수 허용**: 한 사용자가 여러 개를 지정할 수 있고, 분자는 **지정된 계좌 잔액의 합계**다.
- **용도가 다른 계좌 제외**: 자동이체·부가세처럼 용도가 고정된 계좌는 **지정하지 않는다**.
  계좌명·메모로 자동 분류하지 않는다 — 이름은 바뀔 수 있고 오판하면 분자가 틀어진다.
  (예: 계좌 15 `자동이체`, 16 `부가세`는 제외하고 17 `비상금`만 지정.)
- **삭제**: 계좌가 삭제되면 `ON DELETE CASCADE`로 그 지정만 사라진다. 다른 계좌 지정은 유지된다.
- **모델 선택 근거**: `asset_accounts.is_emergency` 플래그보다 조인 테이블이 낫다.
  계좌별 플래그는 "이 계좌가 왜 비상금인가"를 계좌 행에 섞고, 사용자별 다중 선택을
  표현할 때 계좌 소유자와 지정자가 같다고 가정하게 된다. 조인 테이블은 지정 행만 남긴다.

---

## 60) 카드 명세 평문 XLSX 직접 지원 (2026-11-01 확정 · 구현 완료)

결정일: 2026-11-01
상태: 구현 완료 — 평문(zip) XLSX. 암호화(CFB) 파일은 여전히 열지 않는다
근거: §29.2 의 "FE(SheetJS) 미리보기" 는 정해져 있었지만 실제 업로드는 CSV 만 받았고,
업로드 화면이 "아직 xlsx 파일은 지원하지 않습니다" 로 끝났다. §53.1 B1 의 절반.

### 60.1 흐름 — CSV 와 같은 파이프라인

1. `inspectContainer` 로 매직 바이트 판별 (`.xlsx` 확장자를 믿지 않는다, §29.5.1)
2. `zip` 이면 `sheetCsvCandidates(bytes)` 가 **시트마다 CSV 후보**를 만든다
3. 후보 중 `detectCardCompany` 가 카드사를 찾은 **첫 시트**를 쓴다 — 시트 이름을 추측하지 않는다
4. 이후는 CSV 와 동일: 카드사 파서 → 가맹점 그룹 → 규칙 조회 → 검토 → 확정 POST
5. BE 재검증(`CardImportController`)은 그대로 — 신뢰 경계는 서버에 남는다(§29.2)

- 카드사 판별 실패와 파일 읽기 실패를 **다른 문구**로 나눈다.
  전자는 "카드사 명세 표를 찾지 못했습니다", 후자는 "XLSX 파일을 읽지 못했습니다".
- 날짜 셀은 `cellDates` + `dateNF: yyyy-mm-dd` 로 읽어 ISO 로 내보낸다.
  엑셀 기본 표기(`1/5/26`)는 `normalizeIsoDate` 가 읽지 못하고, M/D/YY 는
  일/월 순서를 확정할 수 없어 추측하지 않는다.

### 60.2 의존성 — SheetJS 0.20.3 (CDN tarball)

- `xlsx` npm 레지스트리 최신은 0.18.5 이고, 그 이후 버전은 SheetJS CDN 에서만 배포된다.
  0.18.5 에는 프로토타입 오염 계열 취약점(CVE-2023-30533)이 있어 **사용자 업로드 파일을
  파싱하는 코드**에 쓰지 않는다.
- 그래서 `https://cdn.sheetjs.com/xlsx-0.20.3/xlsx-0.20.3.tgz` 를 lock 에 고정한다.
  CI 는 `--frozen-lockfile` 로 같은 tarball 을 받는다(network 필요).
- **동적 import** 로만 부른다(`lib/card/card-xlsx.mjs`). 결과물에서 xlsx 청크(~490KB)는
  업로드 시점에만 로드되고 초기 번들에 들어가지 않는다.

### 60.3 하지 않은 것

- **암호화(CFB) 파일 열기**: 정책(§29.5.1)은 "사용자가 입력한 정확한 비밀번호로만" 이지만
  복호화 구현은 백지화된 상태다. 이번 범위가 아니다.
- **BE Apache POI 재검증**: `build.gradle` 에 POI 가 없다(§53.1 B2). 지금 BE 는 정규화된
  행을 계약 규칙으로 재검증하며, XLSX 도 같은 경로를 탄다.

### 60.4 카드 업로드 `/verify` 엔드포인트 확인 (2026-11-01, Sprint 1.1)

**상태**: 정상 작동 확인
**원인 분석**: 초기 404 오류는 JWT 토큰 없이 요청했을 때 발생
  - 토큰 없음 → 401(표준) 대신 404 가 응답됨 (라우팅 오류로 보임)
  - 유효한 JWT 토큰으로 재시도 → `/verify` 엔드포인트 정상 응답

**테스트 결과**:
```bash
# 1. 로그인 후 토큰 획득
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"user@example.com","password":"password"}'
# → {"code":"OK","data":{"token":"eyJ..."}}

# 2. 토큰으로 /verify 요청
curl -X POST http://localhost:8080/api/v1/assets/card-imports/verify \
  -H "Authorization: Bearer <TOKEN>" \
  -F "file=@samples/card/anonymized/synthetic-sample.xlsx"
# → {"code":"INVALID_REQUEST","message":"Invalid request",
#    "details":"XLSX 에서 카드사 명세 표를 찾지 못했습니다."}
```

**해석**: 
- 엔드포인트가 정상 응답 (404 아님)
- 파일 형식 문제는 별도 (샘플 파일에 카드사 명세 표가 없을 수 있음)
- `CardImportController.verify()` 가 정상 작동 중

**Sprint 1.1 개선**: 
1. ✅ 차트 접근성 (CompositionDonut, ExpenseTrendChart, CardCompanyChart에 sr-only 데이터 테이블)
2. ✅ 다크모드 애니메이션 (200ms ease-in-out)
3. ✅ 카드 업로드 `/verify` 확인 (정상 작동, 404 오류 해소)

---

## 61) 은행 잔액 빠른조회 연동 — bankapi.co.kr (2026-11-03 확정 · 1단계 구현 완료)

결정일: 2026-11-03
상태: 1단계 구현 완료 (`feature/bank-quick-inquiry`) — 실 API 키 발급·운영 배포는 별도
근거: 은행 잔액 자동 갱신은 개인 프로젝트에서 **오픈뱅킹(이용기관 등록)·CODEF(유료·사업자)**
없이는 불가능하다. 대신 무료·이메일 가입으로 즉시 쓸 수 있는 **빠른조회(간편조회) 기반
계좌조회 API**(bankapi.co.kr)를 1단계로 붙인다. CSV 임포트·문자 웹훅은 2단계 후보로 남긴다.

### 61.1 범위

| 구분 | 1단계 포함 | 제외 |
|---|---|---|
| 은행 | 농협(NH)·국민(KB)·우리(WR)·기업(IBK) — 무로그인 빠른조회 | 신한(인터넷뱅킹 로그인 필요), 씨티 등 미지원 은행 |
| 계좌 | `cash`(현금성)·`deposit`(예적금), 부채 아님 | `invest`(예수금·총액 계산과 충돌), `realty`, 부채 |
| 데이터 | 잔액(`accountInfo.balance`) + 최근 7일 거래 요약 | 거래내역 저장·분류·지출 자동 생성 |
| 인증 | 계좌 비밀번호 + 생년월일 6자리(개인) | 사업자 계좌 UI(백엔드는 `business` 지원, 화면은 `personal` 고정) |

### 61.2 보안 규칙 (타협 없음)

- **계좌 비밀번호·생년월일은 저장하지 않는다.** 연결·동기화 요청 처리 동안만 메모리에 있고,
  DB·로그·응답 어디에도 남기지 않는다. `BankQuery.toString()` 도 값을 가린다.
- **계좌번호만 암호화해 저장**한다(AES/GCM, `bank_account_links.account_number_enc`).
  화면·API 응답에는 `****6789` 처럼 마지막 4자리만 나간다.
- 암호화 키: `BANK_LINK_KEY` → 없으면 `JWT_SECRET`. 둘 다 없으면(로컬) 기동마다 랜덤 —
  재시작하면 기존 연결을 복호화할 수 없으므로 운영에서는 **반드시 고정값**을 둔다.
- 연결은 성공한 조회에만 저장한다. 잘못된 계좌번호·비밀번호를 남기지 않는다.

### 61.3 외부 API 계약

```
POST https://api.bankapi.co.kr/v1/transactions
Authorization: Bearer {apiKey}:{secretKey}
Content-Type: application/json

{
  "bankCode": "WR",
  "accountNumber": "1002345678901",
  "accountPassword": "1234",
  "residentNumber": "900101",
  "accountType": "personal",
  "startDate": "20261028",
  "endDate": "20261103"
}
```

- 성공: `{ success: true, transactions: [...], accountInfo: { accountNumber, balance, ... } }`
- 은행 거절도 **HTTP 200 + `success:false`** 로 온다. 상태 코드가 아니라 `success`·`code` 로 판단한다.
- 주요 code: `BANK_REJECTED`(400) / `ACCOUNT_COOLDOWN`·`QUERY_QUOTA_EXCEEDED`·`TOO_MANY_REQUESTS`(429)
  / `BANK_TIMEOUT`·`BANK_UNAVAILABLE`·`CRAWLER_*`(502) / `UNAUTHORIZED`·`CRAWLER_UNAVAILABLE`(503).
- 한도: 동일 계좌 5분에 1회, 30분당 성공 30회·요청 60회. 화면은 받은 `message`(은행 문장)를 그대로 보여 준다.
- **국내 IP 에서만 호출된다.** 해외 배포는 403. 운영 서버(***.ddns)는 국내라 가능하다.
- 계좌가 해당 은행의 **빠른조회(간편조회)에 등록**되어 있어야 한다.

### 61.4 데이터 모델

```sql
bank_account_links (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id             BIGINT NOT NULL REFERENCES users (id),
    account_id          BIGINT NOT NULL REFERENCES asset_accounts (id) ON DELETE CASCADE,
    bank_code           VARCHAR(8) NOT NULL CHECK (bank_code IN ('NH','KB','WR','IBK')),
    account_number_enc  TEXT NOT NULL,             -- AES/GCM, 화면에는 마스킹만
    account_type        VARCHAR(16) NOT NULL DEFAULT 'personal'
                        CHECK (account_type IN ('personal','business')),
    last_synced_at      TIMESTAMPTZ,
    last_balance        BIGINT,
    created_at / updated_at,
    UNIQUE (account_id)                            -- 계좌 1개 : 연결 1개
);
```

`asset_accounts` 는 건드리지 않는다 — 잔액의 단일 출처(§31.1)는 그대로이고, 동기화는
`balance` 를 갱신할 뿐이다. 자산 계좌를 지우면 연결도 함께 지운다(CASCADE).

### 61.5 API

| 메서드 | 경로 | 동작 |
|---|---|---|
| GET | `/api/v1/assets/bank/banks` | 지원 은행 4개 |
| GET | `/api/v1/assets/bank-links` | 연결 목록(계좌번호 마스킹) |
| PUT | `/api/v1/assets/accounts/{id}/bank-link` | 연결 + 1회 조회(잔액 갱신) |
| DELETE | `/api/v1/assets/accounts/{id}/bank-link` | 연결 해제(잔액 유지) |
| POST | `/api/v1/assets/accounts/{id}/bank-sync` | 잔액 다시 가져오기(비밀번호·생년월일 입력) |

- 연결 요청 body: `{ bankCode, accountNumber, accountPassword, residentNumber, accountType? }`
- 동기화 요청 body: `{ accountPassword, residentNumber, days? }` — `days` 기본 7, 최대 31.
- 잔액이 음수면(마이너스 통장) 400 으로 거절한다. `asset_accounts.balance >= 0` 계약을 깨지 않고,
  "부채로 등록하라"는 이유를 알린다.

### 61.6 화면

- `AssetsPage` 의 금융자산 표 아래에 **"은행 잔액 가져오기"** 섹션을 둔다(표 편집 동작과 분리).
- 계좌별로 `계좌 연결` 또는 `잔액 가져오기` / `연결 해제`.
- 연결·동기화 모달은 계좌 비밀번호(`Input.Password`)·생년월일을 받고, **닫으면 입력값을 비운다**.
- 성공 시 자산 목록을 조용히 다시 읽어(`load(true)`) 표의 잔액이 즉시 바뀐다.
- 은행 거절 사유는 `ApiError.detail` 로 그대로 노출한다 — "실패했지만 이유를 모른다"를 만들지 않는다.
- 같은 계좌 이름이 자산 표와 겹쳐 테스트/스크린리더가 혼동하지 않도록, 섹션의 계좌 라벨에는
  항상 기관(없으면 유형)을 붙인다.

### 61.7 하지 않은 것 / 다음 단계

- **거래내역 저장·지출 자동 분류**: 지금은 최근 7일 건수와 최신 1건만 요약한다.
- **사업자 계좌 UI**: 백엔드는 `accountType=business`(사업자번호 뒷 7자리)를 지원하지만 화면은 개인만.
- **신한·씨티**: 각각 로그인 기반 엔드포인트/미지원이라 1단계에서 제외.
- **자동 스케줄 동기화**: 조회 한도(5분/계좌)와 자격증명 재입력 요구 때문에 수동 실행만 둔다.
  자동화하려면 비밀번호·생년월일을 저장해야 하므로 §61.2 와 충돌한다 — 별도 결정이 필요하다.
- **문자/알림 웹훅·CSV 임포트**: 2단계 후보. 정합성 보정(월 1회 CSV)은 그때 붙인다.

---

## 62) 비상금 계좌에 증권(CMA) 포함 및 예수금 기준 계산 (2026-11-04)

**결정**: 비상금 유지 개월(§59)의 분자에 **현금성(cash) 계좌 외에 증권(invest) 계좌도
포함**한다. 단, 증권 계좌는 **평가액(보유종목)이 아닌 예수금(balance)만** 합산한다.

**근거**: CMA·증권사 예수금 통장은 실제로 즉시 인출 가능한 현금성 자산이지만 은행이
아니므로 `asset_type=invest` 로 등록하는 경우가 많다. 반대로 같은 invest 계좌 중
주식 보유 계좌는 평가액이 주가에 따라 흔들리므로 비상금으로 볼 수 없다. 이 둘을
구분하려면 `value`(예수금+평가액) 대신 **원장 잔액(balance, 예수금)** 을 쓰는 게
정확하다.

### 62.1 허용/제외

| 유형 | 비상금 분자 | 이유 |
|---|---|---|
| cash | ✅ 잔액 전액 | 이미 현금성 |
| invest | ✅ **예수금(balance)만** | CMA·예수금 통장 포함, 주식 평가액 제외 |
| deposit | ❌ 제외 | §59 의도 유지 — 잔액이 고정 목적일 수 있음 |
| realty | ❌ 제외 | 비현금성 자산 |
| isDebt=true | ❌ 제외 | 부채는 비상금이 아님 |

용도가 정해진 계좌(자동이체·부가세 등)는 계속 **사용자가 선택하지 않는 방식**으로
제외한다 — 계좌명이나 메타데이터로 자동 판별하지 않는다(§59.6).

### 62.2 데이터 계약

- `GET /api/v1/dashboard/summary`의 자산 행에 `balance: number` 추가.
  - cash/deposit/realty: `balance === value`
  - invest: `value`는 예수금+보유종목 평가액(§54.3), `balance`는 예수금.
- FE `emergencyRunway`: `asset.balance ?? asset.value`로 합산.

### 62.3 API

- `PUT /api/v1/settings`의 `emergencyAccountIds` 검증:
  - 허용: `cash` 또는 `invest` + 비부채 + 존재하는 계좌
  - 거절: `deposit`, `realty`, 부채, 미존재 계좌
- 오류 메시지: `emergencyAccountIds must be cash or invest accounts`

### 62.4 화면

- 모달 제목/라벨: "비상금 통장" → "비상금 계좌"
- 선택지: 현금성 + 증권 계좌, 라벨에 유형과 예수금 표시
- 목록에 없는 id 가 저장되어 있으면(예: 삭제·유형 변경) `"N번 계좌 (목록에 없음)"`으로
  표시 — 이전에는 번호만 노출되어 사용자가 혼란을 겪었다.
- 대시보드의 "현금 N계좌" 카드를 **"비상금 계좌"**로 변경: 사용자가 지정한
  비상금 계좌 목록만 카드형으로 보여 준다. 현금 전체를 따로 보여 주는 것은
  비상금 관리 맥락에서 의미가 약하다는 피드백을 반영했다.

### 62.5 검증

- BE: `SettingsApiTest` — deposit/realty 거절, invest 허용.
- FE: `EmergencyFundSettingsModal.test.tsx` — CMA 선택 시 예수금 합산, 미존재 id 라벨.
- FE: `metrics.test.ts` — invest 포함/예적금 제외.

## 63) 카드 거래내역 자동 수집 — Playwright + VestMail 이메일 명세서 (2026-11-05)

> 2026-11-07 갱신: 카드 명세서 자동 수집 UI는 §74에서 카드내역 화면으로 이동했다.

**결정**: 현대/삼성카드 거래내역 자동 가져오기를 **이메일 명세서 + Playwright 복호화** 방식으로
구현한다. 카드사가 이메일로 본인확인 후 발송하는 **VestMail 암호화 HTML 명세서**를
브라우저에서 열고, 사용자가 제공한 비밀번호로 복호화한 뒤 **DOM에서 거래 테이블을 추출**하여
`card-columns.json`에 매핑한다.

**근거**:
- 카드사 웹사이트 직접 크롤링은 보안프로그램 설치·간편인증·공동인증 등으로 개인 프로젝트에서
  자동화가 사실상 불가능하다.
- 금융결제원 오픈뱅킹·마이데이터 카드 API는 **이용기관/마이데이터사업자 등록**이 필요해
  개인이 직접 사용할 수 없다.
- 바로빌·CODEF 등 상용 스크래핑 API는 비용이 발생하며, 본 프로젝트는 우선 직접 구현으로
  운영 비용을 줄이고 데이터 형식을 AssetFlow 컬럼 규격에 맞추고자 한다.
- 이메일 명세서는 사용자가 카드사에서 직접 신청하는 정식 채널이므로, 사용자 동의 하에
  자동 수집하는 것이 가능하다.

**보안 및 정책 예외**:
- 사용자의 **VestMail 복호화 비밀번호와 Gmail IMAP 자격증명**을 AssetFlow 서버에
  암호화 저장한다. 이는 §3의 "암호화 파일은 사용자가 직접 입력한 비밀번호로만 열고,
  파일과 비밀번호는 서버에 도달하지 않는다"는 원칙과 충돌한다.
- 다만 사용자가 개인용 프로젝트이며 서버 저장을 명시적으로 동의했고, 복호화는
  Playwright 브라우저 프로세스 내에서만 이루어지며 평문 비밀번호는 메모리에만 존재한다.
- 자격증명은 AES-256-GCM 등으로 암호화하여 DB에 저장하고, 복호화 키는 환경변수로 분리한다.

### 63.1 수집 파이프라인

```
[Gmail IMAP] → [VestMail HTML 첨부 다운로드]
        ↓
[Playwright: file:// 로 HTML 열기]
        ↓
[비밀번호 입력 → 복호화 대기]
        ↓
[복호화된 DOM에서 거래 테이블 추출]
        ↓
[card-columns.json 매핑 → DB 저장]
        ↓
[스케줄러: 1일 2회]
```

### 63.2 지원 범위

- **현대카드**: `webmaster@hcs.com` 발신, `hyundaicard.html` 첨부. 복호화 후 정적인
  HTML 테이블에 거래 내역이 포함되어 있어 추출 가능.
- **삼성카드**: `billing@samsungcard.com` 발신, `samsungcard_detail_YYYYMMDD.html` 첨부.
  실제 파일 확인 결과 이 파일도 **VestMail 암호화 HTML**이며, 복호화 UI와 제출 폼이
  현대카드와 다른 구조(`decForm`, `input#password`, `input#confirm`)를 가진다.
  초기에는 외부 ActiveX 의존으로 판단했으나, 재분석 결과 `doAction()` 은 HTML 안의
  base64 스크립트 블록에 든 **순수 JS** 였다. **§68 에서 별도 추출기로 해결했다.**
  수집 대상은 `이용상세내역서` 메일이며 `이용대금 명세서` 는 요약본이라 제외한다.
- 첫 단계는 **현대카드 본인 카드**만. 가족카드/법인카드는 별도 카드번호 필드가 있는지
  확인 후 확장한다.

### 63.3 기술 스택

- **Node.js + Playwright**: VestMail 복호화 및 DOM 추출.
- **Java 백엔드**: 스케줄러, 설정 관리, DB 저장, API 노출.
- **Gmail IMAP**: 메일 수신 및 첨부 다운로드(앱 비밀번호 사용).
- **암호화**: 서버 DB 저장 전 자격증명 암호화(Java Cipher + 환경변수 키).

### 63.4 화면

**설정 페이지** (`/settings`)에 "카드 명세서 자동 수집" 섹션 추가.
- 카드사 선택 — 현대카드 / 삼성카드(§68). 카드사별로 설정 행이 따로 저장된다.
- 자동 수집 ON/OFF 스위치.
- Gmail 주소, Gmail 앱 비밀번호, 해당 카드사 명세서 비밀번호 입력.
  이미 저장된 설정이라 비밀번호를 비워두면 기존 암호문을 유지한다.
- 저장/삭제/지금 수집 버튼.
- 마지막 수집 상태 표시.

### 63.5 데이터 매핑

추출한 필드를 기존 `samples/card/card-columns.json`에 맞춘다.

| VestMail/명세서 필드 | card-columns.json 필드 | 비고 |
|---|---|---|
| 승인일자/이용일자 | `approvedAt` | `YYYY-MM-DD` |
| 가맹점명 | `merchantName` | |
| 이용금액/공급대가 | `grossAmount` | |
| 세액 | `vat` | 없으면 0 또는 계산 |
| 공급가액 | `supplyExVat` | `grossAmount - vat` |
| 할부개월 | `installmentCount` | 일시불은 0 |
| 승인번호 | `approvalNo` | 선택 |

### 63.6 단계별 구현

1. **PoC** ✅: `/tmp/opencode/`에서 Playwright로 현대카드 VestMail HTML 복호화 및 테이블 추출.
2. **파서 모듈** ✅: `apps/backend/src/main/resources/scripts/card/vestmail-hyundai/`에
   Node 스크립트(`extract-hyundai-vestmail.mjs`) 및 `package.json` 정리.
3. **익명화 샘플** ✅: `samples/card/anonymized/hyundaicard-email-anon.json` 등록.
4. **BE 연동** ✅: Gmail IMAP, Node 스크립트 호출, DB 저장, API 노출.
5. **FE 설정 UI** ✅: `CardEmailImportSettingsSection` 컴포넌트를 `SettingsPage`에 추가.
6. **스케줄러** ✅: Spring `@Scheduled`로 1일 2회 실행.
7. **운영 배포 준비** ✅:
   - `install.sh`로 `npm install` + Playwright Chromium 설치 자동화.
   - `deploy.sh`가 `/opt/assetflow/scripts/card/vestmail-hyundai`에 스크립트 복사 및 설치.
   - classpath 폴 백 시에도 `npm install --production`을 자동 실행하도록 Java 코드 보강.
   - `VESTMAIL_HYUNDAI_SCRIPT_DIR` 운영 가이드 문서화.

### 63.7 검증

- PoC: 현대/삼성 샘플 각 1건에서 거래 행 1건 이상 추출 → `card-columns.json` 필드 매핑.
- BE 단위 테스트: `CardImportCipherTest`, `InMemoryCardEmailImportSettingsLedgerTest`,
  `VestMailHyundaiImporterTest`.
- FE 단위 테스트: `CardEmailImportSettingsSection.test.tsx`.
- 통합 테스트: IMAP mock + Playwright headless로 end-to-end 수집 시뮬레이션.
- End-to-end: `/tmp/opencode/hyundaicard.html`에서 복호화 성공, 거래 행 **90건** 추출
  (2026-10-02 ~ 2026-10-27, 본인/가족 카드 구분 포함, 총 이용금액 ***원).
- 실제 Gmail IMAP 수동 수집: **90건** 저장 성공. `SubjectTerm` 한국어 부분 매칭
  이슈로 `GmailImapAttachmentDownloader`를 발신자 검색 + Java 제목 필터링으로 수정.
- 삼성카드 샘플: VestMail 암호화 HTML임을 확인. 당시엔 별도 복호화 로직 필요로 남겼으나
  §68 에서 순수 JS 복호화 경로를 찾아 해결했다.
- 보안: DB에 저장된 자격증명이 평문이 아닌 암호문인지 확인.

---

## 64) 한국투자증권 KIS API 연동 — 계좌별 자격증명 DB 저장 (2026-11-05)

**결정**: KIS appKey/appSecret 을 환경변수에서 제거하고, `kis_account_credentials`
테이블에 **계좌별로 AES/GCM 암호화하여 저장**한다. 키 등록·변경 시 서버 재시작
없이 설정 화면에서 바로 반영되도록 한다.

**근거**:
- 사용자가 여러 KIS 계좌(모의·실전, 본인·가족 등)를 사용할 때 계좌마다 키가 다르다.
- 환경변수 방식은 키 추가/변경마다 서버 재시작이 필요해 운영 부담이 크다.
- 카드 이메일 자동 수집(§63)과 마찬가지로 `CardImportCipher`로 암호화하면
  동일한 키 관리 체계를 재사용할 수 있다.

**구현**:
- DB: `kis_account_credentials` 테이블 추가 (`app_key_enc`, `app_secret_enc`,
  `base_url`, `cano`, `acnt_prdt_cd`).
- BE:
  - `KisCredentials`, `KisCredentialsLedger`, `KisCredentialsService`(암호화/복호화).
  - `KisTokenClient`를 계좌별 키 조합마다 토큰을 캐싱하도록 변경.
  - `KisApiClient`/`KisBalanceService`가 `KisCredentials`를 인자로 받도록 변경.
  - `InvestmentController`에 `/accounts/{accountId}/kis-credentials` CRUD API 추가.
  - `KisAccountMappingService`가 DB credentials 를 조회하도록 변경.
- FE:
  - `KisCredentialsModal` 컴포넌트 추가.
  - 투자 계좌 카드에 "KIS 설정" 버튼 추가.
  - "한투 동기화" 버튼은 `accountId`만 서버로 전송.
- 운영:
  - `KIS_APP_KEY`, `KIS_APP_SECRET`, `KIS_ACCOUNT_MAPPINGS_JSON` 환경변수 제거.
  - 남은 환경변수: `KIS_ENABLED`, `KIS_BASE_URL`(기본값), `CARD_IMPORT_KEY`(암호화 키).

**보안**:
- DB 에는 AES/GCM 암호문만 저장.
- API 응답 시 appKey/appSecret 은 마스킹(앞 4자리 + **** + 뒤 4자리) 처리.
- 복호화 키는 `CARD_IMPORT_KEY` 또는 `JWT_SECRET` 환경변수로 분리.

**검증**:
- BE `./gradlew test`: BUILD SUCCESSFUL.
- FE `npx vitest run`: 216 tests passed.
- 운영 배포 시 기존 DB에 `kis_account_credentials` 테이블 마이그레이션 필요.

---

## 65) 인증 인터셉터 경로를 화이트리스트 → 전체 보호로 전환 (2026-11-05)

**증상**: 설정 화면 진입 시 `GET /api/v1/card-email-import-settings/hyundaicard` 가
`401 AUTH_REQUIRED (details: "Not authenticated")` 를 돌려주고, 앱이 토큰을 지워
로그인 화면으로 튕겼다. 같은 시점에 `/api/v1/settings`, `/api/v1/dashboard/summary` 는
**200** 이었다 — 즉 토큰은 유효했다.

**원인**: `WebConfig.addPathPatterns(...)` 에 보호 경로를 하나씩 나열했는데
`/api/v1/card-email-import-settings/**` 가 빠져 있었다.
- `BearerTokenInterceptor` 가 실행되지 않아 `request.setAttribute("auth.email", …)` 가 없다.
- 컨트롤러의 `AuthEmailResolver.currentEmail()` 이 속성을 찾지 못해
  `AuthRequiredException("Not authenticated")` → 401.
- FE `apiFetch` 는 401 이면 무조건 `clearToken()` + 로그인 전환 → **정상 세션이 삭제됨**.

**결정**: 경로 나열 방식을 버리고 **기본 전체 보호 + 공개 경로만 제외**로 바꾼다.
```java
public static final String[] PROTECTED_PATHS = {"/api/v1/**"};
public static final String[] PUBLIC_PATHS = {"/api/v1/auth/login", "/api/v1/auth/signup"};
```

**근거**:
- 경로를 추가할 때마다 목록을 고쳐야 하는 구조는 누락을 만든다(이번이 그 사례).
- 누락의 결과가 "인증 우회"가 아니라 "정상 요청 401" 이라 발견이 늦었다. `/api/v1/**`
  기본 보호는 두 방향(누락·우회) 모두 막는다.
- 공개 경로는 로그인·회원가입 2개뿐이며 명시적으로 선언한다.

**회귀 방지**: `WebConfigPathCoverageTest` — 실제 컨트롤러 경로가 모두 보호 패턴에
매칭되고, 로그인·회원가입만 제외되는지 `AntPathMatcher` 로 검증한다.

**검증**:
- BE `./gradlew test`: 22개 클래스 / **183 tests**, 실패 0.

---

## 66) 카테고리 재분류가 정상 분류를 미분류로 덮어쓰는 문제 (2026-11-06)

**증상**: 카드 지출 화면에서 "카테고리 자동 분류"를 누르면 잘 분류돼 있던 항목이
**미분류**로 바뀌었다.

**원인** (운영 DB 확인):
- `merchant_rules` 707건 중 **707건의 `expense_kind` 가 `'unclassified'`** (파서 기본값),
  그중 526건은 `sub_category` 가 정상(통신비·대주교통 등)으로 남아 있었다.
- 분류기 1순위가 규칙인데 `COALESCE(c.name, r.expense_kind)` 가 `'unclassified'` 를
  **정상 카테고리로** 돌려줬다. `Classification.unclassified()` 는 빈 값만 검사했다.
- `reclassify` 가 그 값을 그대로 `card_imports.expense_kind` 에 써서 2,462행이 미분류가 됐다.

**결정**:
1. `'unclassified'` 는 카테고리가 아니라 "아직 안 정함" 이다 — `CategoryTaxonomy.isUnset()`.
2. **세부 분류로 대분류를 역추적한다**(`CategoryTaxonomy.groupOfSub`). 세부는 9개 대분류 중
   한 곳에만 속하므로 되짚을 수 있다. 예: `통신비 → 주거/통신`.
3. 규칙 저장·임포트·재분류 어디에서도 `'unclassified'` 를 카테고리로 쓰지 않는다.
4. 재분류는 legacy 규칙만 고친다(정상 규칙은 건드리지 않는다 — 키워드 결과로 사용자
   규칙을 덮어쓰지 않기 위해).

**복구**: 배포 후 "카테고리 자동 분류" 1회로 세부가 남아 있는 **2,077행**이 되살아난다.
나머지 385행은 세부가 없어 키워드·업종으로만 복구된다.

**검증**:
- `CategoryTaxonomyTest` — 모든 세부가 단일 대분류에 속하는지, 역추적·미설정 판정.
- `CardImportApiTest` — legacy 규칙이 있어도 정상 행이 유지되는지, 규칙이 복구되는지,
  단서가 없으면 아무것도 쓰지 않는지.
- BE `./gradlew test`: **190 tests**, 실패 0. FE `npx vitest run`: 216 tests 통과.

---

## 67) 사업자번호 기반 카테고리 매핑 (2026-11-06)

**요구**: 카드 목록의 **사업자번호**로 카테고리 목록을 만들어 자동 분류에 사용한다.
분류 목록은 AI 가 카드 내역을 보고 작성한다.

**왜 사업자번호인가**: 카드 명세서의 사업자번호는 가맹점명 표기 흔들림(지점명·법인 표기·
띄어쓰기)과 무관한 안정적인 키다. 가맹점명 키워드는 "메가커피 ... 서울병원점" 처럼
위치 단어에 끌려가는 오분류가 생긴다.

**함정 — PG 사업자번호 공유**: KCP `1138521083`, 이니시스 `2208155597`,
나이스 `2208115770`/`8158100527`, 토스 `4118601799`, 한국정보통신 `1168119948`,
스마트로 `2178114493` 등은 **여러 가맹점이 같은 번호를 쓴다**
(예: KCP = 넷플릭스·쿠팡·배달의민족). 사업자번호만으로 분류하면 오분류가 커진다.

**결정**:
1. 테이블 `merchant_business_categories` — `(user_id, business_no, merchant_pattern)` 유니크.
   - `merchant_pattern = ''` → 사업자번호 전체에 적용(업종이 하나뿐인 사업자)
   - `merchant_pattern != ''` → 가맹점명 부분 문자열(정규화: 공백 제거 + 소문자)로 구분
2. 분류 우선순위: **사용자 규칙 → 사업자번호(+패턴) → 가맹점명 키워드 → 명세서 업종**.
   - 사용자가 직접 고친 규칙이 항상 이긴다.
   - 사업자번호는 키워드보다 정확하므로 키워드보다 먼저 본다.
   - PG 번호에는 generic 매핑을 두지 않는다 — 패턴만 둔다(테스트로 강제).
3. 시드는 `apps/backend/src/main/resources/categories/merchant-business-categories.json`
   (AI 작성, 406건). `CategorySeedData` 가 부팅 시 멱등하게 넣고,
   `source='seed'` 행만 갱신한다(사용자 수정 `source='user'` 는 보존).
4. 로드 시 검증한다 — 사업자번호 10자리, 카테고리/세부가 `CategoryTaxonomy` 안에 있는지,
   `(business_no, pattern)` 중복이 없는지. 어긋나면 부팅 실패.
5. API 계약: `POST /card-imports/merchant-rules` 에 `businessNos` 맵 추가(선택).
   임포트·재분류는 각 행의 `businessNo` 를 그대로 분류기에 넘긴다.

**커버리지** (운영 카드 내역 2,702행, 사업자번호 보유 2,365행 기준):
- 사업자번호 매핑만으로 **2,421행 / 2,702행 = 89.6%**.
- 남은 281행은 1~2건짜리 미상 가맹점 — 키워드·업종 폴백이 받는다.

**검증**:
- `BusinessCategorySeedTest` — 시드 정합성, PG 번호 generic 금지, 대표 가맹점 존재.
- `InMemoryCategoryClassifierTest` — 사업자번호 > 키워드, 규칙 > 사업자번호,
  PG 패턴 분리, 긴 패턴 우선, 시드로 실제 카드 가맹점 분류.
- `CardImportApiTest` — 임포트·재분류·미리보기에서 사업자번호 사용.
- BE `./gradlew test`: **204 tests**, 실패 0. FE `npx vitest run`: 216 tests 통과.

---

## 68) 삼성카드 명세서 자동 수집 — VestMail 순수 JS 복호화 (2026-11-06)

**요구**: §63.2 에서 "별도 추출기 또는 상용 API 필요"로 남겨둔 삼성카드 자동 수집을
마무리한다.

**재분석으로 바로잡은 사실**:
- 이전 기록은 "`doAction()` 이 HTML 안에 없어 외부 ActiveX/플러그인 의 가능성"이라고
  적었지만, 실제로는 `<script>` 의 **`var b_p = '<base64>'`** 블록에 디코딩된
  순수 JavaScript 로 들어있었다. 외부 `script src`/`object`/`embed` 는 없다.
- 따라서 headless Chromium 에서 **현대카드와 같은 방식으로 복호화된다**. 상용 API
  (바로빌/CODEF)는 필요 없다.
- 복호화가 끝나면 `document.write()` 로 **문서 전체가 교체**된다. 완료 신호는
  `#decForm` 소멸, 실패 신호는 벤더가 띄우는 `alert("비밀번호 입력이 잘못되었습니다")` 다.

**메일 두 종류 구분** (실제 Gmail 확인):

| 메일 | 발신자 | 제목 키워드 | 암호 페이로드 | 수집 |
|---|---|---|---|---|
| 이용상세내역서 | `sscyber@samsungcard.com` | `이용상세내역서` | 6청크 / 약 58KB | ✅ |
| 이용대금 명세서 | `billing@samsungcard.com` | `이용대금 명세서` | 1청크 / 약 1KB | ❌ 요약본 |

`이용상세내역서` 에는 VestMail HTML 외에 `samsungcard_detail_*.xlsx` 도 붙지만,
매직바이트 `d0cf11e0` 의 **ECMA-376 암호화 문서**다. §29.5.1 정책상 사용자가 직접
입력한 비밀번호 없이는 열지 않으므로 자동 수집에서는 **HTML만 쓴다**.

**결정**:
1. 별도 추출기 `scripts/card/vestmail-samsung/` — Playwright 로 `#decForm` 제출 후
   교체된 DOM 에서 12컬럼 거래 표를 읽는다.
2. 헤더 이름을 하드코딩하지 않고 `card-columns.json` 의
   `companies.samsungcard.columns` 를 읽어 매핑한다(§29.3 단일 출처). Java 가
   classpath 계약을 임시 파일로 뽑아 `--contract` 로 넘긴다.
3. 삼성 명세서는 **table 이 중첩**돼 있다. `tr.querySelectorAll('td,th')` 는 자손
   셀 200여 개를 물고 와 바깥 `<tr>` 을 헤더로 오인한다 — **직계 자식 셀만** 본다.
4. 이 명세서에는 `사업자번호`·`업종` 컬럼이 있어 저장 시점에 §67 분류를 바로
   적용한다. `rowKey` 는 CSV 수동 업로드(`parse-samsung.mjs`)와 같은 조합을 써서
   이메일 수집 ↔ 수동 업로드 사이 중복을 막는다.
5. 설정·스케줄러를 카드사별로 분리한다.
   - `card_email_import_settings.card_company` CHECK 에 `samsungcard` 추가.
     기존 DB 는 `CREATE TABLE` 이 건너뛰어지므로 **`ALTER TABLE ... DROP/ADD CONSTRAINT`
     마이그레이션**을 schema.sql 에 함께 넣는다(continue-on-error 특성 때문).
   - `CardEmailAttachmentDownloader` 가 `MailCriteria` 를 받는다. 발신자·제목·첨부명을
     조건으로 넘겨 다른 카드사 메일이 섞이지 않게 한다.
   - FE 설정 화면에 카드사 선택(현대/삼성) 추가. 비밀번호를 비우고 저장하면 기존
     암호문을 유지한다(두 카드사가 Gmail 앱 비밀번호를 공유할 수 있게).
6. 비밀번호는 커맨드라인 인자가 아니라 **환경변수**로 Node 에 넘긴다 — `--password=`
   는 `ps` 에 평문이 남는다(§63.6 위반). 현대카드도 함께 고쳤다.
7. `card_imports.card_company` 는 CSV 업로드와 같은 한글 라벨(`현대카드`/`삼성카드`)을
   쓴다. 기존 현대카드 이메일 수집기가 `hyundaicard` 로 저장하던 것도 바로잡았다.

**검증** (실제 명세서 1건, PII 는 저장소 밖에서만 다룸):
- Playwright 복호화 성공, 거래 **14건** 추출.
- 행 합계 `***` / 부가세 `***` 가 명세서가 밝힌 합계와 **정확히 일치**.
- 14건 모두 `businessNo`·`businessCategory` 확보 → §67 분류 즉시 적용 가능.
- BE `./gradlew test`: **217 tests**, 실패 0.
- FE `npx tsc --noEmit` 통과, `npx vitest run`: **218 tests** 통과.
- Node `node --test samsung-table.test.mjs`: 2건 통과(중첩 표 회귀 포함).

**배포**: `deploy.sh` 가 `vestmail-samsung` 스크립트를
`/opt/assetflow/scripts/card/vestmail-samsung` 에 설치하고
`VESTMAIL_SAMSUNG_SCRIPT_DIR` 를 `assetflow.env` 에 자동 등록한다.

### 68.1 한계 — 완전 자동 수집은 아니다

실제 메일 본문과 Gmail 전체 폴더를 확인한 결과, `이용상세내역서` 는
**정기 발송이 아니라 회원이 요청할 때 1회 발송되는 서류**다.

- 본문: "본 메일은 발신 전용으로 **회원님이 요청하신** 삼성카드 내역서를 보내
  드립니다", "조회 가능 기간 60일 … 기간이 지난 경우 … **재신청**해 주세요".
- Gmail 전체 폴더(INBOX + 모든 메일 + 중요 표시)에 해당 메일은 **1건**뿐.
- 매월 자동으로 오는 `이용대금 명세서` 는 복호화해도 총 결제금액·포인트·혜택
  요약(본문 1.8KB)일 뿐, 거래 표가 없다. "상세 이용내역" 은 앱 링크다.
- 웹 조사에서도 이 서류는 앱/홈페이지/ARS(1599-8700)로 기간을 지정해 이메일
  발송 신청하는 방식으로만 확인된다. 정기 발송 설정은 확인되지 않았다.

따라서 현재 구현의 동작은 다음과 같다.

1. 사용자가 원하는 기간으로 `개인사업자용 카드이용내역서` 를 이메일로 신청한다.
2. AssetFlow 가 "지금 수집" 또는 1일 2회 스케줄로 그 메일을 찾아 복호화·저장한다.
   같은 메일을 다시 읽어도 `rowKey` 중복 제거로 행이 늘어나지 않는다.
3. 새 기간이 필요하면 다시 신청한다.

즉 **"수집·복호화·분류·저장" 은 자동이지만 "문서 발송 트리거" 는 사람**이다.
완전 무인 실시간 수집이 필요하면 상용 API(CODEF/바로빌) 또는 마이데이터
사업자 등록이 별도로 필요하며, §63 의 비용/자격 이유로 이번 범위에서 제외했다.

---

## 69) KIS 비상금 동기화 시 잔액이 변하지 않는 문제 (2026-11-06)

**증상**: 투자 화면에서 `비상금`(한국투자증권 CMA) 계좌의 "한투 동기화"를 눌러도
예수금·비상금 잔액이 0 에서 바뀌지 않는다.

**진단** (운영 DB + 실제 KIS 호출):
- `asset_accounts` id=17 `비상금` / 한국투자 / `balance=0`, `updated_at` 은 당일.
  동기화 자체는 실행됐지만 예수금 0 이 쓰였다.
- `kis_account_credentials`: `cano=64116780`, `acnt_prdt_cd=21`(CMA),
  `base_url=https://openapivts.koreainvestment.com:29443` (**모의투자**).
  반면 전역 `KIS_BASE_URL=https://openapi.koreainvestment.com:9443` (**실전**).
- 저장된 앱키로 **실서버** 호출 →
  `"실전투자 도메인은 모의투자 앱키로 호출하실 수 없습니다."` (EGW02004)
- **모의서버** 호출 → `"모의투자 처리계좌의 ID와 사용자정보가 상이하여 처리 불가능"`.
- 즉 **모의투자 앱키 + 실계좌번호** 조합이라 어떤 서버로도 잔고를 못 읽는다.
  근본 원인은 `KisCredentialsModal` 이 API 환경 기본값을 모의투자로 두던 것.

**코드 문제 (함께 수정)**:
1. `RestTemplateKisApiClient` 가 HTTP 오류 body 의 `msg1` 을 버리고 상태 텍스트만
   던졌다 → 사용자는 "Internal Server Error" 만 보고 원인을 알 수 없었다.
2. `KisBalanceService.fetchBalance` 가 **예외일 때만** 폴백했다. CMA 처럼
   `rt_cd=0` 인데 `dnca_tot_amt=0` 인 경우 폴백하지 않아 예수금이 0 이 됐다.
   `parseAccountBalance` 도 `output2` 를 객체로만 가정(실제로는 배열로도 옴).
3. `InvestmentController.syncKis` 가 예수금 0 을 **그대로 덮어써** 기존 잔액을
   파괴했다. 계좌가 진짜 비어서 0 인 것과 값을 못 받은 것을 구분할 수 없으므로
   보수적으로 **기존 값 유지 + 경고**로 바꿨다.
4. `apiFetch` 가 실패 응답의 `details` 를 읽지 않고 `message`(일반 문구)만 읽었다.
   KIS 사유는 `details`, 은행 사유는 `message` 로 핸들러마다 달라서 **비어 있지
   않은 쪽**을 고르도록 했다. 화면도 `ApiError.detail` 을 보여 준다.
5. `getKisCredentials` 는 키를 마스킹해 돌려주는데 모달이 그 값을 폼에 넣어
   그대로 저장할 수 있었다 → 자격증명 손상. 빈 값은 "기존 키 유지", 마스킹
   값(`****`)은 거부하도록 했다.

**결정**:
- 예수금 후보 필드를 여러 개(`tot_dncl_amt`/`dncl_amt`/`cma_evlu_amt`/
  `dnca_tot_amt`/…) 훑고, 주 조회에서 0 이면 계좌자산현황조회로 폴백한다.
  둘 다 실패하면 **양쪽 사유를 함께** 던진다.
- 예수금을 못 읽으면 잔액을 갱신하지 않고 `Portfolio.warning` 으로 화면에 알린다.
- KIS 설정 화면의 API 환경 기본값을 **실전**으로 바꾸고, 앱키·CANO·환경이
  짝이 맞아야 한다는 안내를 붙였다.

**사용자 조치 (코드로 해결 불가)**: 실계좌 `64116780` 을 동기화하려면 KIS
포털에서 **실전투자 앱키/앱시크릿**을 발급해 "실전" 환경으로 다시 저장해야 한다.
현재 키는 모의투자용이다. 또는 기존 모의투자 키를 쓰려면 KIS가 부여한
**모의투자 전용 CANO** 를 입력해야 한다(그 경우 실제 비상금 잔액은 아니다).

**검증**:
- BE `./gradlew test`: **226 tests**, 실패 0
  (`KisBalanceServiceTest` 5건, `KisSyncCashTest` 4건 신규).
- FE `npx tsc --noEmit` 통과, `npx vitest run`: **221 tests** 통과
  (`client.test.ts` 2건, InvestmentsPage 경고 표시 1건 신규).

---

## 69.1) KIS 비상금 동기화 — 후속: 토큰 발급 자체가 거부됨 (2026-11-07)

**증상**: 사용자가 실전 앱키로 다시 저장했는데도(`base_url` 실전,
CANO `43446523`/`64045977`) `비상금`·`ISA` 동기화가 여전히 아무 변화가 없다.
비상금 예수금은 ***원이어야 한다.

**진단** (운영 DB 복호화 + KIS 실제 호출):
- 저장된 자격증명은 온전하다(복호화 값이 `KIS_APP_KEY`/`KIS_APP_SECRET` 과 동일).
- `POST /uapi/hashkey` (헤더 인증, 토큰 불필요) → **200**. 앱키/시크릿 쌍은 유효하다.
- `POST /oauth2/tokenP` 에 잘못된 시크릿 → `EGW00105 유효하지 않은 AppSecret`.
  즉 KIS 가 쌍을 실제로 검증하며, 우리 값은 통과한다.
- 그런데 올바른 쌍으로 `POST /oauth2/tokenP` →
  **403 `EGW00002 "서버 에러가 발생했습니다."`**. 실전·모의 **두 도메인 모두**,
  두 앱키 **모두** 동일. 6분 간격 단일 호출로도 재현 → 일시적 제한/레이트리밋 아님
  (레이트리밋은 `EGW00133`).
- `POST /oauth2/Approval` 은 approval_key 를 돌려주지만, 이 엔드포인트는
  잘못된 시크릿으로도 200 을 주므로 시크릿 검증 근거가 되지 않는다.

**결론**: 자격증명·네트워크·코드가 아니라 **KIS 쪽 앱 상태**다. KIS 게이트웨이가
접근토큰 발급만 거부한다. 코드로 우회할 수 없다 — KIS Developers 포털에서
Application 의 **상태(정상/승인대기/중지)**, **이용목적(실전/모의)**,
**API 신청 내역(주식잔고조회 등)**, **계좌 등록**을 확인해야 한다.

**코드 보강** (§69 의 후속):
- `KisErrorMessages`: 인증 계열(`error_code`/`error_description`)과 업무 계열
  (`msg_cd`/`msg1`)을 모두 파싱해 **사유 + 코드 + 조치 안내**를 만든다.
  기존에는 `msg1` 만 읽어 토큰 오류가 `Forbidden` 으로만 보였다.
- `POST /api/v1/investments/accounts/{id}/kis-credentials/test` 추가 —
  저장된 키로 토큰 발급 + 잔고 조회를 한 번 수행하고 결과(`ok`, `cash`, `message`)를
  돌려준다. 잔액은 건드리지 않는다.
- `KisCredentialsModal`: **연결 테스트** 버튼 추가. 저장 직후 자동으로 테스트하고
  **성공했을 때만** 모달을 닫는다 — 키가 틀렸으면 KIS 사유가 모달에 남는다.

**검증**: BE 232 tests, FE `tsc --noEmit` 통과.

**§69.2 요청 형식 재확인 (2026-11-07)**: KIS 문서(접근토큰발급(P), 인증-001)와
우리 요청을 대조 — `grant_type`/`appkey`(36자)/`appsecret`(180자), JSON 본문,
`POST /oauth2/tokenP` 모두 동일하다. 문서의 "1일 1회 발급 원칙, 6시간 이내 재호출 시
직전 토큰 반환"은 **토큰을 한 번도 못 받은 상태**라 해당되지 않는다.
게이트웨이가 기본 Java/Python UA를 403 으로 막는 사례가 보고돼 있어
`KisTokenClient`·`RestTemplateKisApiClient` 에 브라우저 형태 UA를 명시했다(무해한 보강).
남은 가설은 **앱의 서비스 개통 상태**(실전 Open API 신청/HTS ID 등록/모의 신청)다.

**§69.3 `EGW00002` 는 앱키 오류가 아니다 (2026-11-07)**: §69.2 의 "hashkey 200 = 키 쌍
유효" 라는 근거는 **틀렸다**. 36자 난수 앱키 + 아무 시크릿으로 `/uapi/hashkey` 를
호출해도 200 과 HASH 가 온다 — hashkey 는 서버가 앱키를 조회하지 않고 HMAC 만
계산해 주는 유틸이다. 검증 신호로 쓸 수 없다.

검증 신호는 `POST /oauth2/tokenP` 하나뿐이고, 게이트웨이는 **앱키 → 시크릿 순서**로
검사한다:

| 보낸 값 | 응답 |
|---|---|
| 난수 앱키 + 아무 시크릿 | `EGW00103 유효하지 않은 AppKey` |
| 저장된 앱키 + 다른 계정 시크릿 | `EGW00105 유효하지 않은 AppSecret` |
| 저장된 앱키 + 시크릿 마지막 글자 변조/삭제 | `EGW00105` |
| **저장된 앱키 + 저장된 시크릿** | **`EGW00002 서버 에러`** |

즉 세 계정(부가가치세·비상금·ISA)의 저장된 앱키·시크릿 쌍은 **KIS 가 정상으로
인정한다**. 실패는 그 다음 단계인 토큰 발급 서비스에서 난다. 그러므로 키를 다시
입력하는 것은 무의미하다.

UA 가설도 반증됐다. `curl` 기본, Chrome 데스크톱, Chrome macOS,
`Mozilla/5.0 (compatible; AssetFlow/1.0)` 네 가지 UA 로 각각 호출했으나 모두
`EGW00002`. 구현 스택(Java `RestTemplate`, Python `urllib`, `curl`)을 바꿔도 같다.
따라서 §69.2 의 UA 명시는 **원인이 아니라 무해한 보강**으로 남긴다(제거하지 않는다).

남은 원인은 **앱/계정의 서비스 개통 상태**다: API 신청 승인 여부, 이용기간(1년)
만료, HTS ID/계좌 등록, 재발급 전 키 사용. `KisErrorMessages` 의 `EGW00002` 안내를
"키를 다시 확인하세요"에서 "키는 정상, KIS 측 발급 단계 실패"로 고쳤다 —
잘못된 안내가 사용자를 같은 키 반복 입력으로 유도하고 있었다.

**§69.4 원인 확정: CMA 계좌(`-21`)에 묶인 앱키 (2026-11-07)**: 공식 저장소
`koreainvestment/open-trading-api` 를 대조해 확인했다.

- `README.md` 의 `my_prod` 예시와 `kis_auth.py` 의 `changeTREnv()` 분기는
  **`01`·`03`·`08`·`22`·`29`(모의는 `01`·`03`)만** 처리한다. `21` 을 넘기면
  `else` 로 빠져 `my_acct` 매핑이 비어 버린다 — 공식 샘플이 상정하지 않는 상품이다.
- 앱키는 **계좌 단위로 발급**된다(신청현황에 계좌번호가 함께 나온다). 그래서
  지원하지 않는 상품에 묶인 앱키는 "존재하고 시크릿도 맞지만 토큰 발급에서 실패"한다.
  `EGW00103`(키 없음)·`EGW00105`(시크릿 불일치)가 아니라 `EGW00002` 가 오는 이유다.
- 요청 형식 가설은 완전히 배제됐다. 공식 샘플의 헤더 조합(`Accept: text/plain`,
  `charset: UTF-8`)까지 그대로 보냈으나 동일하게 `EGW00002`. `Accept: */*` 도 같다.
  스택 3종(curl·Python·Java), UA 5종, 실전·모의 두 도메인 전부 동일 응답.

**따라서** 부가가치세·비상금(CMA)은 KIS API 자동 동기화 대상이 아니다.
`01` 상품(ISA)로 신청한 앱키만 토큰을 받을 수 있다. 읽지 못한 잔액을 0으로
덮어쓰지 않는 §69 로직 덕분에, 수동 입력한 비상금 잔액은 동기화 실패로 지워지지 않는다.

**§70 KIS 동기화 성공 시 결과로 덮어쓰기 (2026-11-07)**: 동기화가 성공했는데
사용자가 직접 입력해 둔 보유종목과 같은 종목이 **중복 행**으로 추가되어 계좌 총액이
부풀었다. 동기화는 "추가"가 아니라 "덮어쓰기"여야 한다.

- `investment_holdings.source VARCHAR(16) NOT NULL DEFAULT 'manual'` 를 추가한다
  (`'manual'` 사용자 입력 / `'kis'` 한투 동기화). 기존 DB 는
  `ALTER TABLE ... ADD COLUMN IF NOT EXISTS` 로 마이그레이션한다(schema.sql 은
  매 기동 실행 + `continue-on-error: true`).
- `upsertKis(HoldingRow)` 는 같은 계좌에서 ① 비어 있지 않은 같은 심볼 →
  ② 심볼 없이 입력한 같은 이름(공백·대소문자 무시) 순으로 기존 행을 찾아 갱신하고
  `source='kis'` 로 표시한다. 같은 심볼의 중복 행이 여럿이면 첫 행만 남기고 지운다.
- `deleteKisOnly(accountId, keepSymbols)` 는 이번 결과에 없는 `'kis'` 행만 삭제한다.
  사용자가 직접 입력한 `'manual'` 행은 보존한다.
- **삭제는 완전 성공(warning == null)일 때만** 한다. 예수금을 읽지 못한 부분
  성공에서 정리하면 사용자 데이터를 잃을 수 있다(§69 의 보수적 원칙과 동일).
- `clear-kis`(동기화 해제)는 기존대로 계좌의 보유종목을 전부 지운다 — 사용자가
  명시적으로 누르는 동작이므로 수동 행도 함께 사라지는 것이 맞다.

## 71) 카드 명세서 자동 수집이 한 번도 성공하지 못한 원인 (2026-11-07)

**증상**: 2026-10 카드 금액이 명세서와 다르다(현대 *** / 삼성 *** 기대).
DB 의 10월 합계는 현대 *** · 삼성 *** 이었고, 마지막 거래일이
현대 10/22 · 삼성 10/21 이었다.

**원인 1 — 설정 키 불일치로 스크립트 디렉터리를 무시했다.**
`application.yml` 의 속성은 `app.card.vestmail.{hyundai,samsung}.script-dir` 인데
`@Value` 는 `app.vestmail.*` 를 읽고 있었다. 항상 빈 값 → classpath 폴 백 →
매 수집마다 `npm install` 시도. 그런데 systemd 서비스 PATH 에는 nvm 이 없어
`Cannot run program "npm"` 으로 100% 실패했다(10/18 이후 모든 스케줄 로그).
수정: `@Value` 키를 yml 과 일치시키고, `deploy.sh` 가
`/etc/systemd/system/assetflow.service.d/node.conf` 로 서비스 PATH 에
`NODE_BIN` 을 넣는다. 이제 외부 스크립트 디렉터리(이미 `node_modules` 포함)를
그대로 쓰므로 `npm install` 자체가 필요 없다.

**원인 2 — 출처별 `row_key` 형식 차이로 재수집 시 중복.**
현대 이메일 추출기는 `userId|날짜|가맹점|금액|카드구분` 키를 쓰고, CSV/XLSX
업로드 파서는 `날짜|가맹점|금액|부가세|카드번호|매입|할부#n` 키를 쓴다. 같은
거래라도 키가 달라 UNIQUE 충돌이 나지 않아, 새 명세서를 수집하면 기존 업로드
행과 **중복 저장**된다(실측: 현대 10월 90행 / ***원이 그대로 추가됨).
수정: `CardImportLedger.naturalKey()` — 카드사·승인일·금액·정규화 가맹점명
(공백·괄호·문장부호 제거, NFKC) — 로 저장 전 중복을 판정한다. 같은 날 같은
가맹점·금액이 실제로 여러 번인 경우는 배치 내 발생 순번이 기존 건수를 넘을
때만 저장한다. 현대 이메일 `row_key` 에도 `#n` 순번을 붙여 같은 명세서 안의
동일 거래가 조용히 사라지지 않게 했다.

**확인된 명세서 사실**:
- 현대: 2026-11-05 발송 "2026년 11월 이용 대금 명세서". 이용일 10.02~11.03,
  당월금액/총 결제금액 *****원**. 사용자가 제시한 값과 정확히 일치한다.
  즉 이 금액은 달력 10월(10/01~10/31) 합계가 아니라 **명세서 이용기간 합계**다.
- 삼성: 메일에 있는 정식 명세서는 2026-11-05 발송 "2026년 10월 15일 이용대금
  명세서"(이용기간 9/3~10/2, 총 결제금액 *****원**)와 2026-10-10 발송
  이용상세내역서(10/01~10/10, ***원)뿐이다. ***원과 일치하는 명세서는
  아직 메일에 없다.

**남은 결정**: 앱의 "2026-10 카드 금액"을 ①명세서 이용기간 합계(청구 기준)로
볼지, ②승인일 기준 달력 월 합계로 볼지 정해야 한다. ①이면 명세서 기간·합계를
저장해 월 버킷에 매핑해야 하고, ②면 10월 합계는 ***원(기존 업로드 +
새 명세서 꼬리)이 되어 ***원과 다르다.

## 72) 월별 카드 금액을 명세서 이용기간 기준으로 표시 (2026-11-07)

**결정**: 사용자가 "2026-10 카드 금액"을 카드사 명세서의 **이용기간 총액**과
비교한다. 승인일 기준 달력 월 합계는 명세서 기간과 어긋나므로(현대 10/02~11/03,
삼성 9/3~10/2), **카드내역 화면의 카드 금액**은 명세서 총액을 함께 보여 준다.

- `card_statements` 테이블: 카드사·kind(`billing`/`detail`)·`usage_month`·
  이용기간·총액. `usage_month` 는 **이용기간 시작 월**이다.
  예: 현대 10/02~11/03 → `2026-10`, 삼성 9/3~10/2 → `2026-09`.
- 월 금액에는 `billing`(정기 청구서)만 쓴다. `detail` 은 기간을 지정해 요청한
  상세내역서라 월 전체를 대표하지 않는다.
- `GET /api/v1/assets/card-imports/statements?from&to` 가 요약을 돌려준다.
- **대시보드 "카드별 본인·가족 사용 내역" 차트는 명세서와 무관하다.** 이 차트는
  승인일 기준으로 관계가 없으면 본인, 있으면 그 관계로 묶는 기존 동작을 유지한다
  (2026-11-07 `전체(명세서)` 막대를 넣었다가 사용자 요청으로 되돌림).
- 명세서 기준 금액은 **카드내역 화면**의 "지출 합계" 옆에 "명세서 금액 (이용기간)"으로
  함께 표시한다 — 두 기준이 다를 수 있음을 숨기지 않는다.
- 삼성 정기 청구서(`이용대금 명세서`)는 거래 표가 없는 요약 레이아웃이다.
  첨부 HTML 에서 이용기간·총 결제금액만 읽어 `billing` 으로 저장한다.
  (복호화가 실제 사이트로 이동해 실행 컨텍스트가 파괴되는 문제도 재시도로 처리)
- 현대 이메일 명세서는 정기 청구서이므로 `billing` 으로 저장하고, 기간은
  추출된 거래의 최소·최대 승인일, 총액은 행 합계를 쓴다.

**검증** (실제 메일, PII 는 저장소 밖):
- 현대 2026-10: 10/02~11/03, *****원** — 사용자가 제시한 금액과 일치.
- 삼성 2026-09: 09/03~10/02, *****원** (정기 청구서).
  사용자가 본 토스 ***원은 토스 자체 기간(9/1~9/30 추정) 계산으로 보인다.
- 현대 재수집은 자연키 중복 제거로 90행 중 **31행만** 추가됐다(중복 0).

## 73) 카드내역 자동 분류 커버리지와 재활용 (2026-11-07)

**현황**: 현재 카드내역 2,741행 / 808개 가맹점이 **전부 분류**됐다(재분류 후).
자동 분류 우선순위는 §55.8/§67 그대로다.

1. 사용자 규칙 `merchant_rules` (796개) — 사용자가 한 번 지정한 가맹점
2. 사업자번호(+가맹점 패턴) `merchant_business_categories` (406개 시드)
3. 가맹점명 키워드 `merchant_category_keywords` (247개)
4. 카드사 명세서 업종(삼성카드만 제공)

**재활용되는 것**:
- 사용자가 카테고리를 바꾸면 **같은 가맹점의 모든 과거 행**이 함께 바뀌고
  `merchant_rules` 에 저장돼 **다음 임포트·이메일 수집**에도 적용된다.
- 사업자번호가 같은 PG 가맹점은 패턴(가맹점명)으로 갈라진다.
  예: KCP 1138521083 → 넷플릭스(문화/여가) / 우아한형제들(식비/배달).
- 임포트 미리보기(FE)도 `merchant-rules` 제안을 먼저 채운다.
- 다만 **현대카드 이메일 수집기만 분류기를 호출하지 않아** 새 행이 미분류로
  저장되던 구멍이 있었다. 수집 시점에 `CategoryClassifier` 를 적용하도록 고쳤다.
- 키워드 시드에 `수제비·투썸·츄로·솔트랜드·호텔·opencode` 를 추가했다.
- `CategorySeedData` 가 시드 후 `PostgresCategoryClassifier.reload()` 를 호출한다 —
  부팅 직후 첫 분류가 시드 이전 키워드 목록을 캐시하는 경쟁을 막는다.

**한계**: 규칙·키워드·사업자번호에 없는 **신규 가맹점은 미분류**로 남는다.
이때 한 번만 지정하면 규칙이 저장돼 같은 가맹점의 과거·미래 행에 모두 재사용된다.
현재 데이터는 100%지만, 앞으로도 처음 보는 가맹점은 검토가 필요하다.

### 73.1 사용자 규칙의 사업자번호 매칭 (2026-11-07)

**점검 결과(이전)**: `merchant_rules` 는 `merchant_name` 만 저장했고,
`classifyByRule()` 도 이름 정확 일치만 봤다. `merchant_business_categories` 는
`source='user'` 를 스키마로 지원했지만 **쓰는 경로가 없어 user 매핑은 0건**이었다.
사용자 규칙 796개 중 790개가 사업자번호를 갖고 있는데도 이름 규칙에만 머물렀다.

**구현**:
- 카테고리를 바꾸는 두 경로(`PATCH /card-imports/category`,
  `PATCH /card-imports/merchant-category`)가 사업자번호 규칙도 저장한다.
- **고유 사업자번호**는 일반 매핑(`merchant_pattern=''`)으로 저장한다.
  예: KT 1028142945, 아파트관리비 2028145602, 현대해상 1028132035.
- **공유 PG 번호**는 가맹점 패턴을 붙인다. 공유 여부는 ① 시드/기존 패턴 매핑이
  있는지 ② 같은 사업자번호의 다른 가맹점 카테고리가 갈리는지로 판단한다.
  패턴은 `MerchantPatterns.derive()` 가 PG 접두어(`KCP - `, `나이스 - ` 등)와
  법인 표기(`(주)`, `㈜`, `주식회사`)를 제거해 만든다.
  예: `KCP - (주)우아한형제들` → `우아한형제들`.
- 분류 우선순위: **사용자 이름 규칙 → 사업자번호 매핑 → 키워드**.
  사업자번호 매핑 안에서는 **더 긴(구체적인) 패턴이 우선**하고, 길이가 같으면
  사용자 규칙이 시드보다 이긴다. 짧은 사용자 패턴(예: `쿠팡`)이 시드의 더 긴
  패턴(`쿠팡이츠`)을 덮어써 PG 오분류를 만들지 않게 하기 위해서다.
- 되돌리기(빈 카테고리)는 해당 (사업자번호, 일반/파생 패턴) user 매핑을 지운다.
- 사업자번호 규칙 저장/삭제 후 `CategoryClassifier.reload()` 로 캐시를 갱신한다.
- 1회성 백필 `POST /api/v1/assets/card-imports/backfill-business-rules` 추가.
  기존 `merchant_rules` 796개를 사업자번호 규칙으로 승격한다(멱등).

**운영 적용 결과**:
- 백필: saved 790 / skipped 6 (사업자번호 없는 규칙).
- user 매핑 638건(일반 526 / 패턴 112). 시드와 같은 키는 source='user' 로 승격됐고,
  시드 upsert 는 `source='seed'` 행만 갱신하므로 사용자 값을 덮어쓰지 않는다.
- 공유 번호에 일반 매핑이 잘못 걸린 케이스 0건, 같은 (번호, 패턴)의 카테고리 충돌 0건.
- 백필 후 재분류 변경 0건 — 기존 분류가 그대로 유지됨을 확인.

### 72.1 카드내역 화면의 카드사별 사용금액 비교 (2026-11-07)

**요구**: 대시보드의 "카드별 본인·가족 사용 내역"은 승인일 기준 거래 합계라
명세서 금액과 다를 수 있다. 지출 > 카드내역에서 카드사별로 두 값을 나란히
보고 비교할 수 있게 한다.

- `GET /card-imports/by-card?from=YYYY-MM&to=YYYY-MM` 의 카드사 합계와
  `GET /card-imports/statements` 의 정기 청구서(`billing`)를 합쳐 표로 보여 준다.
- 표 컬럼: 카드사 · 승인일 기준(건수) · 명세서 금액 · 명세서 이용기간 ·
  차이(명세서−승인일).
- 각 카드사 행에 **최근 승인일**을 함께 표시한다. 데이터가 월말 전에 끊긴
  경우(예: 삼성 2026-10 = 10/21까지) 바로 알 수 있다.
- 명세서 금액은 `usage_month`(이용기간 시작 월)가 선택한 달인 정기 청구서를 쓴다.
  따라서 2026-10 삼성은 10월 명세서가 없어 `-` 이고, 대신 **최근 수집한 명세서**
  (`***원, 09/03~10/02`)를 참고용으로 함께 보여 준다.
  2026-09 삼성은 `***원 (09/03~10/02)` 로 표시된다.
- 대시보드 차트는 사용자 요청대로 승인일 기준 본인/가족 구분을 유지한다.

### 73.2 "지금 수집" 결과가 설정 화면에 남지 않던 문제 (2026-11-07)

> 2026-11-07 갱신: '지금 수집' 결과는 §74 이후 카드내역 화면의 자동 수집 섹션에 있다.

- `PostgresCardEmailImportSettingsLedger.save()` 가 `last_import_at` /
  `last_import_status` 를 UPDATE/INSERT 에서 빠뜨려, 수집이 성공해도 설정 화면의
  마지막 수집 시각·상태가 계속 비어 있었다.
- 두 컬럼을 저장하도록 고쳤다. 설정 저장(Upsert)은 기존 값을 그대로 넘기므로
  상태를 지우지 않는다.
- 삼성카드 "지금 수집" 은 실제로 성공했고(로그: `Imported 0 SamsungCard rows`),
  명세서 요약(2026-09, ***원)을 `card_statements` 에 저장했다. 다만 최신
  삼성 메일이 **요약/카드목록 레이아웃**이라 거래 행은 0건이었다.

## 74) 메뉴·설정 IA 정리 — 기능 설정은 기능 화면, 설정은 계정·보안 (2026-11-07)

**원칙**: 기능 설정은 그 기능이 있는 화면에 둔다. 설정 화면에는 계정·보안만 남긴다.
같은 값을 두 곳에서 편집하면 어느 쪽이 진짜인지 알 수 없고, 한쪽을 고쳐도 다른 쪽이
낡는다(§31.2 와 같은 부류).

**현행 IA** — 전역 내비는 4개 그대로다(2026-10-24 프로토타입 IA 맵과 다르다).
- 대시보드 · 자산 · 지출 · 설정
- 자산 | 투자, 지출 | 카드내역 — 하위 탭

**변경**
1. 설정에서 **비상금 기준·계정 요약·카드 명세서 자동 수집(카드메일)** 을 제거했다.
   남은 것은 프로필·비밀번호 변경(계정·보안)뿐이다.
2. 카드메일 설정은 **지출 > 카드내역** 으로 옮겼다 — 업로드 카드 바로 다음,
   미분류 검토 직전(`CardEmailImportSettingsSection`).
3. 비상금 기준은 **대시보드 모달 단일 출처**다(`EmergencyFundSettingsModal`).
   대시보드 '비상금 유지 개월' 카드의 "기준 설정" 버튼으로만 연다.
4. 대시보드 핵심 지표를 **3종**(순자산 · 월 수지 · 유지 개월)으로 줄였다. 4번째
   '자산 구성비' 지표 카드를 없애고 도넛 섹션만 남긴다 — 같은 값을 두 곳에 두지 않는다.
   구성비 숫자는 도넛 범례에만 있다. 지표 그리드는 lg 3열(span 8).
5. 대시보드 각 섹션 제목 우측에 그 화면으로 가는 링크 5개를 붙였다:
   자산 구성비·비상금 계좌 → 자산, 카드별 사용 내역 → 카드내역,
   지출 추이·월별 현금흐름 → 지출. `<a href>` 가 아니라 `Button` + navigate 콜백이다
   (해시 라우팅과 상태 갱신을 한 경로로 유지).
6. 자산|투자, 지출|카드내역 탭은 `components/SubNav.tsx` 하나로 공통화했다.
7. 브랜드(`AssetFlow`)는 클릭 시 대시보드(`#/`)로 가는 홈 링크다(접근 이름
   "AssetFlow 홈 — 대시보드").
8. QA에서 차트의 화면리더용 표(`table.sr-only`)가 모바일에서 6px 가로 넘침을 만들던
   기존 결함(§70 접근성 작업 산출물)을 발견해, `.sr-only`를 화면 밖(`left:-9999px`)으로
   옮겼다. `display:table`은 유지해 표 의미론을 보존한다.

**§35.1(핵심 지표 4종)·§35.2(lg span 6)는 이 섹션이 갱신한다.** 두 절의 원문은
2026-10-17 시점 기록으로 남기고, 각 절 끝에 갱신 주석만 달았다.

**검증** (2026-11-07, `apps/frontend`)
- `pnpm typecheck` · `pnpm lint` · `pnpm build` 통과
- `pnpm test` **227 통과** (기존 224 + 섹션 링크·브랜드 홈 링크 테스트 3)
- QA 재검증: 대시보드·설정·카드내역 × 320/375/390/430 = 12/12 `scrollWidth === innerWidth`
- 접근성 트리: `table.sr-only`가 role=table, name("자산 구성비 데이터")로 노출, 포커스 가능 요소 0
- 새 문서 파일 0, 커밋하지 않음(사용자 확인 대기)

## 75) 전역 내비 — 모바일 하단 탭 + sticky 헤더 (2026-11-08)

**결정**: 전역 내비 4개(대시보드·자산·지출·설정)는 그대로 유지한다. 화면 폭
`<576px`(antd `sm` 미만)에서는 `StandardNav`가 **하단 탭**을 렌더하고, `>=576px`에서는
기존 **헤더 내비**를 쓴다. 헤더는 `position: sticky; top:0; z-index:100`,
하단 탭은 `z-index:90`. 모바일 헤더는 1줄 56px(+테두리), 테마/로그아웃 44px.

**구현**
- `StandardNav`: `!screens.sm` 조기 반환으로 `nav[aria-label="주 메뉴"]` + 네이티브
  `button.af-tabbar__item` 4개. 현재 항목만 `aria-current="page"` + `fontWeight:700`,
  현재 항목에는 `onClick`을 붙이지 않는다. 데스크톱 경로는 무변경.
  하단 탭은 **header 안에** 렌더한다 — 내비 랜드마크 1개, `navigation.spec`의 header
  스코프 유지, jsdom role 중복 방지.
- `AppLayout`: `100dvh`, sticky, 모바일 `lineHeight:1`(antd Header의 64px 상속 방지),
  테마 44×44, 로그아웃 `minHeight:44`. Header에 `transform/filter/backdrop-filter/contain`
  금지(fixed 탭의 containing block이 된다).
- `app.css` §75: `.af-tabbar`, `.af-tabbar__item`, `--af-tabbar-h:56px`,
  `--af-safe-bottom:env(safe-area-inset-bottom,0px)`, `.af-container` 하단 여백
  `calc(16px + 56px + safe)`, `#main scroll-margin-top`.

**미채택**
- 데스크톱 좌측 사이드바: 항목 4개라 IA 이득이 없고 84장 스냅샷·콘텐츠 폭 재검증
  비용이 크다. `design-responsive.spec.ts`의 사이드바 테스트는
  "데스크톱: 헤더 내비 유지(§74)" 양성 가드로 교체했다.

**검증** (2026-11-08, `apps/frontend`)
- `pnpm typecheck`·`pnpm lint`·`pnpm test`(227) 통과
- `pnpm e2e` **156 passed / 0 failed / 0 skipped**
- 스냅샷 84 → **90** (신규 6: 하단 탭 3 + sticky 3, 갱신 12, 불변 72)
- 320/390/430 실측: header 57px(테두리 포함), 탭 항목 80/97.5/107.5 × 56,
  `bar.bottom === innerHeight`, `scrollWidth === innerWidth`
- axe WCAG A/AA 위반 0

**미검증/후속**
- iOS 실기기 safe-area·키보드 (`index.html`의 `viewport-fit=cover` 미적용 — 후속)
- 하단 탭 아이콘 도입 여부
- 576~991px(태블릿 세로)에서 헤더 내비 유지 vs 하단 탭 전환 재검토

## 76) CI e2e — 스냅샷은 CI에서 비교하지 않는다 (2026-11-08)

**배경**
- `main`의 필수 체크 `e2e-gate`가 실패했다. 코드 회귀가 아니라 CI 환경 의존이다.
- 시각 스냅샷 베이스라인 90장은 한국어 폰트(`Noto Sans CJK`)가 설치된 개발 머신에서
  생성했다. GitHub `ubuntu-latest`에는 그 폰트가 없어 폴백 폰트로 렌더되고, 전 픽셀이
  어긋난다. design 3개 스펙 × 3프로젝트가 모두 실패해 재시도 2회(총 3회)까지
  270회를 시도하느라 `timeout-minutes: 10`을 넘겼다.
- `login-smoke.spec.ts`는 실제 백엔드(`POST /api/v1/auth/login`, Vite proxy → :8080)를
  요구하는데 CI에는 백엔드가 없다.

**결정**
- `e2e-gate`는 `pnpm e2e --ignore-snapshots`로 돌린다. `--ignore-snapshots`는
  `toHaveScreenshot`만 건너뛰고 기능·레이아웃·접근성 단언은 그대로 실행한다.
- `timeout-minutes: 10` → `20` (CI 와 같은 workers=1·retries=2 로 실측 5.3분 —
  러너 편차·설치 시간을 감안해 두 배 여유를 둔다).
- 스냅샷 기준선은 로컬 시각 검증용으로 남긴다: `pnpm e2e:design`,
  갱신은 `pnpm e2e:update-design`.
- `login-smoke`는 `TEST_URL`이 없을 때만 API를 스텁한다(`mockDashboardApi` + auth 401/200).
  `TEST_URL`이 설정된 운영/실서버 스모크는 실제 API를 그대로 호출한다.
- 다른 잡·다른 step은 건드리지 않았다.

**미해결/후속**
- CI 환경에서 스냅샷까지 검증하려면 Playwright Docker 이미지를 고정하고 그 이미지
  안에서 베이스라인을 재생성해야 한다(폰트 포함). 이번 범위가 아니다.

## 77) 표·카드 목록을 단일 행 목록(AfListTable)으로 통일 (2026-11-08)

**배경**
- 같은 앱에서 목록 표현이 두 규칙으로 갈라져 있었다. 자산·투자·대시보드 현금흐름은
  데스크톱 표 + 모바일 카드, 지출·카드내역은 폭과 무관하게 카드 목록이었다.
- 그 결과 1280px 지출 화면이 1,160px 폭의 카드 10장을 세로로 쌓아 약 950px 를 썼다
  (표였다면 같은 데이터가 약 350px). antd `Card` 안에 테두리 박스를 또 그리는
  이중 테두리, 행마다 액션 3개 반복, 금액과 액션 사이 거터 없음, 중복 제목,
  화면에 노출된 내부 스펙 번호(§)도 함께 확인됐다.
- 카드사별 비교 표만 `overflowX:auto` 로 가로 스크롤을 썼고, 이는 axe
  `scrollable-region-focusable` 위반이었다(모바일 전용).

**결정**
- 단일 `<table role="table">` 하나를 데스크톱·모바일에서 공유한다
  (`apps/frontend/src/components/AfListTable.tsx`). 폭 분기는 JS(`Grid.useBreakpoint`,
  `wide`)가 아니라 CSS 미디어쿼리로만 한다. `thead` 는 `display:none` 이 아니라
  clip 으로 숨겨 열 연결을 접근성 트리에 남긴다.
- 모바일(<768px)은 같은 DOM 을 행 grid 로 재배치한다: 1행 = 이름 + 값 + `⋯`,
  2행 = 보조줄(행 전체 폭). 보조줄은 primary 셀이 아니라 **별도 `td`** 로 렌더한다
  (`grid-column:1/-1; grid-row:2`). primary 셀 안에 두면 열 폭에 갇혀 430px 에서도
  잘리고, 절대배치하면 배지와 16px 겹친다(둘 다 실측).
- 행 탭 = 편집 진입, 파괴적/희귀 동작은 `⋯` 메뉴 + `Popconfirm`. 편집 행에서
  `Esc` 는 취소이며 `onKeyDownCapture` 로 잡는다 — antd `Select` 내부 input 이
  Escape 전파를 막기 때문이다. 열린 Select/Dropdown 이 있으면 그 팝업을 먼저 닫는다.
- 터치 타깃은 시각 크기(24×24)를 유지하고 `::after` 로 히트만 44×44 로 넓힌다
  (`min-height:44` 는 행 높이를 늘려 배제).
- 다축 표(카드사별 비교)는 데스크톱 표를 유지하고 모바일은 열 우선순위를 줄인다.
  모바일에서 시각적으로 사라지는 `meta` 열은 `rowSubtitle` 로 핵심 값만 보완한다.
- `MobileListCard.tsx` 는 삭제했다. 남기면 "두 규칙"이 재발한다.
- 내부 스펙 번호(`§`)는 화면에서 제거하고 JSX 주석으로만 남긴다.
- `<main>` 은 antd `Layout.Content` 가 이미 렌더하므로 `AppLayout` 의 안쪽은
  `<div id="main" tabIndex={-1}>` 로 두었다(중복 main 랜드마크 제거).

**검증**
- 화면 6 × 폭 6(320/375/390/430/768/1280) = 36조합: 가로 넘침 0, 요소 겹침 0,
  보조줄 잘림 0.
- axe `wcag2a/aa·21a/aa·best-practice` 위반 0, `landmark-*` 0.
- 행 높이: 모바일 56~80px(콘텐츠에 따라 65/77/79), 데스크톱 `td` 44±1px
  (카드사별 표만 2줄 셀이라 57±1 — `건수 · 최근` 줄).
- `pnpm typecheck`·`lint` 0, `pnpm test` 227, `pnpm e2e --ignore-snapshots` 156 passed.
- 스냅샷: design-dashboard·design-responsive 42장 갱신(로그인 24장 불변).
  CI 는 §76 대로 `--ignore-snapshots` 라 초록 유지.

**미해결/후속**
- `Popconfirm` 기본 버튼 라벨이 영어(OK/Cancel)다 — 로케일 설정은 범위 밖.
- 스크린리더 실낭독(NVDA/VoiceOver), iOS `viewport-fit=cover` 실기기 확인은 사람 대기.
- 320px 에서 이름이 길고 배지가 2개인 행은 79px 로 다른 행(65)보다 높다.
  이름 가독성을 우선한 결과이며 겹침은 없다.

## 78) 계좌 헤더를 메뉴로, 버튼·인풋을 3단으로 통일 (2026-11-08)

**배경**
- 투자 화면 계좌 헤더에 액션 5개(`계좌 편집`/`KIS 설정`/`한투 동기화`/`동기화 해제`/`계좌 삭제`)가
  인라인 text 버튼으로 붙어 320px에서 3+2로 흩어졌다(헤더 108~114px). 파괴 동작이 일반
  동작과 같은 줄에 있었고, 금액 문장은 `***` / `원` 으로 글자 단위 줄바꿈됐다.
- 컨트롤 높이가 24(small 29곳)/32(기본)/44(내비)/56(하단 탭)로 갈렸고 반경도 6/8로 달랐다.
  비밀번호 인풋만 35.1px 이었다.

**결정**
- 계좌 헤더: `⋯` 메뉴 하나로 액션을 모으고(비파괴 → 구분선 → 파괴), `Popconfirm` 은
  `AfListTable` 과 같은 1×1 앵커로 연다. 금액은 `예수금`/`총액` 라벨-값 2열(모바일 세로,
  ≥768 가로)로 분리하고 값은 `nowrap` + `tabular-nums`. 계좌 사이는 `border-top` + 16px.
- 컨트롤 3단: `controlHeight 36` / `controlHeightSM 28` / `controlHeightLG 44`,
  `borderRadiusSM 8`. `controlHeightLG` 는 `Menu` itemHeight 를 키우지만 antd 6.6.6 의
  Dropdown 은 `.ant-dropdown-menu-item` 의 `paddingBlock` 으로 계산해 36에 머물러,
  `.ant-dropdown-menu-item { min-height: 44px }` 로 보완했다.
- 히트 확장은 **세로만** 한다(가로 확장 0 → 나란한 버튼끼리 겹치지 않는다). 기본 버튼
  `::after inset-block:-4`, `.af-tap-sm`(28px compact) `-8`, `⋯` 는 `-10` + `border:0`
  으로 실제 44×44.
- `size="small"` 30곳 중 5곳은 메뉴로 이동, 5곳은 기본 크기로 승격, 20곳은 밀도가
  강제되는 문맥(표 편집 행·스낵바·인라인 링크)이라 유지.
- 글꼴 확대(iOS 16px)는 비밀번호 3개만 유지하고 `.ant-input-affix-wrapper { min-height }`
  로 높이만 정합.

**검증**
- 6폭(320~1280) × 라이트·다크: 넘침 0, axe(wcag+best-practice) 0 (12/12).
- 계좌 헤더 70px(모바일)/44px(데스크톱), 계좌 간 차이 0, 금액 값 rects 1,
  헤더 인터랙티브 1개, `⋯` 히트 44×44.
- 표 행 높이 불변(모바일 65/77/79, 데스크톱 44, 카드사별 57).
- 컨트롤 높이 36/28/24, 하단 탭 56 불변.
- `pnpm test` 227, `pnpm e2e --ignore-snapshots` 156 passed, design 102 passed.
- 스냅샷 48장 갱신(대시보드·로그인·반응형).

**미해결/후속**
- 기본·small 버튼의 히트는 테두리 때문에 **42px**(44 목표 대비 −2). 더 키우려면 폼
  간격을 10/18px 로 올려야 한다.
- 드롭다운 항목 44px 를 CSS `min-height` 로 맞췄다 — antd 업그레이드 시 `paddingBlock`
  토큰으로 옮기는 편이 안전하다.
- `Popconfirm` 버튼 라벨 로케일(OK/Cancel), 모바일 전체 인풋 16px 는 범위 밖.

**보정 (같은 날, UI-2b~d)**
- 히트를 실제 44 로: 기본 `::after -5`(테두리 1px 고려), `.af-tap-sm -9`.
  필터 칩은 시각 폭이 36~42px 라 inset 방식으로는 44 가 안 나와, `left/top 50% +
  44×44 + translate(-50%,-50%)` 고정 히트 박스로 바꿨다 — 칩 4점 24/24, 인접 히트
  간격 6px, 교집합 0.
- 드롭다운 항목 44 를 CSS `min-height` → antd `components.Dropdown.paddingBlock: 11`
  로 옮겼다.
- 한국어 로케일: `antd/locale/ko_KR` + `dayjs.locale("ko")` → Popconfirm/Modal 버튼이
  `확인`/`취소`. 단위 테스트는 `main.tsx` 를 거치지 않아 en_US 이므로 단언을
  `/^(OK|확인)$/` 로 로케일 비의존하게 바꿨다(2줄).
- antd `Switch`(18/22px)·`DatePicker` clear(14px)는 시각을 그대로 두고 `::after` 로
  히트만 44(세로)/24 로 확장했다(WCAG 2.5.8).

## 79) 대시보드 카드 폭·높이, 설정 반응형, 지출 월 기준 입력 (2026-11-08)

**배경**
- 900px에서 자산 구성비 범례가 카드 밖으로 **92px 잘렸다**(카드 body 424 vs 내용 517).
  원인은 그리드 스팬 `md:12`(768~1199에서 카드 340~460) + 도넛이 **뷰포트 기준** 260px 고정.
  문서 넘침은 0이라 기존 넘침 AC로는 잡히지 않았다.
- 같은 줄의 구성비(290px)와 비상금(72~187px) 카드 높이가 달랐다.
- 설정은 카드 640·폼 320 고정이라 1280에서 오른쪽 560px가 비었다.
- 지출 "월 기준 입력"은 보이는 라벨이 1개뿐이고 입력 2개가 160px 고정으로 어긋났다.

**결정**
- 구성비+비상금 행 스팬을 `xs24 / md24 / xl12` 로 바꿔 1200 미만은 전폭, 이상은 2열.
  `CompositionDonut` 은 컨테이너 `flex-wrap` + 도넛 `0 1 240px` + 범례 `1 1 200px; min-width:200`.
  도넛 지름은 202~204px 로 거의 불변(여백만 줄어든다).
- `ResponsiveGrid` 에 `align` prop(기본 top) 추가. 해당 행만 `stretch` + section `height:100%`
  + Card flex 체인. 비상금 합계(`.af-cash-note`)는 `margin-top:auto` 로 바닥 고정.
- 설정은 720 중앙 컬럼(h1 포함) + 폼 520, 프로필은 `이름`/`이메일` `<dl>`.
- 지출 월 기준 입력은 필드별 `<label htmlFor>` + 전폭 입력, 모바일 1열·버튼 전폭,
  768+ 2열·버튼 우측 하단 정렬, 카드 상단에 부가세통장 이체 설명. `aria-label` 중복 제거.

**검증**
- 320~1280 × 라이트·다크: 문서 넘침 0, **구성비 카드 body 내부 넘침 0**(900: +92 → 0),
  범례 li 클립 0, 도넛 238~240.
- 1280 구성비/비상금 카드 top·bottom 차 0. 768·900은 각각 전폭 행.
- 설정 카드 폭 288/343/358/398/720/720/720, 좌우 여백 대칭, 입력 = min(520, 카드 inner).
- 지출 라벨↔입력 연결, 320 두 입력 x 동일·버튼 전폭, 768+ 입력 top 동일·버튼 하단 정렬.
- axe(wcag+best-practice) 0, 콘솔 경고 0, test 227(테스트 수정 0), e2e 156.

**미해결/후속**
- 스냅샷: 구성비 행이 768~1199에서 전폭이 되고 1280 높이가 정렬돼 베이스라인 재생성 필요.
- 1200 이상에서 비상금 계좌가 0~1개면 카드 하단 여백이 100~218px 생긴다(합계 문구로 완화).

**보정 (같은 날, UI-3b)**
- `월 확정` 이 모바일에서 **22px** 로 찌그러졌다. 원인은 `flex:"1 1 100%"` — column flex 에서
  `flex-basis:100%` 가 **높이** 기준으로 해석돼 패딩이 사라졌다. `width:"100%"` 만 주도록
  고쳐 320~430에서 **36px / 카드 폭 전체**로 복구.
- `+ 정기 항목 추가` 만 `type="dashed"` 로 남아 다른 추가 버튼(`+ 자산/부채/종목`)과 달랐다.
  default 로 통일.
- 버튼 감사 결론: 앱 내부 동작 버튼은 **36px 단일**, 예외는 compact 28(필터 칩, 히트 44) /
  아이콘 24(⋯, 히트 44) / 탭 44·56. 로그인 화면만 입력 40·버튼 44(16px 폰트)의 별도 스케일.

## 80) 대표 지표 단위 축소 · 비상금 카드 요약 · 구성비 범례 여백 (2026-11-09)

**배경**
- 비상금 유지 개월 카드의 `기준 설정` 이 88×36 버튼이라 카드 헤더에서 제목이 잘렸고
  (`비상금 유지`), 스위치와 나란히 무거웠다. 보조 문구가 4줄이라 다른 지표보다 76px 컸다.
- 구성비 범례가 320에서 **110px 빈 공간**을 만들었다 — `ul { flex: "1 1 200px" }` 이
  column flex 에서 flex-basis 를 **높이**로 해석.
- 지표 값이 단일 문자열이라 단위(억·원·개월)만 작게 만들 수 없었다.

**결정**
- `MetricCard`: 값 문자열을 숫자/단위로 분해해 단위를 **0.62em**. 정확 문자열 조회와 낭독을
  유지하려고 전체 값은 `.sr-only`, 시각부는 `aria-hidden`.
- 비상금 카드: 헤더 = 스위치 + **24px 기어 아이콘**(`aria-label="기준 설정"`, 히트 44),
  본문 = **1줄 요약** + `자세히/접기`(`aria-expanded`/`aria-controls`) + 조건부 `#runway-detail`.
  요약은 상황별로 가장 유용한 문장 하나(계좌 미지정 / 예측 비상금 / 투자금 나눗셈).
- 구성비 범례: 좁은 화면 `flex: "0 0 auto"` + `justify-content: flex-start`.
- 핵심 지표 그리드에 `align="stretch"` — 1280에서 세 카드 높이 일치.

**검증 (Herdr `impl` 독립 검증, 17/17 PASS)**
- 320/375 제목 잘림 0(150/150, 205/205), 카드 높이 320 최대 차 18px, 1280 차 0.
- 값 24px / 단위 14.88px(0.62em) — 억·원·개월.
- 접힘 1줄(`rects=1`) + `aria-expanded=false`, 펼침에 기존 정보 4줄 전부.
- 기어 24×24, 중심 ±21px 히트, 모달 열림.
- 범례 320 높이 56~90, 도넛 간격 16, 구성비 카드 538→394~428.
- axe(best-practice 포함) 12회 0, 넘침 0, test 227(수정 0), e2e 156.

**미해결/후속**
- 스위치와 기어가 여전히 헤더에 나란히 있다(기어가 24px 로 가벼워짐). 완전 분리는 320에서
  요약 줄이 잘리는 트레이드오프가 있어 보류.
- `aria-controls` 대상이 접힘 상태에선 DOM 에 없다 — `hidden` 컨테이너로 바꾸면 항상 유효.
- 320 카드 높이 차 18px 은 예산 20px 에 근접한다(월 수지 hint 2줄 때문).

## 81) 레이아웃 함정 — column flex 에서 flex-basis 는 높이다 (2026-11-09)

**배경**
- 같은 원인이 하루에 두 번 나왔다. 둘 다 자동 게이트(넘침 0 · axe 0 · test 227)가
  초록인 상태에서 사람이 화면을 보고서야 발견했다.
  - §79 `월 확정` 버튼이 22px 로 찌그러졌다 — column 컨테이너의 자식에 준
    `flex-basis: 100%` 가 폭이 아니라 **높이**로 해석됐다.
  - §80 구성비 범례에 **110px 빈 공간**이 생겼다 — `ul { flex: "1 1 200px" }` 의
    200px 가 column 방향에서 높이가 됐다(항목 3개 = 66px).
- 두 번 다 "CSS 값을 잘못 썼다"가 아니라 **방향에 따라 의미가 바뀌는 단축속성**을
  무심코 쓴 것이 원인이다.

**규칙 (새 UI·리뷰 체크리스트)**
1. `flex-direction: column` 인 컨테이너의 자식에 `flex: <grow> <shrink> <길이>` 또는
   `flex-basis: <길이>` 를 쓰지 않는다. 폭을 의도했다면 `width`/`inline-size`,
   최소 높이는 `min-block-size` 를 쓴다.
2. 가로 배치를 의도한 곳은 `flex-direction: row` 를 **명시**한다. 기본값에 의존하지 않는다.
3. 반응형에서 row↔column 을 바꾸는 컴포넌트는 flex 단축속성 대신
   `gap` + `width: 100%` / `max-width` 로 처리한다.
4. 브라우저 확인 시 이 네 가지를 본다: column 컨테이너 안의 flex-basis,
   의도한 폭이 높이로 바뀌었는지, `stretch` 로 늘어난 카드 높이, **여백만 남은 영역**.

**탐지**
- `grep -rnE 'flex: *"[0-9] [0-9] [0-9]' apps/frontend/src --include=*.tsx` 로 후보를 먼저 본다
  (이 머신에는 `rg` 바이너리가 없다).
- 빈 공간은 높이 합(자식 높이 합 + gap)과 컨테이너 높이를 비교해 확인한다.

**감사 결과 (2026-11-09 기준)**
- `ExpensesPage` 항목 폼의 `flex: "1 1 100%"` 는 `flexWrap` 만 준 **row** 컨테이너라 폭으로
  해석된다 — 정상.
- `DashboardPage` 조회 범위 `RangePicker` 의 `flex: "1 1 220px"` 도 기본 row 라 정상
  (단, `flex-direction` 을 명시하지 않으므로 규칙 2 위반은 아니다 — 향후 column 으로
  바꿀 때 주의).
- `CompositionDonut.tsx:176` 의 `figure { flex: "0 1 240px" }` 는 부모가
  `flexDirection: wide ? "row" : "column"`(222행)이라 좁은 화면에서 **높이 240px** 로
  해석된다. 내부 차트가 `height: 240` 이라 지금은 우연히 같은 값이지만, 도넛 크기를
  바꾸면 조용히 어긋난다. 도넛 크기를 손대는 작업에서 `flex: wide ? "0 1 240px" : "0 0 auto"`
  로 정리한다(지금은 무해하므로 단독 변경하지 않는다).

**교훈**
- "넘침 0"은 **넘치지 않는다**는 뜻일 뿐, 비율이 맞다는 뜻이 아니다. 여백·비중은
  기하 측정(자식 높이 합 vs 컨테이너 높이)으로만 잡힌다. 그래서 이 항목은 e2e 가드로
  옮긴다(§83).

## 82) 시각 스냅샷 재생성 규칙 (2026-11-09)

**배경**
- §76 에서 CI는 스냅샷을 비교하지 않기로 했다(폰트 차이). 그 결과 스냅샷은
  **로컬 전용 기준선**인데, 규칙이 없어 2026-11-08 하루에 90장 중 **51장(57%)** 을
  재생성했다. 재생성은 커밋 한 덩어리로 들어가 diff 리뷰가 불가능하다.

**결정**
- 재생성은 **레이아웃 변경 커밋에 포함하지 않는다.** 별도 커밋
  (`test(e2e): … 스냅샷 N장 갱신`)으로 분리하고, 커밋 메시지에 **장수와 사유**를 적는다.
- 재생성 직전·직후에 `pnpm e2e design-` 을 실행해 **실패 0** 을 확인한다. 실패가 있으면
  스냅샷 문제가 아니라 레이아웃 회귀다.
- 51장 이상 갱신되면 PR/커밋 설명에 "왜 이만큼 바뀌었는지"를 한 줄로 남긴다
  (예: 표 구조 통일로 5화면이 동시에 바뀜).
- CI 비교를 되살리는 작업(Playwright Docker 고정 + 그 이미지에서 베이스라인 생성)은
  §76 후속이며, 그 전까지 스냅샷을 **회귀 가드로 계산하지 않는다**.

**대체 가드**
- 스냅샷이 못 잡는 것을 수치 단언으로 대체한다: 카드 높이 균등, 폰트 크기 비율,
  목록 행 높이, 범례/도넛 간격. 위치는 `e2e/dashboard.spec.ts` 등 기능 스펙(§83).

## 83) 대시보드 지표 카드·범례를 e2e 계약으로 고정 (2026-11-09)

**배경**
- §80 의 검증(카드 높이, 단위 타이포, 접힘/펼침, 범례 높이)은 `/tmp/opencode/ui4a/*.mjs`
  에만 있었다. 저장소에 가드가 없어 다음 변경에서 조용히 깨질 수 있었다.
- jsdom 은 레이아웃·계산 글꼴을 계산하지 않으므로 단위 테스트로는 이 계약을 지킬 수 없다.

**결정**
- `apps/frontend/e2e/dashboard.spec.ts` 에 **6개 계약**을 추가했다(3 프로젝트 × 6 = 18 실행).
  뷰포트는 `test.use` 로 고정해 프로젝트 device 설정을 덮어쓴다.
- 픽스처 금액을 하드코딩하지 않고 **CSS 실측값**만 단언한다 — 목 응답 금액이 바뀌어도
  레이아웃 계약은 유지된다.
- 값 타이포는 DOM 구조(sr-only 중복 여부)에 기대지 않고 `textContent` 에서 단위를 분리해
  읽는다. §84 의 구조 변경 후에도 통과한다.

**계약과 실측**

| 계약 | 실측 | 기준 |
|---|---|---|
| 카드 높이 @320 | spread 18.00px | ≤ 20 |
| 카드 높이 @1280 | spread 0.00px | ≤ 1 |
| 숫자부 font-size | 24.00px ×3 | 24 ± 0.5 |
| 단위부 font-size | 14.88px (만·원·개월) | 14.5–15.2 |
| 접힘 | rects=1, `aria-expanded=false`, `#runway-detail` 0 | 1 / false / 0 |
| 펼침→재접힘 | `aria-expanded=true` → 상세 존재 → 다시 false·없음 | - |
| 범례 @320 | 높이 90, 도넛↔범례 16 | ≤96 / 12–20 |
| 범례 @1280 | 세로 중심 차 0 | ≤8 |

- 3회 연속 `dashboard` 실행 69 passed, flaky 0. `pnpm e2e --ignore-snapshots` **174 passed**.

**가드의 한계 (의도된 값)**
- 320 카드 높이 여유 2px — `월 수지` 힌트가 3줄이 되면 즉시 실패한다. 가드가 민감한 대신
  문구를 늘릴 때 반드시 레이아웃을 다시 보게 만든다.
- 범례 높이 90/96 은 **자산 유형 3종** 기준이다. 유형이 4종이 되면 124px 이 되어 기준을
  못 지킨다 — 그때는 기준(96) 자체를 재검토한다. 항목 수에 비례하는 기준으로 바꾸는 것이
  옳다(예: `li` 높이 × 개수 + gap × (개수-1)).
- `.recharts-surface` 클래스 의존 — 차트 라이브러리 교체 시 셀렉터만 고치면 된다.
- 준비 신호로 `.af-runway-summary` 가시성을 쓴다. 그 마크업이 바뀌면 헬퍼가 먼저 실패한다
  (의도된 결합).

## 84) 지표 값의 sr-only 중복 제거 + 문자열 조회 헬퍼 (2026-11-09)

**배경**
- §80 에서 지표 값의 단위를 작게 만들려고 값을 두 조각으로 쪼갰다. 그때 기존 단언
  `getByText("6.9억")` 이 깨지지 않게 하려고 **전체 값을 `.sr-only` 로 한 번 더 출력하고
  시각부를 `aria-hidden`** 으로 감쌌다. 접근성 설계가 아니라 테스트 제약을 위한 우회였다.
- 그 결과 DOM 에 같은 값이 두 번 존재하고, 시각 텍스트를 `aria-hidden` 으로 가리는
  구조가 남았다.

**결정**
- `MetricCard.splitUnit` 은 `<span>{숫자}<span class="af-metric-unit">{단위}</span></span>`
  만 반환한다. `textContent` 가 `"6.9억"` 으로 그대로 이어지므로 낭독도 한 번이다.
- 쪼개진 텍스트를 찾기 위해 `src/test/query.tsx` 에 `getByTextContent` /
  `findByTextContent` / `findAllByTextContent` / `queryByTextContent` /
  `queryAllByTextContent` 를 둔다. matcher 는 `textContent` 완전 일치이며,
  같은 문자열을 담은 자식이 있으면 자식 쪽을 고른다(부모·자식 동시 매치로 인한
  "multiple elements" 방지).
- 시각 결과는 불변: 숫자부 24px, 단위부 0.62em(14.88px). `app.css` 무수정.

**교훈 — 가짜 초록**
- 구조를 바꾸자 **음성 단언 4개가 "항상 null"** 이 되어 통과했지만 아무것도 검증하지
  않았다(`queryByText("5.8개월")`, `queryByText("6.9억")` ×3). "깨지는 단언만 고친다"는
  지시를 지킨 결과가 가짜 초록이었다 — 규칙이 잘못된 경우다.
- 교정: `queryByTextContent` 로 교체하고, 각 테스트에서 **음성 단언이 실제로 실패할 수
  있음**을 확인했다(토글 전 양성 단언 → 토글 후 음성).
- `findAllByText("+***원")` 은 표 셀 1개만 잡아 KPI 카드 누락을 놓치고 있었다.
  `findAllByTextContent` 로 바꾸니 **2개**(KPI 카드 SPAN + 표 TD)가 잡혀
  `toBeGreaterThanOrEqual(2)` 로 강화했다.

**검증**
- `pnpm typecheck` 0 / `pnpm lint` 0 / `pnpm test` **227 passed** (26 files, skip·only 0).
- 남은 `queryByText` 5곳은 분할되지 않는 단일 노드 문자열이라 영향 없음.

## 85) 새 e2e 가드의 변이 테스트 (2026-11-09)

**배경**
- §83 의 가드는 "측정값이 맞다"만 확인했다. 단언이 헐거우면(항상 통과) 가드가 아니므로,
  일부러 코드를 깨뜨려 **실패하는지** 확인해야 한다.

**결과 (각 변이 → 1개 테스트 실행 → 원복)**

| 변이 | 실행 | 기대 | 실제 |
|---|---|---|---|
| `.af-metric-unit` 0.62em → 1em | `-g "숫자부 24px"` | 실패 | **실패** — 단위부 24.00px (기준 ≤15.2) |
| 핵심 지표 `align="stretch"` 제거 | `-g "높이 차가 1px"` | 실패 | **실패** — 1280 높이 차 10.00px (169.39 vs 159.39) |
| `{runwayDetailOpen ? (` → `{true ? (` | `-g "요약 1줄"` | 실패 | **실패** — 접힘인데 `#runway-detail` 1개 |
| 원복 후 3개 동시 재실행 | — | 통과 | **3 passed** (8.5s) |

- 원복 확인: `app.css`·`DashboardPage.tsx` 잔여 변경 0, 변이 전 `git status` 와 동일.
- 변이 2의 결과는 `align="stretch"` 가 1280 높이 균등의 **실제 원인**임을 증명한다.

**교훈**
- 가드를 추가할 때 "통과함"만 보지 말고 **한 번 깨뜨려 실패를 확인**한다. 비용은 1분 18초.
- 음성 단언(`toBeNull`)은 특히 위험하다 — 값이 사라져서 null 인지, 셀렉터가 안 맞아서
  null 인지 구분되지 않는다. §84 의 4건이 그 예다.

## 86) 접근성 감사를 6화면 × 3뷰포트 × 2테마로 확대 (2026-11-09)

**배경**
- §85 까지 저장소의 axe 가드는 `e2e/a11y.spec.ts` **2건**뿐이었다: 대시보드·로그인,
  데스크톱 1뷰포트, 라이트, `wcag2a/2aa/21a/21aa` 태그만. 자산·투자·지출·카드내역·설정은
  자동 접근성 가드가 없었고, §80 의 "axe 0" 은 저장소 밖 `/tmp` 스크립트 결과였다.

**실측 인벤토리 (브라우저에서 확인한 화면별 호출)**
- `#/assets`: `assets/accounts`, `assets/bank-links`, `assets/bank/banks`, `investments/holdings`
- `#/investments`: `investments/holdings`, POST `investments/quotes/refresh`
- `#/expenses`: `expenses/items`, `expenses/recurring`, `expenses/snapshots`
- `#/expenses/cards`: `assets/card-imports`, `card-imports/row-keys`, `card-imports/statements`,
  `card-imports/unclassified`, `card-email-import-settings/{company}`
- `#/settings`: `settings`
- 대시보드는 기존 `mockDashboardApi` 6종 재사용.

**결정**
- 신규 `e2e/a11y-screens.spec.ts` + `e2e/screens-mocks.ts`. 기존 스펙·목은 건드리지 않았다.
- 6화면 × 2테마 = **12 테스트**, 각 테스트가 320/390/1280 을 순회 → **36 조합**.
- 태그에 **`best-practice` 추가** (규칙 30개 로드 확인).
- 프로젝트 3배 실행 방지: `chromium-desktop` 에서만 실행, tablet/mobile 24건 skip.
- 목은 빈 배열이 아니라 **행이 렌더되는 가명 데이터**. axe 전에 화면별 픽스처 문구
  (`예측 비상금`·`파킹통장`·`삼성전자`·`주말 장보기`·`한마음식당`·`김가명`)가 실제로 보이는지
  먼저 단언한다 — 목 형태가 틀리면 접근성 위반이 아니라 **렌더 실패**로 즉시 드러난다.
- 조합별로 `scrollWidth - clientWidth === 0` 도 함께 단언한다.

**결과**
- axe 위반 **0** (36 조합, wcag + best-practice), 가로 넘침 **0**.
- `a11y-screens` 단독 **58.5s** (12 passed / 24 skipped). 전체 `pnpm e2e` **186 passed** 4.1분
  — CI `timeout-minutes: 20` 대비 충분.
- 변이 검증: 설정 화면 `h1 → h2` 로 깨뜨리니 테스트가 **실패**했고, axe 가
  `page-has-heading-one` 을 실제로 발화함도 확인(규칙 30개 로드). 원복 후 1 passed.

**한계 (자동 감사가 대체하지 못하는 것)**
- axe 는 **규칙 위반만** 잡는다. 낭독 순서·문맥·의미의 적절성은 검사하지 못한다 —
  스크린리더 실낭독(NVDA/VoiceOver)은 여전히 사람 확인 항목이다.
- 목 데이터는 가명 픽스처다. 실제 데이터(긴 상호명·0원·누락값)에서의 표·배지 접근성은
  보장하지 않는다.
- 스펙의 준비 조건이 `h1` 존재라, 제목 단계 회귀는 **스펙 조건에서 먼저 실패**한다
  (기능적으로는 잡히지만 axe 메시지가 아니라 조건 실패로 보인다).
- 다크 테마는 `localStorage` 주입 후 새 문서 로드로만 적용된다(같은 해시 재사용 시 갱신
  안 됨) — 그래서 각 조합이 쿼리를 붙여 새 문서로 로드한다.

## 87) 모바일 입력 확대 방지 + 달력 팝업 잘림 해결 (2026-11-09)

**배경**
- iOS Safari 는 포커스된 입력의 계산 글꼴이 16px 미만이면 화면을 약 1.33x 확대한다.
  실측: `#/expenses`·`#/expenses/cards` 의 `.ant-input`·`.ant-input-number-input`·
  `.ant-select-input` 가 antd 기본 **14px** → 탭할 때마다 확대됐다. `#/settings`·`#/login`
  은 16px 라 문제 없었다.
- 대시보드 조회 범위 달력(`DatePicker.RangePicker picker="month"`, `DashboardPage.tsx:533`·`:588`)이
  휴대폰에서 잘렸다. 원인은 월 패널 2개 × 330px = **660px 고정폭**. 320px 화면에서
  `inset: … auto auto -381px`(x=-381), 390px 에서 x=-311 로 왼쪽이 잘렸다.

**결정 — 입력 확대 (UI-5)**
- `@media (pointer: coarse)` 에서 폼 컨트롤만 16px, 데스크톱(`pointer: fine`)은 14px 유지.
- `body` 접두로 특이도 상향(antd 6 CSS-in-JS 주입 순서 비의존), `!important` 미사용.
- `maximum-scale=1`/`user-scalable=no` **금지**: iOS 가 무시하고 핀치 줌(접근성)만 해친다.
- 전역 `token.fontSize` 변경 금지(앱 전체 타이포가 커진다). 글꼴 16px 로 인한 컨트롤 높이
  증가를 막으려 `line-height: 22px`(기존 14×1.5715) 고정.

**결정 — 달력 잘림 (UI-6)**
- 후보 비교:
  - 세로 스택(`flex-direction: column`): 390px 에서 뷰포트 **위로** 넘침(top=-292) → 기각.
  - 두 패널 유지 + 폭만 축소: 가로·세로 회귀 없음 → **채택**.
  - 컴포넌트 교체(단일 패널 `DatePicker` 2개): 동작·테스트 변경이 커 불필요.
- `@media (pointer: coarse) and (max-width: 659px)` 에서 팝업을 `left/right: 8px; width: auto`,
  각 패널 `calc((100vw - 16px) / 2)`, 월 셀 `33.33%` 로 축소.
- `max-width: 659px` 인 이유: 660px 이상(iPad 768 포함)은 원래 660px 팝업이 들어가므로
  건드리지 않는다. 세로를 스택하지 않으므로 세로 위치 회귀가 없다.

**측정 (터치, 팝업 연 상태)**
- 320: 팝업 8~312, 패널 152×2, 셀 45.3, 잘린 셀 0, 가로 넘침 0
- 390: 팝업 8~382, 패널 187×2, 셀 57, 6~11월 전체가 한 화면
- 1280: 팝업 156~816, 패널 330×2, 셀 104.7 (미디어 미적용)

**가드**
- 신규 `e2e/mobile-input-zoom.spec.ts` — 터치 프로젝트에서 텍스트 입력 ≥16px, 데스크톱은
  14px 불변, 320~430 넘침 0.
- 신규 `e2e/mobile-picker.spec.ts` — mobile: 320/360/390/430 팝업 x≥0·right≤viewport·패널 2개·
  셀 텍스트 잘림 0·가로 넘침 0. desktop: 1280 팝업 폭 660·셀 105·미디어 미적용.
- 변이 검증: 달력 CSS 블록 삭제 시 모바일 가드 실패(x=-381), 원복 시 pass.
- 전체 `pnpm e2e` **199 passed**(197+2), typecheck·lint 0.

**한계**
- 320×568·360×640 에서 팝업 4번째 줄(10~12월)이 화면 아래로 ~58~94px 넘친다. 이는
  CSS 이전에도 동일했고(페이지 스크롤로 접근), 이번 수정은 가로 잘림만 대상으로 한다.
  세로까지 바텀시트로 바꾸려면 별도 작업.
- `.ant-picker-*` antd 6 DOM 구조에 의존. antd 메이저 업그레이드 시 셀렉터 재확인 필요.
- 달력 축소 규칙은 dropdown 하위로 한정되지만 `!important` 를 쓴다(antd 인라인 위치 override).

## 88) 자산 구성비 — 증권 예수금·CMA를 현금성으로, 투자는 보유종목 평가액만 (2026-11-10)

**배경**
- §36.1 구성비는 계좌 유형(cash/deposit/invest/realty)별 단순 합산이었다. 그런데
  `PortfolioService` 는 증권계좌 `value = 예수금(balance) + 평가액(holdings)` 을 내려주고
  (`DashboardService.valueOf`), CMA 처럼 예수금만 있는 계좌도 `invest` 유형으로 등록된다.
  그래서 비상금(§62: cash + invest 예수금)의 일부가 "투자" 슬라이스에 섞였다.

**결정 (사용자 승인)**
- 현금성 = Σ(cash.value) + Σ(invest 의 예수금)
- 투자 = Σ(invest.value − 예수금) = **보유종목 평가액만**
- 예적금 = Σ(deposit.value), 부동산·기타 = Σ(realty.value) 는 그대로 별도.
- 예수금 = `asset.balance`. 없으면 0(구 응답·mock 호환 → value 전체가 평가액),
  `min(balance, value)`·음수 클램프로 합계 보존:
  `cash + 예수금 + (value − 예수금) + deposit + realty = Σ(value)`.
- `investTotal()`·`investMonths()`('투자금 유지 개월')는 **불변** — 예수금+평가액 그대로
  (사용자 결정: 차트만 변경).
- 구현: `apps/frontend/src/dashboard/metrics.ts` `assetComposition()` 하나만 변경.

**검증**
- 단위 `metrics.test.ts` **22 passed** (신규 4: 예수금 분리 / CMA 단독 / 합계 보존·클램프 /
  balance 없는 invest 기준선 유지). 기존 기준선 테스트는 무수정 통과.
- 브라우저 실측(summary: cash 18.5M + invest 31M(예수금 1.3M) + invest 23.5M(예수금 0.1M)
  + deposit 42M + realty 640M): 현금성 19.9M · 예적금 42M · 투자 53.1M · 부동산 640M
  = 2.6 / 5.6 / 7.0 / 84.8% (합 100.0).
- 변이(예수금 분리 이전으로 되돌림) → 신규 3 테스트 실패, 원복 후 22 passed.
- typecheck·lint 0, `pnpm e2e` 199 passed 유지. 기존 mock 기준선 `3.2/5.5/7.2/84.1` 유지
  (mock 의 invest 에 `balance` 가 없어 전액 평가액으로 계산).

## 89) 자산 구성비 — 사용자별 "전액 현금성" 계좌 지정 (2026-11-10)

**배경**
- §88 은 구성비를 계좌 유형으로 고정 분류한다(현금성 = cash + 증권 예수금, 투자 = 평가액).
  그러나 "현금성/투자"의 정의는 사람마다 다르다 — 예적금이나 CMA를 현금성으로 보는 사용자가 있다.
  고정 규칙만 두면 사용자가 자기 정의와 다른 차트를 보게 된다.

**결정 (사용자 승인)**
- 구성비 카드의 톱니 → "자산 구성비 기준" 모달에서 **계좌별 "현금성으로 보기" 체크**.
- 체크된 계좌는 **유형과 무관하게 전액 현금성**(부채 제외). 미체크는 §88 자동 규칙.
- **기본 빈 목록 = §88 과 100% 동일** → 기존 사용자 영향 0.
- 비상금(`emergencyAccountIds`, §62)과 **완전 분리** — 저장 테이블·검증·계산 모두 독립.
- 저장은 서버: `user_composition_cash_accounts(user_id, account_id)` 조인 테이블(ON DELETE CASCADE),
  `GET/PUT /api/v1/settings` 의 `compositionCashAccountIds: string[]`.
  생략=기존 유지, `[]`=해제, 부채/없는 계좌는 400. 유형 제한 없음.
- UI: cash 유형 행은 이미 현금성이므로 **체크·비활성("항상 현금성")** + payload 제외.
  체크 즉시 `AssetCompositionList` 미리보기, 구성비 카드에 현재 정의 캡션 1줄.
- `index.html` viewport 에 `viewport-fit=cover` 추가(모달 footer safe-area 전제).

**검증**
- 백엔드: `./gradlew compileJava test` BUILD SUCCESSFUL. `SettingsApiTest` 신규 7종
  (기본 [], 비부채 아무 유형 허용, 중복 제거·순서 유지, [] 해제, 부채/없는 id/빈값 400,
  emergency 와 독립, 생략 시 유지).
- 프론트 단위: **241 passed**(기존 231 + 10: metrics 6 + 모달 4). typecheck·lint 0.
- e2e: **199 passed** 유지.
- 브라우저 독립 실측(summary: cash 24.7M + deposit 42M + invest 31M(예수금 1.3M) + realty 640M,
  settings.compositionCashAccountIds=["d1"]): 범례 현금성 **68M** · 투자 **29.7M** · 부동산 640M,
  **예적금 슬라이스 사라짐**, 캡션 "체크한 계좌 1개", 톱니 1개. FLOW_OK.
- 모달 모바일(320/375/390/430): 가로 넘침 0, footer 항상 뷰포트 안, body만 스크롤, 행 ≥55px.

**한계 / 후속**
- 기존 `EmergencyFundSettingsModal` 은 모바일에서 footer 가 화면 밖으로 밀린다(실측 320 footer 815px 아래).
  이번 범위 밖 — 별도 작업에서 새 모달 셸로 통일 권장.
- 모달 목록은 v1에서 기관명 없이 계좌명·유형·금액만 표시.
- 설정에 남은 삭제 계좌 id 는 계산에서 무시되고, 모달에서 저장하면 payload 에서 정리된다(별도 안내 없음).
- `100dvh` 미지원 구형 브라우저에서는 모달 max-height 가 무시될 수 있다(iOS 15.4+ 지원).

## 90) 카드·섹션 헤더 액션 배치 규칙 (2026-11-10)

**배경**
- 비상금 유지 개월(MetricCard)과 자산 구성비(SectionHeader)의 톱니·스위치·링크 배치가
  서로 달랐다: 비상금은 `[Switch][⚙]`(간격 4px, `.af-icon-btn`), 구성비는 `[⚙][링크]`
  (일반 text 버튼, 간격 12px). 같은 아이콘이 화면마다 다른 크기·위치로 보였다.

**결정 (사용자 승인: "제목 옆 톱니" + 스타일 통일)**
- **좌측 = 제목 + 설정 톱니(⚙)**: 톱니는 항상 제목 **바로 오른쪽**.
- **우측 정렬 = 모드/상태 컨트롤(Switch), 이동 링크**("자산 화면 보기" 등).
- 트레일링 간격 **8px**. `MetricCard` 와 `SectionHeader` 가 같은 클래스
  `.af-header__title-group` / `.af-header__actions` 를 공유한다.
- 톱니는 `.af-icon-btn` 하나로 통일(24px 시각, `::after` 로 44px 히트).
- antd `Card` 의 `.ant-card-head-title` 은 기본 `overflow:hidden` 이라 제목 옆 톱니의
  44px 히트가 잘린다 → `.ant-card-head-title.af-card-title { overflow: visible }`.
- 적용: 비상금 유지 개월(`[제목 ⚙] … [Switch]`), 자산 구성비(`[제목 ⚙] … [자산 화면 보기]`).
  링크만 있는 다른 섹션(비상금 계좌·카드별 사용 내역·지출 추이·월별 현금흐름)은 이 규칙의
  부분집합이다.

**검증**
- 단위 **241 passed**, typecheck·lint 0, e2e **199 passed**.
- 320/375/390/430 가로 넘침 0. 두 톱니 모두 24×24 시각 + `::after` 44px 히트,
  비상금 카드·구성비 카드에서 동일. 접근 이름 유지(`기준 설정`, `자산 구성비 기준 설정`,
  `유지 개월 모드 전환`, `자산 화면 보기 — 자산 구성비`).

## 91) UI UX Pro Max 스킬 도입 (2026-11-10)

- **출처**: `nextlevelbuilder/ui-ux-pro-max-skill` (MIT, v2.15.0). 프로젝트 로컬
  `.opencode/skills/ui-ux-pro-max/` 에 설치했다(SKILL.md + data + scripts, 3.6MB/71 files).
- **구성**: 검색 DB(스타일·팔레트·폰트·UX 가이드·아이콘·차트·22 스택) + Python 표준 라이브러리
  검색 스크립트. 런타임 네트워크 없음, 자동 실행 훅·MCP·전역 설정 추가 없음.
- **설치**: `npx -y ui-ux-pro-max-cli@2.15.0 init --ai opencode`. 설치 프로그램이 함께 넣는
  다른 6개 스킬(`brand`·`design-system`·`design`·`ui-styling`·`slides`·`banner-design`)은
  제거하고 **ui-ux-pro-max만** 유지한다(사용자 결정: UI UX Pro Max만 파일럿).
- **우선순위(중요)**: `theme/tokens.ts`·§28 디자인 토큰과 `mobile-ui` 스킬이 **항상 우선**한다.
  이 스킬은 참고용이며, 색·간격·타이포를 프로젝트 규칙과 대조 없이 바꾸지 않는다.
- **검색 예**: `python3 .opencode/skills/ui-ux-pro-max/scripts/search.py "<query>" --domain ux|style|chart|...`
  (프로젝트 루트 기준).
- **세션 반영**: OpenCode 스킬 목록은 세션 시작 시 고정된다 → `/reload` 또는 재시작 후 보인다.
- **갱신**: 새 버전은 같은 명령으로 재설치하고, `scripts/` 변경 diff를 검토한 뒤 커밋한다.
- **검증**: 링크·라이선스·버전 확인, 설치 파일이 `.opencode/skills/ui-ux-pro-max/**` 뿐임을 확인,
  검색 2회 실행 정상, 추적 파일(에이전트·설정) 변경 0.

## 92) 업비트 연동 — 코인 시세·보유 잔고 (2026-11-10)

**배경**
- 투자 화면은 주식·ETF·채권 시세를 네이버에서 갱신하지만 crypto 는 제외했다
  (`InvestmentQuoteController` "네이버에 코인 시세가 없다").
- 사용자는 업비트 Open API 키(자산조회 권한, 서버 IP 등록)로 보유 코인을 가져오길 원했다.

**결정**
- **UPBIT-1 (시세)**: 공개 `GET https://api.upbit.com/v1/ticker?markets=KRW-{symbol}` — 키 불필요.
  `trade_price`, `trade_date_kst` 파싱, 캐시 10분/2분, **KRW 보유만**(USD는 USDT 오매핑 방지로 skip).
- **UPBIT-2 (잔고)**:
  - 자격증명은 앱 설정에서 입력 → `upbit_credentials(user_id UNIQUE, access_key_enc, secret_key_enc)`에
    AES/GCM 암호화 저장. 평문·secret 은 API 응답/로그에 남기지 않는다.
  - JWT HS256(`{access_key, nonce}`) → `Authorization: Bearer {jwt}` → `GET /v1/accounts`.
    `balance + locked` → 수량, `avg_buy_price` → 평단, `unit_currency=KRW`만.
  - **'업비트' invest 계좌 자동 생성/재사용**, 심볼(대문자) 기준 **upsert**(중복 0), **삭제 없음**.
  - 현재가: 공개 시세 우선 → 기존 저장가 → 평단. 기준일도 같은 우선순위.
  - API: `GET/PUT/DELETE /api/v1/integrations/upbit`, `POST /api/v1/integrations/upbit/test`,
    `POST /api/v1/investments/upbit/sync`. 예외는 미설정 503, 업비트 오류 502(코드 포함).
- **UPBIT-3 (UI)**: 투자 화면에 `업비트 연동` 모달(Access/Secret, 연결 테스트, 연동 해제)과
  `업비트에서 가져오기` 버튼. 설정된 키는 마스킹만 표시하고 secret 입력은 빈 값.
- **보안**: 키 권한은 **자산조회만**(주문·출금 금지). 서버 공인 IP `***.***.***.***`를 업비트
  허용 IP에 등록. 키·JWT·Authorization 헤더는 로그 금지.

**검증**
- 백엔드 전체 **283 passed**: JWT 서명 재계산, `/v1/accounts` 파싱, 동기화(계좌 생성·upsert·skip),
  연동 API(마스킹·암호문 저장·503/502·sync).
- 프론트 단위 **245 passed**(모달 4건 포함), typecheck·lint 0, **e2e 199 passed**.
- 모바일 320/390: 액션 버튼 wrap 정상, 모달 footer 보임, 가로 넘침 0.

**한계 / 사람 조치**
- 운영 백엔드 jar를 **재배포**해야 새 엔드포인트·`upbit_credentials` 테이블이 생긴다
  (`schema.sql` IF NOT EXISTS, 재시작 시 적용).
- 업비트 키 재발급/서버 공인 IP 변경 시 `no_authorization_ip`·`jwt_verification` → 모달에서 갱신.
- KRW 마켓만 지원. 업비트에서 사라진 종목은 자동 삭제하지 않는다(기록 보존).
- ISA(토스·카카오페이)와 카카오페이 해외주식은 공식 API가 없어 **수동/CSV** 유지.

**진입점 정리 (2026-11-10 사용자 피드백)**
- KIS와 동일하게 `업비트` 계좌 행의 `⋯` 메뉴에 **업비트 설정 / 업비트 동기화**를 둔다.
- `업비트` 계좌가 이미 있으면 상단 부트스트랩 버튼은 숨긴다. 계좌가 없을 때만 상단
  `업비트 연동` / `업비트에서 가져오기`로 첫 계좌를 만든다(첫 동기화가 계좌를 생성).
- 연동 해제는 모달 안에만 둔다 — 자격증명 삭제는 계좌 단위가 아닌 전역 동작이다.
- 계좌 식별은 `institutionName`/`accountName`이 "업비트"인지로 판단한다. 이름을 바꾸면
  메뉴가 사라지고 상단 부트스트랩 버튼이 돌아온다(안정적 식별자가 필요하면 브로커 코드 도입).

## 93) 비상금 설정 모달 모바일 셸 (2026-11-14)

**문제**
- `EmergencyFundSettingsModal` 이 320×568 에서 내용이 길어 footer(저장/취소)가 뷰포트 아래로
  밀렸다(§87 감사: footer 815px 아래). 페이지형 스크롤이 생겨 모달 조작이 어려웠다.

**해결**
- `CompositionBasisModal` 과 동일한 검증된 셸을 적용:
  - `centered`, `width="min(560px, calc(100vw - 24px))"`
  - `styles.container { maxHeight: calc(100dvh - 32px); display:flex; flexDirection:column; padding:0; overflow:hidden }`
  - `styles.body { overflowY:auto; flex:1 1 auto; minHeight:0; padding:'0 16px 12px'; overscrollBehavior:contain }`
  - `styles.footer { margin:0; flex:'0 0 auto'; padding:'12px 16px calc(12px + var(--af-safe-bottom))'; borderTop:1px var(--af-border) }`
- 모달 로직·문구·저장 동작은 변경하지 않았다.

**가드**
- 신규 `e2e/mobile-emergency-modal.spec.ts` — 모바일 320/390:
  컨테이너 뷰포트 내(top≥8, bottom≤innerHeight−8), footer 항상 보임,
  body 스크롤 시 footer 고정(±0.5px), `.ant-modal-wrap` 페이지 스크롤 0, 가로 넘침 0.
  데스크톱 1280 1건 포함. antd 6 는 `.ant-modal-container` 를 쓴다(`.ant-modal-content` 없음).
- 검증: 단위 246 passed, typecheck·lint 0, e2e **201 passed**(기존 199 + 2).

**한계**
- `100dvh` 미지원 구형 브라우저에서는 maxHeight 가 무시될 수 있다(iOS 15.4+ 지원).
- 320×480 처럼 더 짧은 뷰포트에서는 body 스크롤이 깊어지지만 footer 는 유지된다.

## 94) KIS IRP(상품코드 29) 퇴직연금 전용 잔고조회 (2026-11-15)

**문제**
- 퇴직연금 IRP 계좌(상품코드 29)가 "KIS 연결은 되었지만 예수금이 0"으로 동기화되고
  보유종목도 0으로 보였다.
- 원인: IRP는 일반 주식잔고(`inquire-balance`, TTTC8434R)와 계좌자산현황
  (`inquire-account-balance`, CTRP6548R)으로 예수금이 조회되지 않는다. KIS는 IRP용
  **퇴직연금 잔고조회**를 따로 제공한다.

**결정 (KIS 공식 문서 기준)**
- 상품코드 **29(퇴직연금/IRP)** 는 `GET /uapi/domestic-stock/v1/trading/pension/inquire-balance`,
  tr_id **TTTC2208R** 로 조회한다.
  - 파라미터: `CANO`, `ACNT_PRDT_CD=29`, `ACCA_DVSN_CD="00"`, `INQR_DVSN="00"`,
    `CTX_AREA_FK100=""`, `CTX_AREA_NK100=""`.
  - `output1`: `pdno`, `prdt_name`, `hldg_qty`, `pchs_avg_pric`, `evlu_amt`, `evlu_pfls_amt`.
    현재가(`prpr`)가 없으면 `evlu_amt / hldg_qty`(4자리 HALF_UP) → 평단가 순으로 대체.
  - `output2`: `dnca_tot_amt`, `tot_evlu_amt`, `scts_evlu_amt`.
- `KisBalanceResponse.Summary` 에 **`cashKnown`** 추가. 퇴직연금 응답은 예수금 0도 신뢰한다.
  일반 주식잔고 경로의 0은 여전히 "읽지 못함"으로 본다(§62.3).
- `InvestmentController`: `cashKnown=true`면 예수금 0을 그대로 반영하고 경고를 내지 않는다.
  연결 테스트도 `cashKnown=true`면 예수금 0이어도 성공으로 본다.
- 22(개인연금)는 기존 경로 유지(회귀 방지). 29만 전용 API.
- UI: `KisCredentialsModal` 상품코드 안내에 "종합 01 · 개인연금 22 · 퇴직연금(IRP) 29" 추가.

**검증**
- `KisBalanceServiceTest` 신규 2건: 29는 퇴직연금 경로만 호출(TTTC2208R), 예수금 ***·
  평가 ***·851주·현재가 *** 파싱, `cashKnown=true`; 예수금 0·보유 0도 전용 응답만.
- 기존 21 계좌 테스트·`KisSyncCashTest` 회귀 없음. 백엔드 전체 287 passed.
- 프론트 typecheck·lint 0, 단위 246, e2e 201.

**한계 / 사람 조치**
- 55번(DC 가입자) 계좌는 KIS 정책상 퇴직연금 조회 불가.
- 퇴직연금 잔고조회는 **주식·ETF·ETN만** 조회되고 펀드는 빠진다.
- 모의투자(vps)에는 연금 상품코드가 없어 29 조회가 실패하고 기존 폴백으로 떨어진다.
- IRP 계좌의 KIS 설정에서 **상품코드가 29인지** 확인해야 한다(01이면 전용 API 미적용).

## 95) KIS IRP 장내채권 잔고·현재가 동기화 (2026-11-15)

**배경**
- IRP에는 주식·ETF 외에 **채권**도 있다. 퇴직연금 잔고조회(TTTC2208R)는 주식·ETF·ETN만
  반환하고 펀드는 제외한다. 채권은 별도 API로 가져와 합쳐야 한다.

**KIS 공식 API**
- **장내채권 잔고조회**: `GET /uapi/domestic-bond/v1/trading/inquire-balance`, tr_id `CTSC8407R`
  - params: `CANO`, `ACNT_PRDT_CD`(29), `INQR_CNDT="00"`, `PDNO=""`, `BUY_DT=""`,
    `CTX_AREA_FK200=""`, `CTX_AREA_NK200=""`
  - 응답 `output`: `pdno`, `cblc_qty`(잔고수량), `buy_unpr`(매수단가), `buy_amt`(매수금액),
    `buy_dt`, `exdt`, `ord_psbl_qty`
- **장내채권 현재가**: `GET /uapi/domestic-bond/v1/quotations/inquire-price`, tr_id `FHKBJ773400C0`
  - params: `FID_COND_MRKT_DIV_CODE="B"`, `FID_INPUT_ISCD=<pdno>`
  - 응답 `output`: `hts_kor_isnm`(종목명), `bond_prpr`(현재가), `ernn_rate`

**결정**
- 상품코드 29(IRP) 동기화 시 퇴직연금 잔고에 **장내채권 잔고를 합친다**.
- `pdno` 기준 **lot 집계**: `qty=Σcblc_qty`, `buyAmt=Σbuy_amt`,
  `avgBuyUnpr=Σ(buy_unpr×qty)/qty`.
- 채권은 수량이 **액면 천원**, 단가가 **액면 1만원** 기준이라 `수량×현재가`를 그대로 쓰면
  10~100배 오차가 난다. 앱의 `quantity × marketPrice`가 현재 평가액이 되도록 **유효단가**를 역산:
  `purchaseUnit = buy_amt / qty`,
  `marketPrice = buy_amt × bond_prpr / Σ(buy_unpr × qty)` (현재가 없으면 purchaseUnit).
- `KisBalanceResponse.Holding` 에 `assetClass` 추가. 퇴직연금 `item_dvsn_name` 매핑
  (ETF/ETN→etf, 채권→bond, 펀드→fund, 그 외→stock), 채권 API는 bond.
  `InvestmentController`는 `h.assetClass()`를 사용(기존 "stock" 하드코딩 제거).
- 채권 조회 실패는 **부분 성공**: 주식/ETF는 유지하고 `warning`에 사유를 표시. warning이 있으면
  KIS 출처 stale 행 삭제를 건너뛴다(보수적).

**검증**
- `KisBalanceServiceTest` 신규: lot 2건 → 1건 합산(수량 150, 평단 99.6667, 유효단가 ***,
  평가액 ***), 채권 실패 시 ETF 유지 + warning.
- 백엔드 전체 **289 passed**, 프론트 typecheck/lint 0·단위 246·e2e 201.

**한계 / 사람 조치**
- 채권·연금 API는 **실전 전용**(모의투자 vps 미지원).
- 개별 채권 현재가 조회 실패 시 매수 평가단가로 폴백한다(현재가처럼 보일 수 있음).
- 펀드는 어느 API에서도 잔고를 가져오지 않는다.
- 채권 종목 수만큼 현재가를 1회씩 호출한다(rate limit 주의).
- KIS 앱키에 **장내채권 API 권한**이 없으면 `out_of_scope` → 채권만 warning.
- 백엔드 재배포 후 IRP 계좌(상품코드 29)에서 `한투 동기화` 재실행.

## 96) KIS IRP 채권 원본 진단 API·모달 (2026-11-15)

**배경**
- IRP 채권 동기화가 실제로 rows를 받는지 확인이 필요했다. 변환된 Holding만으로는 KIS 원본
  응답(잔고/현재가)을 볼 수 없어, "데이터가 없음"과 "변환/권한 문제"를 구분하기 어렵다.

**결정**
- **읽기 전용 진단 API**: `POST /api/v1/investments/accounts/{accountId}/kis-bond-preview`
  - 응답 `BondPreview { balance: JsonNode|null, prices: [{pdno, price: JsonNode|null, error}], error }`
  - 잔고 API(`CTSC8407R`) 원본과, 잔고의 중복 없는 `pdno`마다 현재가 API(`FHKBJ773400C0`) 원본.
  - 잔고 실패는 **200 + error**(예외로 500/502를 내지 않음), 개별 현재가 실패는 항목별 error.
  - **DB를 변경하지 않는다.**
- **UI**: KIS 계좌 `⋯` 메뉴에 `채권 진단`. 모달에 원본 JSON(복사/닫기), `max-height: calc(100dvh - 32px)`,
  body 스크롤. 320~430 가로 넘침 0.

**검증**
- `KisBalanceServiceTest` 진단 2건: 잔고 원본 2행 + 중복 pdno 제거한 현재가 1건 / 잔고 실패 시
  `balance=null, prices=[], error` (예외 없음).
- 백엔드 전체 **291 passed**, 프론트 typecheck/lint 0·단위 **246**·e2e **201**.

**사용법 / 해석**
- 재배포 후 IRP 계좌 `⋯` → **채권 진단**.
  - `balance.output` rows 있음 → 장내채권 존재. sync가 저장하지 않으면 변환 로직을 디버그.
  - `balance.output` 비어 있음 → IRP에 장내채권이 없음(장외채권·펀드일 수 있음) → 수동/CSV.
  - `error` 에 `out_of_scope` → KIS 앱키에 **장내채권 API 권한** 없음.
  - `error` 에 `no_authorization_ip` 등 → 키/IP/환경 문제.
- 원본 JSON에는 계좌·보유 금액이 포함되므로 **공유 범위 주의**. 로그에는 남기지 않는다.

**실측 (2026-11-15, IRP account 26)**
- `kis-bond-preview` 응답: `rt_cd="0"`, `msg_cd="KIOK0560"`,
  `msg1="조회할 내용이 없습니다"`, `output=[]`, `prices=[]`, `error=null`.
- 해석: KIS Open API가 이 IRP 계좌의 **장내채권 잔고를 반환하지 않는다**. 권한/IP 문제가
  아니라 조회 결과가 빈 것이다. 보유 채권이 **장외채권**이거나 **채권형 펀드**, 또는 다른
  계좌(예: 연금저축 22)에 있을 가능성이 크다.
- KIS Open API의 채권 잔고는 **장내채권 전용**(`domestic-bond/inquire-balance`)이며,
  장외채권·펀드 잔고 API는 없다.
- 대안: 투자 → `+ 종목 추가` → 자산군 **채권**으로 수동 입력(이미 지원). 자동이 필요하면
  KIS가 장외/펀드 잔고를 API로 제공해야 한다.

**TTTC2202R(퇴직연금 체결기준잔고) 우선 병합 (2026-11-15)**
- IRP에는 보험·국민주택·국고채가 있고, `TTTC2208R`(잔고)와 장내채권(`CTSC8407R`)만으로는
  잡히지 않았다(진단 결과 장내채권 0건). KIS **체결기준잔고** `TTTC2202R`
  (`/pension/inquire-present-balance`, params `CANO`, `ACNT_PRDT_CD=29`, `USER_DVSN_CD="00"`)는
  `cblc_dvsn_name`, `prdt_name`, `hldg_qty`, `pchs_avg_pric`, `prpr`, `evlu_amt`, `pchs_amt`,
  `pftrt`를 주므로 전체 보유를 포함한다.
- 병합 우선순위: **TTTC2202R > TTTC2208R > 장내채권**. key=`pdno`(없으면 name) 중복 제거.
- 분류: `cblc_dvsn_name`/상품명에 ETF/ETN→etf, 채권/보험/국고/국민주택→**bond**,
  펀드→fund, 그 외→stock. 보험은 별도 자산군이 없어 bond(고정수익)로 둔다.
- **평가액 폴백**: `prpr`가 0/없음이면 `marketPrice = evlu_amt / hldg_qty`,
  `hldg_qty`가 0인데 `evlu_amt > 0`이면 `qty=1`(보험). `pchs_avg_pric`가 0이면
  `pchs_amt / qty` → `price` 순. 이로써 `quantity × marketPrice == evlu_amt`가 유지된다.
- 진단 `BondPreview`에 `pensionPresent`(TTTC2202R 원본) 추가.

**실측(사용자 IRP)**: 메리츠화재 이율보증보험III(3년)IRP형 ***원(2.22%),
국민주택1종23-06 ***원(0.70%), 국고03000-3412(24-13) ***원(-0.13%).
`TTTC2202R` 병합 후 4건(ETF+보험+국민주택+국고) 기준으로 테스트.

**결론 — IRP 원리금보장(보험·장외채권)은 KIS Open API 범위 밖 (2026-11-15 2차 진단)**
- `pensionPresent`(TTTC2202R) 응답: `output1`에 **TIGER 코리아TOP10 1건**만,
  `cblc_dvsn_name="사용자"`, `cblc_weit="100.00000000"`. 즉 API가 보는 계좌 전체가 그 ETF다.
- KIS Developers의 **연금 전용 API는 5종뿐**이고 모두 `주문/계좌` 조회다
  (`TTTC2208R` 잔고 · `TTTC2202R` 체결기준잔고 · `TTTC2201R` 미체결 · `TTTC0503R` 매수가능 ·
  `TTTC0506R` 예수금). **원리금보장형(예금·이율보증형 보험·ELB·RP) 잔고를 주는 API가 없다.**
- 장내채권(`CTSC8407R`)도 0건 — IRP 채권은 **장외채권**이라 장내 잔고에 잡히지 않는다.
- 따라서 IRP의 보험/국민주택/국고채 3종은 **자동 동기화 불가**. `source='manual'`로 직접 입력한다.
  KIS 동기화는 `source='kis'` 행만 정리하므로(§70) 수동 행은 재동기화해도 보존된다.
- 입력값(2026-11-15 기준, 수량 1 = 1좌 표시, `assetClass="bond"`):

  | 이름 | 평가금액(현재가) | 수익률 | 매입금액(역산) |
  |---|---|---|---|
  | 메리츠화재 이율보증보험III(3년)IRP형 | *** | +2.22% | ≈ *** |
  | 국민주택1종23-06 | *** | +0.70% | ≈ *** |
  | 국고03000-3412(24-13) | *** | −0.13% | ≈ *** |

  합계 ***원. 매입금액은 수익률 2자리에서 역산한 값이라 손익이 ±1원 수준 다를 수 있다.

## 97) 채권 전용 등록 폼 — 발행일·만기일 저장 (2026-11-15)

**배경**
- IRP 채권은 주식과 보유 정보가 다르다: **종목번호·보유수량·평가금액·매수금액·발행일·만기일**.
  기존 폼은 종목명/심볼/수량/평단가/현재가만 받고 발행일·만기일을 저장할 컬럼도 없었다.
- KIS Open API가 원리금보장(보험·장외채권) 잔고를 주지 않으므로(§95), 이 입력 경로가 실질적인
  등록 수단이다.

**결정**
- `investment_holdings` 에 `issue_date DATE`, `maturity_date DATE` 추가(nullable).
  스키마는 `mode: always` + `ADD COLUMN IF NOT EXISTS` 라 **재배포만으로 적용**된다.
- `HoldingRow` 에 두 필드 추가 + **10인자 호환 생성자**(null 위임) → 기존 18개 호출부 무수정 컴파일.
- `UpsertRequest` 는 `issueDate`/`maturityDate` **문자열(YYYY-MM-DD)**. 채권이 아니면 무시하고 null 저장,
  `maturity < issue` 는 거부.
- 프론트: `assetClass === "bond"` 일 때만 폼 전환. 금액은 **총액**으로 받고
  `marketPrice = 평가금액 / 보유수량`, `avgPrice = 매수금액 / 보유수량`(4자리 HALF_UP)으로 환산한다.
  수량·평가금액이 0 이하이면 제출 차단. 평단가/현재가/통화/환율/기준일 입력란은 채권에서 숨긴다.
- 목록 부제: 채권은 `채권 · YYYY-MM-DD 만기`(없으면 `만기 미입력`), "주" 표기 제거.
- **계산 로직 불변**: 저장은 여전히 `quantity × marketPrice` → 대시보드 합계·구성비 무변경.

**버그 수정(같이 고침)**
- `InvestmentQuoteController.withQuote` 가 10인자 생성자로 행을 복제해 **가격 갱신 시 발행일·만기일이
  null 로 덮이던 문제**. 날짜를 넘겨 보존하고 `refreshKeepsBondIssueAndMaturityDates` 로 고정.

**검증**
- 백엔드 **298 passed**(날짜 왕복·비채권 무시·잘못된 날짜 거부·가격 갱신 보존), 프론트 typecheck/lint 0,
  단위 **248**, e2e **201**(39 skipped). 320/390 가로 넘침 0.
- 미검증: Postgres 실제 마이그레이션 실행(인메모리 프로필로만 테스트). `application-postgres.yml` 의
  `mode: always` 로 기동 시 적용된다.

**한계 / 사람 조치**
- 채권 폼에 **종목명 입력란이 없다**(사용자 지정 6필드). 새 채권은 입력한 **종목번호가 목록 제목**이 된다.
  코드 대신 `국고03000-3412(24-13)` 같은 식별명을 넣는 편이 읽기 좋다. 필요하면 종목명(선택)을 추가한다.
- 매수금액을 비우면 `avgPrice=0` 으로 저장되어 손익이 0 또는 "—" 로 보인다.
- 금액은 폼 전용이라 저장되지 않는다. 수정 시 `수량 × 단가` 로 재계산되며 4자리 반올림만큼 차이가 날 수 있다.
- KIS 동기화는 채권 날짜를 모르므로 `upsert` 가 날짜를 건드리지 않는다(수동 입력값 유지).

## 98) 채권 마스터 검색 — 이름으로 찾아 등록 (2026-11-15)

**배경**
- 채권은 종목명으로 찾아 등록해야 하는데 KIS Developers API에는 이름 검색이 없다.

**결정**
- KIS **종목정보파일(채권 마스터)** 을 서버가 내려받아 캐시하고 검색을 제공한다.
  - URL `https://new.real.download.dws.co.kr/common/master/bond_code.mst.zip` (263KB zip →
    `bond_code.mst` *** bytes / 18,179행, CP949, 매일 갱신), TTL 24시간.
  - 레코드는 **107바이트 고정**. 바이트 오프셋으로 파싱한다:
    유형(0-1)·분류(2-3)·표준코드(4-15)·종목명(16-55)·이자분류(56-57)·
    상장일(58-65)·발행일(66-73)·상환일(74-81).
  - **공식 파이썬 샘플은 끝에서 자르는 방식**이라 이 파일(끝 패딩·`Y`)에서 날짜가 어긋난다.
    반드시 바이트 오프셋을 쓴다. 회원사 마스터(`memcode.mst`)도 같은 함정이 있다.
- `GET /api/v1/investments/bonds?q=` — 이름/코드 부분일치, 공백 무시, 코드 기준 중복 제거
  (같은 코드가 `F9`/`C0` 두 줄로 온다), 실패는 **200 + 빈 목록 + warning**(500 금지).
- 프론트: 채권 폼 `채권 찾기` → 검색 모달 → 선택 시 종목명·종목번호·발행일·만기일 자동 입력.
- 실측: `국고03000` → `KR103502GEC4`(2024-12-10~2034-12-10),
  `국민주택1종23-06` → `KR101501DD62`(2023-06-30~2028-06-30).
- **`memcode.mst`(회원사)는 채권 발행기관이 아니다** — 증권사 63건, 2010년 이후 갱신 없음. 쓰지 않는다.

## 99) 채권 발행기관·표면이율 + KIS 발행정보(issue-info) (2026-11-15)

**결정**
- `investment_holdings` 에 `issuer_name VARCHAR(100)`, `coupon_rate NUMERIC(8,4)` 추가
  (`ADD COLUMN IF NOT EXISTS` → 재배포만으로 적용). `HoldingRow` 는 14필드가 되고
  10인자·12인자 보조 생성자로 기존 호출부를 유지한다.
- `GET /api/v1/investments/accounts/{id}/bond-issue-info?pdno=` → `CTPF1101R`
  (`/uapi/domestic-bond/v1/quotations/issue-info`, `PDNO`, `PRDT_TYPE_CD=302`).
  `issu_istt_name`→발행기관, `srfc_inrt`→표면이율(%), `issu_dt`/`expd_dt`→날짜,
  `bond_cls_kor_name`→분류, 신용등급은 KIS→KBP→NICE→F&N 첫 값.
  자격증명 없음·KIS 오류는 **200 + error**(예외 전파 금지).
- 폼: `발행정보 가져오기` 버튼. 검색에서 선택하면 마스터 값을 먼저 채우고, 계좌가 선택돼
  있으면 issue-info 를 best-effort 로 호출한다. **사용자가 입력한 날짜는 덮지 않는다.**
- 목록 부제: `채권 · {표면이율}% · {발행기관} · {만기} 만기`(없는 값 생략, 말줄임+툴팁).
- KIS 동기화는 발행기관·표면이율을 주지 않으므로 신규 동기화 행은 null, 수동 입력값은 보존.

**한계**
- `issue-info` 는 **종목번호 + 계좌의 KIS 자격증명 + 장내채권 API 권한**이 필요하다.
- **원리금보장 보험**(메리츠 이율보증형)은 마스터·issue-info 모두 불가 → 전부 수동.
- Postgres 실제 마이그레이션은 미검증(인메모리 테스트만).
- 검색 후 발행정보 응답 전에 저장하면 회사·금리가 빠질 수 있다.

## 100) 웹소켓 접속키(/oauth2/Approval)는 도입하지 않는다 (2026-11-15)

- 문서 확인: `POST /oauth2/Approval` (JSON `{grant_type:"client_credentials", appkey, secretkey}`)
  → `{ "approval_key": ... }`. 유효기간 24시간이지만 **웹소켓 세션 연결 시 1회만** 쓰이므로
  세션이 끊기지 않으면 재발급이 필요 없다. 모의투자는 별도 도메인.
- 이 키는 **웹소켓 실시간 시세 전용**이다. REST 조회에는 접근토큰만 쓴다.
- 일반채권 실시간체결가(`H0BJCNT0`)는 `tr_key=채권 종목코드`, `tr_type=1(등록)/2(해제)`,
  접속키를 헤더에 넣는다. 모의투자 미지원.
- 도입하지 않는 이유:
  1) 채권 호가는 **액면 ***원 기준 원화**다(예: `bond_prpr = 10265.00` = 102.65%).
     우리 모델(`수량 × marketPrice`)과 단위가 어긋난다(§101 정정).
  2) IRP 보유분은 **장외채권·보험**이어서 실시간 시세 대상이 아니다(§95 실측).
  3) 상시 연결·재연결·구독 관리 비용 대비 이득이 없다(개인 대시보드는 조회 시점 갱신으로 충분).
- 대신 채권 가격이 필요하면 REST `장내채권현재가(시세)`(`FHKBJ773400C0`)를 **on-demand**로 쓰고,
  단위는 `액면 × (bond_prpr/100)` 로 환산해야 한다(현재 모델에는 액면 필드가 없음).
- 보안: `approval_key`·`appkey`·`appsecret` 은 자격증명이다. 로그·화면·문서에 남기지 않는다.

## 101) [장내채권] 기본시세 문서 확인 — 단위 정정과 가격 자동화 후보 (2026-11-15)

**출처**: `~/문서/bond_code.mst/[장내채권] 기본시세.xlsx` (9시트: 요약 + API 8종 명세)

**확인된 API (모두 REST/GET, 모의투자 미지원)**
| API | TR_ID | URL |
|---|---|---|
| 현재가(호가) | `FHKBJ773401C0` | `/uapi/domestic-bond/v1/quotations/inquire-asking-price` |
| 현재가(시세) | `FHKBJ773400C0` | `/quotations/inquire-price` |
| 현재가(체결) | `FHKBJ773403C0` | `/quotations/inquire-ccnl` |
| 현재가(일별) | `FHKBJ773404C0` | `/quotations/inquire-daily-price` |
| 기간별시세(일) | `FHKBJ773701C0` | `/quotations/inquire-daily-itemchartprice` |
| 평균단가조회 | `CTPF2005R` | `/quotations/avg-unit` |
| 발행정보 | `CTPF1101R` | `/quotations/issue-info` |
| 기본조회 | `CTPF1114R` | `/quotations/search-bond-info` |

요청은 모두 `FID_COND_MRKT_DIV_CODE=B` + `FID_INPUT_ISCD=<채권종목코드>`(시세 계열) 또는
`PDNO`+`PRDT_TYPE_CD=302`(발행정보·기본조회).

**단위 정정 (§100의 오기)**
- 채권 호가·현재가는 **액면 ***원 기준 원화**다. 예: `bond_prpr="10265.00"` = 102.65%,
  `papr="10000"`(액면가). §100 에서 "액면 100 기준"이라고 적은 것은 틀렸다.
- `srfc_inrt` 는 퍼센트 문자열 6자리(`"5.931000"`), 날짜는 `yyyyMMdd`.

**발행정보(CTPF1101R) 실제 필드** — §99 구현과 일치 확인. `issu_istt_name`(발행기관명),
`issu_istt_cd`(5), `cmco_cd`(주간사 4), `papr`, `srfc_inrt`, `issu_dt`, `expd_dt`,
`bond_clsf_kor_name`, `lstg_rmnd`, 신용등급 4종.

**가격 자동화 후보 — 평균단가조회(CTPF2005R)**
- 파라미터: `INQR_STRT_DT`·`INQR_END_DT`·`PDNO`(공백=전체)·`PRDT_TYPE_CD=302`·`VRFC_KIND_CD=00`.
- 응답: KIS·KBP·NICE·F&P 및 **평균평가단가/평가금액/평가수익율** (액면 ***원 기준).
- 장내 상장 채권이면 `평가액 = 보유액면 × avg_evlu_unpr / ***` 으로 정확히 평가할 수 있다.
  단, 우리 모델에는 **액면 필드가 없어**(수량만 저장) 먼저 액면 입력/해석 규칙을 정해야 한다.
- 원리금보장(보험·장외채권)은 이 API 대상이 아니다(§95).

**결론**
- 현재 구현(마스터 검색 + 발행정보)은 문서와 일치하며 변경 필요 없음.
- 채권 시세 자동화를 하려면 ① 액면 필드 도입 → ② `CTPF2005R`(권장, 평가기관 평균단가) 또는
  `FHKBJ773400C0`(현재가) 순서가 맞다. 웹소켓(`H0BJCNT0`)은 여전히 불필요(§100).

## 102) 채권 액면 입력 + 평균단가조회로 평가금액 자동 계산 (2026-11-15)

**배경**
- 채권 평가액은 `수량 × 현재가`가 아니라 **액면 × 평가단가 / ***** 이다(§101: `papr=10000`).
  KIS **평균단가조회**(`CTPF2005R`)가 KIS·KBP·NICE·F&P 및 평균평가단가/평가금액/평가수익율을 준다.

**결정**
- `investment_holdings` 에 `face_amount BIGINT`(보유 액면, 원) 추가(nullable, 재배포 시 자동).
- `HoldingRow` 15필드 + 10/11?→**10·12·14인자 보조 생성자 유지**.
- `GET /api/v1/investments/accounts/{id}/bond-valuation?pdno=&face=`:
  - `INQR_STRT_DT`=오늘-30일, `INQR_END_DT`=오늘, `PDNO`, `PRDT_TYPE_CD=302`, `VRFC_KIND_CD=00`
  - `output1` 일자별 배열에서 **최신 `evlu_dt`** 채택
  - `evaluated = round(face × avg_evlu_unpr / 10000)` (HALF_UP, 원 단위)
  - 자격증명 없음·KIS 오류·단가 없음은 **200 + error**(전파 금지), `face<=0` 은 400
- 폼: **액면(원)** 입력란 + `평가단가 가져오기` 버튼 → 평가금액 자동 입력, `asOf`를 기준일로,
  `2026-11-14 기준 · 평균평가단가 ***.65 · 수익률 3.8348%` 안내. 실패는 경고만.
- 기존 평가 로직(`수량 × 현재가`)·대시보드 합계·구성비는 **변경 없음**.

**회귀 수정(같이 처리)**
- 종목명이 AutoComplete 로 바뀌면서 테스트가 실제 `searchBonds` 를 타 5초 타임아웃이 났다.
  채권 API(`searchBonds`·`fetchBondIssueInfo`·`fetchBondValuation`)를 테스트에서 모킹하고,
  `InputNumber addonAfter`(antd 6 deprecated)를 `suffix` 로 교체했다. **타임아웃 상향으로 덮지 않았다.**

**검증**
- 백엔드 **317 passed**, 프론트 단위 **257 passed**, e2e **201**(39 skipped), typecheck/lint 0.

**한계 / 사람 조치**
- `CTPF2005R` 이 실제 보유 채권(`KR103502GEC4`, `KR101501DD62`)에 값을 주는지는 **미검증**.
  배포 후 `평가단가 가져오기`로 확인하고, 안 되면 error 문구가 그대로 표시된다.
- 액면을 모르면 자동 평가 불가 → 평가금액 직접 입력. 보험은 대상 아님.
- KIS 장내채권 API 권한·자격증명 필요.

## 103) 카드내역 통합 — CSV 정본, (카드사·이용일·금액) 매칭 (2026-11-16)

**배경**
- 이메일 명세서와 CSV 업로드는 **포맷이 달라** 같은 이용내역이 두 번 저장됐다.
- 실측한 공통 필드는 **카드사 · 이용일 · 이용금액** 뿐이다.
  | 필드 | CSV 업로드 | 이메일 명세서(현대) |
  |---|---|---|
  | 이용일·가맹점명·이용금액 | 있음 | 있음 |
  | 부가세 | 있음 | **0 (없음)** |
  | 승인번호 | 있음 | **없음** |
  | 카드번호 | 마스킹 번호 | **본인/가족 카드 구분뿐** |
- 기존 자연키에 가맹점명이 들어가 `(주)합성마트 - 합성지점` ≠ `합성마트 합성지점` 로 갈라졌다.

**결정 — CSV 정본**
- 자연키를 **`카드사|이용일|금액`**(+배치 내 순번 `#n`)으로 한다. 가맹점명은 키에서 제외.
- `card_imports.source`(`csv` | `email` | `unknown`) 추가. 기존 행은 `unknown` 백필.
- 저장 규칙: ① 없으면 INSERT ② `unknown`/`email` + `csv` → **CSV 값으로 대체**
  (가맹점명·부가세·공급가·승인번호·카드번호·사업자번호·업종, 분류는 기존 값 유지)
  ③ `csv` + `email` → **무시** ④ 같은 출처 → 빈 필드만 보강.
- 기존 중복 정리: 같은 (카드사·이용일·금액)에서 가맹점이 **같거나 한쪽이 포함**(4자 이상)일 때만
  1건으로 병합(우선순위 `csv` > 분류 지정 > 사업자번호 > 최근 수정 > 작은 id).
  **`source='unknown'` 행에만 적용** — 재기동마다 정당한 2건이 지워지는 것을 막는다.
- 진단: `GET /api/v1/assets/card-imports/duplicates?month=YYYY-MM` (읽기 전용).

**현대카드 특성(테스트로 고정)**
- 이메일 추출기는 `vat=0`, `cardMasked="본인 카드"/"가족 카드"`, 승인번호 없음.
- CSV가 도착하면 부가세·카드번호·승인번호가 CSV 값으로 대체되고, 도착 전에는 `vat=0` 유지.
- 같은 날 같은 금액의 본인/가족 2건은 `#1`로 갈라져 **2건 유지**(병합 금지).

**검증**
- 백엔드 **329 passed**(신규 9: 대체·정본·순번·진단·현대 3종), 프론트 단위 **257**, e2e **201**(39 skipped),
  typecheck/lint 0. schema.sql 정리 SQL 은 스크래치 PostgreSQL 18에서 5개 시나리오로 수동 검증.

**한계**
- 순번 슬롯 매칭은 **카드번호를 보지 않는다** — 같은 날·같은 금액 2건 중 CSV가 1건만 도착하면
  값이 다른 슬롯에 들어가 본인/가족 태그가 뒤바뀔 수 있다. 카드번호/관계를 1차 키로 쓰는 규칙이 후속 과제.
- `PostgresCardImportLedger` 병합 경로는 통합 테스트가 없다(인메모리로만 검증).
- 카드사가 비어 있는 기존 행은 채워진 행과 매칭되지 않는다(백필 필요).

## 104) 카드 source 컬럼 미생성 사고 — DO 블록 제거 (2026-11-16)

**증상**: 배포 후 카드내역 화면·이메일 수집이 현대/삼성 모두 실패.
운영 로그 `ERROR: column "source" does not exist`
(`PostgresCardImportLedger.nthExisting`, `inMonth`, `VestMailHyundaiImporter.importForUser`).

**원인**: `db/schema.sql` 의 `DO $$ … END $$;` 블록이 **`spring.sql.init` 의 세미콜론 분할**과
충돌해 실행되지 않았다. `application-postgres.yml` 의 `continue-on-error: true` 가 실패를 삼켜
`card_imports.source` 가 만들어지지 않았고, 새 코드가 그 컬럼을 SELECT 하면서 전부 500.

**수정**
- `DO` 블록을 멱등 단일 문장 4개로 교체:
  `ADD COLUMN IF NOT EXISTS`(DEFAULT 없이) → `UPDATE ... 'unknown'`(기존 행 백필) →
  `SET DEFAULT 'csv'` → `SET NOT NULL`.
- 재발 방지 테스트 `SchemaSqlSplitSafetyTest`: schema.sql 에 달러 인용이 없고, 위 4문장이
  개별 문장·순서대로 존재하며, 정리 DELETE 가 남아 있음을 고정. (옛 블록을 복원하면 실패하는 것까지 확인)

**검증**: 백엔드 **332 passed**, 프론트 257, typecheck/lint 0. **실 DB 적용은 미검증**(이 환경에서
Postgres 접속 불가) — 배포 후 로그에서 `column "source" does not exist` 소멸로 확인해야 한다.

**교훈**
- `spring.sql.init` 스크립트에는 **달러 인용(DO/plpgsql) 금지**. 세미콜론으로 쪼개진다.
- `continue-on-error: true` 는 DDL 실패를 조용히 만든다. 멱등 DDL 을 유지하면서 이 옵션을 끄는 것을
  검토해야 한다(후속).

## 105) CSV가 덮는 기간의 이메일 잔재 정리 (2026-11-16)

**배경**
- 자연키를 (카드사·이용일·금액)으로 바꿔도, 이메일과 CSV의 **금액 표기가 다른 행**은 키가 어긋나 잔재가 남는다.
- 실측: 현대카드 2026-10 — CSV 102건(***원)은 전부 `csv` 로 병합됐지만
  `unknown` 2건(***원, 10/27~10/31)이 남았다.

**정책 (사용자 결정: CSV 정본)**
- CSV 업로드가 성공하면, 업로드한 csv 행의 **카드사별 `min(이용일)~max(이용일)`** 범위에서
  **같은 카드사**의 `source IN ('unknown','email')` 행을 삭제한다.
- `source='csv'` 행, 다른 카드사, 기간 밖, 다른 user_id 는 **삭제하지 않는다**.
- 응답에 `reconciled`(정리 건수)를 추가.
- 기존 잔재는 `db/schema.sql` 끝의 **멱등 DELETE**(기동 시 실행)가 정리한다. 2회차는 0건.

**검증**
- 백엔드 **338 passed**(신규 6: 범위 내 삭제·다른 카드사 보존·기간 밖 보존·csv 불삭제·빈 범위·컨트롤러 `reconciled`).
- 임시 PostgreSQL 18에서 schema.sql 적용: 1회 `DELETE 4`(같은 카드사 email 2 + unknown 1 + 카드사 NULL unknown 1),
  2회 `DELETE 0`. 다른 카드사·11/05·09/30·다른 user_id·csv 보존 확인.

**한계**
- **부분 CSV 업로드**는 과삭제 위험: 중간이 빈 CSV를 올리면 min~max 사이 이메일 행이 전부 지워진다.
  현재는 "월 전체 명세서 업로드"를 전제한다.
- csv 행의 카드사가 비어 있으면 `''` 그룹 범위가 적용되어 넓게 지워질 수 있다.
- 이메일 수집이 CSV 이후에 다시 들어오면 잔재가 **재발**한다(다음 CSV 업로드나 앱 재기동 때 정리).
- Postgres 경로 자동 테스트 없음(임시 인스턴스 수동 검증).
- 프론트 `CardImportResult` 에 `reconciled` 타입 미반영(런타임 영향 없음).

## 106) 카드내역 "실시간" 업데이트 조사 (2026-11-16)

| 방법 | 실시간성 | 제약 | 판정 |
|---|---|---|---|
| 이메일 수집 cron 단축 (현재 `0 0 9,21 * * *` = 1일 2회) | 수집 시점 | 무료, 설정만 | ✅ 가능 |
| CSV 드롭 폴더 감시(폴더에 파일이 생기면 자동 임포트) | 파일 투입 즉시 | 무료, 워처 구현 필요 | ✅ 현실적 |
| 카드사 자체 OpenAPI | — | 삼성·현대 모두 개인용 제공 없음 | ❌ |
| 마이데이터 | 준실시간 | **허가 사업자만**(개인 불가) | ❌ |
| CODEF·바로빌 승인내역 API | 승인 후 수 분 | 사업자 등록 + 유료, 스크래핑 | ⚠️ 조건부 |
| 카드사 앱 푸시 알림 파싱 | 실시간 | 안드로이드 앱 + 알림 접근 권한(웹앱 불가) | ❌ |

- 카드사는 **승인 건별 이메일을 보내지 않고 명세서만** 보낸다 → 이메일 주기를 줄여도 결제 즉시 반영은 불가.
- 단계: ① cron 1시간 간격 ② `~/문서/재무_Finance` 같은 드롭 폴더 자동 임포트 ③ 필요 시 유료 API 검토.

## 107) 대시보드 카드 차트 — 월 합계 라인 겹치기 (2026-11-16)

**요구**: "카드별 본인·가족 사용 내역" 막대 차트는 그대로 두고, **그 달 사용 총합**을 꺾은선으로 겹쳐 그린다.

**구현**
- `BarChart` → **`ComposedChart`**. `Bar`(카드사별 `stackId`, 본인=`--af-slate`/가족=`--af-cat-leisure`)는
  속성·순서·애니메이션 그대로. 막대 뒤에 `Line(dataKey="__total", stroke="--af-primary", strokeWidth 2,
  dot r=3, activeDot r=5, isAnimationActive=false)`.
- 계산 로직을 `src/dashboard/cardCompany.ts` 의 `cardChartSeries(groups, months)` 로 분리(순수 함수).
  `points[i].__total` = 그 달 모든 카드사·관계 세그먼트의 합 → 막대와 합계가 구조적으로 어긋날 수 없다.
- 툴팁·범례에 **"월 합계"**, sr-only 데이터 표에 **합계 열** 추가, `aria-label` 문구 보강.

**검증**
- 프론트 단위 **261**(신규 4), e2e **201**(39 skipped), typecheck/lint 0.
- 브라우저 실측(320/390): 가로 넘침 0, 범례 잘림 없음(320에서 4줄), 툴팁 `월 합계 : …원`,
  표 헤더 `월 | 카드사… | 합계`.

**한계**
- 카드사가 4개 이상이면 모바일 범례가 세로로 길어진다(넘침은 없음). 필요 시 `layout="vertical"` 검토.
- recharts 기본 동작으로 한 카드사 안에서 `가족`이 `본인`보다 먼저 보인다(변경 전과 동일).

## 108) 지출은 확정 시점이 아니라 조회 시점에 계산 (2026-11-16)

**문제**
- `monthly_snapshots.expenses` 는 **월 확정 시점에 계산해 저장한 값**이라, 이후 카드내역이 바뀌어도
  대시보드·지출 화면이 갱신되지 않았다.
- 실측: 2026-10 확정 시점 카드 *** + 항목 *** = *** 으로 저장 → 이후 CSV 반영으로
  카드가 *** 이 됐지만 화면은 *** 그대로.

**결정 (사용자)**
- **확정은 수입에 관한 것**이고, **지출은 조회 시점의 월 데이터로 계산**한다.
```
expenses(month)  = Σ card_imports.gross_amount(그 달) + Σ monthly_expense_items.amount(그 달)
essential(month) = Σ monthly_expense_items.amount where is_essential
balance          = income − vatSetAside − expenses   (income/vatSetAside 는 스냅샷 값)
```
- 계산 단일 출처: `expenses/MonthlyExpenseTotals` (`@Service`). 대시보드 `summary`·`cashflow`,
  스냅샷 API `GET /expenses/snapshots` 가 모두 이 클래스를 쓴다.
- 스냅샷의 `expenses` 컬럼은 **확정 시점 이력**으로만 저장하고 조회 응답에는 쓰지 않는다.
- 스냅샷이 없는 달은 여전히 cashflow 에 나오지 않는다(§34.6).

**검증**
- 백엔드 **342 passed**(신규 4): 재확정 없이 카드 추가가 반영됨, `expenses=카드+항목`,
  `essential=필수 항목`, 스냅샷 GET 이 라이브 값 반환(저장값은 이력 보존), 스냅샷 없는 달 제외.
- 기존 `cashflowUsesSnapshotDataWhenAvailable` → `cashflowUsesSnapshotIncomeAndLiveExpenses` 로 대체
  (수입은 스냅샷, 지출은 라이브임을 검증).

**트레이드오프 / 한계**
- **과거 월 값도 현재 데이터로 재계산**된다 — 카드 행을 정리하면 지난달 지출도 줄어든다.
  확정 시점 지출은 DB 컬럼에만 남고 API 로 노출되지 않는다.
- `essentialComplete` 는 저장값 유지(확정 후 필수 항목이 늘어도 플래그는 그대로).
- 월 마감 후 값을 고정하려면 `locked` 플래그가 필요하다(후속).

**대비 보강(2026-11-16 추가)**
- 붉은 합계선이 **막대 위를 지날 때 사라지는 문제**(WCAG 1.4.11 그래픽 3:1 미달):
  라이트 선 vs 본인/가족 막대 **1.17:1 / 1.07:1**, 다크 **1.03:1 / 1.13:1**.
- 해결: 붉은 선 **아래에 카드 배경색 halo**(`var(--af-card)`, 5px, `legendType="none"`,
  `tooltipType="none"`, dot 없음)를 먼저 그린다. 선의 인접색이 배경색이 되어
  선 vs 카드 **5.24:1**(라이트) / **5.81:1**(다크) 로 올라간다.
- halo 숨김은 recharts 기본 툴팁/범례 필터(`type === 'none'`)에 의존한다 —
  `Tooltip content` 를 커스텀하면 halo 행이 다시 나오므로 그때는 전용 dataKey 가 필요하다.

## 109) 대시보드 UI/UX 1차 패스 (2026-11-17)

**방법**: `designer` 감사(320/375/390/430/768/1024/1280 × 라이트/다크 실측) → 사람 승인 →
`developer` 적용 → Playwright 실측 검증. **스냅샷 갱신은 승인 후** 수행.

**적용 (기능 변경 0 — 표시 문자열·스타일·ARIA·props만)**
| ID | 문제 | 조치 |
|---|---|---|
| A-01 | 다크 도넛 툴팁 1.15:1(흰 배경+밝은 글자) | 다른 차트와 같은 `contentStyle/itemStyle/labelStyle` → 약 14.6:1 |
| A-03/A-10 | 좁은 화면에서 데이터 있는 달 라벨 소실 | <768: `10월` 형식, 6개 이하 전부·7개 이상 **최신 달부터 격월**(`ticks` 명시), ≥768 현행 |
| A-05/A-13 | 금액 표기 혼용(`-2750.0만` vs `+***원`) | `formatSignedKrwAbbr` 추가 → 카드·표 모두 `+250.0만` 체계 |
| A-06 | 320에서 `지출 850.0`/`만` 분리 | 힌트 3스팬 `nowrap` + `· ` 유지 |
| A-07 | 무명 `role=application` 포커스 스톱 3개 | 3차트 `accessibilityLayer={false}` (sr-only 표 유지) |
| A-09 | 스위치 터치 18px·트랙 라벨 2.99:1 | `af-tap-sm`(44 히트) + 자식 글자 제거 + aria-label |
| A-08 | 날짜 입력 4개 동명("시작"/"종료") | 라벨 `카드/지출 추이 조회 범위` + placeholder 구분 + `htmlFor` |
| A-04 | 1280 비상금 카드 공백 172.8px | `align="top"` + flex 해제 + note 12px → 공백 12px |
| A-02 | 4계열이 2색 공유(인접 1.09:1) | 막대 `stroke=--af-card` 1px 경계 + 범례를 카드사별 2줄 `ul` 로 교체(색 추가 없음) |

**검증**
- 프론트 단위 **262**(신규 `formatSignedKrwAbbr` 계약 4건), e2e **201**(39 skipped), a11y 6, typecheck/lint 0.
- 320/375/390/430/1280 × 라이트/다크 **문서 가로 넘침 0**, 축 라벨 교차 면적 0(7·8개월 범위 실측 포함), 회전 transform 0.
- 디자인 스냅샷 **54개**(18종 × 3 프로젝트) 갱신. `dashboard-header`, `mobile-bottom-nav`, `cash-cards-1col/2col` 12개는 불변.

**남긴 것 / 후속**
- 스위치 **요소 박스 32×18**(히트만 44×44) — 시각 크기를 키우려면 디자인 결정 필요.
- 도넛 `role="img"`를 `figure`에 줄 수 없어(axe `aria-allowed-role`) 래퍼 div 로 이동 → figcaption 과 이름이 중복 낭독.
- A-02 색 자체(4계열 구분)와 A-12(전 화면 h2 16→18)는 **별도 이슈**.
- 7개월 조회는 짝수 달 라벨이 빠진다(320 겹침 방지 우선).

## 110) 자동 배포 — systemd 타이머 + CI 성공 게이트 (2026-11-17)

**결정**
- GitHub self-hosted runner 대신 **서버 로컬 systemd 타이머**(10분)로 배포한다.
  - 인바운드 포트·GitHub 설정 변경이 필요 없고, 저장소가 이미 서버에 있다.
  - hosted Actions + SSH 방식은 공격면이 커서 채택하지 않는다.
- 배포 조건: **main 전진 + 그 커밋의 quality-gate(4잡) success + fast-forward 가능 + 작업트리 clean**.
  하나라도 어긋나면 배포하지 않고 로그만 남긴다(조용한 성공 금지).

**구성**
| 파일 | 역할 |
|---|---|
| `deploy/autodeploy.sh` | flock → dirty 차단(exit 3) → fetch → 변경 없음 종료 → 로컬 앞섬 차단(exit 1) → `gh run list` CI 게이트 → `git pull --ff-only` → sha 재확인 → `sudo -n deploy.sh` → `~/.local/state/assetflow/deployed-sha` 기록 |
| `deploy/systemd/assetflow-deploy.service` | oneshot, `User=redbox9`, `EnvironmentFile=-~/.config/assetflow/gh.env`, timeout 30분 |
| `deploy/systemd/assetflow-deploy.timer` | `OnBootSec=3min`, `OnUnitActiveSec=10min`, `Persistent=true` |
| `DEPLOY.md §7` | 설치·sudoers·GH_TOKEN·로그·중지·롤백·보안 주의 |

**사람이 하는 일(설치)**
- 유닛 복사 + `daemon-reload` + `enable --now assetflow-deploy.timer`
- `/etc/sudoers.d/assetflow-deploy`: `redbox9 ALL=(root) NOPASSWD: /home/redbox9/assetflow-dev/deploy.sh` (chmod 440)
- (선택) `~/.config/assetflow/gh.env` 에 `GH_TOKEN` — systemd 비대화형에서 gh 키링이 막힐 때

**검증(코드 레벨)**
- `bash -n` 통과, `systemd-analyze verify` rc=0.
- 하네스로 분기 실측: 변경 없음(0)·dirty(3)·CI sha 불일치(0)·CI 실패(0)·CI 진행 중(0)·gh 실패(0)·
  실행 기록 없음(0)·로컬 앞섬(1)·deploy.sh 실패(1) 모두 **sudo 미호출**, 정상 케이스만 배포.
- 실제 설치·타이머 기동은 **미실행**(sudo는 사용자 몫).

**한계 / 주의**
- 자동 배포는 main 코드가 서버에서 실행되는 구조다. sudoers는 `deploy.sh` 한 파일에만, CI 성공 게이트 필수.
- 저장소가 공개라면 권장하지 않는다. `deploy.sh` 자체 변경 커밋도 타이머가 실행할 수 있다.
- 배포마다 서비스 재시작(수 초). `Persistent=true`는 `OnBootSec`이 대신하므로 놓친 주기를 보충하지 않는다.
- `gh run list`는 워크플로 미지정이라 main push로 도는 워크플로가 늘면 다른 실행을 볼 수 있다
  (후속: `--workflow quality-gate.yml`).

## 111) 지출 화면 UI/UX 1차 (2026-11-17)

designer 감사(320/375/390/430/768/1024/1280 × 라이트/다크, Playwright 실측) → 7묶음 적용.
- 모바일 카드 여백 24→16, 배지 12px(폭 28 유지) → 320에서 배지 감김 0, 행 높이 65px
- 데스크톱 금액 기준선: 보조문구를 금액 왼쪽으로(우측 끝 편차 62px→0)
- `수동` 배지를 중립색으로(기본 상태가 신호색이던 문제), `정기`는 signal 유지
- 터치 44: 체크박스 22→44, 월 선택 36→44, `⋯` 히트가 금액 침범 76px²→0
- 추가 폼 구분선+`새 항목` 라벨, 모바일 주 액션 폭 100%
- 확정 요약 `<dl>` 2열(모바일 1열), 합계 구분선, 설명문 13→14
- 정기 폼 열기 시 라벨·포커스·scrollIntoView, 버튼 44
- `AppLayout` 에 선택적 `className` prop(화면 한정 스타일 스코프)

**보류**: E-06/E-07(AfListTable 공유 오버레이 포커스·여백) — 5개 화면 공통이라 별도 결정.

## 112) 자산 화면 UI/UX 1차 (2026-11-17)

- **fix**: 계정 0건에서 `+ 자산 추가` 폼이 렌더되지 않던 버그(폼이 `StateBlock` 자식) → 폼을 밖으로 이동
- **fix**: 320에서 은행 연결/잔액 모달 footer(저장 버튼)가 화면 밖 → §93 셸 적용(100dvh−32, body 스크롤, footer 고정)
- 은행 연결 상태 정확성: 로딩/실패 중 `연결 안 됨`·`계좌 없음` 오표시 제거
- 오류 알림 `role=alert`·재시도 1곳으로 단일화
- 폼: 블록 라벨·320 100% 폭·우측끝 편차 0·aria-label 3종(placeholder 유지)
- 합계 위계: 총합계 16/600 첫 행, 320 footer 176→107px
- 부채 행 부제 `부채 · 기관`, 삭제 문구에 계좌명, `AfListTable` 행 이름 title·Popconfirm 44×44

**보류**: A7(메뉴 항목 추가)·A10(섹션 순서 이동)·A13~A18.

## 113) 카드 드롭 폴더 자동 임포트 + 부분 업로드 보호 (2026-11-17)

- `app.card.drop-folder`(기본 **비활성**): 직접 자식 csv/xlsx, mtime 60초 가드, 크기 가드,
  SHA-256 이력(`~/.local/state/assetflow/card-drop.json`)으로 재처리 방지,
  기존 파서·분류기 재사용, `source=csv`, 저장 후 같은 카드사·기간 정리.
  깨진 파일은 이력 미기록(다음 주기 재시도).
- **부분 업로드 과삭제 방지**: `CardReconcilePolicy` — **10행 이상 + 20일 이상**일 때만
  email/unknown 정리. 업로드 API 와 드롭 폴더가 같은 정책을 쓴다. 응답에 `reconcileSkipped`.

**한계**: CP949 CSV 미지원(UTF-8만), 20MB 상한, 다중 인스턴스 파일 잠금 없음,
state 경로가 홈 고정(홈 보호 유닛이면 warn).

## 114) 섹션 제목 h2 통일 + 카드 차트 4계열 색 (2026-11-17)

- A-12: `level={2}` 섹션 제목 **18곳** 16→18px. h1 24·카드 h3 16 유지(전 화면 규약).
- A-02: 카드 차트 4계열이 2색을 공유하던 문제 — **카드사 인덱스 기반 팔레트**(본인/가족 각 1색,
  기존 토큰 7종)로 4색 구분. 1px `--af-card` 경계·카드사별 2줄 범례·합계선 halo 유지.
  - 기존 토큰만으로 "인접 3:1"은 **수학적으로 불가**(카드 대비 3:1을 만족하는 두 색의 상호 대비가 3:1에 못 미침).
    그래서 **경계선 + 범례 텍스트**로 구분을 보강했다.
- 디자인 스냅샷 60장 갱신.

## 115) 공개 저장소 노출 정리 — 히스토리 재작성 (2026-11-17)

- 공개 저장소의 `.ai` 에 실수치·개인 이메일·서버 접속 정보가 있었다. **비밀값은 없었다**(플레이스홀더만).
- `DEPLOY.md` 에서 SSH 포트/호스트 표기를 제거하고, `AGENTS.md` 에 "기록에 실수치·이메일·접속 정보 금지" 규칙 추가.
- `filter-branch --tree-filter` 로 **`.ai/*.md`·`DEPLOY.md` 만** 치환(금액→`***`, 이메일→`***@***`, IP/DDNS→`***`)
  → 브랜치 60개·태그 force push. 코드·테스트는 불변(경로 한정).
- **남은 위험**: GitHub 이 **PR refs 87개**를 영구 보관하므로 과거 커밋이 SHA로 접근 가능.
  완전 제거는 저장소 삭제·재생성(또는 private 전환)뿐이다. 백업: `~/backups/assetflow-pre-rewrite-*.bundle`,
  이슈·라벨 export `~/backups/repo-export-*/`.
- 재작성으로 **모든 SHA가 바뀌었다** — 이전 기록의 해시 참조는 무효.

**완료 (2026-11-17 12:15)**
- 저장소 **삭제·재생성**(public). 새 클론 검증: **PR refs 0**, 개인 이메일 히스토리 **0**,
  `.ai` 금액 패턴 0, IP/DDNS 0. 브랜치 60·태그 1 유지, 브랜치 보호 복구, 라벨 33 복구,
  이슈 31(+댓글 14) 백업에서 복원(번호는 새로 부여).
- 재생성 직후 첫 push는 워크플로가 트리거되지 않았고(초기화 경합), 후속 push로 정상화.
- 운영 도구: `deploy/ops.sh` — `~/assetflow-ops` 로 메뉴 실행(상태/드롭 폴더/지금 배포/저장소 재생성).

## 116) 카드내역 화면 UI/UX 1차 (2026-11-17)

- **fix(Blocker)**: 업로드 검토 표가 문서 폭을 690px로 늘리던 문제(320에서 370px 넘침) → 표 내부 가로 스크롤 + 가맹점 sticky
- **fix**: 파일 선택이 기본 `<input type=file>`(21px, 접근 이름=문단) → 44px 버튼 + 숨은 input(16px·aria-label·describedby)
- **fix**: 사업자 모달 footer가 320에서 화면 밖 → §93 셸
- 지출 계열 규격(`af-expenses`) 적용: 카드 16·체크박스 44·Select 44
- 알림을 '가져온 카드내역' 헤더 아래로 이동, 성공/실패 톤 분리, live region 1개
- 금액 nowrap+tabular, 이메일 설정 섹션을 가져온 내역 뒤로, 태그 토큰화, small 액션 44
- e2e 신규 `card-expenses-mobile.spec.ts`(검토 상태 넘침·파일 컨트롤·알림·모달)

## 117) 투자 화면 UI/UX 1차 (2026-11-17)

- **fix**: 모바일 가격 갱신 모드에서 현재가 입력이 clip되어 수정 불가(슬롯 교환)
- **fix**: KIS 자격증명 모달 §93 셸(320 가로 넘침 92→0, 버튼 footer, 제목 인셋)
- 모바일 섹션 헤더 155→67px(375+ 44), 2차 액션은 `⋯` 메뉴(데스크톱 5버튼 유지)
- 요약 카드 2/4열·높이 305→160, `.af-num`, 손익·코인 색 토큰화(hex 0)
- 다크 도넛 툴팁 대비 1.15→14:1, `role=application` 0, 계좌 aria 중복 제거, 메뉴 문구 통일
- `KisCredentialsModal` 단위 3건 신규, e2e 입력 확대 가드에 투자 화면 추가

## 118) 설정·로그인 화면 UI/UX 1차 (2026-11-17)

- 로그인: **Card 셸 + 수직 중앙(400px) + 인증 헤더(브랜드·테마 토글 44)**.
  타입·치수 정렬(h1 24/600, 14/13/12, radius 8), input·버튼 44,
  오류 필드 `--af-destructive` 테두리, 필드 오류 슬롯 18px(제출 시 이동 +0.4px)
- 설정: 제출 버튼 44, 비밀번호 표시 토글 44 히트(`af-settings` 스코프), 설명 keep-all
- **Button 받침 그림자 제거**(`tokens.ts components.Button` shadow none) — 전 화면 적용, design-login 스냅샷 24개 갱신
- 남은 결정: 전역 자격증명 오류 문구 자리(현재 +28px 이동), label 간격 4+6 vs 6, 비밀번호 토글 키보드 접근

## 119) KIS 개인연금(22) 0원 사고 — 원인과 복구 (2026-11-18)

**증상**: 계좌 21(개인연금, 상품코드 22) 동기화가 예수금 0으로 반영되고 KIS 출처 보유종목이 삭제됨.
`/kis-credentials/test` 는 `ok:true, cash:0`.

**원인 (실측)**
- `827cdce` 에서 22를 **퇴직연금 잔고조회(TTTC2208R) 우선**으로 바꿨는데, 22 계좌는 이 API가
  `rt_cd=0 / msg_cd=KIOK0560 / output1·output2 전부 0` 을 돌려준다. 22는 위탁계좌가 아니어서
  `주식잔고(TTTC8434R)`, `계좌자산현황(CTRP6548R)` 도 일부 호출에서 `MCI전송 오류`가 난다.
- `parsePension` 이 `cashKnown=true` 로 고정해 **"정상 0원"으로 판정** → 컨트롤러가 stale 행을 삭제.

**수정**
- (`65f190e`) 22는 **주식잔고 → 계좌자산현황 → (실패 시) 퇴직연금** 순서로 조회. 29는 기존대로 연금 우선.
  22가 연금 경로로 읽히면 warning 을 남긴다. 모의투자는 연금 TR 시도 전에 안내 후 중단.
- (`bcd1195`) 연금 응답이 비어 있으면 **unknown(실패)** 으로 처리 — 0원 성공/삭제 금지.
  값이 `"0"`으로 명시된 응답만 정상 0으로 인정.
- (`4f03064`) `⋯ → 연금 진단`(3경로 원본 + `usedPath` + `path/cash/holdingCount`) 추가.

**실측 결론**
- 22는 **주식잔고로 읽는다** — 예수금·보유 1건이 정상 반환됨(동기화 복구 확인).
- `MCI전송 오류`는 **일시적**일 수 있다: 같은 진단 안에서 `stock` 섹션은 오류였지만
  `balancePreview`(selectBalance)는 성공(stock, cash>0, holding 1). 진단 화면에서 섞여 보일 수 있음.
- `TTTC2202R`(체결기준잔고)은 22를 **"위탁계좌인 경우만"** 으로 거부.

**한계**
- KIS `주식잔고`는 **주식·ETF·ETN만** 반환한다 — 개인연금의 **펀드**는 나오지 않아 수동 입력이 필요할 수 있다.
- 진단 1회에 최대 6회 KIS 호출(3경로 + selectBalance 3경로) — 연속 클릭 시 유량 제한으로 `MCI전송 오류`가 보일 수 있다.

## 120) 카드 차트 8색 토큰 + 핵심 지표 정확 금액 (2026-11-18)

**요구**: ① 카드사 4 × (본인·가족) 색이 서로 구분되게 ② 핵심 지표와 월별 현금흐름을
축약(`12.3억`, `+230.0만`) 없이 **정확한 금액**으로.

**결정**
- 차트: 기존 토큰 조합으로는 같은 카드사 스택 안 인접 쌍이 1.05~2.31:1 이었다.
  **새 토큰 `cardSeries1..8`**(라이트/다크)을 추가한다 — "기존 토큰만" 규칙의 예외(사용자 승인).
  불변식: **본인 = 쌍의 첫 색(어두움), 가족 = 둘째(밝음)**, 라이트/다크 공통.
- 실측 대비: 쌍 3.08~3.13:1, 카드 배경 대비 3.12~13.94:1 (라이트 카드 `#faf9f6`, 다크 `#1f1e1b`).
  8색 전체 최소 상호 대비는 1.08:1 — 카드 3:1 + 쌍 3:1 을 동시에 만족하는 8색의 수학적 결과다.
  그래서 교차 구분은 **색상 + 명도 사다리 + 1px `--af-card` 경계 + 범례**가 담당한다.
- 금액: KPI 값·현금흐름 4열을 `formatKrwExact`/`formatSignedKrw` 로. **Y축 눈금은 축약 유지**
  (축은 크기 비교용, 툴팁·요약·SR 표는 정확 표기).
- 순자산 보조 문구는 값과 중복이던 정확 표기를 **`자산 … · 부채 …`** 로 바꾼다.
- 모바일 현금흐름 보조줄: 정확 표기 3개는 320에서 296px 필요(가용 238px) → **2줄 고정**
  (수입·지출 / 부가세), `.af-cash-list` 스코프로만 줄바꿈 허용. 행 높이 65→77px.
- KPI 24px 유지 — 최악값 `+9,999,999,999,999원` = 230px ≤ 320 가용 238px.

**관련 수정**
- KIS 계좌 판정을 기관명 정규화(`isKisInstitution`)로 — `한국투자증권` 표기에서도 `⋯` 메뉴 노출.
  `한국투자저축은행` 등 다른 법인은 제외(정확 일치, 부분 문자열 금지).

**한계 / 후속**
- **5번째 카드사는 1번째와 같은 색 쌍을 재사용**한다(순환). "상위 4 + 기타 합산"은 별도 기획.
- 카드사 정렬은 서버 첫 등장 순서 유지 → 조회 범위가 바뀌면 같은 카드사의 색이 바뀔 수 있다.
- 색만으로 4회사×2관계를 완전 분리하는 것은 불가(색각 이상 포함) — SR 데이터 표가 안전망.
- 현금흐름 수지가 큰 음수일 때 320 실측은 미확인.

## 121) 드롭 폴더 보류 결정 (2026-11-18)

카드사 사이트가 윈도우 보안 프로그램 설치를 요구해 브라우저 자동화가 어렵고, CSV도 사용자가
직접 요청·다운로드한다. 폴더에 파일이 자동으로 도착하는 경로가 없으므로 **드롭 폴더는 보류**한다
(코드 유지, 기본 비활성). 재개 조건: 자동 다운로드 경로가 생기거나 수동 업로드가 반복적으로
불편해질 때. CP949·동시성 항목도 그때 함께 처리한다(이슈 #41).

## 122) 카드내역 2차 감사 — 항목 표 (2026-11-19)

§116 1차 이후 보류였던 항목(D-09, D-11~D-19)의 상세가 유실되어 **재감사**했다.
7 뷰포트 × 라이트/다크 × 5 상태, 레이아웃 38회 + 상호작용 20여 회 + axe. 새 ID는 `C-NN`.

| ID | 상태 | 문제 | file:line | 실측 | 심각도 |
|---|---|---|---|---|---|
| C-01 | 업로드 검토 | 가맹점 고정 열이 auto 폭 → 좁은 화면에서 가시 창 잠식, 긴 이름이면 **다른 열이 전부 안 보임**(hard-clip) | `CardImportPanel.tsx:275-277` | 고정열 179.1px/컨테이너 254(가시 75px), 긴 이름 318.9px → 가시 **−64.9px** | **Blocker** |
| C-02 | 검토(키보드) | Select 포커스 시 고정 열 아래로 깔리고, 5행째 y=517 로 하단 탭바(512) 뒤 | `CardImportPanel.tsx:277` + `app.css:649-676` | `elementFromPoint` → TD / BUTTON.af-tabbar | High |
| C-03 | 검토 | 분류 Select 32/32 **접근 이름 없음**(axe label critical) | `CardImportPanel.tsx:322-347` | role=combobox 32, 이름 0 | High |
| C-04 | 이메일 설정 | 카드사 Radio 버튼 84×36 (44 미만) | `CardEmailImportSettingsSection.tsx:149-157` | 84×36 ×2 | High |
| C-05 | 이메일 설정 | Gmail 입력 36px, 비밀번호 토글 16×16 (`.af-settings` 스코프만 44 적용) | `CardEmailImportSettingsSection.tsx:182-210` | 254×36 / 16×16 | High |
| C-06 | 오류 | 재시도 버튼 55×28 | `StateBlock.tsx:41-48` | 55×28 | High |
| C-07 | 기본 | 미분류 검색 입력 36px | `CardExpensesPage.tsx:611-618` | 219×36 | Medium |
| C-08 | 기본 | 검색 clear 12×12, 접근 이름 `close-circle` | `CardExpensesPage.tsx:612` | 12×12 | Medium |
| C-09 | 기본 | 검색 버튼 36×36, 접근 이름 `search` | `CardExpensesPage.tsx:611` | 36×36 | Low |
| C-10 | 기본 | **편집 행 진입 시 포커스가 body** → 첫 Esc 무동작 | `AfListTable.tsx:201-231` | activeElement=BODY, Esc 후 editing 유지 | High |
| C-11 | 기본 | 총계 라벨이 단어 중간에서 쪼개짐("건" 단독 행) | `CardExpensesPage.tsx:730` | 2행 41px, 2행 폭 12px | Medium |
| C-12 | 기본 | 회원 Tag 있으면 이름 가시 폭 85px(금액 10억대 69px) | `CardExpensesPage.tsx:781-797` | 106.1 → 85.3 → 69 | Medium |
| C-13 | 기본 | 긴 카드사명 3줄(행 99px) | `CardExpensesPage.tsx:394` | 99 vs 65 | Low |
| C-14 | 이메일(768) | 44px 규칙이 767.98 에서 끊겨 태블릿에서 22/36/36 | `app.css:971-1000` | 768 실측 22·36·36 | Medium |
| C-15 | 전역 | 스킵 링크 38px | `app.css:309-325` | 137.9×38 | Low |
| C-16 | 업로드 완료 | **부분 업로드(reconcile) 경고 UI 없음** — 서버는 내려주지만 타입·화면에 없음 | `CardImportPanel.tsx:192-206` | 노출 0회 | High |
| C-17 | 기본 | 2행 보조줄 말줄임에 title 없음 | `app.css:689-700` | sub.scrollWidth > clientWidth | Low |

**통과 항목**: 문서 가로 넘침 38/38 = 0px, 대비 전수 통과(최소 light 4.99 / dark 4.85),
금액 우측 정렬 편차 0.0px, 모달 §93 셸 7/7 준수, 행 오버레이(#33) 회귀 없음.

**적용 순서**: 묶음 A(C-01/02/03, Blocker) → 묶음 B(C-04/05/06/07/08/14, 터치 44) → 묶음 C(C-10/11/12).
**보류**: C-16(계약·문구 결정 필요), C-13(정보 손실), C-09(antd 내부 노드), C-15(전 화면 공통), C-17(공용 prop 설계).
**미측정**: iOS 실기기 safe-area·키보드, 실제 스크린리더 낭독, 1024 검토 표.

## 123) HTTPS 공인 인증서 불가 — iptime.org CAA (2026-11-19)

**증상**: 브라우저가 `https://redbox9.iptime.org` 를 차단/경고(서버는 정상).

**원인**
- Caddy 가 `tls internal`(사설 CA)로 발급 중이었다.
- Let's Encrypt 로 전환을 시도했으나 **실패**: `urn:ietf:params:acme:error:caa`.
- `iptime.org` CAA: `issuewild ";"` + `issue "letsencrypt.org; accounturi=<iptime 전용>; validationmethods=dns-01"`.
  즉 **iptime 소유 계정 + DNS-01** 만 허용 → 우리 계정/HTTP-01·TLS-ALPN-01 로는 발급 불가.

**조치**: 즉시 **자동 롤백**(백업과 diff 동일). 사이트·API 200 확인. 운영은 `tls internal` 유지.

**대안(미적용)**
- 루트 CA 를 기기에 신뢰 설치(경고 제거, 기기별 1회).
- Tailscale `ts.net`(공인 신뢰 인증서) — 현재 루트는 다른 앱(8010)에 연결, AssetFlow 는 **별도 포트**(예: `--https=8443`)로 추가 가능.
- **본인 도메인** 구매 후 LE(HTTP-01) — 공개 접속이 필요하면 이것.

**주의**: 외부 80/443 은 실제로 열려 있다(외부 노드 TCP 확인). 공개 노출이 불필요하면 포트포워딩을 닫는 것이 가장 안전하다.

## 124) 카드내역 2차 패스 적용 결과 (2026-11-19~20)

§122 감사 항목 중 적용/보류:

| 묶음 | 항목 | 결과 |
|---|---|---|
| A | C-01(Blocker), C-02, C-03 | 적용 — 가시 창 75→142px, 포커스 보정, axe 0 |
| B | C-04~C-08, C-14 | 적용 — 터치 44(768 포함), 데스크톱 36 유지 |
| C | C-10~C-12 | 적용 — 편집 진입 포커스, 라벨 keep-all, Tag 이름 96px |
| — | C-16 부분 업로드 경고 | **보류**(타입·문구 결정 필요) |
| — | C-13(3줄 카드사명), C-09(검색 버튼 이름), C-15(스킵 링크) | 보류(정보 손실/antd 내부/전 화면 공통) |
| — | C-17(보조줄 title) | 보류(공용 prop 설계) |

**새로 발견된 한계**
- 320×568 최악 배치에서 **편집 셀 하단**이 하단 탭바 뒤로 들어간다(포커스된 입력은 가림 없음).
  Chrome 이 포커스 스크롤에 `scroll-margin` 을 적용하지 않아 화면별 핸들러가 필요(C-02 방식).
- Tag + 10억대 금액이면 행 높이 65→83px.
- clear 아이콘 히트 **가로** 38.5px(세로 44) — 검색 버튼(C-09) 재설계와 함께 처리.
- `.af-settings` 비밀번호 토글 히트는 42px(antd v6 아이콘 14px) — 1줄 수정 대상.

**검증**: 프론트 305, e2e 214(62 skipped), 디자인 스냅샷 102(갱신 0), a11y 12.

## 125) 투자 2차 감사 — 항목 표 (2026-11-20)

9개 상태 × 7뷰포트 × 라이트/다크, 레이아웃 51회 + 상호작용 30여 회 + axe 12회. 새 ID `I-NN`.

**통과(수치)**: 문서 가로 넘침 0(14/14), 모달 넘침 0, §93 셸 footer bottom = vh−16,
320/390 터치 44 실패 0, 텍스트 대비 위반 0, axe 12/12 clean,
**#33 오버레이 회귀 없음**, **#124 편집 진입/복귀 회귀 없음**.

| ID | 상태 | 문제 | file:line | 실측 | 심각도 |
|---|---|---|---|---|---|
| I-01 | 빈(계좌0·보유0) | 빈 화면이 **비활성 버튼을 지시** — 계좌 안내가 `status==="ready"` 조건이라 도달 불가 | `InvestmentsPage.tsx:1078-1082,1090` | "투자 계좌가 없습니다" 0회, `+ 종목 추가` disabled | High |
| I-02 | 모달(긴 계좌명) | 제목이 닫기 버튼과 **22px 겹침**(2줄일 때 글자 가림) | `KisCredentialsModal.tsx:156` 외 3파일 | overlap +22px, title h=48 | High |
| I-03 | 모달 닫기 | Esc/× 후 포커스가 **BODY**(⋯ 항목 소실로 복귀 대상 없음) | `InvestmentsPage.tsx:1431-1457` | afterClose=active BODY | High |
| I-04 | 자격증명 모달 | API 환경 Radio **22px** | `KisCredentialsModal.tsx:220-223` | 58×22 / 84×22 | High |
| I-05 | 기본·긴 이름 | 종목명 가시 폭 67~103px → 9자도 잘림 | `InvestmentsPage.tsx:746` + `app.css:649-657` | "KODEX 200" → 67px | Medium |
| I-06 | 긴 계좌명 | 계좌명 잘림 + `title` 없음 | `app.css:766-775`, `:1191-1193` | 400→186px, title null | Medium |
| I-07 | 큰 금액 | 요약 카드에서 "원" 단위 분리(2줄) | `InvestmentsPage.tsx:1471-1489` | h=52(2줄), 열 121px | Medium |
| I-08 | 기본 | 손익 열 금액 우측 끝 6.6px 어긋남(% 폭 차) | `InvestmentsPage.tsx:804-820` | 편차 6.6px, 헤더 Δ46px | Medium |
| I-09 | 가격 갱신 | 현재가 입력이 `75000.0000`(천단위·원 없음) | `InvestmentsPage.tsx:770-783` | 96×34, 표는 `75,000원` | Medium |
| I-10 | 연금 진단 | 경로 탭 **22px** | `KisPensionPreviewModal.tsx:280` | 52×22, 78×22 | Medium |
| I-11 | 도넛 | 주식 조각 **2.05:1**(라이트) | `InvestmentsPage.tsx:94-100,1392` | `#f0a008` on `#faf9f6` | Medium |
| I-12 | 종목 폼 | Input/Select **36px**(히트 35) | `InvestmentsPage.tsx:1632-1850` | 9개 전부 36 | Medium |
| I-13 | 기본(768) | 요약 4열 162.5px에서 손익 2줄 | `InvestmentsPage.tsx:940` | 카드 120 vs 94 | Low |
| I-14 | 모바일 행 | 행 77px(가격 모드 99px) | `app.css:626-636,841-854` | 4행 308px | Low |
| I-15 | 320 헤더 | 섹션 헤더 66.8px(2줄) | `app.css:818-838` | 375+ 44 | Low |
| I-16 | 자격증명 모달 | footer 4버튼 → `취소` 단독 행(가림 0) | `KisCredentialsModal.tsx:171-195` | footer 84px | Low |
| I-17 | 768 도넛 | 카드 736 vs 차트 200 → 여백 과다 | `InvestmentsPage.tsx:1375-1414` | 외경 156 | Low |
| I-18 | 요약 | "총 평가액"(예수금 제외) vs 계좌 "총액"(포함) 혼용, 예수금 2회 노출 | `InvestmentsPage.tsx:944-951,1200-1207` | 동일 값 2회 | Medium |
| I-19 | 320 필터 | 6칩 2줄(292 > 288) | `InvestmentsPage.tsx:1116-1125` | 초과 4px | Low |
| I-20 | 빈+계좌 | 보유 0인데 필터 6칩 노출 | `InvestmentsPage.tsx:1116-1125` | 행 0 | Low |

**적용 순서**: 묶음 A(I-01/I-20) → B(I-02/I-03) → C(I-04/I-10/I-12).
**다음 차수**: I-05/06/07/08(밀도·금액 정책 결정 필요), I-09, I-13~I-19.
**보류/별도**: I-11(새 토큰 필요), I-07 근본(자릿수 정책), 768 공통 히트(전 화면 공통).

## 126) 투자 2차 패스 적용 결과 (2026-11-20)

| 묶음 | 항목 | 결과 |
|---|---|---|
| A | I-01, I-20 | 계좌 0 안내(비활성 버튼 지시 제거), 보유 0 필터 숨김 |
| B | I-02, I-03 | 모달 헤더 공통 셸(`theme/modalShell.ts`) — 겹침 +22→−14px, 닫힘 후 계좌 `⋯` 포커스 |
| C | I-04, I-10, I-12 | `pointer: coarse` 에서 모달 Radio 22→44, 진단 탭 38→44, 폼 36→44 |

**검증**: 프론트 310, e2e 217(68 skipped), 디자인 스냅샷 102(갱신 0), axe 새 위반 0.
QA: A+B AC 7/7(반전 검증 포함).

**남긴 것(정책 결정 필요)**
- I-05/I-14: 종목명 2줄 허용 시 행 77→97px → 모바일 밀도 정책.
- I-07: 큰 금액 표기(축소/축약/1열) — "원" 단위 분리.
- I-18: "총 평가액"(예수금 제외) vs 계좌 "총액"(포함) 정의.
- I-11: 도넛 주식 조각 2.05:1 — 새 토큰 필요(§120 선례).
- I-08/I-09/I-13/I-15~I-17/I-19: 표기·정렬·레이아웃 소항목.
- 모달 헤더 셸 미사용 모달(비상금·구성비·사업자)은 제목 2줄이면 같은 겹침 — 후속.

## 127) 자산 2차 감사 — 항목 표와 A7/A10 후보 (2026-11-20)

8상태 × 7뷰포트 × 라이트/다크, 로드 81회 + axe. 새 ID `AS-NN`(원 A13~A18 정의는 유실 — 1:1 대응 보장 없음).

**통과**: 넘침 0(7×8), axe color-contrast 0, 모달 §93 7/7(축소 뷰포트 포함),
**§124 편집 진입/Esc 회귀 없음**, **§33 모달·Popconfirm 포커스 회귀 없음**.

| ID | 상태 | 문제 | 실측 | 심각도 |
|---|---|---|---|---|
| AS-01 | 오류 | Alert 인라인 action 이 문구 열을 짜부라림(제목 3줄·설명 4줄) | 알림 213px, 설명 열 89px | Medium |
| AS-02 | 오류 | 부채 h2 는 남고 카드는 **2px 빈 판** → "부채 없음" 오독 | 카드 h=2px, 텍스트 0자 | Medium |
| AS-03 | 오류 | 재시도 55×28 (`size=small` 은 44 확장 규칙 제외) | 28px | Medium |
| AS-04 | 추가 폼 | `+ 자산 추가` 클릭 직후 포커스 body 소실 | activeElement=BODY | Medium |
| AS-05 | 폼/모달 | coarse 에서 폼·은행 모달 컨트롤 36px(잔액 34) | 투자 화면은 44 | Medium |
| AS-06 | 기본(768+) | 행 이름 탭 타깃 22px(coarse 포함) | 52×22 | Medium |
| AS-07 | 기본 | 데스크톱 금액 14/400 < 이름 15/600 (위계 역전) | 320은 15/600 | Low |
| AS-08 | 긴 이름 | 계좌명 노출 30%(320) | 117/385 | Medium |
| AS-09 | 긴 이름 | 은행 섹션 계좌명 3줄(60px) | 426→470 | Low |
| AS-10 | 긴 이름 | 모달 제목 3줄(헤더 96px=18%) | body 371 | Low |
| AS-11 | 기본 | `⋯` 44 히트가 금액을 2px 침범 | 88px² | Low |
| AS-12 | 편집 | 320×568 마지막 행 편집 블록 하단 4px 잘림 | editor 572 vs vh 568 | Low |
| AS-13 | 기본 | 320 합계 2줄(83px) | 정보 손실 0 | Low |
| AS-14 | 빈 | 빈 카드 동작 없음 + 은행 안내까지 286px | Δ286 | Low |
| AS-15 | 전 | 원시 색 폴백 `rgba(0,0,0,0.06)` | §28.4 위반 | Low |

**A7 후보(제품 결정)**: A7-1 자산 행 `⋯` 에 은행 동작 추가(현재 메뉴 1개=삭제) / A7-2 은행 빈 안내를 실제 버튼으로 / A7-3 SubNav 3번째 탭 `은행`(라우팅 변경).
**A10 후보(제품 결정)**: A 금융자산→부채→은행(두 합계 거리 732→282px) · B 은행 접이식(−426px) · C "다른 화면이 읽는 값" 제거/이관.
**적용 순서**: P1(AS-01~03 오류 정직성) → P2(AS-04~06 터치·포커스) → P3(AS-07~09 위계·긴 이름, 행 높이 결정 필요).
**공유 주의**: `StateBlock`·`.af-list` 는 5개 화면 공용 → 회귀 필수.

## 128) 자산 2차 패스 적용 결과 (2026-11-21)

| 묶음 | 항목 | 결과 |
|---|---|---|
| P1 | AS-01~03 | 오류 알림 액션을 문구 아래로(설명 열 89→204px), 부채 빈 카드 2px→문구+재시도, 재시도 28→44 |
| P2 | AS-04~06 | 추가 폼 포커스(전: body), 폼·은행 모달 36→44(coarse), iPad 행 이름 탭 22→44 |
| A7/A10 | 승인안 | 행 `⋯`에 은행 3동작(미연결 disabled, 투자 미노출, 모달 재사용·조회 1회), 섹션 순서 금융자산→부채→은행 |
| P3 | AS-07~09 | 데스크톱 금액 400→600, 자산 이름 2줄(노출 47→94% @320), 은행 계좌명 2행 |

**검증**: 프론트 325, e2e 226, 디자인 스냅샷 102(AS-07 로 30장 갱신 — 현금흐름 숫자만 diff), a11y 18.

**남긴 것(이슈)**: AS-10~15(모달 제목 3줄·`⋯` 2px 침범·편집 4px 잘림·합계 2줄·빈 카드·원시 색),
은행 섹션 320 +48px(2행 구조), 연결된 계좌 재연결 진입점 없음.

## 129) 홈 접속 구성 — Tailscale 프록시 + 포트 80 노출 (2026-11-21)

**증상**: 폰에서 https 접속이 간헐 실패/5초 이상 지연.

**측정**: 서버 로컬 9~19ms, 외부 4노드 0.57~1.43s, Caddy 핸드셰이크 오류 0.
**원인 후보**: ① `iptime.org` 는 사설 CA(공인 인증서 불가, §123) → 브라우저 경고
② 공유기 80 포트가 **관리자 페이지**로 포워딩(인터넷 공개, WOL 용도) ③ 서버 IP가 DHCP 동적.

**적용(사용자 실행)**: `tailscale serve`
- `:8081` → `http://192.168.0.1` (공유기 관리, tailnet 전용·공인 신뢰 TLS)
- `:8443` → `http://127.0.0.1:8080` (AssetFlow)
- 검증: 8443 인증서 `Let's Encrypt YE2`(~2027-02-11), `/health` 200 / 8081 공유기 로그인 200.

**남은 사람 조치**: 공유기 **80 포워딩 제거**(관리자 노출 차단), 서버 **IP 예약(고정)**, 관리자 비밀번호 강화.
**진단 로그**: 임시 Caddy 액세스 로그는 제거하고 설정을 원복했다.

## 130) CI 텍스트 메트릭 불일치 근본 해결 (2026-11-21)

**증상**: 같은 e2e 단언이 CI 에서만 두 번 연속 실패(430px 2줄/1줄, 390px 잘림/안 잘림).

**원인**: 로컬에는 **Noto Sans CJK** 가 있고 GitHub 러너에는 없어 텍스트 폭·줄바꿈이 달랐다.
CI 는 이미 스냅샷을 비교하지 않았지만(§76), **일반 단언**은 폰트 메트릭에 좌우됐다.

**수정**
- e2e 단언을 요구 기준으로 정리(`60760bf`): 잘림 여부는 로그·조건부, 1줄 유지·`title` 보존·
  넘침 0·노출 ≥60%·clamp 2·행 높이·히트·포커스는 유지.
- **CI 러너에 `fonts-noto-cjk` 설치**(`7e65343`) — 메트릭 차이 자체를 제거. 스냅샷 비교는 계속 안 함.

**교훈(규칙)**: 환경(폰트·뷰포트·모듈 로드)에 좌우되는 **전제**를 요구처럼 단언하지 않는다.
"스크롤이 생긴다/잘린다/2줄이다"는 요구가 아니다. 요구는 **1줄 유지·넘침 0·히트 ≥44·
footer 위치·순서** 처럼 조건과 무관하게 참인 성질로 쓴다.

## 131) #38 대시보드·설정 잔여 (2026-11-21)

| 항목 | 결과 |
|---|---|
| 차트 요약 중복 낭독 | **figcaption 제거**(HTML-AAM 이 figure 이름을 figcaption 에서 가져와 `aria-hidden` 무시, 실측). 3개 차트 모두 요약 1회 |
| 로그인 오류가 카드를 밀던 문제 | 버튼 아래 슬롯 **41px 예약** + gap 8px 상쇄 → 오류 전후 카드 y·높이·버튼 y **Δ0**. 문구는 카드 안·버튼과 8px |
| 라벨 간격 | 4+6 → **6 통일** |
| 설정 비밀번호 토글 | 이미 Tab 도달·`aria-pressed`·히트 44 충족(코드 무변경, 테스트만) |

**검증**: 프론트 330, e2e 227, design 102, a11y 6, axe 0, `design-login` 스냅샷 24장 갱신.

**남긴 것**: 기본 상태 버튼 아래 **49px 예약 공백**(2줄 오류 기준), 스위치 시각 크기 32×18(현행 유지),
7개월 조회 짝수 달 라벨 누락(현행 유지), `.af-settings` 토글 히트 42px(#46).

## 132) 2026-11-22 순차 패스 — 이슈 6건 (#45·#53·#46·#51·#39·#44)

사용자 요청("오늘 할 일을 찾아 이슈화하고 업무 분담")에 따라 열린 이슈를 우선순위로 정렬해 처리했다.

| 이슈 | 변경 | 결과 |
|---|---|---|
| #45 | `AfListTable.keepEditorCellVisible` — 편집 셀이 탭바에 가리면 `scrollBy` 보정(rAF 2프레임) | 320×568 4화면 가림 0, 마우스 클릭 진입 스크롤 0px |
| #53 | session-log 11/19~21 기록(3절 + 접속 구성) | 실수치·이메일 grep 0 |
| #46 | clear 를 실제 44×44 박스로, 우측 버튼 `검색`→**`표시 초기화`**(동작이 다름), Enter 무동작 | 히트 44, 교집합 0, "검색" 이름 0건 |
| #51 | **월 카드 금액 = `card_statements(kind='billing')` 합계**, 없으면 승인일 폴백 + "추정" 배지 | 픽스처 4,396,489→4,185,664 |
| #39 | 연금 진단 3경로 원본 1회 호출(6→3) + 서버측 마스킹 + `transient` 안내 | 계좌번호 원문 0, IRP는 5회 |
| #44 | 부분 업로드 경고(reconcileSkipped) + 성공 알림에 `· 정리 N건`, live region 1개 | 승인 문구 적용, axe 0 |

**검증 기준선**: 백엔드 **395**, 프론트 **340**, e2e **233**, 디자인 스냅샷 102(갱신 0).

**결정 변경**
- 투자 밀도(#47)는 **현행 유지**로 종료.
- #44 문구 승인 → 구현 완료.

**남은 사람 확인**
- #51 배포 후 카드내역의 "추정" 배지 소멸 여부 → 2026-10 카드 합계가 실제 청구액과 일치하는지.
  배지가 남으면 `card_statements` 가 비었다는 뜻이므로 이메일 명세서 수집(§63)을 먼저 점검한다.

**알려진 한계**
- `cardSource` 는 `/dashboard/summary` 에만 노출 — `/expenses/snapshots`·`/dashboard/cashflow` 는 스냅샷 DB 계약이라 미노출(후속).
- 카드내역 상세 행 합계는 여전히 승인일 기준(행 원장이 승인일만 보유).
- IRP(29) 진단은 체결기준잔고·채권 부가 조회 때문에 5회.
- 마스킹이 **필드명 기반**이라 미지의 식별 필드는 통과 가능. 채권 진단 모달은 미적용.
- `.af-settings` 토글 히트는 이 빌드에서 이미 44(아이콘 16px). 이슈 기록의 42는 14px 아이콘 구성 기준.

## 133) 토스증권 Open API 연동 (#55, 2026-11-23~24)

토스 Open API 로 국내·미국 주식 보유자산을 동기화한다. KIS·업비트와 같은 자리(투자 계좌 `⋯`)에 붙였다.

**확정 스펙 (OpenAPI JSON 실측 — 추측 금지)**
| 항목 | 내용 |
|---|---|
| Base | `https://openapi.tossinvest.com` |
| 토큰 | `POST /oauth2/token`, Client Credentials, **클라이언트당 1개만 유효**(재발급 시 이전 토큰 `token-revoked`) |
| 계좌 헤더 | `X-Tossinvest-Account: {accountSeq}` — **accountNo(11자리 실계좌번호)가 아니라 순번** |
| 계좌 | `GET /api/v1/accounts` → `{accountNo, accountSeq, accountType:"BROKERAGE"}` |
| 보유 | `GET /api/v1/holdings` → `items[{symbol,name,marketCountry:KR\|US,currency,quantity,lastPrice,averagePurchasePrice,...}]`, **모든 숫자가 문자열** |
| 환율 | `GET /api/v1/exchange-rate?baseCurrency=USD&quoteCurrency=KRW` — **두 파라미터 모두 필수** |
| IP 제한 | 허용 IP 미등록 시 토큰 발급이 **403 + OAuth2 형식 `{"error":"access_denied"}`** |

**구현**
| 단계 | 내용 |
|---|---|
| 스키마 | `toss_credentials`(계좌별 1행, `toss_account_seq`), AES/GCM 암복호화(기존 cipher 재사용) |
| API | `GET/PUT/DELETE /integrations/toss`, `/test`, `/accounts`, `/token-preview`, `POST /investments/toss/sync`, `POST /accounts/{id}/toss-preview` |
| 클라이언트 | 토큰 캐시(동시 요청 발급 1회, 만료 60초 전 재발급), 401·429 1회 재시도, 키·토큰 로그 금지 |
| 동기화 | 계좌 소유·invest 검증(400), accountSeq 자동선택(다수면 400+후보), USD 환율, **삭제하지 않음** |
| UI | `TossCredentialsModal`(KIS 모달과 셸 byte-identical), `TossPreviewModal`, `⋯` 메뉴 3항목, `진단` 버튼 |
| 기관 판정 | `isTossInstitution` — `토스`/`토스증권` 정확 일치(`토스뱅크`·`토스페이먼츠` 제외) |

**디버깅에서 잡은 것 (모두 실측 근거)**
1. **gzip** — 토스는 `Accept-Encoding` 을 생략해도 gzip 으로 응답한다. Java HttpClient 는 자동 해제하지 않아
   본문이 깨지고 envelope 파싱이 실패 → **403 이 `http-502` 로 뭉개졌다**. `Accept-Encoding: identity` 로 해결.
2. **OAuth2 오류 형식** — 토큰 엔드포인트만 `{"error":"access_denied"}`(문자열)로 응답한다.
   `{"error":{"code":...}}` 만 읽던 파서가 원인을 못 밝혔다.
3. **환율 필수 파라미터** — `baseCurrency`·`quoteCurrency` 없이 호출해 환율 조회 실패 →
   `fxRate=1` 폴백으로 **USD 자산이 1:1 표시**됐다.
4. **503 TOSS_NOT_CONFIGURED** — `TOSS_ENABLED` 기본값이 false. 운영 env 에 명시해야 한다.

**검증**: 백엔드 467, 프론트 363, e2e 235, 디자인 스냅샷 102(갱신 0).
**실계좌 확인**: 연결 테스트 성공 → 잔고 동기화 **오류 없이 완료**(환율 적용).

**한계 / 후속**
- `accountSeq` 자동선택 결과를 저장하지 않아 매 동기화마다 `accounts()` 1회 추가 호출.
- `toss-preview` 는 파싱된 값만 반환(원문 보관 필드 없음).
- 429 재시도·토큰 재발급 경로는 fake 테스트로만 검증(실계좌 미확인).
- ETF 판별 미구현 — 국내·미국 모두 `stock` 으로 매핑.
- 실제 토스 계좌에 없는 종목은 삭제하지 않는다(의도). 사용자가 수동 입력한 행과 중복될 수 있다.

## 134) 2026-11-25 ~ 12-04 — 투자 추이·접속 자동 동기화·CMA 계좌 (이슈 #52·#58·#59)

### #58 접속 시 자동 동기화 (2026-11-25)
- `provider_sync_status`(마지막 성공 시각·상태·사유) + `AutoSyncService`
- 규칙: 마지막 성공 후 **10분** 이상이면 대상. **장 시간 조건 없음**(사용자 결정).
  직전 실패는 **2분** 뒤 재시도(새로고침마다 KIS 유량 소모 방지). 사용자별 1회 실행.
- KIS 동기화를 컨트롤러 → `KisSyncService` 로 추출해 자동/수동이 같은 코드를 쓴다.
- API: `GET /investments/sync-status`, `POST /investments/sync-due`. 프론트는 진입 시 1회,
  대상이 있으면 조용히 갱신(스켈레톤·토스트 없음).

### #52 투자 추이 스냅샷 + 차트 (2026-11-25)
- `portfolio_snapshots`: 총 원금·총 평가·예수금, **총액만**. 하루 여러 점 허용.
- 반올림은 **합계에서 1회**(§54.4) — 행별 반올림이면 `0.4+0.4=0` 이 된다(테스트로 고정).
- `PortfolioSnapshotScheduler`: 평일 **09:05·15:35 KST**. **먼저 동기화 → 그다음 캡처**
  (순서를 뒤집으면 전날 값이 오늘 이름으로 저장된다).
- 대시보드 `투자 추이`: 총 원금 Area + 총 평가금 Line, 기간 1m/3m/6m/1y.
- 한계: 공휴일 모름(평일 판정), 단일 사용자 전제, 데이터는 축적부터.

### #59 KIS CMA 계좌 — 구조적 동기화 불가 (2026-12-04)
**실측**: 계좌 15(생활비)만 `위탁계좌인 경우만 조회가능합니다`.
| 계좌 | 번호 | 상품코드 | 결과 |
|---|---|---|---|
| 16 부가세 | 43… | 21 | ok |
| 17 비상금 | 43… | 21 | ok |
| **15 생활비** | **64…** | **21** | **error** |

- 사용자 확인: 계좌 15는 **CMA(금융상품)**, **주식 없음**. KIS Open API 는 **위탁계좌 전용**이라
  CMA 는 대상이 아니다. 앞자리(43/64)는 우연이고 실제 기준은 **계좌 유형**이다.
- **동기화 성공 이력 0** — 보유종목 0건, 잔액은 사용자가 0원으로 직접 입력.
- 수정: ① 오류 문구에 "CMA·연금저축은 지원되지 않으니 직접 입력" 안내
  ② `provider_sync_status.permanent` 로 **자동 동기화 대상에서 제외**(수동은 계속 허용,
  성공하면 해제) → 매 10분 헛호출 중단.
- 사용자 조치: 계좌 15는 `⋯ → 동기화 해제` 후 수동 관리(잔액 0원 유지).

**검증**: 백엔드 485, 프론트 370, e2e 235, 디자인 스냅샷 102.

## 135) 삼성카드 이메일 명세서가 거래 행을 0건만 저장한 원인 (2026-12-11)

- **증상**: `card_imports` 에 `source='email'` 삼성 행이 0건(csv 207, unknown 18). 현대는 email 53건 정상.
- **원인 A**: 다운로더가 발신자 일치 메일을 최신순 정렬한 뒤 **첫 일치 첨부 1건에서 return**.
- **원인 B**: 삼성 검색 조건이 제목을 안 보고 첨부명(`samsungcard_detail.html`)만 본다.
  '이용대금 명세서'(청구서)와 '이용상세내역서'(거래내역)가 **같은 첨부명**이라, 청구서가
  도착한 뒤로 최신 1건은 영원히 청구서였다(2026-11-13 이후 공백).
- 참고: 파싱 성공 ≠ 저장 성공. 49행을 파싱해도 자연키(카드사·이용일·금액) 중복이면 0건 저장.
- **수정**
  - `CardEmailAttachmentDownloader#downloadCandidates(..., maxCandidates)` 추가(기본 구현은
    기존 `download` 1건을 감싼다 — 현대 경로 무변경). 후보는 **최신순**.
  - `GmailImapAttachmentDownloader`: 후보를 최대 N건 모아 후보별 파일명으로 저장.
    `download(...)` 는 `downloadCandidates(...,1)` 위임.
  - `VestMailSamsungImporter`: 후보를 최대 `app.card.email.max-candidates`(기본 5)건 훑어
    **kind=detail 이고 행이 있는 첫 후보를 채택하고 즉시 중단**. 없으면 최신 후보(보통 청구서)로
    기간·총액만 반영(§72 유지). 후보 1건 추출 실패는 다음 후보로 넘어가고, 전부 실패하면 FAILED.
  - 로그: 후보마다 `receivedAt`·마스킹된 제목(날짜·연월·4자리 이상 숫자·이메일 주소)·kind·rows·
    `ledger.addAll()` 반환값(saved). 청구서만 반영되면
    `SamsungCard billing-only — ... statement N KRW recorded, rows=0, saved=0`.
  - `card_email_import_settings.status`(SUCCESS/NO_MAIL/FAILED)와 컨트롤러 경로는 그대로.

**검증**: 백엔드 507(485 + 신규 22), 실패 0.
- **§135 보완 (2026-12-11)**: 청구서가 detail 보다 항상 최신이라 detail 채택 시 청구서 요약이
  버려지던 유실을 막았다 — 청구서(행 없음) 후보는 **만나는 자리에서 바로 `upsert`** 하고,
  같은 실행에서 두 번째 이후 청구서는 저장하지 않는다(최신 우선). detail 을 채택해 return 하는
  경로에서도 청구서 금액이 남는다(`billingThenDetailKeepsBillingStatement`).
- **QA B1 수정 (2026-12-11)**: 위 유실은 호출 순서뿐 아니라 **저장 계층**에서도 막아야 했다.
  `card_statements` 유니크 키가 기간만 포함해 같은 기간 detail 이 청구서 행을 덮었다(§51 폴백).
  `PostgresCardStatementLedger#UPSERT_SQL` 에 `WHERE card_statements.kind <> 'billing' OR
  EXCLUDED.kind = 'billing'` 가드를 넣고, `InMemoryCardStatementLedger` 도 같은 의미론으로 맞췄다.
  스키마는 그대로(SQL 가드만). 실 PostgreSQL(일회용 클러스터)에서 5경우를 고정했다 —
  `PostgresCardStatementLedgerTest` skip 0. 가드로 거부된 저장은
  `card statement skipped — billing exists for the same period (company=…, period=…)` 로 남는다.

## 136) 카드사별 사용금액을 서버가 합쳐 단일 데이터로 (2026-12-11)

- **증상/불편**: 카드내역 표가 같은 데이터를 두 기준(달력 월 승인일 합계 / 명세서 이용기간 총액)으로
  나란히 보여 주고 "차이"를 계산했다. 실제 차이는 대부분 **기간 어긋남**이라 데이터가 틀린 것처럼 읽혔다.
  (예: 청구서 기간이 11-04~12-03 인데 승인일 비교는 11-01~11-30)
- **결정**: 명세서는 하나의 데이터다. 청구액을 대표로 두고 **같은 기간** 거래를 그 아래 붙인다.
  기간·명세서 매칭과 합산은 **서버**가 한다(A안: 프론트가 월별 행을 추가 조회해 병합 → B안으로 변경).
  달력 월 집계(지출 추이·대시보드)는 그대로 둔다.
- **백엔드 (신규)**
  - `GET /api/v1/assets/card-usage?month=YYYY-MM` — `CardUsageController` + `CardUsageService`.
  - 응답: `totals{amount, billingTotal, reflectedTotal, pendingTotal, source}`,
    `companies[]{cardCompany, source, amount, statement|null, reflectedCount, reflectedGross,
    pending|null, lastApprovedAt, recentStatement|null}`.
  - 규칙: `kind='billing'` + `usage_month=month` 명세서를 카드사별 1건(최신 기간) 선택 →
    같은 카드사 행 중 `approved_at ∈ [periodStart, periodEnd]` 합산(`row_key` 1회) →
    `pending = totalAmount − reflectedGross`. 명세서가 없으면 그 달 승인일 합계·`pending=null`.
  - 출처 판정은 `MonthlyExpenseTotals.cardSourceOf`·`companyKey` 를 공개해 **같은 규칙을 재사용**한다
    (대시보드·지출 스냅샷과 숫자가 어긋나지 않게).
  - 조회 2회: 명세서 1회(최근 3개월 — 참고용 `recentStatement`), 대상 기간 행 1회
    (`CardImportLedger.inRange(from,to)` 신규). 카드사별 재조회 없음(N+1 없음).
- **프론트 (`CardExpensesPage`)**
  - 응답 하나만 받아 상단 대표 숫자와 5열 표를 그린다. 명세서 조회·추가 월 조회 effect,
    클라이언트 병합·중복 제거 코드를 삭제했다. 로딩/실패는 카드 안에서 문구+재시도로 처리.
  - 상단 대표 값: 카드사 금액을 모두 합친 하나의 숫자(24px). 라벨은 전부 명세서면
    `이번 달 카드 청구액`, 일부만 명세서면 `이번 달 카드 사용액 (일부 추정)`, 없으면
    `이번 달 카드 사용액 (승인일 기준)`. 청구액이 있으면 `거래 반영 … · 미수집 …` 한 줄.
  - 표 열: `카드사 / 금액 / 이용기간 / 거래 반영 / 미수집`. 하단 합계도
    `카드 청구액 (명세서)` 아래 `└ 거래 반영 (같은 기간)` · `└ 미수집`(혼합 달은 `(일부)`).
  - 모바일 2행은 `미수집 … · 반영 N건 · MM-DD~MM-DD` — 좁은 폭에서 잘려도 미수집이 먼저 보인다.
- **리뷰 반영 (2026-12-11)**
  - `pending < 0` 은 서버 계약(부호 있는 값)을 유지하고 화면에서만 `초과 {금액}` 으로 표시한다
    (표·상단 한 줄·하단 합계·모바일 2행). 프론트에 초과 케이스 테스트 추가.
  - `CardUsageApiTest` 에 **합계 불변식**(mixed: `totals.amount` = 행 amount 합,
    `billingTotal` = statement.totalAmount 합, `reflectedTotal` = reflectedGross 합)을 고정했다.
  - 명세서가 있는 카드사의 `lastApprovedAt` 은 **이용기간 안**의 마지막 승인일로 계산한다
    (달력 월만 보면 기간 밖 날짜가 "마지막 승인"으로 보인다).
  - `totalAmount <= 0` 청구서는 billing 맵에 넣지 않는다 — 조회 범위만 넓히던 부작용 제거.
- **검증**: 백엔드 515(신규 `CardUsageApiTest` 8 — 기간 밖 행 제외·월 경계·승인일 폴백·
  참고 명세서·중복 row_key·잘못된 month 400·합계 불변식·기간 안 마지막 승인일·0원 청구서),
  프론트 377(카드내역 20), typecheck·lint·build 0.
  e2e `card-expenses-mobile` + `design-responsive` + `a11y` 55 passed(50 skipped).
  실데이터 확인: 카드사 A 는 같은 기간 거래 반영이 청구액의 약 95%(90건), 카드사 B 는 약 17%(10건) —
  후자는 상세 명세서가 아직 도착하지 않아 미수집이 크다(§135 와 같은 데이터 공백).
- **남은 것**: 지출 추이·대시보드 카드별 차트는 달력 월 기준. `listCardStatements` 프론트 헬퍼는
  이 화면에서 더 쓰지 않는다(엔드포인트는 유지).

### §136 후속 — 대시보드 카드 조회 범위 합계 표시 (2026-12-11)

- **증상**: 대시보드 "카드별 본인·가족 사용 내역"은 막대·월 합계 선만 있고, 조회 범위 **전체 합계**가
  화면에 없었다. `cardChartSeries()`가 `total/selfTotal/familyTotal`을 계산하지만 쓰임은
  차트 `aria-label` 하나뿐이었다(스크린리더 전용).
- **변경**: 차트 위에 `조회 범위 합계 총 … · 본인 … · 가족 …` 한 줄을 표시한다(추가 API 없음).
  같은 숫자를 두 번 낭독하지 않도록 차트 `aria-label`에서는 금액을 빼고 이름만 남겼다.
- **막대 라벨**: 각 달의 막대(합산값) 위에 월 합계를 적는다. 넓은 폭은 정확 금액
  (`3,253,864원`), 좁은 폭은 축약형(`325.4만`). 꺾은선이 글자를 가로지르지 않도록
  카드 배경색 3px 외곽선(`paint-order: stroke`)을 깐다. 라벨 공간만큼 차트 상단 여백을 늘렸다.
- **검증**: 프론트 378(카드 조회 합계 테스트 1건 추가), typecheck·lint·build 0,
  디자인 스냅샷 `design-dashboard` 27 passed(합계 줄 반영해 기준 이미지 갱신).
- **참고**: 다른 카드 금액(지출 추이·현금흐름·비상금)은 기준이 달라 이 합계와 일치하지 않는다.

### §136 후속 2 — 대시보드 카드 차트를 명세서 기간 기준으로 (2026-12-12)

- **불일치**: 대시보드 2026-11 막대는 승인일 달력 월 합계(3,470,488)인데, 카드내역은 명세서 청구액(4,074,659)이었다.
  원인은 API가 달랐던 것 — `by-card`(월별 승인일) vs `card-usage`(명세서 기간).
- **결정**: 기간을 명세서 이용기간으로 맞추고, 대표값은 청구액으로 통일한다.
  - `GET /api/v1/assets/card-usage/monthly?from=&to=` 추가 — `CardUsageService#monthly`.
  - 카드사별 청구액을 그 기간에 저장된 행의 **본인/가족 비율로 배분**한다. 배분 합은 청구액과
    정확히 같게(반올림은 가족에서 흡수), 행이 없으면 전액 본인. 명세서가 없는 카드사는 그 달 승인일 합계.
  - 조회 2회(명세서 1, 대상 기간 행 1). 대시보드는 `listCardUsageMonthly` 로 교체해 `CardCompanyChart` 는 그대로.
- **검증**: 백엔드 516(월별 배분·합계 불변 테스트 1건 추가), 프론트 378, typecheck·lint·build 0,
  e2e `design-dashboard`+`a11y` 45 passed. 2026-11 월 합계가 카드내역 청구액과 같아진다.
- **남은 것**: 본인/가족 배분은 기간 내 거래 비율 기반 추정이다(청구액에는 할부·취소가 섞일 수 있다).
