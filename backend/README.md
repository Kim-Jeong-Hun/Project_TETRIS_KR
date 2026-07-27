# tetrio-proxy

1단계(TETR.IO 한국어 전적 조회)를 위한 Tetra Channel API 프록시 + 캐싱 서버.

## 실행

```bash
./gradlew bootRun
```

기본 포트는 `8080`. `src/main/resources/application.yml`에서 CORS 허용 origin과
API 호출 속도(min-request-interval-ms)를 조정할 수 있다.

## API

```
GET /api/tetrio/users/{query}
```

`{query}`에 닉네임 또는 유저 ID를 넣으면 프로필 · 테트라 리그 스탯과 함께
40 라인 스프린트 / 블리츠 / 퀵 플레이 기록 원본을 반환한다.

## 빌드 / Docker

```bash
./gradlew build
docker build -t tetrio-proxy .
docker run -p 8080:8080 tetrio-proxy
```
