package gg.mino.tetrioproxy.controller;

import gg.mino.tetrioproxy.dto.AggregatedUserResponse;
import gg.mino.tetrioproxy.dto.LeaderboardEntry;
import gg.mino.tetrioproxy.dto.RankDistribution;
import gg.mino.tetrioproxy.service.TetrioService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tetrio")
public class TetrioController {

	private final TetrioService tetrioService;

	public TetrioController(TetrioService tetrioService) {
		this.tetrioService = tetrioService;
	}

	@GetMapping("/users/{query}")
	public AggregatedUserResponse getUser(@PathVariable String query) {
		return tetrioService.getAggregatedUser(query);
	}

	@GetMapping("/leaderboard/league")
	public List<LeaderboardEntry> getLeagueLeaderboard(
			@RequestParam(required = false) String country,
			@RequestParam(defaultValue = "50") int limit) {
		return tetrioService.getLeagueLeaderboard(country, limit);
	}

	@GetMapping("/league/ranks")
	public RankDistribution getLeagueRankDistribution() {
		return tetrioService.getLeagueRankDistribution();
	}
}
