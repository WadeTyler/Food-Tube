package foodtube.com.backend.appuser;

import foodtube.com.backend.exception.HttpStatusException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

	private final UserRepository userRepository;

	public Mono<AppUser> findById(UUID id) {
		return Mono.fromCallable(() -> userRepository.findById(id))
				.subscribeOn(Schedulers.boundedElastic())
				.flatMap(optionalUser -> optionalUser
						.map(Mono::just)
						.orElseGet(() -> Mono.error(HttpStatusException.notFound("User not found with ID: " + id.toString())))
				);
	}

	public Mono<AppUser> findById(String id) {
		return findById(UUID.fromString(id));
	}

}