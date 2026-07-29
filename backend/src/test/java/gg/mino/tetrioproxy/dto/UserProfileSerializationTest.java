package gg.mino.tetrioproxy.dto;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * TETR.IO는 소문자(gamesplayed 등)로 응답하지만, 우리 API는 프론트엔드가 기대하는
 * 카멜케이스(gamesPlayed)로 내보내야 한다. @JsonProperty를 잘못 쓰면 입력 이름이
 * 출력에도 그대로 새어나가는 회귀가 생기므로 이를 고정하는 테스트.
 */
class UserProfileSerializationTest {

	private final ObjectMapper objectMapper = new ObjectMapper();

	@Test
	void deserializesTetrioLowercaseFieldsAndSerializesAsCamelCase() throws Exception {
		String tetrioStyleJson = """
				{
				  "_id": "abc123",
				  "username": "bleax",
				  "role": "user",
				  "country": "KR",
				  "xp": 5170081.0,
				  "gamesplayed": 400,
				  "gameswon": 250,
				  "badges": [],
				  "league": {
				    "gamesplayed": 400,
				    "gameswon": 250,
				    "rating": 21345.6,
				    "rank": "s",
				    "bestrank": "s+",
				    "glicko": 1780,
				    "rd": 55,
				    "apm": 45.2,
				    "pps": 2.3,
				    "vs": 210.5,
				    "decaying": false
				  }
				}
				""";

		UserProfile profile = objectMapper.readValue(tetrioStyleJson, UserProfile.class);
		assertThat(profile.gamesPlayed()).isEqualTo(400);
		assertThat(profile.gamesWon()).isEqualTo(250);
		assertThat(profile.league().gamesPlayed()).isEqualTo(400);
		assertThat(profile.league().bestRank()).isEqualTo("s+");

		String outgoingJson = objectMapper.writeValueAsString(profile);
		JsonNode outgoing = objectMapper.readTree(outgoingJson);

		assertThat(outgoing.has("gamesPlayed")).isTrue();
		assertThat(outgoing.has("gamesWon")).isTrue();
		assertThat(outgoing.has("gamesplayed")).isFalse();
		assertThat(outgoing.has("gameswon")).isFalse();

		JsonNode leagueOut = outgoing.get("league");
		assertThat(leagueOut.has("gamesPlayed")).isTrue();
		assertThat(leagueOut.has("bestRank")).isTrue();
		assertThat(leagueOut.has("gamesplayed")).isFalse();
		assertThat(leagueOut.has("bestrank")).isFalse();
	}
}
