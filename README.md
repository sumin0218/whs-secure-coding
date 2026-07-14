# WHS Secure Coding — Tiny Second-hand Shopping Platform

시큐어코딩 실습 과제: 중고거래 플랫폼

## 기술 스택
- Frontend: React (`whs-secure-coding-web`)
- Backend: Spring Boot (`whs-secure-coding-server`)
- DB: PostgreSQL (Docker)

## 프로젝트 구조
```
.
├── whs-secure-coding-server/   # Spring Boot 백엔드
├── whs-secure-coding-web/      # React 프론트엔드
├── docs/                       # 요구사항 분석, 시스템 설계 등 문서
└── docker/                     # docker-compose 등 인프라 설정
```

## 환경 설정 및 실행 방법
> TODO: 개발 진행되는 대로 채워넣을 것

### 사전 요구사항
- Node.js
- JDK
- Docker / Docker Compose

### 실행
```
# DB
docker compose up -d

# Backend
cd whs-secure-coding-server
./mvnw spring-boot:run

# Frontend
cd whs-secure-coding-web
npm install
npm start
```

## 문서
- [요구사항 분석](docs/01-requirements-analysis.md)
