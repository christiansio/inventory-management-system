package com.personal.ims.feature.auth.entity;

import java.time.Instant;

import com.personal.ims.shared.entity.UuidBaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class RefreshToken extends UuidBaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_id", nullable = false)
    private AuthSession authSession;

    @Column(nullable = false, updatable = false)
    private String tokenHash;

    @Column(updatable = false)
    private Instant usedAt;

}
