package foodtube.com.backend.videos.comment;

import foodtube.com.backend.appuser.AppUser;
import foodtube.com.backend.videos.Video;
import foodtube.com.backend.videos.comment.dto.CreateCommentDTO;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentService {

	private final CommentRepository commentRepository;

	@Transactional
	public List<Comment> findAllByVideo_Id(Long videoId) {
		return commentRepository.findAllByVideo_IdOrderByCreatedAtDesc(videoId);
	}

	@Transactional
	public Comment createComment(Video video, AppUser user, CreateCommentDTO createCommentDTO) {
		Comment comment = Comment.builder()
				.video(video)
				.user(user)
				.content(createCommentDTO.content())
				.build();

		return commentRepository.save(comment);
	}
}