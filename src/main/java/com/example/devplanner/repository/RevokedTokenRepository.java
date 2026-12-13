package com.example.devplanner.repository;

import com.example.devplanner.entity.RevokedTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

public interface RevokedTokenRepository extends JpaRepository<RevokedTokenEntity, String> {
	boolean existsByTokenId(String tokenId);
	
	@Modifying
	@Query("""
			DELETE FROM RevokedTokenEntity r
			WHERE r.expiresAt <= :now
			""")
	int deleteExpiredTokens(@Param("now") Instant now);
}
