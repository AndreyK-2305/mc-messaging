package com.pragma.messaging.infrastructure.configuration;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

import org.springframework.mock.web.MockHttpServletRequest;

import static org.junit.jupiter.api.Assertions.*;

class InternalMessagingAuthorizationTest {

    private static final String TOKEN = "test-messaging-token";
    private static final String HEADER = "X-Service-Token";

    private final InternalMessagingAuthorization authorization =
            new InternalMessagingAuthorization(TOKEN);

    @Test
    void shouldAcceptCorrectToken() {

        var request = new MockHttpServletRequest();

        request.addHeader(HEADER, TOKEN);

        assertTrue(authorization.isAuthorized(request));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            " ",
            "wrong-token",
            "TEST-MESSAGING-TOKEN",
            "test-messaging-token ",
            " test-messaging-token",
            "test-messaging-token,test-messaging-token"
    })
    void shouldRejectInvalidToken(String token) {

        var request = new MockHttpServletRequest();

        if (token != null) {
            request.addHeader(HEADER, token);
        }

        assertFalse(authorization.isAuthorized(request));
    }

    @Test
    void shouldRejectDuplicateHeaders() {

        var request = new MockHttpServletRequest();

        request.addHeader(HEADER, TOKEN);
        request.addHeader(HEADER, TOKEN);

        assertFalse(authorization.isAuthorized(request));
    }

    @Test
    void shouldRejectJwtWithoutInternalToken() {

        var request = new MockHttpServletRequest();

        request.addHeader("Authorization", "Bearer fake-jwt");

        assertFalse(authorization.isAuthorized(request));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void shouldRejectMissingConfiguration(String token) {

        assertThrows(IllegalStateException.class,
                () -> new InternalMessagingAuthorization(token));
    }
}