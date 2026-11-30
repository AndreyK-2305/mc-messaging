package com.pragma.messaging.domain.model;

import com.pragma.messaging.domain.exception.SmsDeliveryException;

import java.util.Set;

public record SmsReceipt(
        String messageSid,
        String status
) {

    private static final Set<String> ACCEPTED_STATUSES =
            Set.of(
                    "accepted",
                    "queued",
                    "sending",
                    "sent",
                    "delivered"
            );

    public SmsReceipt {

        if (messageSid == null
                || messageSid.isBlank()
                || messageSid.length() > 64
                || status == null
                || !ACCEPTED_STATUSES.contains(status)) {

            throw new SmsDeliveryException(
                    "Invalid SMS provider response",
                    false
            );
        }
    }
}