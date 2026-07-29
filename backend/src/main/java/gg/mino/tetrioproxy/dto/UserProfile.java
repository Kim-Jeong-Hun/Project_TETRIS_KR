package gg.mino.tetrioproxy.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/**
 * @JsonAlias는 역직렬화(TETR.IO -> 서버) 시에만 대체 이름을 허용하고,
 * 직렬화(서버 -> 프론트엔드) 시에는 항상 카멜케이스 필드명을 그대로 사용한다.
 *
 * @param avatarRevision 아바타 갱신 번호. 0이거나 없으면 기본 아바타를 쓰는 유저이며,
 *                       값이 있으면 이미지 URL의 캐시 무효화 파라미터로 쓰인다.
 * @param bannerRevision 배너 갱신 번호. 배너는 서포터 전용 기능이라 없을 수 있다.
 * @param ts             계정 생성 시각 (ISO-8601)
 * @param ar             도전과제 점수 (Achievement Rating)
 * @param gameTime       총 플레이 시간(초). 집계하지 않으면 -1이 온다.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record UserProfile(
		@JsonAlias("_id") String id,
		String username,
		String role,
		String country,
		String bio,
		double xp,
		@JsonAlias("gamesplayed") int gamesPlayed,
		@JsonAlias("gameswon") int gamesWon,
		@JsonAlias("gametime") double gameTime,
		@JsonAlias("avatar_revision") Long avatarRevision,
		@JsonAlias("banner_revision") Long bannerRevision,
		@JsonAlias("friend_count") Integer friendCount,
		boolean supporter,
		boolean verified,
		String ts,
		Integer ar,
		List<Badge> badges,
		LeagueStats league
) {
}
