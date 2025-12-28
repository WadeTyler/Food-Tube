package foodtube.com.backend.videos.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.codec.multipart.FilePart;

public record UploadVideoRequest(
		@NotBlank
		@Size(min = 1, max = 255)
		String title,

		String description,

		FilePart thumbnailFile,

		@NotNull
		FilePart videoFile
) {


	@JsonIgnore
	public boolean isMp4FileType() {
		String extension = getVideoFilenameExtension();
		System.out.println(extension);
		return extension.equals(".mp4");
	}

	@JsonIgnore
	public String getVideoFilenameExtension() {
		return videoFile.filename().substring(videoFile.filename().lastIndexOf("."));
	}

	@JsonIgnore
	public boolean isThumbnailPngOrJpeg() {
		String extension = getThumbnailFilenameExtension();
		return extension.equals(".png") || extension.equals(".jpg") || extension.equals(".jpeg");
	}

	@JsonIgnore
	public String getThumbnailFilenameExtension() {
		return thumbnailFile.filename().substring(thumbnailFile.filename().lastIndexOf("."));
	}

}