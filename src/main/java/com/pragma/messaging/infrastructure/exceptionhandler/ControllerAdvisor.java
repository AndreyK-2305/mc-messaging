package com.pragma.messaging.infrastructure.exceptionhandler;

import com.pragma.messaging.infrastructure.constants.HttpConstants;
import com.pragma.messaging.domain.exception.InvalidMessageException;
import com.pragma.messaging.domain.exception.SmsDeliveryException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class ControllerAdvisor {

    @ExceptionHandler(InvalidMessageException.class)
    public ResponseEntity<Map<String, String>> handleInvalidMessage(
            InvalidMessageException exception
    ) {

        return ResponseEntity.badRequest()
                .body(Map.of(HttpConstants.MESSAGE_FIELD, exception.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationError() {

        return ResponseEntity.badRequest()
                .body(Map.of(HttpConstants.MESSAGE_FIELD, "Invalid message request"));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleUnreadableRequest() {

        return ResponseEntity.badRequest()
                .body(Map.of(HttpConstants.MESSAGE_FIELD, "Invalid message request body"));
    }

    @ExceptionHandler(SmsDeliveryException.class)
    public ResponseEntity<Map<String, String>> handleSmsFailure(
            SmsDeliveryException exception
    ) {

        HttpStatus status = exception.isRetryable()
                ? HttpStatus.SERVICE_UNAVAILABLE
                : HttpStatus.UNPROCESSABLE_ENTITY;

        return ResponseEntity.status(status)
                .body(Map.of(HttpConstants.MESSAGE_FIELD, "SMS provider request failed"));
    }
}