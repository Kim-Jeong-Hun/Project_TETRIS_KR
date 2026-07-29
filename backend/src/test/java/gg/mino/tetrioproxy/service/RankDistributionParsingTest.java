package gg.mino.tetrioproxy.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import gg.mino.tetrioproxy.cache.TetrioCache;
import gg.mino.tetrioproxy.client.TetrioApiClient;
import gg.mino.tetrioproxy.dto.RankDistribution;
import gg.mino.tetrioproxy.dto.RankTier;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 실제 GET /labs/league_ranks 응답 일부를 그대로 사용해, 등급 이름이 JSON "키"로
 * 오는 구조를 목록으로 펴는 로직과 상위 랭크 우선 정렬을 검증한다.
 */
class RankDistributionParsingTest {

	private final ObjectMapper objectMapper = new ObjectMapper();

	// 실제 응답에서 발췌 (키 순서를 일부러 뒤섞어 정렬이 키 순서에 의존하지 않음을 확인).
	private static final String REAL_SAMPLE = """
			{
			  "total": 35655,
			  "d": { "pos": 35655, "percentile": 1, "tr": 3.9898779297156377, "targettr": 0,
			         "apm": 6.828447256454564, "pps": 0.7055437266033404, "vs": 13.950301805438084, "count": 877 },
			  "x+": { "pos": 71, "percentile": 0.002, "tr": 24051.093109315032, "targettr": 24000,
			          "apm": 168.9717286643486, "pps": 3.274532861929696, "vs": 338.6822725690288, "count": 73 },
			  "ss": { "pos": 3922, "percentile": 0.11, "tr": 18339.902977800182, "targettr": 18000,
			          "apm": 70.20171211319061, "pps": 1.9512997078046936, "vs": 146.44043151421994, "count": 2169 },
			  "x": { "pos": 356, "percentile": 0.01, "tr": 22758.49903343472, "targettr": 22500,
			         "apm": 131.55937197548397, "pps": 2.8261110816473223, "vs": 267.4612205840643, "count": 301 }
			}
			""";

	private TetrioService serviceReturning(String json) throws Exception {
		JsonNode node = objectMapper.readTree(json);
		TetrioApiClient client = mock(TetrioApiClient.class);
		when(client.fetchData(anyString())).thenReturn(node);
		return new TetrioService(client, objectMapper);
	}

	@Test
	void flattensRankKeysIntoSortedTiers() throws Exception {
		RankDistribution distribution = serviceReturning(REAL_SAMPLE).getLeagueRankDistribution();

		assertThat(distribution.total()).isEqualTo(35655);

		// total은 등급이 아니므로 제외되어야 한다.
		assertThat(distribution.tiers()).extracting(RankTier::rank)
				.containsExactly("x+", "x", "ss", "d");

		RankTier top = distribution.tiers().get(0);
		assertThat(top.rank()).isEqualTo("x+");
		assertThat(top.count()).isEqualTo(73);
		assertThat(top.tr()).isEqualTo(24051.093109315032);
		assertThat(top.targetTr()).isEqualTo(24000);
		assertThat(top.percentile()).isEqualTo(0.002);
	}

	@Test
	void unwrapsNestedDataObject() throws Exception {
		// 응답이 { "data": { ... } } 로 한 겹 더 감싸여 오는 경우도 처리해야 한다.
		String wrapped = "{\"_id\":\"abc\",\"s\":\"league_ranks\",\"data\":" + REAL_SAMPLE + "}";
		RankDistribution distribution = serviceReturning(wrapped).getLeagueRankDistribution();

		assertThat(distribution.total()).isEqualTo(35655);
		assertThat(distribution.tiers()).hasSize(4);
		assertThat(distribution.tiers().get(0).rank()).isEqualTo("x+");
	}
}
