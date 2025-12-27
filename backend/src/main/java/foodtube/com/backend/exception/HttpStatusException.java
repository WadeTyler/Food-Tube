package foodtube.com.backend.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

import java.time.LocalDateTime;

@RequiredArgsConstructor
@Getter
public class HttpStatusException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	private final HttpStatusCode statusCode;

	private final String statusText;

	private final String message;

	private final LocalDateTime timestamp;

	public static HttpStatusException badRequest(String message) {
		return new HttpStatusException(HttpStatus.BAD_REQUEST, HttpStatus.BAD_REQUEST.getReasonPhrase(), message, LocalDateTime.now());
	}

	public static HttpStatusException unauthorized(String message) {
		return new HttpStatusException(HttpStatus.UNAUTHORIZED, HttpStatus.UNAUTHORIZED.getReasonPhrase(), message, LocalDateTime.now());
	}

	public static HttpStatusException forbidden(String message) {
		return new HttpStatusException(HttpStatus.FORBIDDEN, HttpStatus.FORBIDDEN.getReasonPhrase(), message, LocalDateTime.now());
	}

	public static HttpStatusException notFound(String message) {
		return new HttpStatusException(HttpStatus.NOT_FOUND, HttpStatus.NOT_FOUND.getReasonPhrase(), message, LocalDateTime.now());
	}

	public static HttpStatusException methodNotAllowed(String message) {
		return new HttpStatusException(HttpStatus.METHOD_NOT_ALLOWED, HttpStatus.METHOD_NOT_ALLOWED.getReasonPhrase(), message, LocalDateTime.now());
	}

	public static HttpStatusException conflict(String message) {
		return new HttpStatusException(HttpStatus.CONFLICT, HttpStatus.CONFLICT.getReasonPhrase(), message, LocalDateTime.now());
	}

	public static HttpStatusException unprocessableEntity(String message) {
		return new HttpStatusException(HttpStatus.UNPROCESSABLE_ENTITY, HttpStatus.UNPROCESSABLE_ENTITY.getReasonPhrase(), message, LocalDateTime.now());
	}

	public static HttpStatusException tooManyRequests(String message) {
		return new HttpStatusException(HttpStatus.TOO_MANY_REQUESTS, HttpStatus.TOO_MANY_REQUESTS.getReasonPhrase(), message, LocalDateTime.now());
	}

	public static HttpStatusException internalServerError(String message) {
		return new HttpStatusException(HttpStatus.INTERNAL_SERVER_ERROR, HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(), message, LocalDateTime.now());
	}

	public static HttpStatusException notImplemented(String message) {
		return new HttpStatusException(HttpStatus.NOT_IMPLEMENTED, HttpStatus.NOT_IMPLEMENTED.getReasonPhrase(), message, LocalDateTime.now());
	}

	public static HttpStatusException badGateway(String message) {
		return new HttpStatusException(HttpStatus.BAD_GATEWAY, HttpStatus.BAD_GATEWAY.getReasonPhrase(), message, LocalDateTime.now());
	}

	public static HttpStatusException serviceUnavailable(String message) {
		return new HttpStatusException(HttpStatus.SERVICE_UNAVAILABLE, HttpStatus.SERVICE_UNAVAILABLE.getReasonPhrase(), message, LocalDateTime.now());
	}

	public static HttpStatusException gatewayTimeout(String message) {
		return new HttpStatusException(HttpStatus.GATEWAY_TIMEOUT, HttpStatus.GATEWAY_TIMEOUT.getReasonPhrase(), message, LocalDateTime.now());
	}


}