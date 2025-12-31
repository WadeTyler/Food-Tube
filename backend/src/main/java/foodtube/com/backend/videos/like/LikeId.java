package foodtube.com.backend.videos.like;

import foodtube.com.backend.appuser.AppUser;
import foodtube.com.backend.videos.Video;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class LikeId implements Serializable {

	private Video video;
	private AppUser user;
}