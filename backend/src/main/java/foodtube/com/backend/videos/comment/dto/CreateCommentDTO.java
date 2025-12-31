package foodtube.com.backend.videos.comment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCommentDTO(

		@NotBlank
		@Size(min = 1, max = 1000)
		String content
) {

}