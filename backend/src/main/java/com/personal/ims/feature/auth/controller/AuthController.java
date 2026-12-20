package com.personal.ims.feature.auth.controller;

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

    public LoginResponseDto login(@Valid LoginRequestDto request) {
        return authService.login(request);
    }

}
