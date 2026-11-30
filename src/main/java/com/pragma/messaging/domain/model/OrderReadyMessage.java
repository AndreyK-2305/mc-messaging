package com.pragma.messaging.domain.model;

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
                    "Notification ID is required"
            );
        }

        if (orderId == null || orderId <= 0) {
            throw new InvalidMessageException(
                    "Order ID must be positive"
            );
        }

        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new InvalidMessageException(
                    "Phone number is required"
            );
        }

        if (pin == null || !pin.matches("\\d{6}")) {
            throw new InvalidMessageException(
                    "PIN must contain six digits"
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