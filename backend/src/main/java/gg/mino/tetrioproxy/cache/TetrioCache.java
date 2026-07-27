package gg.mino.tetrioproxy.cache;

import com.fasterxml.jackson.databind.JsonNode;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.Expiry;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * TETR.IO 응답의 cache.cached_until 값을 그대로 TTL로 사용하는 캐시.
 * 항목마다 만료 시각이 다르므로 Caffeine의 커스텀 Expiry로 구현한다.
 */
@Component
public class TetrioCache {

	// cached_until이 없거나 과거 시각일 때 최소한으로 적용할 안전장치용 TTL.
	private static final long FALLBACK_TTL_MILLIS = 30_000L;

	private final Cache<String, CacheEntry> cache = Caffeine.newBuilder()
			.maximumSize(5_000)
			.expireAfter(new Expiry<String, CacheEntry>() {
				@Override
				public long expireAfterCreate(String key, CacheEntry value, long currentTime) {
					long remaining = value.expiresAtMillis() - System.currentTimeMillis();
					return TimeUnit.MILLISECONDS.toNanos(Math.max(remaining, FALLBACK_TTL_MILLIS));
				}

				@Override
				public long expireAfterUpdate(String key, CacheEntry value, long currentTime, long currentDuration) {
					return expireAfterCreate(key, value, currentTime);
				}

				@Override
				public long expireAfterRead(String key, CacheEntry value, long currentTime, long currentDuration) {
					return currentDuration;
				}
			})
			.build();

	public JsonNode get(String key) {
		CacheEntry entry = cache.getIfPresent(key);
		return entry != null ? entry.data() : null;
	}

	public void put(String key, JsonNode data, long expiresAtMillis) {
		cache.put(key, new CacheEntry(data, expiresAtMillis));
	}
}
