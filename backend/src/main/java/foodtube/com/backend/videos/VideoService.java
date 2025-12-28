package foodtube.com.backend.videos;

import foodtube.com.backend.appuser.UserService;
import foodtube.com.backend.file.FileService;
import foodtube.com.backend.videos.dto.UploadVideoRequest;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import net.tylerwade.springbootvideostreaming.adapter.ContentStreamAdapter;
import net.tylerwade.springbootvideostreaming.model.StreamContentRequest;
import net.tylerwade.springbootvideostreaming.model.StreamedContent;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import software.amazon.awssdk.services.s3.model.ObjectCannedACL;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VideoService {

	private final VideoRepository videoRepository;
	private final UserService userService;
	private final FileService fileService;
	private final ContentStreamAdapter contentStreamAdapter;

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
	public Mono<List<Video>> getAllVideos() {
		return Mono.just(videoRepository.findAll());
	}

	public Mono<StreamedContent> getVideoContent(StreamContentRequest streamContentRequest) {
		return contentStreamAdapter.loadContent(streamContentRequest);
	}

}