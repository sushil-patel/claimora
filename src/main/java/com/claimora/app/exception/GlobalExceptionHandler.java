package com.claimora.app.exception;

import com.claimora.app.dto.ErrorResponse;
import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mapping.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private final Clock clock = Clock.systemUTC();

    @ExceptionHandler({
            InvalidClaimException.class,
            HttpMessageNotReadableException.class,
            MethodArgumentNotValidException.class,
            IllegalArgumentException.class,
            PropertyReferenceException.class,
            HttpRequestMethodNotSupportedException.class})
    public ResponseEntity<ErrorResponse> handleValidationErrors(
            Exception ex,
            HttpServletRequest request) {

        String message = "Invalid request payload or parameters";
        String errorTitle = "Payload Validation Failed";

        if (ex instanceof InvalidClaimException ice) {
            message = ice.getMessage();
        }
        else if (ex instanceof MethodArgumentNotValidException manv) {
            message = manv.getBindingResult()
                    .getFieldErrors()
                    .stream()
                    .map(error -> String.format("'%s': %s", error.getField(), error.getDefaultMessage()))
                    .collect(Collectors.joining(", "));
        } else if (ex instanceof HttpMessageNotReadableException hmnre) {
            // Handle Jackson JSON parsing / payload issues
            if (hmnre.getCause() instanceof InvalidFormatException ife
                    && ife.getTargetType() != null
                    && ife.getTargetType().isEnum()) {

                String fieldName = ife.getPath().isEmpty() ? "unknown" : ife.getPath().getFirst().getFieldName();
                String invalidValue = ife.getValue() != null ? ife.getValue().toString() : "null";
                String allowedValues = Arrays.toString(ife.getTargetType().getEnumConstants());
                message = String.format("Invalid value '%s' for field '%s'. Allowed values are: %s",
                        invalidValue, fieldName, allowedValues);

            } else if (hmnre.getCause() instanceof JsonParseException jpe) {
                message = "Malformed JSON syntax: " + jpe.getOriginalMessage();

            } else if (hmnre.getCause() instanceof MismatchedInputException mie) {
                String fieldName = mie.getPath().isEmpty() ? "unknown" : mie.getPath().getFirst().getFieldName();
                message = String.format("Invalid value or type mismatch for field '%s'", fieldName);

            } else {
                message = "Required request body is missing or unreadable";
            }
        } else if (ex instanceof IllegalArgumentException iae) {
            message = "Invalid argument(s): " + iae.getMessage();
        } else if (ex instanceof PropertyReferenceException pre) {
            message = "Invalid sort field: " + pre.getMessage();
        } else if (ex.getCause() instanceof InvalidFormatException ife
                && ife.getTargetType() != null
                && ife.getTargetType().isEnum()) {

            String fieldName = ife.getPath().getFirst().getFieldName();
            String invalidValue = ife.getValue().toString();
            String allowedValues = Arrays.toString(ife.getTargetType().getEnumConstants());
            message = String.format("Invalid value '%s' for field '%s'. Allowed values are: '%s'",
                    invalidValue, fieldName, allowedValues);
        } else if (ex instanceof HttpRequestMethodNotSupportedException) {
            message = "invalid method/method not supported with this URL";
        }

        ErrorResponse response = ErrorResponse.builder()
                .timestamp(LocalDateTime.now(clock))
                .status(HttpStatus.BAD_REQUEST.value())
                .error(errorTitle)
                .message(message)
                .path(request.getRequestURI())
                .build();

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @ExceptionHandler({BadCredentialsException.class, JwtAuthenticationException.class})
    public ResponseEntity<ErrorResponse> handleAuthException(
            Exception ex,
            HttpServletRequest request
    ) {
        String error = "Authentication Error";
        if (ex instanceof BadCredentialsException bce) {
            error = "Incorrect Credentials";
        } else if (ex instanceof JwtAuthenticationException jae) {
            error = "JWT Authentication Failed";
        }
        ErrorResponse response = ErrorResponse.builder()
                .timestamp(LocalDateTime.now(clock))
                .status(HttpStatus.UNAUTHORIZED.value())
                .error(error)
                .message(ex.getMessage())
                .path(request.getRequestURI())
                .build();

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(response);
    }

    @ExceptionHandler({
            org.springframework.security.authorization.AuthorizationDeniedException.class,
            org.springframework.security.access.AccessDeniedException.class
    })
    public ResponseEntity<ErrorResponse> handleAccessDeniedException(
            Exception ex,
            HttpServletRequest request
    ) {
        ErrorResponse response = ErrorResponse.builder()
                .timestamp(LocalDateTime.now(clock))
                .status(HttpStatus.FORBIDDEN.value())
                .error("Access Denied")
                .message("You do not have permission to access this resource")
                .path(request.getRequestURI())
                .build();

        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(response);
    }

    @ExceptionHandler({ClaimNotFoundException.class, NoResourceFoundException.class})
    public ResponseEntity<ErrorResponse> handleNotFoundExceptions(
            Exception ex,
            HttpServletRequest request
    ) {
        String message = ex instanceof NoResourceFoundException
                ? "The requested endpoint or resource does not exist"
                : ex.getMessage();

        ErrorResponse response = ErrorResponse.builder()
                .timestamp(LocalDateTime.now(clock))
                .status(HttpStatus.NOT_FOUND.value())
                .error("Not Found")
                .message(message)
                .path(request.getRequestURI())
                .build();

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(
            Exception ex,
            HttpServletRequest request
    ) {

        log.error("unhandled exception occurred on path {}: ", request.getRequestURI(), ex);

        ErrorResponse response = ErrorResponse.builder()
                .timestamp(LocalDateTime.now(clock))
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .error("Internal Server Error")
                .message("Something went wrong!")
                .path(request.getRequestURI())
                .build();

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(response);
    }
}

