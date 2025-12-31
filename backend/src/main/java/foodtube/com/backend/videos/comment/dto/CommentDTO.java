package foodtube.com.backend.videos.comment.dto;

import foodtube.com.backend.videos.comment.Comment;

import java.time.LocalDateTime;
import java.util.UUID;

public record CommentDTO(

		Long id,

		Long videoId,

		UUID userId,

		String username,

		String content,

		LocalDateTime createdAt

) {

	public static CommentDTO from(Comment comment) {
		return new CommentDTO(comment.getId(),
				comment.getVideo().getId(),
				comment.getUser().getId(),
				comment.getUser().getUsername(),
				comment.getContent(),
				comment.getCreatedAt());
	}

}