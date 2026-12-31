package com.personal.ims.feature.auth.controller;

import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.personal.ims.feature.auth.dto.request.LoginRequestDto;
import com.personal.ims.feature.auth.dto.response.LoginResponseDto;
import com.personal.ims.feature.auth.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@Valid @RequestBody LoginRequestDto request) {

        LoginResponseDto tokens = authService.login(request);

        // Add both Access and Refresh tokens in the response as seperate SET-COOKIE
        // headers
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, tokens.accessToken().toString())
                .header(HttpHeaders.SET_COOKIE, tokens.refreshToken().toString())
                .body(Map.of("message", "Login Successful"));
    }

    @PostMapping("/refresh")
    public void refreshAccessToken(HttpServletRequest request) {
        authService.refreshAccessToken(request);

    }

    // Generate and save CSRF cookie
    @GetMapping("/csrf")
    public ResponseEntity<Void> csrf(CsrfToken token) {
        token.getToken();

        return ResponseEntity
                .noContent()
                .build();

    }

}
