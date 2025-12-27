package foodtube.com.backend.appuser;

import foodtube.com.backend.appuser.dto.LoginRequest;
import foodtube.com.backend.appuser.dto.RegisterRequest;
import foodtube.com.backend.config.security.jwt.JwtService;
import foodtube.com.backend.exception.HttpStatusException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceV1 implements AuthService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;

	@Override
	public String authenticate(LoginRequest loginRequest) {
		String username = loginRequest.username();
		String password = loginRequest.password();

		AppUser appUser = userRepository.findByUsernameOrEmailIgnoreCase(username, username)
				.orElseThrow(() -> {
					log.debug("User not found with username/email: {}", username);
					return HttpStatusException.unauthorized("Invalid credentials");
				});

		// Verify password match
		if (!passwordEncoder.matches(password, appUser.getPasswordHash())) {
			log.debug("Invalid password for user: {}", username);
			throw HttpStatusException.unauthorized("Invalid credentials");
		}


		return jwtService.encode(appUser);
	}

	@Override
	public String register(RegisterRequest registerRequest) {
		String username = registerRequest.username();
		String email = registerRequest.email();
		String password = registerRequest.password();

		if (isUsernameOrEmailTaken(username, email)) {
			throw HttpStatusException.conflict("Username or email already taken");
		}

		String passwordHash = passwordEncoder.encode(password);

		AppUser newUser = userRepository.save(AppUser.builder()
				.username(username)
				.email(email)
				.passwordHash(passwordHash)
				.accountNonExpired(true)
				.accountNonLocked(true)
				.credentialsNonExpired(true)
				.enabled(true)
				.build());

		return jwtService.encode(newUser);
	}

	private boolean isUsernameOrEmailTaken(String username, String email) {
		return userRepository.existsByUsernameOrEmailIgnoreCase(username, email);
	}

	@Override
	public Mono<AppUser> findById(UUID id) throws HttpStatusException {
		return Mono.fromCallable(() -> userRepository.findById(id))
				.subscribeOn(Schedulers.boundedElastic())
				.flatMap(optionalUser -> optionalUser
						.map(Mono::just)
						.orElseGet(() -> Mono.error(HttpStatusException.notFound("User not found with ID: " + id.toString())))
				);
	}

	@Override
	public Mono<AppUser> findById(String id) throws HttpStatusException {
		return findById(UUID.fromString(id));
	}

	@Override
	public Mono<UserDetails> findByUsername(String username) {
		return Mono.fromCallable(() -> userRepository.findByUsernameOrEmailIgnoreCase(username, username))
				.subscribeOn(Schedulers.boundedElastic())
				.flatMap(user -> Mono.justOrEmpty(user.map(UserDetails.class::cast)))
				.switchIfEmpty(Mono.error(() -> new UsernameNotFoundException("User not found with username: " + username)));
	}
}