package gg.mino.tetrioproxy.dto;

import java.util.List;

/**
 * @param total 랭크가 부여된 전체 인원 수
 * @param tiers 상위 랭크부터 정렬된 등급 목록
 */
public record RankDistribution(int total, List<RankTier> tiers) {
}
