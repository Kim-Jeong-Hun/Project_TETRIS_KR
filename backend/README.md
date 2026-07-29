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
GET /api/tetrio/leaderboard/league?country={countryCode}&limit={n}
GET /api/tetrio/league/ranks
```

- `/users/{query}`: 닉네임 또는 유저 ID로 프로필 · 테트라 리그 스탯과 함께
  40 라인 스프린트 / 블리츠 / 퀵 플레이 기록 원본을 반환한다.
- `/leaderboard/league`: 국가별(기본 전체) 테트라 리그 리더보드. `country`는
  생략 가능(전체), `limit`은 기본 50, 최대 100.
- `/league/ranks`: 랭크 분포/컷오프. 등급 이름을 JSON 키로 쓰는 원본 구조를
  `{ total, tiers: [...] }` 형태의 목록으로 펴서 반환한다 (상위 랭크 순 정렬).

## 빌드 / Docker

```bash
./gradlew build
docker build -t tetrio-proxy .
docker run -p 8080:8080 tetrio-proxy
```
