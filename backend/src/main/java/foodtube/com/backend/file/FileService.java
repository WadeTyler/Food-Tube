package foodtube.com.backend.file;

import foodtube.com.backend.config.AwsProperties;
import io.awspring.cloud.s3.ObjectMetadata;
import io.awspring.cloud.s3.S3Resource;
import io.awspring.cloud.s3.S3Template;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.model.ObjectCannedACL;

import java.io.InputStream;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileService {

	private final AwsProperties awsProperties;
	private final S3Template s3Template;

	public S3Resource uploadFile(String key, InputStream is, ObjectCannedACL acl) {

		ObjectMetadata metadata = ObjectMetadata.builder()
				.acl(acl)
				.build();

		return s3Template.upload(awsProperties.getBucket(),
				key,
				is,
				metadata);
	}

	public S3Resource uploadFile(String key, InputStream is) {
		S3Resource resource = s3Template.upload(awsProperties.getBucket(), key, is);
		log.info("Uploaded object with key '{}' to s3", key);
		return resource;
	}

	public S3Resource getResource(String key) {
		return s3Template.download(awsProperties.getBucket(), key);
	}

}