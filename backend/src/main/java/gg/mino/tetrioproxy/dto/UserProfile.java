package gg.mino.tetrioproxy.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record UserProfile(
		@JsonProperty("_id") String id,
		String username,
		String role,
		String country,
		double xp,
		@JsonProperty("gamesplayed") int gamesPlayed,
		@JsonProperty("gameswon") int gamesWon,
		List<Badge> badges,
		LeagueStats league
) {
}
