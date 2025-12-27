package foodtube.com.backend.config.security;

import foodtube.com.backend.appuser.AuthService;
import foodtube.com.backend.config.security.jwt.CookieBearerTokenConverter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.ReactivePreAuthenticatedAuthenticationManager;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

	private final CookieBearerTokenConverter cookieBearerTokenConverter;
	private final AuthService authService;
	private final CustomAccessDeniedHandler customAccessDeniedHandler;
	private final CustomAuthenticationEntryPoint customAuthenticationEntryPoint;

	@Bean
	public SecurityWebFilterChain securityFilterChain(ServerHttpSecurity http) {
		return http
				.cors(ServerHttpSecurity.CorsSpec::disable)
				.csrf(ServerHttpSecurity.CsrfSpec::disable)
				.securityContextRepository(NoOpServerSecurityContextRepository.getInstance())
				.authorizeExchange(auth -> auth
						.pathMatchers("/actuator/**").permitAll()
						.pathMatchers("/v3/api-docs", "/v3/api-docs/**").permitAll()
						.pathMatchers("/swagger-ui/**", "/swagger-ui.html").permitAll()
						.pathMatchers("/api/v*/auth/register", "/api/v*/auth/authenticate").permitAll()
						.anyExchange().authenticated()
				)
				.oauth2ResourceServer(oauth2 -> oauth2
						.bearerTokenConverter(cookieBearerTokenConverter)
						.jwt(Customizer.withDefaults())
						.accessDeniedHandler(customAccessDeniedHandler)
						.authenticationEntryPoint(customAuthenticationEntryPoint)
				)
				.exceptionHandling(ex -> ex
						.accessDeniedHandler(customAccessDeniedHandler)
						.authenticationEntryPoint(customAuthenticationEntryPoint)

				)
				.build();
	}


	@Bean
	public ReactiveAuthenticationManager authenticationManager() {
		return new ReactivePreAuthenticatedAuthenticationManager(authService);
	}
}