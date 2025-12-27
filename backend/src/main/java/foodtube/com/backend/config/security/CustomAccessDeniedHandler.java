package foodtube.com.backend.config.security;

import foodtube.com.backend.exception.HttpErrorResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferFactory;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.server.authorization.ServerAccessDeniedHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class CustomAccessDeniedHandler implements ServerAccessDeniedHandler {

	private final ObjectMapper objectMapper;

	@Override
	public Mono<Void> handle(ServerWebExchange exchange, AccessDeniedException denied) {
		return Mono.defer(() -> {
			exchange.getResponse().setStatusCode(HttpStatusCode.valueOf(403));
			exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);

			HttpErrorResponse errorResponse = new HttpErrorResponse(403,
					"Forbidden",
					"Forbidden",
					LocalDateTime.now());

			byte[] bytes = objectMapper.writeValueAsBytes(errorResponse);
			DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);

			return exchange.getResponse().writeWith(Mono.just(buffer));
		});
	}
}