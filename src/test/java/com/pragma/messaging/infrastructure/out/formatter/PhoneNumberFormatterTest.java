package com.pragma.messaging.infrastructure.out.formatter;

import com.pragma.messaging.domain.exception.InvalidMessageException;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

import static org.junit.jupiter.api.Assertions.*;

class PhoneNumberFormatterTest {

    private final PhoneNumberFormatter formatter =
            new PhoneNumberFormatter();

    @ParameterizedTest
    @CsvSource({
            "3001234567, +573001234567",
            "573001234567, +573001234567",
            "+573001234567, +573001234567",
            "+14155552671, +14155552671",
            "+34612345678, +34612345678",
            "' 3001234567 ', +573001234567",
            "+12345678, +12345678",
            "+123456789012345, +123456789012345"
    })
    void shouldNormalizeValidNumbers(String input, String expected) {

        assertEquals(expected, formatter.toFormat(input));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            " ",
            "12345",
            "300123456",
            "30012345678",
            "1234567890",
            "14155552671",
            "+0123456789",
            "+1234567",
            "+1234567890123456",
            "abc1234567",
            "300-123-4567",
            "+57 3001234567",
            "++573001234567"
    })
    void shouldRejectInvalidNumbers(String input) {

        var exception = assertThrows(
                InvalidMessageException.class,
                () -> formatter.toFormat(input)
        );

        assertTrue(exception.getMessage().startsWith(
                "Phone number") ||
                exception.getMessage().equals(
                        "Invalid phone number format"));
    }
}