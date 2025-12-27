package foodtube.com.backend.appuser;

import foodtube.com.backend.appuser.dto.LoginRequest;
import foodtube.com.backend.appuser.dto.RegisterRequest;
import foodtube.com.backend.exception.HttpStatusException;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface AuthService extends ReactiveUserDetailsService {

	String authenticate(LoginRequest loginRequest);

	String register(RegisterRequest registerRequest);

	Mono<AppUser> findById(UUID id) throws HttpStatusException;

	Mono<AppUser> findById(String id) throws HttpStatusException;

}