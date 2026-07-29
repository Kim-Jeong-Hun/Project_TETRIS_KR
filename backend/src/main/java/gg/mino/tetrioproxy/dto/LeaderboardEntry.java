package gg.mino.tetrioproxy.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record LeaderboardEntry(String username, String country, LeagueStats league) {
}
