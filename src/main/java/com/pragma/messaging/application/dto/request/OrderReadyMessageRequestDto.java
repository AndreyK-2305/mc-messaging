package com.pragma.messaging.application.dto.request;

import com.pragma.messaging.application.constants.ValidationConstants;
import com.pragma.messaging.domain.constants.MessageConstants;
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
        @Size(max = ValidationConstants.MAX_PHONE_LENGTH)
        String phoneNumber,

        @NotBlank
        @Pattern(regexp = MessageConstants.PIN_PATTERN)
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