package gg.mino.tetrioproxy.dto;

/**
 * 테트라 리그 랭크 한 등급의 분포·컷오프 정보.
 *
 * @param rank       랭크 이름 (x+, x, u, ss, ... d). 원본에서는 JSON 키였다.
 * @param pos        이 등급의 하한선에 해당하는 순위 (작을수록 상위)
 * @param percentile 상위 누적 비율 (0.002 = 상위 0.2%)
 * @param tr         이 등급 하한선의 실제 TR — 사실상의 컷오프
 * @param targetTr   TETR.IO가 목표로 잡은 명목 TR 기준선
 * @param count      이 등급에 속한 인원 수
 */
public record RankTier(
		String rank,
		int pos,
		double percentile,
		double tr,
		double targetTr,
		double apm,
		double pps,
		double vs,
		int count
) {
}
