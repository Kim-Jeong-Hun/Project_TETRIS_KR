package gg.mino.tetrioproxy.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

// @JsonAlias는 역직렬화(TETR.IO -> 서버) 시에만 대체 이름을 허용하고,
// 직렬화(서버 -> 프론트엔드) 시에는 항상 카멜케이스 필드명을 그대로 사용한다.
// @JsonProperty를 쓰면 양방향에 같은 이름이 강제되어 프론트엔드로 나가는
// JSON도 TETR.IO의 소문자 표기를 따라가 버리는 문제가 있었다.
@JsonIgnoreProperties(ignoreUnknown = true)
public record LeagueStats(
		@JsonAlias("gamesplayed") int gamesPlayed,
		@JsonAlias("gameswon") int gamesWon,
		@JsonAlias("tr") double rating,
		String rank,
		@JsonAlias("bestrank") String bestRank,
		double glicko,
		double rd,
		double apm,
		double pps,
		double vs,
		boolean decaying
) {
}
