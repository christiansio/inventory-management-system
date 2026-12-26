package com.personal.ims.feature.auth.controller;

import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.personal.ims.feature.auth.dto.request.LoginRequestDto;
import com.personal.ims.feature.auth.dto.response.LoginResponseDto;
import com.personal.ims.feature.auth.service.AuthService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    public ResponseEntity<Map<String, String>> login(@Valid LoginRequestDto request) {
        LoginResponseDto tokens = authService.login(request);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, tokens.accessToken().toString())
                .header(HttpHeaders.SET_COOKIE, tokens.refreshToken().toString())
                .body(Map.of("message", "Login Successful"));
    }

}
