package com.example.devplanner.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "revoked_tokens")
@Getter
@Setter
public class RevokedTokenEntity {
	@Id
	@Column(name = "jti", nullable = false)
	private UUID jti;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id", nullable = false)
	private UserEntity user;
	
	@Column(name = "expires_at", nullable = false)
	private Instant expiresAt;
	
	@Column(name = "revoked_at", nullable = false, updatable = false)
	private Instant revokedAt;

	@PrePersist
	protected void onCreate() {
		revokedAt = Instant.now();
	}
}
