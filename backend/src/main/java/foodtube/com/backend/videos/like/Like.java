package foodtube.com.backend.videos.like;

import foodtube.com.backend.appuser.AppUser;
import foodtube.com.backend.videos.Video;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "likes")
@IdClass(LikeId.class)
@EntityListeners(AuditingEntityListener.class)
@Getter @Setter @NoArgsConstructor
@AllArgsConstructor @Builder
public class Like {

	@Id
	@ManyToOne
	@JoinColumn(name = "video_id", nullable = false)
	private Video video;

	@Id
	@ManyToOne
	@JoinColumn(name = "user_id", nullable = false)
	private AppUser user;

	@CreatedDate
	private LocalDateTime createdAt;

}