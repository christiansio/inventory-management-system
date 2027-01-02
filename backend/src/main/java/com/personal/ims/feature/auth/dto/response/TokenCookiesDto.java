package com.personal.ims.feature.auth.dto.response;

import org.springframework.http.ResponseCookie;

public record TokenCookiesDto(
                ResponseCookie accessToken,
                ResponseCookie refreshToken) {

}
