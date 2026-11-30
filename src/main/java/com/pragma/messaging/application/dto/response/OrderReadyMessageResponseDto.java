package com.pragma.messaging.application.dto.response;

public record OrderReadyMessageResponseDto(
        String messageSid,
        String status
) {
}