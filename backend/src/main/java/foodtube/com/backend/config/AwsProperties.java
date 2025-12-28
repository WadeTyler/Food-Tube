package foodtube.com.backend.config;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "aws")
@AllArgsConstructor
@Getter
@Setter
public class AwsProperties {
	private final String bucket;

}