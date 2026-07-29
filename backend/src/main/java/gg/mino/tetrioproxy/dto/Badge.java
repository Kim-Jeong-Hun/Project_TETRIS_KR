package gg.mino.tetrioproxy.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * @param id    배지 식별자. 이미지 파일명으로도 쓰인다.
 * @param label 배지 설명
 * @param group 같은 계열 배지를 묶는 그룹 (없을 수 있음)
 * @param ts    획득 시각 (없을 수 있음)
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Badge(String id, String label, String group, String ts) {
}
