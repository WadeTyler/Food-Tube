package foodtube.com.backend.appuser;

import foodtube.com.backend.appuser.dto.AppUserDTO;
import foodtube.com.backend.appuser.dto.LoginRequest;
import foodtube.com.backend.appuser.dto.RegisterRequest;
import foodtube.com.backend.config.AppProperties;
import foodtube.com.backend.config.security.jwt.JwtProperties;
import foodtube.com.backend.config.security.jwt.JwtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import static org.springframework.http.HttpStatus.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthControllerV1 {

	private final AuthService authService;
	private final JwtService jwtService;
	private final AppProperties appProperties;
	private final JwtProperties jwtProperties;

	@GetMapping
	@ResponseStatus(OK)
	public Mono<AppUserDTO> getAuthUser(@AuthenticationPrincipal Jwt jwt) {
		return authService.findById(jwt.getSubject())
				.map(AppUserDTO::from);
	}

	@PostMapping("/register")
	@ResponseStatus(CREATED)
	public Mono<String> register(@RequestBody @Valid RegisterRequest registerRequest, ServerWebExchange exchange) {
		String jwtToken = authService.register(registerRequest);
		exchange.getResponse().addCookie(jwtService.createAuthTokenCookie(jwtToken));
		return Mono.just(jwtToken);
	}

	@PostMapping("/login")
	@ResponseStatus(CREATED)
	public Mono<String> login(@RequestBody @Valid LoginRequest loginRequest, ServerWebExchange exchange) {
		String jwtToken = authService.authenticate(loginRequest);
		exchange.getResponse().addCookie(jwtService.createAuthTokenCookie(jwtToken));
		return Mono.just(jwtToken);
	}

	@PostMapping("/logout")
	@ResponseStatus(NO_CONTENT)
	public Mono<Void> logout(ServerWebExchange exchange) {
		exchange.getResponse().addCookie(jwtService.removeAuthTokenCookie());
		return Mono.empty();
	}

}