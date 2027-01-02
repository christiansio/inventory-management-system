package com.personal.ims.feature.auth.util;

import java.time.Duration;

import org.springframework.http.ResponseCookie;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;

public final class AuthCookieUtil {

    // --Host prefix requires "Secure" attribute and only Host Domain
    public static final String ACCESS_COOKIE = "__Host-access_token";
    // --Secure prefix requires "Secure" attribute
    public static final String REFRESH_COOKIE = "__Secure-refresh_token";

    public static final String REFRESH_PATH = "/api/auth/refresh";

    private AuthCookieUtil() {
    };

    public static ResponseCookie accessToken(String token, Duration maxAge) {
        return ResponseCookie.from(ACCESS_COOKIE, token)
                .httpOnly(true) // block client-side scripts (JS) from reading or modifying cookie
                .secure(true) // only sends to secure protocol (HTTPS) or local
                .sameSite("Strict") // Only sends cookies if site is the same
                .path("/") // Sends cookies on configured path
                .maxAge(maxAge)
                .build();
    }

    public static ResponseCookie refreshToken(String token, Duration maxAge) {
        return ResponseCookie.from(REFRESH_COOKIE, token)
                .httpOnly(true)
                .secure(true)
                .sameSite("Strict")
                .path(REFRESH_PATH) // only send this cookie when refresh path is accessed
                .maxAge(maxAge)
                .build();
    }

    // Clear access Token
    public static ResponseCookie clearAccessToken() {

        return ResponseCookie.from(ACCESS_COOKIE, "")
                .httpOnly(true)
                .secure(true)
                .sameSite("Strict")
                .path("/")
                .maxAge(Duration.ZERO)
                .build();
    }

    // Clear refresh token
    public static ResponseCookie clearRefreshToken() {

        return ResponseCookie.from(REFRESH_COOKIE, "")
                .httpOnly(true)
                .secure(true)
                .sameSite("Strict")
                .path(REFRESH_PATH)
                .maxAge(Duration.ZERO)
                .build();
    }

    // Reads token and returns the Access token
    public static String readAccessToken(HttpServletRequest request) {

        Cookie[] cookies = request.getCookies();

        if (cookies == null) {
            return null;
        }

        for (Cookie cookie : cookies) {
            if (cookie.getName().equals(ACCESS_COOKIE)) {
                return cookie.getValue();
            }
        }

        return null;

    }

    // Reads token and returns the Refresh token
    public static String readRefreshToken(HttpServletRequest request) {

        Cookie[] cookies = request.getCookies();

        if (cookies == null) {
            return null;
        }

        for (Cookie cookie : cookies) {
            if (cookie.getName().equals(REFRESH_COOKIE)) {
                return cookie.getValue();
            }
        }

        return null;

    }

}
