package foodtube.com.backend.videos.view;

import foodtube.com.backend.appuser.AppUser;
import foodtube.com.backend.videos.Video;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ViewService {

	private final ViewRepository viewRepository;

	@Transactional
	public View createView(Video video, AppUser user) {
		return viewRepository.save(View.builder()
				.video(video)
				.user(user)
				.build());
	}
}