# WHS Secure Coding — Tiny Second-hand Shopping Platform

시큐어코딩 실습 과제: 중고거래 플랫폼

## 기술 스택
- Frontend: React + Vite (`whs-secure-coding-web`)
- Backend: Spring Boot (`whs-secure-coding-server`)
- DB: PostgreSQL (Docker)

## 프로젝트 구조
```
.
├── whs-secure-coding-server/   # Spring Boot 백엔드
├── whs-secure-coding-web/      # React 프론트엔드
├── docs/                       # 요구사항 분석, 시스템 설계 등 문서
└── docker-compose.yml          # PostgreSQL + 백엔드 실행 환경
```

## 환경 설정 및 실행 방법

### 사전 요구사항
- Docker / Docker Compose
- (프론트엔드 개발 시) Node.js
- 로컬에 JDK를 설치하지 않아도 백엔드는 Docker 컨테이너(Maven 이미지) 안에서 빌드/실행된다.

### 백엔드 + DB 실행
```
cp .env.example .env   # 필요 시 값 수정
docker compose up
```
- PostgreSQL: localhost:5432
- Backend: http://localhost:8080 (헬스체크: `GET /api/health` → `{"status":"ok"}`)
- `whs-secure-coding-server/` 소스가 컨테이너에 마운트되어 있어 코드 저장 시 devtools가 자동 재시작한다.

### 프론트엔드 실행
```
cd whs-secure-coding-web
cp .env.example .env   # 필요 시 VITE_API_BASE_URL 수정
npm install
npm run dev
```
- http://localhost:5173 에서 접속
- 백엔드 `SecurityConfig`의 CORS 허용 origin 기본값이 `http://localhost:5173`이라 포트를 바꾸면 `CORS_ALLOWED_ORIGIN` 환경변수도 같이 맞춰야 한다.
- 관리자 계정: `.env`에 `ADMIN_USERNAME`/`ADMIN_PASSWORD`를 설정하면 백엔드 최초 기동 시 자동 생성된다.

## 문서
- [요구사항 분석](docs/01-requirements-analysis.md)
- [시스템 설계](docs/02-system-design.md)
- [개발 보고서(초안)](docs/03-implementation-report.md)
