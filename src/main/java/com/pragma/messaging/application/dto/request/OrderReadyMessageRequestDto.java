package com.pragma.messaging.application.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record OrderReadyMessageRequestDto(

        @NotNull
        UUID notificationId,

        @NotNull
        @Positive
        Long orderId,

        @NotBlank
        @Size(max = 32)
        String phoneNumber,

        @NotBlank
        @Pattern(regexp = "[0-9]{6}")
        String pin

) {

    @Override
    public String toString() {
        return "OrderReadyMessageRequestDto[notificationId="
                + notificationId
                + ", orderId=" + orderId
                + ", phoneNumber=REDACTED, pin=REDACTED]";
    }
}