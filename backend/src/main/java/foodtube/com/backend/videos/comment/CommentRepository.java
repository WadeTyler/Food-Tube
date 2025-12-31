package foodtube.com.backend.videos.comment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {

	List<Comment> findAllByVideo_IdOrderByCreatedAtDesc(Long videoId);
}