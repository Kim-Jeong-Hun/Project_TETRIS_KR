package gg.mino.tetrioproxy.dto;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * TETR.IO는 소문자(gamesplayed 등)로 응답하지만, 우리 API는 프론트엔드가 기대하는
 * 카멜케이스(gamesPlayed)로 내보내야 한다. @JsonProperty를 잘못 쓰면 입력 이름이
 * 출력에도 그대로 새어나가는 회귀가 생기므로 이를 고정하는 테스트.
 *
 * league.rating 필드는 실제 응답에서 "rating"이 아니라 "tr"로 온다 — 실제
 * ch.tetr.io 응답(아래 turtleEntryJson)에서 그대로 가져온 값으로 검증한다.
 */
class UserProfileSerializationTest {

	private final ObjectMapper objectMapper = new ObjectMapper();

	// 실제 GET /users/by/league?limit=20 응답의 1위 엔트리를 그대로 가져온 것.
	private static final String TURTLE_ENTRY_JSON = """
			{
			  "_id": "62296d5a07acc4e1283167da",
			  "username": "turtle",
			  "role": "user",
			  "xp": 26820351.185428962,
			  "league": {
			    "gamesplayed": 1011,
			    "gameswon": 768,
			    "glicko": 4100.318951602283,
			    "rd": 84.27184824886999,
			    "tr": 24671.353586983816,
			    "gxe": 99.9947699966788,
			    "rank": "x+",
			    "bestrank": "x+",
			    "apm": 182.32,
			    "pps": 3.14,
			    "vs": 360.69,
			    "decaying": false
			  },
			  "country": "KR"
			}
			""";

	@Test
	void deserializesTetrioLowercaseFieldsAndSerializesAsCamelCase() throws Exception {
		UserProfile profile = objectMapper.readValue(TURTLE_ENTRY_JSON, UserProfile.class);
		assertThat(profile.username()).isEqualTo("turtle");
		assertThat(profile.gamesPlayed()).isZero(); // 이 응답엔 최상위 gamesplayed가 없으므로 기본값
		assertThat(profile.league().gamesPlayed()).isEqualTo(1011);
		assertThat(profile.league().gamesWon()).isEqualTo(768);
		assertThat(profile.league().bestRank()).isEqualTo("x+");
		assertThat(profile.league().rating()).isEqualTo(24671.353586983816);

		String outgoingJson = objectMapper.writeValueAsString(profile);
		JsonNode outgoing = objectMapper.readTree(outgoingJson);

		JsonNode leagueOut = outgoing.get("league");
		assertThat(leagueOut.has("gamesPlayed")).isTrue();
		assertThat(leagueOut.has("bestRank")).isTrue();
		assertThat(leagueOut.has("rating")).isTrue();
		assertThat(leagueOut.has("gamesplayed")).isFalse();
		assertThat(leagueOut.has("bestrank")).isFalse();
		assertThat(leagueOut.has("tr")).isFalse();
	}

	@Test
	void deserializesLeaderboardEntryFromRealApiSample() throws Exception {
		LeaderboardEntry entry = objectMapper.readValue(TURTLE_ENTRY_JSON, LeaderboardEntry.class);
		assertThat(entry.username()).isEqualTo("turtle");
		assertThat(entry.country()).isEqualTo("KR");
		assertThat(entry.league().rating()).isEqualTo(24671.353586983816);
		assertThat(entry.league().rank()).isEqualTo("x+");
	}
}
