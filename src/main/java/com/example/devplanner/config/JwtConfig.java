package com.example.devplanner.config;

import com.example.devplanner.entity.UserEntity;
import com.example.devplanner.repository.RevokedTokenRepository;
import com.example.devplanner.repository.UserRepository;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import jakarta.annotation.PostConstruct;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import lombok.Getter;
import lombok.Setter;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;

import org.springframework.validation.annotation.Validated;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import java.util.Base64;
import java.util.UUID;

@Configuration
@ConfigurationProperties(prefix = "app.jwt")
@Validated
@Getter
@Setter
public class JwtConfig {

	@NotBlank
	private String issuer;

	@NotBlank
	private String secret;

	@Positive
	private long expiration;

	@Bean
	public JwtEncoder jwtEncoder() {

		return new NimbusJwtEncoder(
				new ImmutableSecret<>(getSigningKey())
		);
	}

	@Bean
	public JwtDecoder jwtDecoder(
			RevokedTokenRepository revokedTokenRepository,
			UserRepository userRepository) {

		NimbusJwtDecoder decoder =
				NimbusJwtDecoder
						.withSecretKey(getSigningKey())
						.macAlgorithm(MacAlgorithm.HS256)
						.build();

		OAuth2TokenValidator<Jwt> revokedValidator = jwt -> {

			try {
				UUID jti = UUID.fromString(jwt.getId());

				if (revokedTokenRepository.existsById(String.valueOf(jti))) {
					return invalidToken();
				}

			} catch (IllegalArgumentException | NullPointerException e) {
				return invalidToken();
			}

			return OAuth2TokenValidatorResult.success();
		};

		OAuth2TokenValidator<Jwt> userValidator = jwt -> {

			try {
				Long userId = Long.valueOf(jwt.getSubject());

				UserEntity user = userRepository
						.findById(userId)
						.orElse(null);

				if (user == null ||
						!Boolean.TRUE.equals(user.getEnabled())) {
					return invalidToken();
				}

			} catch (NumberFormatException | NullPointerException e) {
				return invalidToken();
			}

			return OAuth2TokenValidatorResult.success();
		};

		decoder.setJwtValidator(
				new DelegatingOAuth2TokenValidator<>(
						JwtValidators.createDefaultWithIssuer(issuer),
						revokedValidator,
						userValidator
				)
		);

		return decoder;
	}

	private OAuth2TokenValidatorResult invalidToken() {

		return OAuth2TokenValidatorResult.failure(
				new OAuth2Error(
						"invalid_token",
						"Token is invalid",
						null
				)
		);
	}

	public SecretKey getSigningKey() {

		byte[] keyBytes = getSecretBytes();

		if (keyBytes.length < 32) {
			throw new IllegalStateException(
					"JWT secret must contain at least 32 bytes"
			);
		}

		return new SecretKeySpec(
				keyBytes,
				"HmacSHA256"
		);
	}

	public byte[] getSecretBytes() {
		return Base64.getDecoder().decode(secret);
	}

	@PostConstruct
	public void validateJwtConfiguration() {

		byte[] keyBytes;

		try {
			keyBytes = Base64.getDecoder().decode(secret);

		} catch (IllegalArgumentException e) {

			throw new IllegalStateException(
					"JWT secret must be a valid Base64 value"
			);
		}

		if (keyBytes.length < 32) {
			throw new IllegalStateException(
					"JWT secret must contain at least 32 bytes"
			);
		}
	}
}
