package foodtube.com.backend.videos;

import foodtube.com.backend.videos.dto.UploadVideoRequest;
import foodtube.com.backend.videos.dto.VideoDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.tylerwade.springbootvideostreaming.model.Range;
import net.tylerwade.springbootvideostreaming.model.StreamContentRequest;
import net.tylerwade.springbootvideostreaming.model.StreamedContent;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/v1/videos")
@RequiredArgsConstructor
public class VideoControllerV1 {

	private final VideoService videoService;

	@PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public Mono<VideoDTO> uploadVideo(@AuthenticationPrincipal Jwt jwt,
							@ModelAttribute @Valid UploadVideoRequest uploadVideoRequest) {
		return videoService.uploadVideo(jwt.getSubject(), uploadVideoRequest)
				.map(VideoDTO::from);
	}

	@GetMapping
	public Mono<List<VideoDTO>> getAllVideos() {
		return videoService.getAllVideos()
				.map(videos -> videos.stream()
						.map(VideoDTO::from)
						.toList());
	}
	@GetMapping("/stream/{key}")
	public Mono<ResponseEntity<Flux<DataBuffer>>> getVideoContent(@PathVariable String key,
																  @RequestHeader(value = "Range", required = false) String rangeHeader) {
		Range range = parseRangeHeader(rangeHeader);

		StreamContentRequest contentRequest = StreamContentRequest
				.builder()
				.key(key)
				.range(range)
				.build();

		return videoService.getVideoContent(contentRequest)
				.map(StreamedContent::toResponseEntity);
	}

	private static Range parseRangeHeader(String rangeHeader) {
		if (rangeHeader == null || !rangeHeader.contains("=")) {
			return new Range(0L, null);
		}

		String[] parts = rangeHeader.split("=", 2);
		String[] rangeValues = parts[1].split("-", 2);

		Long start = parseLongOrNull(rangeValues[0]);
		Long end = (rangeValues.length > 1) ? parseLongOrNull(rangeValues[1]) : null;

		return new Range(start != null ? start : 0L, end);
	}

	private static Long parseLongOrNull(String value) {
		try {
			return (value == null || value.isBlank()) ? null : Long.parseLong(value.trim());
		} catch (NumberFormatException e) {
			return null;
		}
	}

}