package foodtube.com.backend.config.security.jwt;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.RSAPublicKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@ConfigurationProperties(prefix = "jwt")
@AllArgsConstructor
@Getter
@Setter
public class JwtProperties {

	private final String issuer;
	private final Long expirationMs;
	private final String privateKey;
	private final String publicKey;

	public RSAPublicKey rsaPublicKey() {
		try {
			String key = publicKey.replace("-----BEGIN PUBLIC KEY-----", "")
					.replace("-----END PUBLIC KEY-----", "")
					.replaceAll("\\s", "");
			byte[] decode = Base64.getDecoder().decode(key);
			KeyFactory keyFactory = KeyFactory.getInstance("RSA");
			return (RSAPublicKey) keyFactory.generatePublic(new X509EncodedKeySpec(decode));
		} catch (Exception e) {
			throw new RuntimeException("Failed to reconstruct RSA Public Key", e);
		}
	}

	public RSAPrivateKey rsaPrivateKey() {
		try {
			String key = privateKey.replace("-----BEGIN PRIVATE KEY-----", "")
					.replace("-----END PRIVATE KEY-----", "")
					.replaceAll("\\s", "");
			byte[] decode = Base64.getDecoder().decode(key);
			KeyFactory keyFactory = KeyFactory.getInstance("RSA");
			return (RSAPrivateKey) keyFactory.generatePrivate(new PKCS8EncodedKeySpec(decode));
		} catch (Exception e) {
			throw new RuntimeException("Failed to reconstruct RSA Private Key", e);
		}
	}

}