package com.personal.ims.feature.auth.service;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.personal.ims.feature.auth.dto.request.CreateUserRequestDto;
import com.personal.ims.feature.auth.dto.request.LoginRequestDto;
import com.personal.ims.feature.auth.dto.response.CreateUserResponseDto;
import com.personal.ims.feature.auth.dto.response.RotateRefreshTokenResponseDto;
import com.personal.ims.feature.auth.dto.response.TokenCookiesDto;
import com.personal.ims.feature.auth.entity.AuthSession;
import com.personal.ims.feature.auth.entity.Location;
import com.personal.ims.feature.auth.entity.Role;
import com.personal.ims.feature.auth.entity.User;
import com.personal.ims.feature.auth.repository.LocationRepository;
import com.personal.ims.feature.auth.repository.RoleRepository;
import com.personal.ims.feature.auth.repository.UserRepository;
import com.personal.ims.feature.auth.security.CustomUserDetails;
import com.personal.ims.feature.auth.util.AuthCookieUtil;
import com.personal.ims.shared.exception.AppException;
import com.personal.ims.shared.exception.ProblemCode;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final LocationRepository locationRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final AuthSessionService authSessionService;
    private final RefreshTokenService refreshTokenService;

    @Transactional
    public TokenCookiesDto login(LoginRequestDto request) throws AppException {

        Instant now = Instant.now();

        Authentication authentication;

        // Catch BadCredentialsException and return a generic error message
        try {
            // authenticate user using configured authentication manager
            authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                    request.email(), request.password()));

        } catch (BadCredentialsException e) {
            throw new AppException(ProblemCode.INVALID_CREDENTIALS, "Invalid email or password");
        }

        // get userDetails from authenticated user
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        Long currentUserId = userDetails.getUserId();

        // create a session for the logged in user
        AuthSession authSession = authSessionService.createAuthSession(currentUserId, now);

        // create AccessToken and Refresh Token
        String accessToken = jwtService.createToken(currentUserId, authSession.getId());
        String refreshToken = refreshTokenService.createRefreshToken(authSession);

        // Return The Login Cookies
        return new TokenCookiesDto(
                AuthCookieUtil
                        .accessToken(
                                accessToken,
                                Duration.ofMillis(jwtService.tokenValidity)),
                AuthCookieUtil
                        .refreshToken(
                                refreshToken,
                                Duration.ofMillis(authSessionService.authSessionExp)));
    }

    // TODO, onboarding process
    @Transactional
    public CreateUserResponseDto createUser(CreateUserRequestDto request) throws AppException {

        User user = new User();

        Location location = locationRepository.findById(request.locationId()).orElseThrow(
                () -> new AppException(ProblemCode.INVALID_REFERENCE, "The selected location could not be found."));
        Role role = roleRepository.findById(request.roleId()).orElseThrow(
                () -> new AppException(ProblemCode.INVALID_REFERENCE, "The selected role could not be found."));

        String email = request.email().trim().toLowerCase();

        if (userRepository.findByEmail(request.email()).isPresent()) {
            throw new AppException(ProblemCode.CONFLICT, "A user with this email already exists.");
        }

        user.setEmail(email);

        user.setRole(role);

        user.setLocation(location);

        User saved = userRepository.save(user);

        return new CreateUserResponseDto(saved.getId());

    }

    @Transactional
    public TokenCookiesDto refreshAccessToken(String refreshToken) throws AppException {

        if (refreshToken == null || refreshToken.isBlank()) {
            throw new AppException(ProblemCode.UNAUTHENTICATED, "Refresh token is required.");
        }

        RotateRefreshTokenResponseDto newRefreshToken = refreshTokenService.rotateRefreshToken(refreshToken);

        String accessToken = jwtService
                .createToken(
                        newRefreshToken.userId(),
                        newRefreshToken.sessionId());

        return new TokenCookiesDto(
                AuthCookieUtil
                        .accessToken(
                                accessToken,
                                Duration.ofMillis(jwtService.tokenValidity)),
                AuthCookieUtil
                        .refreshToken(
                                newRefreshToken.rawRefreshToken(),
                                Duration.ofMillis(authSessionService.authSessionExp)));
    }

}
