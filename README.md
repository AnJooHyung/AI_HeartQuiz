# AI 마음코치 (HeartQuiz) - Backend

상황을 입력하면 AI가 상대방에게 보낼 질문을 만들고, 두 사람의 답변을 분석해서 감정 차이와 오해 지점을 리포트로 보여주는 관계 소통 서비스입니다.

- 진행 기간: 2025.12 ~ 2026.02
- 팀 구성: Backend 2명, Frontend 1명, AI 1명
- 담당: Backend (백엔드 코드 대부분 작성, API 23개)
- 원본 저장소: [AI-HeartQuiz/BackEnd](https://github.com/AI-HeartQuiz/BackEnd)

## 기술 스택

- Java 21, Spring Boot 4
- Spring Security, JWT (jjwt)
- Spring Data JPA, MySQL
- OpenAI 기반 AI 서버 연동

## 주요 기능

- 회원가입/로그인 (JWT, BCrypt)
- 닉네임 검색으로 친구 요청·수락
- 상황을 채팅하듯 입력하면 AI가 상대에게 보낼 질문 생성
- 초대 링크로 상대방을 세션에 초대하고 답변 받기
- 두 사람의 답변을 분석한 감정 이해 리포트 생성·조회
- 알림 (읽음 처리)

## 패키지 구조

```
com.heartquiz.api
├── ai        # AI 서버 연동 (AiClient 인터페이스, 요청/응답 DTO)
├── security  # JWT 인증 필터, 보안 설정
├── user      # 회원가입, 로그인
├── friend / notification
├── session   # 질문 세션
├── chat      # 상황 입력, 꼬리질문
├── question / answer / invite / report
└── common    # 공통 응답, 전역 예외 처리
```

## 내가 해결한 문제

**1. 권한 검사가 빠져서 다른 사람의 리포트를 볼 수 있던 문제**

리포트 조회 API가 요청한 사람이 세션 참여자인지 확인하지 않아서, sessionId만 바꾸면 다른 사람의 상담 리포트를 볼 수 있었습니다. API를 하나씩 확인해보니 같은 문제가 4곳에 있었습니다. API마다 따로 검사를 넣으면 또 빠질 수 있다고 생각해서 `SessionService.requireParticipant()`로 검사를 한 곳에 모았고, 권한이 없으면 403을 반환하도록 했습니다. 참여자는 통과하고 다른 사용자는 막히는지 확인하는 테스트도 작성했습니다.

**2. 리포트를 다시 요청하면 AI를 또 호출하는 문제**

리포트는 세션 하나에 하나면 충분해서, 이미 만들어진 리포트가 있으면 DB에서 바로 반환하고 없을 때만 AI를 호출하도록 했습니다. 중복 저장을 막기 위해 sessionId에 유니크 제약도 걸었습니다.

**3. DB 비밀번호가 코드에 그대로 올라가 있던 문제**

설정 파일에 있던 DB 비밀번호와 JWT 시크릿을 환경변수로 옮기고, 커밋 기록에서도 지웠습니다.

## 실행 방법

MySQL에 `heartquiz` 데이터베이스를 만들고 환경변수를 설정한 뒤 실행합니다.

```bash
export DB_USERNAME=root
export DB_PASSWORD=비밀번호
export JWT_SECRET=32자 이상의 시크릿 문자열

./gradlew bootRun
```

테스트

```bash
./gradlew test
```
