package foodtube.com.backend.videos.like;

import foodtube.com.backend.appuser.AppUser;
import foodtube.com.backend.videos.Video;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LikeService {

	private final LikeRepository likeRepository;

	@Transactional
	public Optional<Like> findLikeByVideoAndUser(Video video, AppUser user) {
		return likeRepository.findById(new LikeId(video, user));
	}

	@Transactional
	public Like createLike(Video video, AppUser user) {
		Like like = Like.builder()
				.video(video)
				.user(user)
				.build();

		return likeRepository.save(like);
	}

	@Transactional
	public void deleteLike(Video video, AppUser user) {
		likeRepository.deleteById(new LikeId(video, user));
	}

}