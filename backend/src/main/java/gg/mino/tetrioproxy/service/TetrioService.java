package gg.mino.tetrioproxy.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import gg.mino.tetrioproxy.client.TetrioApiClient;
import gg.mino.tetrioproxy.dto.AggregatedUserResponse;
import gg.mino.tetrioproxy.dto.LeaderboardEntry;
import gg.mino.tetrioproxy.dto.LeagueStats;
import gg.mino.tetrioproxy.dto.RankDistribution;
import gg.mino.tetrioproxy.dto.RankTier;
import gg.mino.tetrioproxy.dto.UserProfile;
import gg.mino.tetrioproxy.exception.TetrioApiException;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class TetrioService {

	// 리그를 제외하고 화면에 표시하는 모드. 순서가 곧 화면 표시 순서다.
	private static final List<String> SUMMARY_MODES = List.of("zenith", "40l", "blitz");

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

		// 모드별로 따로 부르지 않고 /summaries 한 번으로 전부 받는다.
		// API 호출 수가 줄어 "초당 1회" 매너 규칙을 지키기도 쉬워진다.
		JsonNode allSummaries;
		try {
			allSummaries = client.fetchData("/users/" + encoded + "/summaries");
		} catch (TetrioApiException e) {
			// 요약을 못 받아도 프로필만으로 화면을 그릴 수 있어야 한다.
			allSummaries = null;
		}

		Map<String, JsonNode> summaries = new LinkedHashMap<>();
		for (String mode : SUMMARY_MODES) {
			summaries.put(mode, allSummaries != null ? allSummaries.get(mode) : null);
		}

		return new AggregatedUserResponse(profile, extractLeague(allSummaries, profile), summaries);
	}

	/**
	 * 테트라 리그 스탯은 현재 API에서 /users/:user 가 아니라 요약 쪽에 들어 있다.
	 * 구버전 응답과의 호환을 위해 프로필 안에 있는 값도 대비책으로 둔다.
	 */
	private LeagueStats extractLeague(JsonNode allSummaries, UserProfile profile) {
		if (allSummaries != null) {
			JsonNode leagueNode = allSummaries.get("league");
			if (leagueNode != null && leagueNode.isObject()) {
				return objectMapper.convertValue(leagueNode, LeagueStats.class);
			}
		}
		return profile.league();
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
	 * 테트라 리그 랭크 분포/컷오프.
	 *
	 * 원본 응답은 등급 이름을 JSON "키"로 쓰는 구조(x+, x, u, ... 와 total이 한
	 * 객체에 섞여 있음)라 그대로 쓰기 불편하다. 여기서 등급 목록으로 펴서 반환한다.
	 * 정렬은 키 순서에 의존하지 않고 pos(순위) 기준으로 계산한다.
	 */
	public RankDistribution getLeagueRankDistribution() {
		JsonNode data = client.fetchData("/labs/league_ranks");
		// 응답이 { data: { total, "x+": {...} } } 로 한 겹 더 감싸져 오는 경우를 함께 처리한다.
		JsonNode ranksNode = data.has("data") ? data.get("data") : data;

		List<RankTier> tiers = new ArrayList<>();
		ranksNode.fields().forEachRemaining(entry -> {
			JsonNode value = entry.getValue();
			// "total" 같은 스칼라 필드는 등급이 아니므로 건너뛴다.
			if (value.isObject()) {
				tiers.add(toRankTier(entry.getKey(), value));
			}
		});
		tiers.sort(Comparator.comparingInt(RankTier::pos));

		return new RankDistribution(ranksNode.path("total").asInt(), tiers);
	}

	private RankTier toRankTier(String rank, JsonNode node) {
		return new RankTier(
				rank,
				node.path("pos").asInt(),
				node.path("percentile").asDouble(),
				node.path("tr").asDouble(),
				node.path("targettr").asDouble(),
				node.path("apm").asDouble(),
				node.path("pps").asDouble(),
				node.path("vs").asDouble(),
				node.path("count").asInt()
		);
	}
}
