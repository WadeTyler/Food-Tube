package foodtube.com.backend.videos.view;

import java.time.LocalDateTime;
import java.util.UUID;

public record ViewDTO(
		Long id,
		Long videoId,
		UUID userId,
		LocalDateTime createdAt
) {

	public static ViewDTO from(View view) {
		return new ViewDTO(view.getId(), view.getVideo().getId(), view.getUser().getId(), view.getCreatedAt());
	}

}