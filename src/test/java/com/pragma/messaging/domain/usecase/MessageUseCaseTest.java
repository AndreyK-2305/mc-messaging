package com.pragma.messaging.domain.usecase;

import com.pragma.messaging.domain.exception.InvalidMessageException;
import com.pragma.messaging.domain.exception.SmsDeliveryException;
import com.pragma.messaging.domain.model.OrderReadyMessage;
import com.pragma.messaging.domain.model.SmsReceipt;
import com.pragma.messaging.domain.spi.IPhoneNumberFormatterPort;
import com.pragma.messaging.domain.spi.ISmsSenderPort;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MessageUseCaseTest {

    private static final UUID ID = UUID.randomUUID();
    private static final String PHONE = "3001234567";
    private static final String PIN = "038192";
    private static final String NORMALIZED = "+573001234567";

    private static final String CONTENT =
            "Tu pedido #42 esta listo para recoger. PIN de seguridad: 038192";

    @Mock
    private ISmsSenderPort sender;

    @Mock
    private IPhoneNumberFormatterPort formatter;

    @InjectMocks
    private MessageUseCase useCase;

    @Test
    void shouldNormalizePhoneAndSendMessage() {

        var receipt = new SmsReceipt("SM123", "queued");

        when(formatter.toFormat(PHONE)).thenReturn(NORMALIZED);
        when(sender.send(NORMALIZED, CONTENT)).thenReturn(receipt);

        assertEquals(receipt, useCase.sendOrderReady(message()));

        var calls = inOrder(formatter, sender);

        calls.verify(formatter).toFormat(PHONE);
        calls.verify(sender).send(NORMALIZED, CONTENT);

        verifyNoMoreInteractions(formatter, sender);
    }

    @Test
    void shouldRejectNullMessage() {

        assertThrows(InvalidMessageException.class,
                () -> useCase.sendOrderReady(null));

        verifyNoInteractions(formatter, sender);
    }

    @Test
    void shouldNotSendWhenPhoneNormalizationFails() {

        var failure = new InvalidMessageException("Invalid phone");
        var request = message();

        when(formatter.toFormat(PHONE)).thenThrow(failure);

        var result = assertThrows(
                InvalidMessageException.class,
                () -> useCase.sendOrderReady(request)
        );

        assertSame(failure, result);

        verifyNoInteractions(sender);
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void shouldPropagateProviderFailure(boolean retryable) {

        var failure = new SmsDeliveryException(
                "Provider failure", retryable);

        var request = message();

        when(formatter.toFormat(PHONE)).thenReturn(NORMALIZED);
        when(sender.send(NORMALIZED, CONTENT)).thenThrow(failure);

        var result = assertThrows(
                SmsDeliveryException.class,
                () -> useCase.sendOrderReady(request)
        );

        assertSame(failure, result);
        assertEquals(retryable, result.isRetryable());

        verify(sender).send(NORMALIZED, CONTENT);
    }

    @Test
    void shouldRejectMissingNotificationId() {

        assertThrows(InvalidMessageException.class,
                () -> new OrderReadyMessage(null, 42L, PHONE, PIN));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0, -1})
    void shouldRejectInvalidOrderId(Long orderId) {

        assertThrows(InvalidMessageException.class,
                () -> new OrderReadyMessage(ID, orderId, PHONE, PIN));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void shouldRejectMissingPhone(String phone) {

        assertThrows(InvalidMessageException.class,
                () -> new OrderReadyMessage(ID, 42L, phone, PIN));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"12345", "1234567", "abcdef", "12 345"})
    void shouldRejectInvalidPin(String pin) {

        assertThrows(InvalidMessageException.class,
                () -> new OrderReadyMessage(ID, 42L, PHONE, pin));
    }

    @Test
    void shouldRedactSensitiveMessageData() {

        String description = message().toString();

        assertFalse(description.contains(PHONE));
        assertFalse(description.contains(PIN));
        assertTrue(description.contains("REDACTED"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "accepted", "queued", "sending", "sent", "delivered"
    })
    void shouldAcceptValidProviderStatuses(String status) {

        assertEquals(status, new SmsReceipt("SM123", status).status());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"failed", "undelivered", "unknown"})
    void shouldRejectInvalidProviderStatus(String status) {

        var failure = assertThrows(SmsDeliveryException.class,
                () -> new SmsReceipt("SM123", status));

        assertFalse(failure.isRetryable());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void shouldRejectMissingProviderId(String sid) {

        assertThrows(SmsDeliveryException.class,
                () -> new SmsReceipt(sid, "queued"));
    }

    @Test
    void shouldRejectOversizedProviderId() {

        String oversizedSid = "S".repeat(65);

        assertThrows(
                SmsDeliveryException.class,
                () -> new SmsReceipt(oversizedSid, "queued")
        );
    }

    private OrderReadyMessage message() {
        return new OrderReadyMessage(ID, 42L, PHONE, PIN);
    }
}