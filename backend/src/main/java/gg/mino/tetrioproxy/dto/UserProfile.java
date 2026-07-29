package gg.mino.tetrioproxy.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

// @JsonAlias는 역직렬화(TETR.IO -> 서버) 시에만 대체 이름을 허용하고,
// 직렬화(서버 -> 프론트엔드) 시에는 항상 카멜케이스 필드명을 그대로 사용한다.
@JsonIgnoreProperties(ignoreUnknown = true)
public record UserProfile(
		@JsonAlias("_id") String id,
		String username,
		String role,
		String country,
		double xp,
		@JsonAlias("gamesplayed") int gamesPlayed,
		@JsonAlias("gameswon") int gamesWon,
		List<Badge> badges,
		LeagueStats league
) {
}
