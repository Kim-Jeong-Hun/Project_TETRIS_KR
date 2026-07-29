package gg.mino.tetrioproxy.dto;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.Map;

/**
 * @param profile   /users/:user 의 기본 프로필
 * @param league    테트라 리그 스탯. 현재 API에서는 프로필이 아니라
 *                  /users/:user/summaries/league 쪽에 들어 있다.
 * @param summaries 리그를 제외한 모드별 요약. key는 "zenith"(퀵 플레이) / "40l" / "blitz".
 *                  값은 TETR.IO 응답을 그대로 통과시킨 원본 JSON이다 — 정확한 필드
 *                  매핑은 실제 응답 확인 후 전용 DTO로 다듬을 예정.
 */
public record AggregatedUserResponse(
		UserProfile profile,
		LeagueStats league,
		Map<String, JsonNode> summaries
) {
}
