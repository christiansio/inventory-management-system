package com.personal.ims.shared.exception;

import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

        private final ProblemDetailFactory problemDetailFactory;
        private final ValidationErrorMapper validationErrorMapper;

        @ExceptionHandler(AppException.class)
        public ResponseEntity<Object> handleAppException(AppException e, WebRequest request) {

                // Build problem detail of expected exceptions using existing problemCode
                ProblemDetail problemDetail = problemDetailFactory.buildProblemDetail(
                                e.getProblemCode(),
                                e.getMessage());

                // output using Spring's "common response-building step" for consistent and
                // complete response
                return createResponseEntity(
                                problemDetail,
                                HttpHeaders.EMPTY,
                                HttpStatusCode.valueOf(problemDetail.getStatus()),
                                request);

        }

        @ExceptionHandler(Exception.class)
        public ResponseEntity<Object> handleUnexpectedException(Exception e, WebRequest request) {

                // set unhandled exceptions status code into 500
                ProblemDetail problemDetail = problemDetailFactory.buildProblemDetail(
                                ProblemCode.INTERNAL_ERROR,
                                null);
                problemDetail.setInstance(problemDetailFactory.createProblemInstance());

                // log every unhandled exception
                log.error("Unhandled Exception, occurrenceId: {}", problemDetail.getInstance(),
                                e);

                return createResponseEntity(
                                problemDetail,
                                HttpHeaders.EMPTY,
                                HttpStatusCode.valueOf(problemDetail.getStatus()),
                                request);

        }

        @Override
        protected ResponseEntity<Object> handleMethodArgumentNotValid(
                        MethodArgumentNotValidException e,
                        HttpHeaders headers,
                        HttpStatusCode status,
                        WebRequest request) {

                // Create a problem detail object that uses ProblemCode validation error enum w/
                // properties
                ProblemDetail problemDetail = problemDetailFactory.buildProblemDetail(
                                ProblemCode.VALIDATION_ERROR, null);

                // Calls the method to format validation errors
                // Adds an extension property into response body for more detailed error details
                problemDetail.setProperty(
                                "errors",
                                validationErrorMapper.toValidationErrors(e));

                return createResponseEntity(
                                problemDetail,
                                headers,
                                HttpStatusCode.valueOf(problemDetail.getStatus()),
                                request);
        }

        // Response Builder that every exception handler calls
        @Override
        protected ResponseEntity<Object> createResponseEntity(@Nullable Object body, HttpHeaders headers,
                        HttpStatusCode statusCode, WebRequest request) {

                // Generation of instance UUID for every exception
                if (body instanceof ProblemDetail problemDetail) {

                        // For Details without instance (Handled Exceptions), set instance
                        if (problemDetail.getInstance() == null) {
                                problemDetail.setInstance(problemDetailFactory.createProblemInstance());
                        }
                }

                return super.createResponseEntity(
                                body,
                                headers,
                                statusCode,
                                request);
        }

}
