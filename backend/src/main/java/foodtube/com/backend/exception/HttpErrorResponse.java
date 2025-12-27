package foodtube.com.backend.exception;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

public record HttpErrorResponse(
		int status,
		String detail,
		String message,
		LocalDateTime timestamp
) {

	public static HttpErrorResponse from(HttpStatusException e, boolean isProd) {
		String message = isProd && e.getStatusCode().is5xxServerError() ? "Internal Server Error" : e.getMessage();

		return new HttpErrorResponse(e.getStatusCode().value(),
				e.getStatusText(),
				message,
				e.getTimestamp());
	}

	public static HttpErrorResponse from(Exception e, boolean isProd) {
		String message = isProd ? "Internal Server Error" : e.getMessage();

		return new HttpErrorResponse(500, "Internal Server Error", message, LocalDateTime.now());
	}

}