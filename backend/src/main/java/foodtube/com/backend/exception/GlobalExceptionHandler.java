package foodtube.com.backend.exception;

import foodtube.com.backend.config.AppProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

	private final AppProperties appProperties;

	@ExceptionHandler(IllegalArgumentException.class)
	public Mono<ResponseEntity<HttpErrorResponse>> handleIllegalArgumentException(IllegalArgumentException e) {
		logException(e);

		return Mono.just(ResponseEntity.badRequest()
				.body(new HttpErrorResponse(400, "Bad Request", e.getMessage(), LocalDateTime.now())));
	}

	@ExceptionHandler(WebExchangeBindException.class)
	public Mono<ResponseEntity<HttpErrorResponse>> handleWebExchangeBindException(WebExchangeBindException e) {
		logException(e);

		FieldError fieldError = e.getBindingResult().getFieldError();

		String message;
		if (fieldError == null) {
			message = "Invalid field";
		} else {
			message = fieldError.getField() + ": " + fieldError.getDefaultMessage();
		}

		return Mono.just(ResponseEntity.badRequest()
				.body(new HttpErrorResponse(400, "Bad Request", message, LocalDateTime.now())));
	}

	@ExceptionHandler(HttpStatusException.class)
	public Mono<ResponseEntity<HttpErrorResponse>> handleHttpStatusException(HttpStatusException e) {
		logException(e);

		return Mono.just(ResponseEntity.status(e.getStatusCode())
				.body(HttpErrorResponse.from(e, appProperties.isProd())));
	}

	@ExceptionHandler(ResponseStatusException.class)
	public Mono<ResponseEntity<HttpErrorResponse>> handleResponseStatusException(ResponseStatusException e) {
		logException(e);

		return Mono.just(ResponseEntity.status(e.getStatusCode())
				.body(new HttpErrorResponse(e.getStatusCode().value(), e.getReason(), e.getReason(), LocalDateTime.now())));
	}

	@ExceptionHandler(ServerWebInputException.class)
	public Mono<ResponseEntity<HttpErrorResponse>> handleServerWebInputException(ServerWebInputException e) {
		logException(e);

		return Mono.just(ResponseEntity.status(e.getStatusCode())
				.body(new HttpErrorResponse(e.getStatusCode().value(), "Bad Request", e.getReason(), LocalDateTime.now())));
	}

	@ExceptionHandler(Exception.class)
	public Mono<ResponseEntity<HttpErrorResponse>> handleException(Exception e) {
		logException(e);

		return Mono.just(ResponseEntity.status(500)
				.body(HttpErrorResponse.from(e, appProperties.isProd())));
	}

	private void logException(Exception e) {
		if (appProperties.isProd()) {
			log.info("Exception Caught: {}", e.getMessage());
			log.debug("Exception Stack Trace: ", e);
		} else {
			e.printStackTrace();
		}
	}
}