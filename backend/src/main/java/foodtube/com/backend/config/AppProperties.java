package foodtube.com.backend.config;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
@AllArgsConstructor
@Getter
@Setter
public class AppProperties {

	private final String environment;

	public boolean isProd() {
		return environment.equalsIgnoreCase("PRODUCTION");
	}

}