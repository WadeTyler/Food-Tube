package foodtube.com.backend.config.security.jwt;

import foodtube.com.backend.appuser.AppUser;
import foodtube.com.backend.config.AppProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseCookie;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.function.Consumer;

@Service
@RequiredArgsConstructor
public class JwtService {

	private final JwtProperties jwtProperties;
	private final AppProperties appProperties;
	private final ReactiveJwtDecoder jwtDecoder;
	private final JwtEncoder jwtEncoder;


	public String encode(AppUser user) {
		Instant now = Instant.now();
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.issuer(jwtProperties.getIssuer())
				.issuedAt(now)
				.expiresAt(now.plus(jwtProperties.getExpirationMs(), ChronoUnit.MILLIS))
				.subject(user.getId().toString())
				.claims(extractAppUserClaims(user))
				.build();

		return jwtEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
	}

	private Consumer<Map<String, Object>> extractAppUserClaims(AppUser user) {
		return claims -> {
			claims.put("username", user.getUsername());
			claims.put("email", user.getEmail());
			claims.put("accountNonExpired", user.getEmail());
			claims.put("accountNonLocked", user.getEmail());
			claims.put("credentialsNonExpired", user.getEmail());
			claims.put("enabled", user.getEmail());
		};
	}

	public Mono<Jwt> decode(String token) {
		return jwtDecoder.decode(token);
	}

	public ResponseCookie createAuthTokenCookie(String jwtToken) {
		return ResponseCookie.from("auth_token", jwtToken)
				.httpOnly(true)
				.secure(appProperties.isProd())
				.path("/")
				.maxAge(jwtProperties.getExpirationMs() / 1000)
				.build();
	}

	public ResponseCookie removeAuthTokenCookie() {
		return ResponseCookie.from("auth_token", "")
				.httpOnly(true)
				.secure(appProperties.isProd())
				.path("/")
				.maxAge(0)
				.build();
	}

}