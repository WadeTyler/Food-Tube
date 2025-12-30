package foodtube.com.backend.config;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
@AllArgsConstructor
@Getter
@Setter
public class AppProperties {

	private final String environment;
	private final String clientUrl;

	public boolean isProd() {
		return environment.equalsIgnoreCase("PRODUCTION");
	}

}