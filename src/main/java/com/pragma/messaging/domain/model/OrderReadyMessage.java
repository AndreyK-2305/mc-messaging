package com.pragma.messaging.domain.model;

import com.pragma.messaging.domain.constants.MessageConstants;
import com.pragma.messaging.domain.constants.MessageErrors;
import com.pragma.messaging.domain.exception.InvalidMessageException;

import java.util.UUID;

public record OrderReadyMessage(
        UUID notificationId,
        Long orderId,
        String phoneNumber,
        String pin
) {

    public OrderReadyMessage {

        if (notificationId == null) {
            throw new InvalidMessageException(
                    MessageErrors.NOTIFICATION_ID_REQUIRED
            );
        }

        if (orderId == null || orderId <= 0) {
            throw new InvalidMessageException(
                    MessageErrors.ORDER_ID_POSITIVE
            );
        }

        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new InvalidMessageException(
                    MessageErrors.PHONE_NUMBER_REQUIRED
            );
        }

        if (pin == null || !pin.matches(MessageConstants.PIN_PATTERN)) {
            throw new InvalidMessageException(
                    MessageErrors.INVALID_PIN
            );
        }
    }

    @Override
    public String toString() {
        return "OrderReadyMessage[notificationId="
                + notificationId
                + ", orderId=" + orderId
                + ", phoneNumber=REDACTED, pin=REDACTED]";
    }
}