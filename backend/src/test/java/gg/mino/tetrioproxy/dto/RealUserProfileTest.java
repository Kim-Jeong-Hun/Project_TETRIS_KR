package gg.mino.tetrioproxy.dto;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 실제 GET /users/bleax 응답(엔벌로프의 data 부분)을 그대로 사용한 매핑 검증.
 * 필드 이름을 추측으로 정하지 않았음을 고정해 두기 위한 테스트다.
 */
class RealUserProfileTest {

	private final ObjectMapper objectMapper = new ObjectMapper();

	private static final String REAL_RESPONSE = """
			{
			  "_id": "62ff92a55a84da3b21b28816",
			  "username": "bleax",
			  "role": "user",
			  "ts": "2022-08-19T13:39:49.935Z",
			  "badges": [],
			  "xp": 5170081.568952391,
			  "gamesplayed": 2216,
			  "gameswon": 1115,
			  "gametime": 1305077.1928888925,
			  "country": "KR",
			  "badstanding": false,
			  "supporter": false,
			  "supporter_tier": 0,
			  "avatar_revision": 1782810274010,
			  "banner_revision": 1753602343887,
			  "connections": {
			    "discord": {
			      "id": "323105566962745356",
			      "username": "_bleax_",
			      "display_username": "_bleax_"
			    }
			  },
			  "friend_count": 22,
			  "achievements": [5, 4, 1],
			  "ar": 106,
			  "ar_counts": { "1": 1, "2": 3, "3": 4, "4": 3, "5": 9 },
			  "oldusernames": []
			}
			""";

	@Test
	void mapsEveryFieldWeDisplay() throws Exception {
		UserProfile profile = objectMapper.readValue(REAL_RESPONSE, UserProfile.class);

		assertThat(profile.id()).isEqualTo("62ff92a55a84da3b21b28816");
		assertThat(profile.username()).isEqualTo("bleax");
		assertThat(profile.country()).isEqualTo("KR");
		assertThat(profile.gamesPlayed()).isEqualTo(2216);
		assertThat(profile.gamesWon()).isEqualTo(1115);
		assertThat(profile.gameTime()).isEqualTo(1305077.1928888925);
		assertThat(profile.avatarRevision()).isEqualTo(1782810274010L);
		assertThat(profile.bannerRevision()).isEqualTo(1753602343887L);
		assertThat(profile.friendCount()).isEqualTo(22);
		assertThat(profile.ar()).isEqualTo(106);
		assertThat(profile.arCounts()).containsEntry("5", 9);
		assertThat(profile.supporter()).isFalse();
		assertThat(profile.supporterTier()).isZero();
		assertThat(profile.badStanding()).isFalse();
		assertThat(profile.ts()).isEqualTo("2022-08-19T13:39:49.935Z");
		assertThat(profile.connections().discord().displayUsername()).isEqualTo("_bleax_");
		assertThat(profile.oldUsernames()).isEmpty();
		assertThat(profile.badges()).isEmpty();
	}

	@Test
	void serializesOutgoingJsonAsCamelCase() throws Exception {
		UserProfile profile = objectMapper.readValue(REAL_RESPONSE, UserProfile.class);
		JsonNode out = objectMapper.readTree(objectMapper.writeValueAsString(profile));

		assertThat(out.has("gamesPlayed")).isTrue();
		assertThat(out.has("avatarRevision")).isTrue();
		assertThat(out.has("friendCount")).isTrue();
		assertThat(out.has("badStanding")).isTrue();
		// TETR.IO 쪽 표기가 그대로 새어나가면 안 된다.
		assertThat(out.has("gamesplayed")).isFalse();
		assertThat(out.has("avatar_revision")).isFalse();
		assertThat(out.has("friend_count")).isFalse();
		assertThat(out.get("connections").get("discord").has("displayUsername")).isTrue();
	}
}
