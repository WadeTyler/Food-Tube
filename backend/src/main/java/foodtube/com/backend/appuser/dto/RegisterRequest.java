package foodtube.com.backend.appuser.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(

		@NotBlank
		@Size(min = 3, max = 255)
		String username,

		@NotBlank
		@Size(min = 3, max = 255)
		@Email
		String email,

		@Size(min = 6, max = 64)
		String password
) {

}