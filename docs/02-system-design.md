# 시스템 설계 — Tiny Second-hand Shopping Platform

전제: [요구사항 분석](01-requirements-analysis.md)에서 정의한 FR-1~7을 기준으로 설계한다.

## 1. 아키텍처 개요

- Client(React SPA) ↔ Backend(Spring Boot REST API + STOMP WebSocket) ↔ PostgreSQL
- **인증**: JWT (Access Token + Refresh Token)
  - Access Token: 만료 15분, 응답 바디로 전달 후 프론트에서 메모리에 보관(로컬스토리지 저장 지양 → XSS로 탈취 시 피해 축소)
  - Refresh Token: 만료 14일, `HttpOnly + Secure + SameSite=Strict` 쿠키로 저장, 서버 DB에 저장된 토큰과 대조(탈취/재사용 탐지 및 즉시 폐기 가능)
  - 모든 API 요청은 `Authorization: Bearer <accessToken>` 헤더로 인증
- **채팅**: STOMP over WebSocket
  - WebSocket 핸드셰이크(`/ws?token=...`) 단계에서 `HandshakeInterceptor`가 JWT를 검증 — 브라우저 WebSocket API가 커스텀 헤더를 지원하지 않아 쿼리 파라미터로 전달, 실패 시 업그레이드 전에 HTTP 401로 즉시 차단. 이후 STOMP `CONNECT`의 `ChannelInterceptor`는 핸드셰이크에서 검증된 사용자 정보만 신뢰
  - 전체 채팅: 앱 시작 시 자동 생성되는 GLOBAL `ChatRoom` 1개, 다른 방과 동일하게 `/topic/rooms/{roomId}`로 주소 지정 (모든 인증 사용자가 접근 가능)
  - 1:1 채팅: 유저쌍마다 생성되는 `ChatRoom`에 대해 `/topic/rooms/{roomId}` (당사자만 SUBSCRIBE 허용하도록 인터셉터에서 참여자 검증)
- **권한 체계**: `Role { USER, ADMIN }` 기반 RBAC + 리소스 소유자 검증(본인 상품/채팅/포인트만 접근)

## 2. ERD

```mermaid
erDiagram
    USER ||--o{ PRODUCT : sells
    USER ||--o{ REPORT : reports
    USER ||--o{ CHAT_ROOM_PARTICIPANT : joins
    USER ||--o{ CHAT_MESSAGE : sends
    USER ||--o{ POINT_TRANSACTION : "from/to"
    USER ||--o{ ADMIN_ACTION_LOG : performs
    USER ||--o{ REFRESH_TOKEN : owns
    CHAT_ROOM ||--o{ CHAT_ROOM_PARTICIPANT : has
    CHAT_ROOM ||--o{ CHAT_MESSAGE : contains

    USER {
        bigint id PK
        varchar username UK
        varchar password_hash
        varchar nickname
        text bio
        int points
        varchar role "USER, ADMIN"
        varchar status "ACTIVE, DORMANT, WITHDRAWN"
        timestamp created_at
    }
    PRODUCT {
        bigint id PK
        bigint seller_id FK
        varchar name
        int price
        text description
        varchar image_url
        varchar status "ON_SALE, BLOCKED"
        int report_count
        timestamp created_at
    }
    REPORT {
        bigint id PK
        bigint reporter_id FK
        varchar target_type "PRODUCT, USER"
        bigint target_id
        text reason
        timestamp created_at
    }
    CHAT_ROOM {
        bigint id PK
        varchar type "GLOBAL, DIRECT"
        timestamp created_at
    }
    CHAT_ROOM_PARTICIPANT {
        bigint id PK
        bigint room_id FK
        bigint user_id FK
        timestamp joined_at
    }
    CHAT_MESSAGE {
        bigint id PK
        bigint room_id FK
        bigint sender_id FK
        text content
        timestamp sent_at
    }
    POINT_TRANSACTION {
        bigint id PK
        varchar type "SIGNUP_GRANT, ADMIN_CHARGE, ADMIN_DEDUCT, TRANSFER"
        bigint from_user_id FK
        bigint to_user_id FK
        int amount
        int balance_after
        timestamp created_at
    }
    ADMIN_ACTION_LOG {
        bigint id PK
        bigint admin_id FK
        varchar action_type
        varchar target_type
        bigint target_id
        text detail
        timestamp created_at
    }
    REFRESH_TOKEN {
        bigint id PK
        bigint user_id FK
        varchar token_hash
        timestamp expires_at
        boolean revoked
    }
```

### 설계 노트
- `REPORT`에 `(reporter_id, target_type, target_id)` 유니크 제약 → 동일 대상 중복 신고로 임계치 조작 방지
- `PRODUCT.report_count`, `USER`(피신고 횟수는 REPORT 테이블 COUNT로 조회)는 신고 시 트리거/서비스 로직에서 갱신 후 임계치 도달 시 자동 상태 전환
- `POINT_TRANSACTION`은 불변 로그(수정/삭제 없음) — 송금 내역 위변조 방지
- `REFRESH_TOKEN`은 원문이 아닌 해시로 저장(탈취 DB 유출 시 재사용 방지)

## 3. API 설계

### FR-1 인증/회원
| Method | Endpoint | 설명 | 인증 |
|---|---|---|---|
| GET | /api/auth/check-username | 아이디 중복 확인 | - |
| POST | /api/auth/signup | 회원가입 (가입 시 기본 포인트 지급) | - |
| POST | /api/auth/login | 로그인 → Access/Refresh 발급 | - |
| POST | /api/auth/refresh | Refresh Token으로 Access 재발급 | Refresh Cookie |
| POST | /api/auth/logout | Refresh Token 폐기 | USER |
| GET | /api/users/{id} | 공개 프로필 조회 | - |
| GET | /api/users/me | 내 정보 조회 | USER |
| PATCH | /api/users/me | 소개글 수정 | USER |
| PATCH | /api/users/me/password | 비밀번호 변경 (현재 비밀번호 확인 필수) | USER |

### FR-2 / FR-6 상품 등록·조회·검색
| Method | Endpoint | 설명 | 인증 |
|---|---|---|---|
| POST | /api/products | 상품 등록 | USER |
| GET | /api/products?keyword=&minPrice=&maxPrice= | 목록 조회(이름만 반환) + 검색/필터 | - |
| GET | /api/products/{id} | 상세 조회 | - |
| PATCH | /api/products/{id} | 수정 (소유자만) | USER(owner) |
| DELETE | /api/products/{id} | 삭제 (소유자만) | USER(owner) |
| GET | /api/users/me/products | 내 상품 목록 | USER |
| POST | /api/products/images | 상품 이미지 업로드 (jpg/png/webp, 5MB 이하) | USER |

### FR-3 채팅
| Method/Type | Endpoint | 설명 | 인증 |
|---|---|---|---|
| GET | /api/chat/rooms | 내가 속한 채팅방 목록 | USER |
| POST | /api/chat/rooms/direct/{userId} | 1:1 채팅방 생성 또는 기존 방 조회 | USER |
| GET | /api/chat/rooms/{roomId}/messages?page= | 과거 메시지 페이징 조회 | USER(참여자) |
| STOMP SUBSCRIBE | /topic/rooms/{roomId} | 실시간 메시지 수신 | USER(참여자) |
| STOMP SEND | /app/rooms/{roomId}/send | 메시지 전송 | USER(참여자) |

### FR-4 신고/차단
| Method | Endpoint | 설명 | 인증 |
|---|---|---|---|
| POST | /api/reports | 상품/유저 신고 (사유 필수) | USER |
| GET | /api/admin/reports | 신고 목록 조회 | ADMIN |
| PATCH | /api/admin/reports/{id} | 신고 처리(반려/조치 기록) | ADMIN |

> 자동 차단/휴면 전환은 별도 관리자 API가 아니라, 신고 등록 서비스 로직 내에서 임계치 도달 시 즉시 수행된다.

### FR-5 포인트/송금
| Method | Endpoint | 설명 | 인증 |
|---|---|---|---|
| GET | /api/points/me | 잔액 및 거래내역 조회 | USER |
| POST | /api/points/transfer | 다른 유저에게 송금 | USER |
| POST | /api/admin/points/{userId}/charge | 포인트 충전 | ADMIN |
| POST | /api/admin/points/{userId}/deduct | 포인트 차감 | ADMIN |

### FR-7 관리자
| Method | Endpoint | 설명 | 인증 |
|---|---|---|---|
| GET | /api/admin/users | 회원 목록/검색 | ADMIN |
| PATCH | /api/admin/users/{id}/status | 상태 변경(휴면/해제/탈퇴) | ADMIN |
| GET | /api/admin/products | 상품 목록 | ADMIN |
| PATCH | /api/admin/products/{id}/status | 차단/차단해제 | ADMIN |
| DELETE | /api/admin/products/{id} | 강제 삭제 | ADMIN |
| GET | /api/admin/logs | 감사 로그 조회 | ADMIN |

## 4. 핵심 보안/동시성 설계

- **포인트 송금 동시성**: 송금은 하나의 `@Transactional` 메서드 안에서 두 `USER` row를 `SELECT ... FOR UPDATE`로 잠근 뒤 잔액을 검증·차감·증액한다. 데드락 방지를 위해 항상 `user_id`가 작은 쪽을 먼저 잠근다. 잔액 검증은 반드시 서버(DB 트랜잭션) 측에서 수행하고 클라이언트가 보낸 잔액 값은 신뢰하지 않는다.
- **IDOR 방지**: 상품 수정/삭제, 채팅방 조회, 포인트 조회 등 모든 소유자 기반 엔드포인트는 서비스 계층에서 `resource.ownerId == currentUser.id`를 명시적으로 검증한다(URL의 id만으로 접근 허용 금지).
- **관리자 API 분리**: `/api/admin/**` 경로는 Spring Security `FilterChain`에서 `ROLE_ADMIN`만 통과하도록 별도 체인으로 구성.
- **입력 검증**: DTO에 Bean Validation(`@NotBlank`, `@Size`, `@Positive` 등) 적용, 상품 이미지 업로드는 MIME 타입/확장자 화이트리스트 + 파일 크기 제한.
- **XSS**: 채팅 메시지·소개글 등 사용자 입력은 저장 시 그대로 저장하되 React가 기본적으로 이스케이프하여 렌더링(별도 `dangerouslySetInnerHTML` 사용 금지)하고, 서버 응답에도 이스케이프 처리를 신뢰하지 않고 프론트 렌더링 규칙으로 방어.
- **신고 남용 방지**: `REPORT` 유니크 제약 + 동일 유저의 짧은 시간 내 반복 신고 요청에 대한 rate limit(추후 구현).
- **감사 로그**: 모든 `ADMIN` 액션은 `AdminActionLog`에 기록, 삭제 불가.

## 5. 화면(페이지) 목록

- `/login`, `/signup`
- `/` 상품 목록(검색 포함)
- `/products/:id` 상품 상세
- `/products/new`, `/products/:id/edit`
- `/mypage` (프로필/소개글/비밀번호/내 상품/포인트 내역)
- `/chat` (전체 채팅 + 1:1 채팅방 목록/대화창)
- `/admin` (회원/상품/신고/로그 관리)

## 6. 미결 사항
- 신고 자동 차단 임계치 수치 → 구현 단계에서 상수로 정의(기본값 5, 설정으로 조정 가능하게)
