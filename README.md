# Dear Native

AI가 영어 일기를 자연스러운 문장으로 교정해주는 Spring Boot 기반 웹 애플리케이션입니다.

사용자는 영어로 일기를 작성하고, AI 교정을 요청해 더 자연스러운 표현과 문법 피드백을 확인할 수 있습니다. 별도 프론트엔드 앱 없이 Spring Boot와 Thymeleaf만으로 화면과 서버 기능을 함께 구성했습니다.

## 프로젝트 개요

| 항목 | 내용 |
| --- | --- |
| 프로젝트명 | Dear Native |
| 목적 | 영어 일기 작성과 AI 문장 교정을 통한 영어 학습 보조 |
| 형태 | Spring Boot + Thymeleaf 서버 사이드 렌더링 웹앱 |
| 배포 구조 | Render Web Service + Neon PostgreSQL |
| 주요 사용자 흐름 | 회원가입 → 로그인 → 일기 작성 → AI 교정 → 결과 확인 |

## 주요 기능

- 회원가입, 로그인, 로그아웃
- 로그인 사용자 기준 일기 CRUD
- AI 문장 교정 요청
- 교정 결과 DB 저장
- 원문과 AI 교정 결과 분리 표시
- 문법 포인트와 추천 표현 저장 및 조회
- 모바일 앱처럼 사용할 수 있는 반응형 Thymeleaf UI
- PostgreSQL 운영 DB와 H2 local profile 지원

## 화면 구성

- 로그인 화면
- 회원가입 화면
- 일기 목록 화면
- 새 일기 작성 화면
- 일기 상세 화면
- 일기 수정 화면

UI는 `src/main/resources/static/css/app.css`에서 관리하며, 삭제 확인, AI 교정 버튼 로딩 문구, textarea 글자 수 표시는 `src/main/resources/static/js/app.js`에서 최소한으로 처리합니다.

## 기술 스택

### Backend

- Java 17
- Spring Boot 3.3.5
- Spring Web
- Spring Data JPA
- Spring Security
- Validation
- Lombok

### View

- Thymeleaf
- HTML
- CSS
- JavaScript

### Database

- PostgreSQL
- H2 local profile

### AI

- Gemini API 연동 구조
- API Key가 없거나 호출 실패 시 mock correction fallback

### Deploy

- Docker
- Render Web Service
- Neon PostgreSQL

## 아키텍처

```text
Browser
  ↓
Spring Boot Web Service
  ├─ Spring Security
  ├─ Thymeleaf Templates
  ├─ DiaryController / AuthController
  ├─ DiaryService / UserService
  ├─ GeminiClient
  ↓
PostgreSQL
```

배포 환경에서는 다음 구조로 동작합니다.

```text
사용자 브라우저
→ Render에 배포된 Spring Boot + Thymeleaf 서버
→ Neon PostgreSQL
→ Gemini API
```

## 핵심 구현 포인트

- Spring Security 기반 세션 로그인 구현
- BCrypt를 사용한 비밀번호 암호화
- 로그인 사용자 기준 일기 접근 제어
- JPA 연관관계를 사용한 사용자별 일기 관리
- AI 교정 결과를 일기 상세 데이터와 함께 저장
- 원문 수정 시 기존 교정 결과 초기화
- 운영 환경 설정을 환경변수 기반으로 분리
- Render 배포를 위한 Docker multi-stage build 구성
- Thymeleaf 기반 화면을 모바일 앱 형태의 카드 UI로 개선

## 주요 URL

| Method | URL | 설명 |
| --- | --- | --- |
| GET | `/signup` | 회원가입 화면 |
| POST | `/signup` | 회원가입 처리 |
| GET | `/login` | 로그인 화면 |
| POST | `/login` | 로그인 처리 |
| POST | `/logout` | 로그아웃 |
| GET | `/diaries` | 일기 목록 |
| GET | `/diaries/new` | 일기 작성 화면 |
| POST | `/diaries` | 일기 저장 |
| GET | `/diaries/{id}` | 일기 상세 |
| GET | `/diaries/{id}/edit` | 일기 수정 화면 |
| POST | `/diaries/{id}/edit` | 일기 수정 |
| POST | `/diaries/{id}/delete` | 일기 삭제 |
| POST | `/diaries/{id}/correct` | AI 문장 교정 및 결과 저장 |
| POST | `/diaries/analyze` | 텍스트 분석 API |
| GET | `/health` | 상태 확인 |

## ERD 요약

```text
users
  └─ diary
       ├─ grammar_point
       └─ useful_expression
```

### users

| 컬럼 | 설명 |
| --- | --- |
| id | PK |
| email | 로그인 이메일 |
| password | BCrypt 암호화 비밀번호 |
| nickname | 닉네임 |
| created_at | 가입 일시 |

### diary

| 컬럼 | 설명 |
| --- | --- |
| id | PK |
| user_id | users FK |
| title | 일기 제목 |
| extracted_text | 원문 |
| corrected_text | AI 교정 결과 |
| natural_version | 자연스러운 표현 |
| summary_ko | 한국어 요약 |
| created_at | 작성 일시 |
| updated_at | 수정 일시 |

### grammar_point / useful_expression

AI 교정 과정에서 생성된 문법 설명과 추천 표현을 저장합니다.

## 로컬 실행

### H2 local profile

PostgreSQL 없이 빠르게 실행할 때 사용합니다.

```powershell
.\gradlew.bat bootRun --args='--spring.profiles.active=local'
```

H2 Console:

```text
http://localhost:8080/h2-console
JDBC URL: jdbc:h2:mem:dear_native_agent
User Name: sa
Password:
```

### PostgreSQL 실행

로컬 PostgreSQL 또는 Docker PostgreSQL을 준비한 뒤 환경변수를 설정합니다.

Windows PowerShell:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/dear_native"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="postgres"
$env:GEMINI_API_KEY="your-gemini-api-key"

.\gradlew.bat bootRun
```

Windows CMD:

```cmd
set DB_URL=jdbc:postgresql://localhost:5432/dear_native
set DB_USERNAME=postgres
set DB_PASSWORD=postgres
set GEMINI_API_KEY=your-gemini-api-key

gradlew.bat bootRun
```

기본 로컬 PostgreSQL fallback 값:

```text
DB_URL=jdbc:postgresql://localhost:5432/diarydb
DB_USERNAME=diaryuser
DB_PASSWORD=diarypass
```

## 빌드 및 테스트

```cmd
gradlew.bat clean bootJar
gradlew.bat test
```

## Docker

이미지 빌드:

```cmd
docker build -t dear-native-agent .
```

컨테이너 실행 예시:

```cmd
docker run --rm -p 8080:8080 -e DB_URL=jdbc:postgresql://host.docker.internal:5432/dear_native -e DB_USERNAME=postgres -e DB_PASSWORD=postgres -e GEMINI_API_KEY=your-gemini-api-key dear-native-agent
```

## 배포

### Neon PostgreSQL

1. Neon 프로젝트를 생성합니다.
2. PostgreSQL Database를 생성합니다.
3. Connection string을 확인합니다.
4. username, password, host, database name을 확인합니다.
5. Spring Boot용 JDBC URL로 변환합니다.

```text
Neon URL:
postgresql://<neon-username>:<neon-password>@<neon-host>/<db-name>?sslmode=require

Spring Boot DB_URL:
jdbc:postgresql://<neon-host>/<db-name>?sslmode=require
```

Neon은 SSL 연결이 필요할 수 있으므로 `DB_URL`에 `sslmode=require`를 포함합니다.

### Render Web Service

1. GitHub repository에 프로젝트를 push합니다.
2. Render Dashboard에서 `New Web Service`를 생성합니다.
3. GitHub repository를 연결합니다.
4. Dockerfile 기반 배포를 선택합니다.
5. 환경변수를 등록합니다.
6. Deploy를 실행합니다.
7. 배포 URL에서 기능을 확인합니다.

Render 환경변수:

```text
SPRING_PROFILES_ACTIVE=prod
DB_URL=jdbc:postgresql://<neon-host>/<db-name>?sslmode=require
DB_USERNAME=<neon-username>
DB_PASSWORD=<neon-password>
GEMINI_API_KEY=<gemini-api-key>
GEMINI_MODEL=gemini-3.1-flash-lite
```

Render는 `PORT` 환경변수를 자동으로 제공합니다. 애플리케이션은 `${PORT:8080}` 설정을 사용합니다.

## 배포 후 확인 체크리스트

1. 배포 URL 접속
2. 회원가입
3. 로그인
4. 일기 작성
5. 일기 목록 조회
6. 일기 상세 조회
7. AI 문장 교정
8. 교정 결과 화면 표시 확인
9. 교정 결과 DB 저장 확인
10. 일기 수정
11. 일기 삭제
12. 로그아웃
13. 로그아웃 후 `/diaries` 접근 제한 확인

## 환경변수

| 이름 | 설명 | 예시 |
| --- | --- | --- |
| `SPRING_PROFILES_ACTIVE` | 실행 profile | `prod` |
| `PORT` | 서버 포트, Render가 자동 제공 | `8080` |
| `DB_URL` | PostgreSQL JDBC URL | `jdbc:postgresql://host/db?sslmode=require` |
| `DB_USERNAME` | DB 사용자명 | `username` |
| `DB_PASSWORD` | DB 비밀번호 | `password` |
| `GEMINI_API_KEY` | Gemini API Key | `your-gemini-api-key` |
| `GEMINI_MODEL` | Gemini 모델명 | `gemini-3.1-flash-lite` |

## 민감정보 관리

다음 값은 GitHub에 커밋하지 않습니다.

- `.env`
- `application-secret.yml`
- 실제 DB 비밀번호
- Neon 접속 정보
- API Key

`.gitignore`와 `.dockerignore`에 민감정보와 빌드 산출물이 포함되지 않도록 설정했습니다.
