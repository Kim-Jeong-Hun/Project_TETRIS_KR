package gg.mino.tetrioproxy.dto;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.Map;

/**
 * summaries의 key는 "40l" / "blitz" / "zenith" (Quick Play).
 * 값은 TETR.IO 응답을 그대로 통과시킨 원본 JSON이다 — 정확한 필드 매핑은
 * 실제 API 문서 검증 후 전용 DTO로 다듬을 예정 (README 1단계 후속 작업).
 */
public record AggregatedUserResponse(UserProfile profile, Map<String, JsonNode> summaries) {
}
