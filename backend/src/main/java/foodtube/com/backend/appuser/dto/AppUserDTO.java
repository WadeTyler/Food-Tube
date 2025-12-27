package foodtube.com.backend.appuser.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import foodtube.com.backend.appuser.AppUser;

public record AppUserDTO(
		String id,
		String username,
		String email,
		boolean accountNonExpired,
		boolean accountNonLocked,
		boolean credentialsNonExpired,
		boolean enabled
) {

	@JsonIgnore
	public static AppUserDTO from(AppUser appUser) {
		return new AppUserDTO(
				appUser.getId().toString(),
				appUser.getUsername(),
				appUser.getEmail(),
				appUser.isAccountNonExpired(),
				appUser.isAccountNonLocked(),
				appUser.isCredentialsNonExpired(),
				appUser.isEnabled()
		);
	}

}