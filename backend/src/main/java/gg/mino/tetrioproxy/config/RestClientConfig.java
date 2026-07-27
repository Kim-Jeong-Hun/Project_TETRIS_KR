package gg.mino.tetrioproxy.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

	@Bean
	public RestClient tetrioRestClient(@Value("${app.tetrio.base-url}") String baseUrl) {
		return RestClient.builder()
				.baseUrl(baseUrl)
				.defaultHeader(HttpHeaders.USER_AGENT,
						"mino.gg-tetrio-proxy/0.1 (+https://github.com/kim-jeong-hun/project_tetris_kr)")
				.build();
	}
}
