package com.personal.ims.feature.auth.dto.response;

import java.util.UUID;

public record RotateRefreshTokenResponseDto(
        String rawRefreshToken,
        UUID sessionId,
        Long userId) {

}
