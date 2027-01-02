package com.personal.ims.feature.auth.service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.personal.ims.feature.auth.entity.AuthSession;
import com.personal.ims.feature.auth.repository.AuthSessionRepository;

import jakarta.transaction.Transactional;

@Service
public class AuthSessionService {

    private final AuthSessionRepository authSessionRepository;
    public final long authSessionExp;

    public AuthSessionService(
            AuthSessionRepository repository,
            @Value("${auth.session.expiration}") long authSessionExp) {
        this.authSessionRepository = repository;
        this.authSessionExp = authSessionExp;
    }

    @Transactional
    public AuthSession createAuthSession(Long userId, Instant loggedInTime) {
        AuthSession session = new AuthSession();

        session.setUserId(userId);

        // use the logged in time + session expiry to set expiresAt field
        session.setExpiresAt(loggedInTime.plusMillis(authSessionExp));

        // after setting the values save and flush so the id will be generated
        // immediately and be
        // returned by the service
        AuthSession saved = authSessionRepository.saveAndFlush(session);

        return saved;
    }

    public boolean isSessionValid(UUID sessionId, long userId) {

        // validate session by checking if it is not revoked and current time is before
        // expiry
        return authSessionRepository.findByIdAndUserId(sessionId, userId)
                .filter(session -> session.isValidAtNow(Instant.now()))
                .isPresent();
    }

}
