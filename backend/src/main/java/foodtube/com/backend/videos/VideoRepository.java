package foodtube.com.backend.videos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VideoRepository extends JpaRepository<Video, Long> {

	@Query("SELECT v.fileKey FROM Video v WHERE v.id = :id")
	Optional<String> findFileKeyByVideoId(@Param("id") Long id);

}