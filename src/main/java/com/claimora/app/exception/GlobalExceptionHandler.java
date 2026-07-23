package com.claimora.app.exception;

import com.claimora.app.dto.ErrorResponse;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.mapping.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final Clock clock = Clock.systemUTC();
    
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleJsonErrors(
            HttpMessageNotReadableException ex,
            HttpServletRequest request) {

        String message = "Malformed JSON request or invalid data type";

        if (ex.getCause() instanceof InvalidFormatException ife
            && ife.getTargetType() != null
            && ife.getTargetType().isEnum()) {

            String fieldName = ife.getPath().getFirst().getFieldName();
            String invalidValue = ife.getValue().toString();
            String allowedValues = Arrays.toString(ife.getTargetType().getEnumConstants());
            message = String.format("Invalid value '%s' for field '%s'. Allowed values are: '%s'",
                    invalidValue, fieldName, allowedValues);

        }
        ErrorResponse response = ErrorResponse.builder()
                .timestamp(LocalDateTime.now(clock))
                .status(HttpStatus.BAD_REQUEST.value())
                .error("Invalid Payload")
                .message(message)
                .path(request.getRequestURI())
                .build();

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @ExceptionHandler({MethodArgumentNotValidException.class,
            IllegalArgumentException.class, PropertyReferenceException.class})
    public ResponseEntity<ErrorResponse> handleValidationErrors(
            Exception ex,
            HttpServletRequest request) {

        String message = "Invalid request payload or parameters";
        String errorTitle = "Validation Failed";

        if (ex instanceof MethodArgumentNotValidException manv) {
            message = manv.getBindingResult()
                    .getFieldErrors()
                    .stream()
                    .map(error -> String.format("'%s': %s", error.getField(), error.getDefaultMessage()))
                    .collect(Collectors.joining(", "));
        } else if (ex instanceof IllegalArgumentException iae) {
            message = "Invalid argument(s): " + iae.getMessage();
        } else if (ex instanceof PropertyReferenceException pre) {
            message = "Invalid sort field: " + pre.getMessage();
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

