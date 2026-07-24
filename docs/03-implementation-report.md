# 개발 보고서 (초안) — Tiny Second-hand Shopping Platform

> 이 문서는 PDF 변환 전 초안입니다. 프론트엔드(React) 구현 및 최종 체크리스트는 이후 갱신 예정입니다.

## 0. 개요

| 항목 | 내용 |
|---|---|
| 과제 | WHS 시큐어코딩 — Tiny Second-hand Shopping Platform |
| 기술 스택 | React(예정) + Spring Boot 4.1 (Java 17) + PostgreSQL 16 (Docker) |
| 저장소 | `whs-secure-coding-server/`(백엔드), `whs-secure-coding-web/`(프론트, 미착수), `docs/`(문서) |
| 현재 상태 | 백엔드 FR-1~7 전 기능 구현 및 실동작 검증 완료. 프론트엔드 미착수 |

---

## 1. 요구사항 분석

전체 내용은 [01-requirements-analysis.md](01-requirements-analysis.md) 참고. 핵심 요약:

- **이해관계자**: 비회원(열람만), 회원(거래 전반), 관리자(전체 관리)
- **필수 기능 (FR-1~4, 강의자료 24p 명세 포함)**: 회원가입/로그인, 상품 등록·조회, 사용자 간 소통(채팅), 악성 유저/상품 신고·자동 차단
- **자체 분석 기능 (FR-5~7)**: 포인트 송금, 상품 검색, 관리자 전체 관리
- **보안 비기능 요구사항**: 인증/인가, 입력 검증, 채팅 인가, 신고 남용 방지, 포인트 동시성, 관리자 감사 로그, 공통(HTTPS/CSRF/정보노출 최소화)

---

## 2. 시스템 설계

전체 내용은 [02-system-design.md](02-system-design.md) 참고. 핵심 요약:

- **아키텍처**: React SPA ↔ Spring Boot REST API + STOMP WebSocket ↔ PostgreSQL
- **인증**: JWT Access Token(15분, 응답 바디) + Refresh Token(14일, HttpOnly/Secure/SameSite=Strict 쿠키, DB엔 해시로만 저장)
- **ERD**: User, Product, Report, ChatRoom/ChatRoomParticipant/ChatMessage, PointTransaction, AdminActionLog, RefreshToken
- **API 설계**: FR별 REST 엔드포인트 + STOMP destination 명세

---

## 3. 구현

### 3.1 진행 순서 (커밋 히스토리)

| # | 커밋 | 내용 |
|---|---|---|
| 1 | `0e69911` | 요구사항 분석 문서 + 프로젝트/GitHub 협업 스캐폴딩 |
| 2 | `be75b04` | 시스템 설계 문서 |
| 3 | `f45a3bb` | Spring Boot 프로젝트 생성 + Docker(Postgres+백엔드) 개발 환경 |
| 4 | `fc62ac5` | **FR-1** 회원가입/로그인 (JWT) |
| 5 | `cd2b2e2` | **FR-2** 상품 등록/조회/검색 |
| 6 | `1ceeaf3` | **FR-3** 채팅 (전체 + 1:1, STOMP WebSocket) |
| 7 | `4536870` | **FR-4** 신고/자동 차단·휴면 + 관리자 신고 처리 |
| 8 | `41bfcf8` | **FR-5** 포인트 송금 + **FR-7** 관리자 전체 관리 |

FR-6(검색)은 FR-2 구현 시 `GET /api/products?keyword=&minPrice=&maxPrice=`로 함께 구현되었다.

### 3.2 기능별 구현 상세

#### FR-1. 회원가입/로그인
- `User` 엔티티(PostgreSQL `users` 테이블), 비밀번호는 BCrypt로 해싱하여 저장
- 로그인 시 Access/Refresh Token 발급. Refresh Token은 SHA-256 해시로 DB에 저장하고 원문은 쿠키로만 전달 — DB 유출 시에도 토큰 재사용 불가
- **로그인 5회 실패 시 5분간 계정 잠금**(`failedLoginAttempts`, `lockedUntil` 컬럼)
- `PATCH /api/users/me/password`로 비밀번호 변경, 변경 시 현재 비밀번호 재확인

#### FR-2. 상품 등록/조회/검색
- `Product` 엔티티, 목록 조회는 이름만 노출(명세 준수), 상세 조회 시 전체 정보 반환
- 이미지 업로드: 확장자(jpg/png/webp) + Content-Type 화이트리스트, 5MB 제한, UUID 파일명(경로 조작 방지), `/uploads/**`로 정적 서빙
- 소유자만 수정/삭제 가능(IDOR 방지, 서비스 계층에서 `sellerId == currentUser.id` 명시적 검증)
- 신고 누적으로 `BLOCKED` 상태가 된 상품은 소유자 외에는 조회/검색에서 숨김(404)

#### FR-3. 채팅 (전체 + 1:1)
- STOMP over WebSocket, 앱 시작 시 GLOBAL 채팅방 1개 자동 생성, 1:1 채팅방은 최초 대화 요청 시 생성
- **WebSocket 핸드셰이크 단계에서 JWT 검증**(`HandshakeInterceptor`) — 브라우저 WebSocket API가 커스텀 헤더를 지원하지 않아 쿼리 파라미터로 토큰 전달, 실패 시 업그레이드 전에 HTTP 401
- SUBSCRIBE 시점에 채팅방 접근 권한 검사(`ChannelInterceptor`) — REST 히스토리 조회와 동일한 권한 로직 재사용
- 메시지 내용 서버 측 검증(공백/2000자 초과 거부), 실패 시 발신자 개인 큐로만 에러 전달(다른 참여자에게 노출 안 됨)

#### FR-4. 신고/차단
- `Report` 엔티티에 `(reporterId, targetType, targetId)` 유니크 제약으로 중복 신고 차단
- 본인 상품/본인 계정 신고 차단
- **신고 5회 누적 시 자동 조치**: 상품 → `BLOCKED`, 유저 → `DORMANT`(이후 로그인 차단)
- 관리자 신고 처리(`PATCH /api/admin/reports/{id}`) 시 `AdminActionLog`에 감사 기록

#### FR-5. 포인트/송금
- `PointTransaction` 원장(가입 지급/관리자 충전·차감/송금 전부 불변 기록으로 남김)
- **송금 동시성 제어**: 두 `User` row를 `SELECT ... FOR UPDATE`로 잠그되 항상 `id` 오름차순으로 잠가 데드락 방지, 잔액 검증은 반드시 서버(락 이후)에서 수행
- 자기 자신 송금 차단, 이용 제한(비활성) 계정 간 송금 차단

#### FR-7. 관리자 전체 관리
- 회원 목록/검색/상태 변경(휴면·활성·탈퇴), 상품 목록(모든 상태)/상태 변경/강제 삭제, 포인트 충전/차감, 감사 로그 조회
- 모든 관리자 액션은 `AdminActionLog`에 기록(수정/삭제 불가한 로그)
- 최초 관리자 계정은 `.env`의 `ADMIN_USERNAME`/`ADMIN_PASSWORD`가 모두 설정된 경우 앱 시작 시 자동 생성(승격 API는 의도적으로 제공하지 않음 — 권한 상승 공격 표면 최소화)

### 3.3 공통 보안 조치

| 영역 | 조치 |
|---|---|
| 인증/세션 | BCrypt 해싱, JWT 단기 Access + 회전형 Refresh, Refresh는 해시 저장 |
| 인가 | 모든 소유자 기반 리소스에 서비스 계층 명시적 검증(IDOR 방지), `/api/admin/**`은 `ROLE_ADMIN` 전용 필터체인 |
| 입력 검증 | Bean Validation(`@NotBlank`, `@Positive`, `@Size` 등), 이미지 업로드 확장자/타입 화이트리스트 |
| 동시성 | 포인트 송금 비관적 락(데드락 방지 순서 고정) |
| 브루트포스 방지 | 로그인 5회 실패 시 5분 잠금 |
| 신고 남용 방지 | (신고자, 대상) 유니크 제약 |
| 감사 로그 | 모든 관리자 액션 `AdminActionLog`에 기록 |

---

## 4. 체크리스트 및 테스트

전 기능을 `docker compose up`으로 실제 기동한 뒤 curl / 자체 제작 STOMP 테스트 클라이언트(Node.js)로 검증했다. 자동화된 테스트 스위트(JUnit)는 아직 없음 — **유지보수 항목 참고**.

### 4.1 기능 체크리스트

| 기능 | 시나리오 | 결과 |
|---|---|---|
| 회원가입 | 정상 가입, 아이디 중복(409), 비밀번호 8자 미만 거부 | ✅ |
| 로그인 | 정상 로그인, 잘못된 비밀번호(401), 5회 실패 후 잠금(423) | ✅ |
| 인증 | 토큰 없이 보호 API 접근(401), 유효 토큰으로 접근(200) | ✅ |
| 상품 CRUD | 등록/조회/검색, 타인 상품 수정·삭제 시도(403) | ✅ |
| 이미지 업로드 | 정상 업로드(png), 비허용 확장자(.txt) 거부(400) | ✅ |
| 채팅 | JWT 인증 연결, 1:1 실시간 송수신, 잘못된 토큰 핸드셰이크 거부 | ✅ |
| 신고/차단 | 중복 신고(409), 자기 신고(400), 5회 신고 시 상품 자동 차단 / 유저 자동 휴면 | ✅ |
| 관리자 | 비관리자 접근 차단(403), 신고 처리, 회원/상품 상태 변경, 로그 조회 | ✅ |
| 송금 | 정상 송금, 자기 송금(400), 잔액 부족(400) | ✅ |
| 송금 동시성 | 잔액 100,000P에 15,000P씩 10건 동시 요청 → 정확히 6건만 성공, 잔액 음수 없음 | ✅ |

### 4.2 보안 체크리스트

- [x] 비밀번호 평문 저장 안 함 (BCrypt)
- [x] 인증 토큰이 로컬스토리지가 아닌 HttpOnly 쿠키(Refresh)로 관리됨
- [x] 모든 상태변경 API가 서버 측 소유권/권한 검증을 거침
- [x] SQL은 전부 JPA/JPQL 파라미터 바인딩 사용 (문자열 조합 쿼리 없음)
- [x] 파일 업로드에 확장자/MIME 화이트리스트 + 크기 제한 적용
- [x] 응답에 `X-Content-Type-Options: nosniff` 등 기본 보안 헤더 적용 (Spring Security 기본값)
- [x] 관리자 기능이 별도 권한 체계로 분리됨
- [ ] 이미지 업로드 시 실제 파일 시그니처(매직바이트) 검증 — 현재는 확장자/Content-Type만 검증 (§5.2 참고)
- [ ] HTTPS 적용 — 로컬 개발 환경이라 미적용, 배포 시 필요
- [ ] 자동화 테스트(JUnit/통합테스트) 부재 — 전부 수동 curl 검증

---

## 5. 개발 과정에서 발견한 보안 약점과 수정 내역

과제 요구사항에 따라, 구현 중 실제로 발견하고 수정한 보안/정합성 문제를 정리한다.

### 5.1 WebSocket 인증 실패가 클라이언트에 전달되지 않던 문제 (Critical)

- **증상**: STOMP `CONNECT` 프레임의 `Authorization` 헤더로 JWT를 검증하던 초기 구현에서, 잘못된 토큰으로 연결해도 서버가 **아무 응답 없이 연결을 열어둔 채 방치**했다. `ChannelInterceptor`에서 예외를 던져도 클라이언트에 `ERROR` 프레임이나 연결 종료가 전달되지 않아, 인증되지 않은 소켓이 조용히 살아있는 상태가 되었다.
- **원인**: 브라우저 WebSocket API는 핸드셰이크 요청에 커스텀 헤더를 설정할 수 없어 애초에 실제 배포 시에는 사용할 수 없는 방식이었고, 예외 기반 거부도 클라이언트에 신뢰성 있게 전달되지 않았다.
- **조치**: `HandshakeInterceptor`를 추가해 WebSocket 업그레이드 **이전**(HTTP 단계)에 쿼리 파라미터(`/ws?token=...`)로 JWT를 검증하도록 변경. 검증 실패 시 HTTP 401을 반환해 업그레이드 자체를 막았다. 이후 STOMP `CONNECT` 처리는 핸드셰이크에서 이미 검증된 사용자 정보만 신뢰한다.
- **검증**: 잘못된 토큰으로 연결 시도 시 `WebSocket` 객체가 `OPEN`에 도달하지 못하고 즉시 `error`/`readyState=CONNECTING`으로 실패하는 것을 확인.

### 5.2 SUBSCRIBE 인가 로직이 개인 큐까지 차단하던 문제

- **증상**: 채팅방 SUBSCRIBE 인가 검사를 모든 SUBSCRIBE 요청에 적용했더니, 에러 알림용 개인 큐(`/user/queue/errors`) 구독까지 "채팅방 접근 권한 없음"으로 차단됨.
- **조치**: 인가 검사 대상을 `/topic/rooms/`로 시작하는 destination에만 한정하도록 수정.

### 5.3 Spring Security 예외 응답이 항상 403으로 덮어써지던 문제

- **증상**: 회원가입 중복(409), 로그인 잠금(423) 등 서비스 계층에서 명시적으로 지정한 상태 코드가 실제 응답에서는 전부 403으로 나타남.
- **원인**: `ResponseStatusException`을 Spring MVC가 `response.sendError()`로 처리하는 과정에서 Tomcat이 `/error`로 내부 포워드를 수행하는데, 이 포워드 요청이 다시 Spring Security 필터 체인을 통과하면서 `/error` 경로가 별도로 허용되어 있지 않아 인가 실패로 403이 되고, 원래 상태 코드를 덮어썼다.
- **조치**: `SecurityConfig`에 `/error` 경로를 `permitAll`로 추가. 동시에 인증되지 않은 요청의 기본 응답이 403(Spring Security 기본 `Http403ForbiddenEntryPoint`)으로 나가던 것도 REST API 관례에 맞게 401을 반환하도록 커스텀 `AuthenticationEntryPoint`를 추가.

### 5.4 상품 검색이 키워드 없이 호출하면 500 에러

- **증상**: `GET /api/products` (키워드 파라미터 생략) 호출 시 `function lower(bytea) does not exist` PostgreSQL 오류로 500 발생. FR-2 구현 당시엔 항상 키워드를 포함해 테스트했기 때문에 발견하지 못하다가, FR-7 관리자 상품 목록 API를 테스트하며 뒤늦게 드러났다.
- **원인**: JPQL의 `:keyword is null or lower(...) like lower(concat('%', :keyword, '%'))` 패턴에서, `keyword`가 null이어도 `concat()` 표현식 자체는 타입 검사를 거치는데 PostgreSQL JDBC 드라이버가 null 파라미터의 타입을 추론하지 못해 `bytea`로 바인딩하면서 `lower(bytea)`가 실패했다.
- **조치**: `cast(:keyword as string)`으로 파라미터 타입을 명시해 해결.
- **교훈**: "옵셔널 파라미터 + null 허용 조건"의 파라미터화 쿼리는 null 값 케이스를 반드시 별도로 테스트해야 한다.

### 5.5 (설계 단계에서 사전 방어) 포인트 송금 동시성

- 버그는 아니지만, 설계 시점부터 인지하고 있던 동시성 위험(경쟁 조건으로 인한 잔액 음수/이중 지급)을 실제로 부하 테스트해 검증했다. 잔액 100,000P인 계정에 15,000P 송금 요청 10건을 동시에 보냈을 때, 비관적 락 없이 구현했다면 여러 건이 동시에 잔액을 읽어 중복 차감(레이스 컨디션)이 발생했을 것이다. `SELECT ... FOR UPDATE` + 오름차순 잠금 순서를 적용한 결과, 정확히 6건만 성공하고 4건은 잔액 부족으로 정상 거부되어 잔액이 음수가 되지 않음을 확인했다.

### 5.6 알려진 한계 (의도적으로 남겨둔 리스크)

- **이미지 업로드 매직바이트 미검증**: 확장자와 클라이언트가 선언한 `Content-Type`만 검사하고 실제 파일 시그니처는 검사하지 않는다. 둘 다 공격자가 조작 가능한 값이라, 이론적으로는 악성 파일을 이미지 확장자로 위장해 업로드할 수 있다. 다만 응답에 `X-Content-Type-Options: nosniff`가 적용되어 있어 브라우저가 선언된 Content-Type을 신뢰하고 실행하지 않으므로 실질적 위험(예: 저장형 XSS로 이어지는 MIME 스니핑)은 낮다고 판단해 이번 범위에서는 매직바이트 검증을 추가하지 않았다.
- **HTTPS 미적용**: 로컬 Docker 개발 환경이라 평문 HTTP로 통신한다. Refresh 쿠키의 `Secure` 속성은 최신 브라우저가 `localhost`를 보안 컨텍스트로 취급해 정상 동작하지만, 실제 배포 시에는 반드시 HTTPS로 전환해야 한다.

---

## 6. 유지보수 (향후 계획)

- **프론트엔드(React) 미착수** — 다음 단계로 진행 예정
- **자동화 테스트 부재**: 현재 모든 검증이 수동 curl/스크립트 기반. JUnit + `@SpringBootTest`/`@DataJpaTest` 기반 회귀 테스트 필요
- **DB 마이그레이션**: 현재 `hibernate.ddl-auto: update`로 스키마를 자동 관리 중 — 실 서비스 전환 시 Flyway/Liquibase로 버전 관리되는 마이그레이션 도입 권장
- **관리자 승격 플로우 부재**: 현재는 `.env` 기반 최초 1계정만 부트스트랩 가능. 필요 시 슈퍼관리자가 다른 유저를 관리자로 승격하는 기능 검토
- **신고 임계치 하드코딩**: 자동 차단/휴면 기준(5회)이 상수로 고정되어 있음 — 운영 데이터를 보고 조정 가능하도록 설정화 검토
- **이미지 업로드 매직바이트 검증** 추가 검토 (§5.6)
- **레이트 리미팅**: 신고/로그인 외의 일반 API에 대한 요청 제한은 아직 없음
