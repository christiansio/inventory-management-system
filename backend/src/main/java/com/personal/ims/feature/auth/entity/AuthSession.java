package com.personal.ims.feature.auth.entity;

import java.time.Instant;

import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.personal.ims.shared.entity.UuidBaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class AuthSession extends UuidBaseEntity {

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Instant expiresAt;

    private Instant revokedAt;

    public boolean isValidAtNow(Instant now) {
        return revokedAt == null && expiresAt.isAfter(now);
    }

}
