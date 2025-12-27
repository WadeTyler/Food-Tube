package foodtube.com.backend.appuser.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
		// Username may be username or email.
		@NotBlank
		String username,

		@NotBlank
		String password
) {

}