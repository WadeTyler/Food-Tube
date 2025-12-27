package foodtube.com.backend.appuser;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<AppUser, UUID> {

	Optional<AppUser> findByUsernameOrEmailIgnoreCase(String username, String email);

	boolean existsByUsernameOrEmailIgnoreCase(String username, String email);
}