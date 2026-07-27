package gg.mino.tetrioproxy.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record LeagueStats(
		@JsonProperty("gamesplayed") int gamesPlayed,
		@JsonProperty("gameswon") int gamesWon,
		double rating,
		String rank,
		@JsonProperty("bestrank") String bestRank,
		double glicko,
		double rd,
		double apm,
		double pps,
		double vs,
		boolean decaying
) {
}
