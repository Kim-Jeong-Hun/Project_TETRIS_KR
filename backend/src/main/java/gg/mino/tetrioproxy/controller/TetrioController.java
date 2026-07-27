package gg.mino.tetrioproxy.controller;

import gg.mino.tetrioproxy.dto.AggregatedUserResponse;
import gg.mino.tetrioproxy.service.TetrioService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
