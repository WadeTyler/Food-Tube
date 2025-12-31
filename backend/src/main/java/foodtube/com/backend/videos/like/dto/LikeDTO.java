package foodtube.com.backend.videos.like.dto;

import foodtube.com.backend.videos.like.Like;

import java.time.LocalDateTime;
import java.util.UUID;

public record LikeDTO(
		Long videoId,
		UUID userId,
		LocalDateTime createdAt
) {

	public static LikeDTO from(Like like) {
		return new LikeDTO(like.getVideo().getId(), like.getUser().getId(), like.getCreatedAt());
	}

}