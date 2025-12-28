package foodtube.com.backend.config;

import lombok.RequiredArgsConstructor;
import net.tylerwade.springbootvideostreaming.adapter.ContentStreamAdapter;
import net.tylerwade.springbootvideostreaming.adapter.S3ContentStreamAdapter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.services.s3.S3Client;

@Configuration
@RequiredArgsConstructor
public class ContentStreamAdapterConfig {

	private final S3Client s3Client;
	private final AwsProperties awsProperties;

	@Bean
	public ContentStreamAdapter contentStreamAdapter() {
		return new S3ContentStreamAdapter(s3Client, awsProperties.getBucket());
	}



}