package foodtube.com.backend.videos.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import foodtube.com.backend.videos.Video;

import java.time.LocalDateTime;
import java.util.UUID;

public record VideoDTO(
		Long id,
		UUID userId,
		String title,
		String description,
		String thumbnailUrl,
		String fileKey,
		Long likes,
		Long comments,
		Long views,
		LocalDateTime createdAt
) {

	@JsonIgnore
	public static VideoDTO from(Video video) {
		return new VideoDTO(video.getId(),
				video.getUser().getId(),
				video.getTitle(),
				video.getDescription(),
				video.getThumbnailUrl(),
				video.getFileKey(),
				video.getLikes(),
				video.getComments(),
				video.getViews(),
				video.getCreatedAt());
	}

}