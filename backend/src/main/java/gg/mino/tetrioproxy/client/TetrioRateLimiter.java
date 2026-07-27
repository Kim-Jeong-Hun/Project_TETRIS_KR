package gg.mino.tetrioproxy.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Tetra Channel API 매너 규칙(초당 1회 수준) 준수를 위한 최소 요청 간격 제어.
 * 단일 인스턴스 기준 전역 스로틀이며, 다중 인스턴스로 스케일 아웃 시 별도 분산 조율이 필요하다.
 */
@Component
public class TetrioRateLimiter {

	private final long minIntervalMillis;
	private long nextAllowedTimeMillis = 0L;

	public TetrioRateLimiter(@Value("${app.tetrio.min-request-interval-ms:1000}") long minIntervalMillis) {
		this.minIntervalMillis = minIntervalMillis;
	}

	public synchronized void acquire() {
		long now = System.currentTimeMillis();
		long waitMillis = nextAllowedTimeMillis - now;
		if (waitMillis > 0) {
			try {
				Thread.sleep(waitMillis);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			}
		}
		nextAllowedTimeMillis = Math.max(now, nextAllowedTimeMillis) + minIntervalMillis;
	}
}
