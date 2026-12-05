package com.pragma.messaging.domain.model;

import com.pragma.messaging.domain.constants.MessageConstants;
import com.pragma.messaging.domain.constants.MessageErrors;
import com.pragma.messaging.domain.exception.SmsDeliveryException;

public record SmsReceipt(
        String messageSid,
        String status
) {

    public SmsReceipt {

        if (messageSid == null
                || messageSid.isBlank()
                || messageSid.length() > MessageConstants.MAX_MESSAGE_SID_LENGTH
                || status == null
                || !MessageConstants.ACCEPTED_SMS_STATUSES.contains(status)) {

            throw new SmsDeliveryException(
                    MessageErrors.INVALID_PROVIDER_RESPONSE,
                    false
            );
        }
    }
}