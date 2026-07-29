package gg.mino.tetrioproxy.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;
import java.util.Map;

/**
 * 필드 구성은 실제 GET /users/:user 응답을 확인해 맞춘 것이다.
 *
 * @JsonAlias는 역직렬화(TETR.IO -> 서버) 시에만 대체 이름을 허용하고,
 * 직렬화(서버 -> 프론트엔드) 시에는 항상 카멜케이스 필드명을 그대로 사용한다.
 *
 * @param avatarRevision 아바타 갱신 번호. 없거나 0이면 기본 아바타를 쓰는 유저이며,
 *                       값이 있으면 이미지 URL의 캐시 무효화 파라미터로 쓰인다.
 * @param bannerRevision 배너 갱신 번호. 배너는 서포터 전용 기능이라 없을 수 있다.
 * @param ts             계정 생성 시각 (ISO-8601)
 * @param gameTime       총 플레이 시간(초). 집계하지 않으면 -1이 온다.
 * @param ar             도전과제 점수 (Achievement Rating)
 * @param arCounts       도전과제 종류별 개수. 키는 등급(1~5)과 순위권 표기(t10, t100 등)가 섞여 있다.
 * @param badStanding    제재 등으로 계정 상태가 불량한 경우 true
 * @param supporterTier  서포터 등급. 0이면 서포터가 아니다.
 * @param oldUsernames   이전에 쓰던 닉네임 목록
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record UserProfile(
		@JsonAlias("_id") String id,
		String username,
		String role,
		String country,
		double xp,
		@JsonAlias("gamesplayed") int gamesPlayed,
		@JsonAlias("gameswon") int gamesWon,
		@JsonAlias("gametime") double gameTime,
		@JsonAlias("avatar_revision") Long avatarRevision,
		@JsonAlias("banner_revision") Long bannerRevision,
		@JsonAlias("friend_count") Integer friendCount,
		boolean supporter,
		@JsonAlias("supporter_tier") Integer supporterTier,
		@JsonAlias("badstanding") boolean badStanding,
		String ts,
		Integer ar,
		@JsonAlias("ar_counts") Map<String, Integer> arCounts,
		Connections connections,
		@JsonAlias("oldusernames") List<Object> oldUsernames,
		List<Badge> badges,
		LeagueStats league
) {
}
