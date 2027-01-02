package com.personal.ims.shared.exception;

import java.io.IOException;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class SecurityExceptionHandler
                implements AuthenticationEntryPoint, AccessDeniedHandler {

        private final ObjectMapper objectMapper;
        private final ProblemDetailFactory problemDetailFactory;

        // Handle Authentication failures
        @Override
        public void commence(
                        HttpServletRequest request,
                        HttpServletResponse response,
                        AuthenticationException exception) throws IOException, ServletException {

                // Build problemDetail using factory
                // Use Unauthenticated problemCode
                ProblemDetail problemDetail = problemDetailFactory
                                .buildProblemDetail(ProblemCode.UNAUTHENTICATED, null);

                // Create Instance
                problemDetail.setInstance(problemDetailFactory.createProblemInstance());

                // set status and content type to this method's response builder
                response.setStatus(problemDetail.getStatus());
                response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);

                // let the client know the appropriate header to use whenever this exception is
                // called
                response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");

                // Use ObjectMapper to Serialize Java Object into JSON
                // Put Java Object (ProblemDetail) into the output Stream
                objectMapper.writeValue(response.getOutputStream(), problemDetail);

        }

        @Override
        public void handle(
                        HttpServletRequest request,
                        HttpServletResponse response,
                        AccessDeniedException accessDeniedException) throws IOException, ServletException {

                ProblemDetail problemDetail = problemDetailFactory
                                .buildProblemDetail(ProblemCode.ACCESS_DENIED, null);

                problemDetail.setInstance(problemDetailFactory.createProblemInstance());

                response.setStatus(problemDetail.getStatus());
                response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);

                objectMapper.writeValue(response.getOutputStream(), problemDetail);
        }

        public void handleAccessTokenExpired(
                        HttpServletResponse response) throws IOException {

                ProblemDetail problemDetail = problemDetailFactory
                                .buildProblemDetail(ProblemCode.ACCESS_TOKEN_EXPIRED, null);

                problemDetail.setInstance(problemDetailFactory.createProblemInstance());

                response.setStatus(problemDetail.getStatus());
                response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);

                objectMapper.writeValue(response.getOutputStream(), problemDetail);
        }

}
