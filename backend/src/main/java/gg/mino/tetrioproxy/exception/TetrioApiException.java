package gg.mino.tetrioproxy.exception;

public class TetrioApiException extends RuntimeException {

	public TetrioApiException(String message) {
		super(message);
	}

	public TetrioApiException(String message, Throwable cause) {
		super(message, cause);
	}
}
