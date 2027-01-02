package com.personal.ims.feature.auth.security;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.personal.ims.feature.auth.service.AuthSessionService;
import com.personal.ims.feature.auth.service.CustomUserDetailsService;
import com.personal.ims.feature.auth.service.JwtService;
import com.personal.ims.feature.auth.util.AuthCookieUtil;
import com.personal.ims.shared.exception.AppException;
import com.personal.ims.shared.exception.ProblemCode;
import com.personal.ims.shared.exception.SecurityExceptionHandler;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final CustomUserDetailsService customUserDetailsService;
    private final AuthSessionService authSessionService;
    private final SecurityExceptionHandler securityExceptionHandler;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        // Use AuthCookieUtil's method to read Access Token
        String token = AuthCookieUtil.readAccessToken(request);

        if (token == null || token.isBlank()) {
            filterChain.doFilter(request, response);
            return;
        }

        Claims claims;
        Long userId;

        try {
            claims = jwtService.extractClaims(token);
            userId = jwtService.getUserId(claims);
        } catch (ExpiredJwtException e) {
            securityExceptionHandler.handleAccessTokenExpired(response);
            return;
        } catch (JwtException | IllegalArgumentException e) {
            filterChain.doFilter(request, response);
            return;
        }

        // if current token is authenticated, validation passes and proceeds to next
        // processes
        if (userId != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            CustomUserDetails userDetails;

            try {
                userDetails = customUserDetailsService.loadByUserId(userId);
            } catch (Exception e) {
                filterChain.doFilter(request, response);
                return;
            }

            try {

                // token validity, user status, and session validity checks
                if (jwtService.isTokenValid(claims, userId)
                        && userDetails.isEnabled()
                        && authSessionService.isSessionValid(
                                jwtService.getSessionId(claims), userId)) {

                    // Creates a Spring Authentication object that will be used to supply the value
                    // for Security Context
                    UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities());

                    // capture remote IP address and current HTTP session ID if exists, and store in
                    // authenticationToken, which makes it available through
                    // authentication.getDetails() later
                    authenticationToken
                            .setDetails(new WebAuthenticationDetailsSource()
                                    .buildDetails(request));

                    // Stores authenticated user's authentication object in SecurityContext
                    // This can be accessed through
                    // SecurityContextHolder.getContext().getAuthentication
                    SecurityContextHolder
                            .getContext()
                            .setAuthentication(authenticationToken);
                }
            } catch (Exception e) {
                SecurityContextHolder.clearContext();
            }
        }

        filterChain.doFilter(request, response);

    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return "/auth/refresh".equals(request.getServletPath());
    }

}
