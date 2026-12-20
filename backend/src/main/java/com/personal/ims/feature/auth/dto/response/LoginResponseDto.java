package com.personal.ims.feature.auth.dto.response;

public record LoginResponseDto(
        String accessToken,
        String refreshToken) {

}
