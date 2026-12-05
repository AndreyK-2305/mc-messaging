package com.pragma.messaging.infrastructure.out.formatter;

import com.pragma.messaging.domain.constants.MessageErrors;
import com.pragma.messaging.domain.exception.InvalidMessageException;
import com.pragma.messaging.domain.spi.IPhoneNumberFormatterPort;

public class PhoneNumberFormatter implements IPhoneNumberFormatterPort {

    private static final String COLOMBIAN_LOCAL = "3[0-9]{9}";

    private static final String COLOMBIAN_INTERNATIONAL = "573[0-9]{9}";

    private static final String E164 = "\\+[1-9][0-9]{7,14}";

    @Override
    public String toFormat(String phoneNumber) {

        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new InvalidMessageException(
                    MessageErrors.PHONE_NUMBER_REQUIRED
            );
        }

        String normalized = phoneNumber.strip();

        if (normalized.matches(COLOMBIAN_LOCAL)) {
            return "+57" + normalized;
        }

        if (normalized.matches(COLOMBIAN_INTERNATIONAL)) {
            return "+" + normalized;
        }

        if (normalized.matches(E164)) {
            return normalized;
        }

        throw new InvalidMessageException(
                MessageErrors.INVALID_PHONE_NUMBER
        );
    }
}