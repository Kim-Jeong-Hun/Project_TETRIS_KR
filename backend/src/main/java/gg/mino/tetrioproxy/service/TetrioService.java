package gg.mino.tetrioproxy.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import gg.mino.tetrioproxy.client.TetrioApiClient;
import gg.mino.tetrioproxy.dto.AggregatedUserResponse;
import gg.mino.tetrioproxy.dto.LeaderboardEntry;
import gg.mino.tetrioproxy.dto.UserProfile;
import gg.mino.tetrioproxy.exception.TetrioApiException;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class TetrioService {

	// Tetra Channel API 문서에 명시된, 이 단계에서 다루는 게임 모드.
	private static final List<String> SUMMARY_MODES = List.of("40l", "blitz", "zenith");

	private final TetrioApiClient client;
	private final ObjectMapper objectMapper;

	public TetrioService(TetrioApiClient client, ObjectMapper objectMapper) {
		this.client = client;
		this.objectMapper = objectMapper;
	}

	public AggregatedUserResponse getAggregatedUser(String query) {
		String normalized = query.trim().toLowerCase();
		if (normalized.isEmpty()) {
			throw new TetrioApiException("닉네임 또는 유저 ID를 입력해 주세요.");
		}
		String encoded = URLEncoder.encode(normalized, StandardCharsets.UTF_8);

		JsonNode userData = client.fetchData("/users/" + encoded);
		UserProfile profile = parseProfile(userData);

		Map<String, JsonNode> summaries = new LinkedHashMap<>();
		for (String mode : SUMMARY_MODES) {
			try {
				summaries.put(mode, client.fetchData("/users/" + encoded + "/summaries/" + mode));
			} catch (TetrioApiException e) {
				// 해당 모드 기록이 없는 유저일 수 있으므로 전체 요청을 실패시키지 않는다.
				summaries.put(mode, null);
			}
		}

		return new AggregatedUserResponse(profile, summaries);
	}

	private UserProfile parseProfile(JsonNode data) {
		// API 버전에 따라 유저 객체가 data 바로 아래이거나 data.user 아래일 수 있어 방어적으로 처리한다.
		JsonNode userNode = data.has("user") ? data.get("user") : data;
		return objectMapper.convertValue(userNode, UserProfile.class);
	}

	/**
	 * 테트라 리그 국가별 리더보드. countryCode가 비어 있으면 전체 리더보드를 반환한다.
	 */
	public List<LeaderboardEntry> getLeagueLeaderboard(String countryCode, int limit) {
		int safeLimit = Math.min(Math.max(limit, 1), 100);
		StringBuilder path = new StringBuilder("/users/by/league?limit=").append(safeLimit);
		if (countryCode != null && !countryCode.isBlank()) {
			// TETR.IO는 국가 코드를 대문자(ISO 3166-1 alpha-2)로 저장/비교한다.
			path.append("&country=").append(URLEncoder.encode(countryCode.trim().toUpperCase(), StandardCharsets.UTF_8));
		}

		JsonNode data = client.fetchData(path.toString());
		// 응답이 { entries: [...] } 형태이거나 배열 자체일 수 있어 방어적으로 처리한다.
		JsonNode entriesNode = data.has("entries") ? data.get("entries") : data;

		List<LeaderboardEntry> entries = new ArrayList<>();
		if (entriesNode.isArray()) {
			for (JsonNode entryNode : entriesNode) {
				entries.add(objectMapper.convertValue(entryNode, LeaderboardEntry.class));
			}
		}
		return entries;
	}

	/**
	 * 테트라 리그 랭크 분포/컷오프. 정확한 필드 구조는 API 문서 검증 후
	 * 전용 DTO로 다듬을 예정이라 원본 JSON을 그대로 반환한다.
	 */
	public JsonNode getLeagueRankDistribution() {
		return client.fetchData("/labs/league_ranks");
	}
}
