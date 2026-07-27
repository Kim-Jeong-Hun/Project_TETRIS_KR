package gg.mino.tetrioproxy.cache;

import com.fasterxml.jackson.databind.JsonNode;

public record CacheEntry(JsonNode data, long expiresAtMillis) {
}
