package com.pragma.messaging.infrastructure.out.twilio;

import com.pragma.messaging.domain.exception.SmsDeliveryException;
import com.pragma.messaging.domain.model.SmsReceipt;

import com.twilio.exception.ApiConnectionException;
import com.twilio.exception.ApiException;
import com.twilio.http.TwilioRestClient;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.rest.api.v2010.account.MessageCreator;
import com.twilio.type.PhoneNumber;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

import org.mockito.MockedStatic;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TwilioSmsAdapterTest {

    private static final String FROM = "+15005550006";
    private static final String TO = "+573001234567";
    private static final String BODY = "Test PIN: 038192";

    private TwilioRestClient client;
    private MessageCreator creator;
    private MockedStatic<Message> factory;
    private TwilioSmsAdapter adapter;

    @BeforeEach
    void setUp() {

        client = mock(TwilioRestClient.class);
        creator = mock(MessageCreator.class);

        factory = mockStatic(Message.class);

        factory.when(() -> Message.creator(
                any(PhoneNumber.class),
                any(PhoneNumber.class),
                eq(BODY)
        )).thenReturn(creator);

        adapter = new TwilioSmsAdapter(client, FROM);
    }

    @AfterEach
    void tearDown() {
        factory.close();
    }

    @ParameterizedTest
    @EnumSource(value = Message.Status.class, names = {
            "ACCEPTED", "QUEUED", "SENDING", "SENT", "DELIVERED"
    })
    void shouldReturnAcceptedReceipt(Message.Status status) {

        Message response = mock(Message.class);

        when(response.getSid()).thenReturn("SM123");
        when(response.getStatus()).thenReturn(status);
        when(creator.create(client)).thenReturn(response);

        assertEquals(
                new SmsReceipt("SM123", status.toString()),
                adapter.send(TO, BODY)
        );

        factory.verify(() -> Message.creator(
                argThat((PhoneNumber number) ->
                        TO.equals(number.toString())),
                argThat((PhoneNumber number) ->
                        FROM.equals(number.toString())),
                eq(BODY)
        ));

        verify(creator).create(client);
        verifyNoMoreInteractions(creator);
    }

    @ParameterizedTest
    @CsvSource({
            "400, false",
            "401, false",
            "403, false",
            "404, false",
            "408, true",
            "422, false",
            "429, true",
            "500, true",
            "502, true",
            "503, true",
            "504, true"
    })
    void shouldTranslateProviderErrors(
            int status, boolean retryable
    ) {

        ApiException providerError = mock(ApiException.class);

        when(providerError.getHttpStatusCode()).thenReturn(status);
        when(creator.create(client)).thenThrow(providerError);

        var failure = assertThrows(SmsDeliveryException.class,
                () -> adapter.send(TO, BODY));

        assertEquals(retryable, failure.isRetryable());
        assertEquals("SMS provider rejected the request",
                failure.getMessage());
        assertNull(failure.getCause());

        verify(creator).create(client);
    }

    @Test
    void shouldUseFallbackStatusCode() {

        var providerError = new ApiException("Provider error", 429);

        when(creator.create(client)).thenThrow(providerError);

        var failure = assertThrows(SmsDeliveryException.class,
                () -> adapter.send(TO, BODY));

        assertTrue(failure.isRetryable());
    }

    @Test
    void shouldRetryUnknownProviderError() {

        when(creator.create(client))
                .thenThrow(new ApiException("Unknown error"));

        var failure = assertThrows(SmsDeliveryException.class,
                () -> adapter.send(TO, BODY));

        assertTrue(failure.isRetryable());
    }

    @Test
    void shouldTranslateConnectionFailure() {

        when(creator.create(client))
                .thenThrow(mock(ApiConnectionException.class));

        var failure = assertThrows(SmsDeliveryException.class,
                () -> adapter.send(TO, BODY));

        assertTrue(failure.isRetryable());
        assertNull(failure.getCause());

        verify(creator).create(client);
    }

    @Test
    void shouldRejectNullResponse() {

        when(creator.create(client)).thenReturn(null);

        assertPermanentFailure();
    }

    @Test
    void shouldRejectMissingStatus() {

        when(creator.create(client))
                .thenReturn(mock(Message.class));

        assertPermanentFailure();
    }

    @ParameterizedTest
    @EnumSource(value = Message.Status.class, names = {
            "FAILED", "UNDELIVERED", "CANCELED"
    })
    void shouldRejectUnacceptedStatus(Message.Status status) {

        Message response = mock(Message.class);

        when(response.getSid()).thenReturn("SM123");
        when(response.getStatus()).thenReturn(status);
        when(creator.create(client)).thenReturn(response);

        assertPermanentFailure();
    }

    @Test
    void shouldRejectMissingMessageSid() {

        Message response = mock(Message.class);

        when(response.getStatus()).thenReturn(Message.Status.QUEUED);
        when(creator.create(client)).thenReturn(response);

        assertPermanentFailure();
    }

    private void assertPermanentFailure() {

        var failure = assertThrows(SmsDeliveryException.class,
                () -> adapter.send(TO, BODY));

        assertFalse(failure.isRetryable());

        verify(creator).create(client);
    }
}