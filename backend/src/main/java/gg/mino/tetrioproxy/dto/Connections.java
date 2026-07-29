package gg.mino.tetrioproxy.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * 유저가 TETR.IO 계정에 연결한 외부 서비스. 연결하지 않았으면 해당 필드가 비어 있다.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Connections(Discord discord) {

	@JsonIgnoreProperties(ignoreUnknown = true)
	public record Discord(
			String id,
			String username,
			@JsonAlias("display_username") String displayUsername
	) {
	}
}
