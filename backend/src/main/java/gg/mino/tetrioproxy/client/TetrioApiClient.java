package gg.mino.tetrioproxy.client;

import com.fasterxml.jackson.databind.JsonNode;
import gg.mino.tetrioproxy.cache.TetrioCache;
import gg.mino.tetrioproxy.exception.TetrioApiException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.UUID;

/**
 * Tetra Channel API 호출 어댑터. 캐싱과 요청 속도 제한을 이 계층에서 전담하고,
 * 응답 포맷(엔벌로프 구조)이 바뀌더라도 여기만 수정하면 되도록 격리한다.
 */
@Component
public class TetrioApiClient {

	private final RestClient restClient;
	private final TetrioRateLimiter rateLimiter;
	private final TetrioCache cache;
	private final String sessionId = UUID.randomUUID().toString();

	public TetrioApiClient(RestClient tetrioRestClient, TetrioRateLimiter rateLimiter, TetrioCache cache) {
		this.restClient = tetrioRestClient;
		this.rateLimiter = rateLimiter;
		this.cache = cache;
	}

	/**
	 * 주어진 경로(예: "/users/osk")를 호출해 응답 엔벌로프의 "data" 노드를 반환한다.
	 * cached_until이 지나지 않은 응답은 업스트림을 다시 부르지 않고 캐시에서 반환한다.
	 */
	public JsonNode fetchData(String path) {
		JsonNode cached = cache.get(path);
		if (cached != null) {
			return cached;
		}

		rateLimiter.acquire();
		JsonNode envelope;
		try {
			envelope = restClient.get()
					.uri(path)
					.header("X-Session-ID", sessionId)
					.exchange((request, response) -> response.bodyTo(JsonNode.class));
		} catch (RestClientException e) {
			throw new TetrioApiException("TETR.IO 서버에 연결할 수 없습니다.", e);
		}

		if (envelope == null) {
			throw new TetrioApiException("TETR.IO API 응답이 비어 있습니다.");
		}
		if (!envelope.path("success").asBoolean(false)) {
			throw new TetrioApiException(extractErrorMessage(envelope));
		}

		JsonNode data = envelope.path("data");
		long cachedUntil = envelope.path("cache").path("cached_until").asLong(0L);
		cache.put(path, data, cachedUntil);
		return data;
	}

	private String extractErrorMessage(JsonNode envelope) {
		JsonNode error = envelope.path("error");
		if (error.has("msg")) {
			return error.path("msg").asText("TETR.IO API 요청이 실패했습니다.");
		}
		if (error.isTextual()) {
			return error.asText();
		}
		return "TETR.IO API 요청이 실패했습니다.";
	}
}
