package foodtube.com.backend.videos;

import foodtube.com.backend.videos.comment.dto.CommentDTO;
import foodtube.com.backend.videos.comment.dto.CreateCommentDTO;
import foodtube.com.backend.videos.dto.UploadVideoRequest;
import foodtube.com.backend.videos.dto.VideoDTO;
import foodtube.com.backend.videos.like.dto.LikeDTO;
import foodtube.com.backend.videos.view.ViewDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.tylerwade.springbootvideostreaming.model.Range;
import net.tylerwade.springbootvideostreaming.model.StreamedContent;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/v1/videos")
@RequiredArgsConstructor
public class VideoControllerV1 {

	private final VideoService videoService;

	@PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	@ResponseStatus(HttpStatus.CREATED)
	public Mono<VideoDTO> uploadVideo(@AuthenticationPrincipal Jwt jwt,
									  @ModelAttribute @Valid UploadVideoRequest uploadVideoRequest) {
		return videoService.uploadVideo(jwt.getSubject(), uploadVideoRequest)
				.map(VideoDTO::from);
	}

	@GetMapping
	@ResponseStatus(HttpStatus.OK)
	public Mono<Page<VideoDTO>> getAllVideos(@RequestParam(defaultValue = "0") int page,
											 @RequestParam(defaultValue = "25") int size,
											 @RequestParam(defaultValue = "createdAt,desc") String sort,
											 @RequestParam(defaultValue = "") String query) {
		return videoService.getAllVideos(page, size, sort, query)
				.map(videoPage -> new PageImpl<>(
						videoPage.stream().map(VideoDTO::from).toList(),
						videoPage.getPageable(),
						videoPage.getTotalElements()));
	}

	@GetMapping("/{videoId}")
	@ResponseStatus(HttpStatus.OK)
	public Mono<VideoDTO> getVideoById(@PathVariable Long videoId) {
		return videoService.getVideoById(videoId)
				.map(VideoDTO::from);
	}

	@PostMapping("/{videoId}/views")
	@ResponseStatus(HttpStatus.CREATED)
	public Mono<ViewDTO> viewVideo(@AuthenticationPrincipal Jwt jwt, @PathVariable Long videoId) {
		return videoService.viewVideo(videoId, jwt.getSubject())
				.map(ViewDTO::from);
	}

	@PostMapping("/{videoId}/likes")
	@ResponseStatus(HttpStatus.CREATED)
	public Mono<LikeDTO> likeVideo(@AuthenticationPrincipal Jwt jwt, @PathVariable Long videoId) {
		return videoService.likeVideo(videoId, jwt.getSubject())
				.map(LikeDTO::from);
	}

	@GetMapping("/{videoId}/comments")
	@ResponseStatus(HttpStatus.OK)
	public Mono<List<CommentDTO>> getCommentsByVideoId(@PathVariable Long videoId) {
		return videoService.getCommentsByVideoId(videoId)
				.map(comments -> comments.stream().map(CommentDTO::from).toList());
	}

	@PostMapping("/{videoId}/comments")
	@ResponseStatus(HttpStatus.CREATED)
	public Mono<CommentDTO> createComment(@PathVariable Long videoId, @AuthenticationPrincipal Jwt jwt, @RequestBody @Valid CreateCommentDTO createCommentDTO) {
		return videoService.createComment(videoId, jwt.getSubject(), createCommentDTO)
				.map(CommentDTO::from);
	}

	@GetMapping("/{videoId}/stream")
	public Mono<ResponseEntity<Flux<DataBuffer>>> getVideoContent(@AuthenticationPrincipal Jwt jwt,
																  @PathVariable Long videoId,
																  @RequestHeader(value = "Range", required = false) String rangeHeader) {
		Range range = RangeParser.parseRangeHeader(rangeHeader);

		return videoService.getVideoContent(videoId, range, jwt.getSubject())
				.map(StreamedContent::toResponseEntity);
	}


}