package foodtube.com.backend.videos;

import foodtube.com.backend.appuser.AppUser;
import foodtube.com.backend.appuser.UserService;
import foodtube.com.backend.exception.HttpStatusException;
import foodtube.com.backend.file.FileService;
import foodtube.com.backend.videos.comment.Comment;
import foodtube.com.backend.videos.comment.CommentService;
import foodtube.com.backend.videos.comment.dto.CreateCommentDTO;
import foodtube.com.backend.videos.dto.UploadVideoRequest;
import foodtube.com.backend.videos.like.Like;
import foodtube.com.backend.videos.like.LikeService;
import foodtube.com.backend.videos.view.View;
import foodtube.com.backend.videos.view.ViewService;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.tylerwade.springbootvideostreaming.adapter.ContentStreamAdapter;
import net.tylerwade.springbootvideostreaming.model.Range;
import net.tylerwade.springbootvideostreaming.model.StreamContentRequest;
import net.tylerwade.springbootvideostreaming.model.StreamedContent;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import software.amazon.awssdk.services.s3.model.ObjectCannedACL;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class VideoService {

	private final VideoRepository videoRepository;
	private final UserService userService;
	private final FileService fileService;
	private final ContentStreamAdapter contentStreamAdapter;
	private final ViewService viewService;
	private final LikeService likeService;
	private final CommentService commentService;

	@Transactional
	public Mono<Video> uploadVideo(String userId, UploadVideoRequest uploadVideoRequest) {
		if (!uploadVideoRequest.isMp4FileType()) {
			throw new IllegalArgumentException("Invalid video file type. (Accepts: .mp4)");
		}

		if (!uploadVideoRequest.isThumbnailPngOrJpeg()) {
			throw new IllegalArgumentException("Invalid thumbnail file type. (Accepts: .jpg .jpeg .png)");
		}

		return userService.findById(userId)
				.flatMap(user -> {
					String videoFileKey = generateVideoFileKey(uploadVideoRequest.getVideoFilenameExtension());
					String thumbnailFileKey = generateThumbnailFileKey(uploadVideoRequest.getThumbnailFilenameExtension());

					Mono<Void> videoUpload = DataBufferUtils.join(uploadVideoRequest.videoFile().content())
							.flatMap(dataBuffer -> Mono.fromCallable(() -> {
								try (var is = dataBuffer.asInputStream(true)) {
									fileService.uploadFile(videoFileKey, is);
									return null;
								}
							}).subscribeOn(Schedulers.boundedElastic())).then();

					Mono<String> thumbnailUpload = Mono.justOrEmpty(uploadVideoRequest.thumbnailFile())
							.filter(file -> !file.filename().isEmpty())
							.flatMap(thumbFile -> DataBufferUtils.join(thumbFile.content())
									.flatMap(dataBuffer -> Mono.fromCallable(() -> {
										try (var is = dataBuffer.asInputStream(true)) {
											return fileService.uploadFile(thumbnailFileKey, is, ObjectCannedACL.PUBLIC_READ)
													.getURL().toString();
										}
									}).subscribeOn(Schedulers.boundedElastic())));

					return Mono.zip(videoUpload.thenReturn(videoFileKey), thumbnailUpload.defaultIfEmpty(""))
							.flatMap(tuple -> {
								String vKey = tuple.getT1();
								String tUrl = tuple.getT2().isEmpty() ? null : tuple.getT2();

								return Mono.fromCallable(() -> videoRepository.save(Video.builder()
												.user(user)
												.title(uploadVideoRequest.title())
												.description(uploadVideoRequest.description())
												.thumbnailUrl(tUrl)
												.fileKey(vKey)
												.build()))
										.subscribeOn(Schedulers.boundedElastic());
							});
				});
	}

	private String generateThumbnailFileKey(String extension) {
		return "thumbnail-" + UUID.randomUUID() + extension;
	}

	private String generateVideoFileKey(String extension) {
		return "video-" + UUID.randomUUID() + extension;
	}

	@Transactional
	public Mono<Video> getVideoById(Long videoId) {
		return Mono.fromCallable(() -> videoRepository.findById(videoId)
						.orElseThrow(() -> HttpStatusException.notFound("Video not found.")))
				.subscribeOn(Schedulers.boundedElastic());
	}

	@Transactional
	public Mono<Page<Video>> getAllVideos(int page, int size, String sort, String query) {
		String[] sortSplit = sort.split(",", 2);
		String sortBy = sortSplit[0];
		Sort.Direction direction = Sort.Direction.fromString(sortSplit[1]);
		Pageable pageable = PageRequest.of(page, size, direction, sortBy);

		return Mono.fromCallable(() -> {

			if (query != null && !query.isBlank()) {
				return videoRepository.searchVideos(query, pageable);
			}
			return videoRepository.findAll(pageable);
		}).subscribeOn(Schedulers.boundedElastic());
	}

	@Transactional
	public Mono<StreamedContent> getVideoContent(Long videoId, Range range, String userId) {
		return Mono.fromCallable(() -> videoRepository.findFileKeyByVideoId(videoId)
						.orElseThrow(() -> HttpStatusException.notFound("Video not found."))
				).subscribeOn(Schedulers.boundedElastic())
				.flatMap(key -> {
					StreamContentRequest streamContentRequest = StreamContentRequest.builder()
							.key(key)
							.range(range)
							.build();

					return contentStreamAdapter.loadContent(streamContentRequest);
				});
	}

	@Transactional
	public Mono<View> viewVideo(Long videoId, String userId) {
		return getVideoById(videoId)
				.zipWith(userService.findById(userId))
				.flatMap(tuple -> Mono.fromCallable(() -> {
					Video video = tuple.getT1();
					AppUser user = tuple.getT2();

					View view = viewService.createView(video, user);

					video.setViews(video.getViews() + 1);
					videoRepository.save(video);

					return view;
				}).subscribeOn(Schedulers.boundedElastic()));
	}

	@Transactional
	public Mono<Like> likeVideo(Long videoId, String userId) {
		return getVideoById(videoId)
				.zipWith(userService.findById(userId))
				.flatMap(tuple -> Mono.fromCallable(() -> toggleLike(tuple.getT1(), tuple.getT2()))
						.subscribeOn(Schedulers.boundedElastic()));
	}

	private Like toggleLike(Video video, AppUser user) {
		Optional<Like> existingLike = likeService.findLikeByVideoAndUser(video, user);

		if (existingLike.isPresent()) {
			likeService.deleteLike(video, user);

			video.setLikes((video.getLikes() == null ? 0 : video.getLikes()) - 1);
			videoRepository.save(video);

			return null;
		} else {
			Like like = likeService.createLike(video, user);

			video.setLikes((video.getLikes() == null ? 0 : video.getLikes()) + 1);
			videoRepository.save(video);

			return like;
		}
	}

	@Transactional
	public Mono<List<Comment>> getCommentsByVideoId(Long videoId) {
		return Mono.fromCallable(() -> commentService.findAllByVideo_Id(videoId))
				.subscribeOn(Schedulers.boundedElastic());
	}

	@Transactional
	public Mono<Comment> createComment(Long videoId, String userId, @Valid CreateCommentDTO createCommentDTO) {
		return Mono.zip(getVideoById(videoId), userService.findById(userId))
				.flatMap(tuple -> Mono.fromCallable(() -> {
					Video video = tuple.getT1();
					AppUser user = tuple.getT2();

					Comment comment = commentService.createComment(video, user, createCommentDTO);
					video.setComments(video.getComments() + 1);
					videoRepository.save(video);
					return comment;
				}).subscribeOn(Schedulers.boundedElastic()));
	}
}