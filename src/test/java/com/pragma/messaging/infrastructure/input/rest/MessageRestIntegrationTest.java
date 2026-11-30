package com.pragma.messaging.infrastructure.input.rest;

import com.pragma.messaging.domain.exception.SmsDeliveryException;
import com.pragma.messaging.domain.model.SmsReceipt;
import com.pragma.messaging.domain.spi.ISmsSenderPort;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "twilio.account-sid=AC00000000000000000000000000000000",
        "twilio.auth-token=test-auth-token",
        "twilio.from-number=+15005550006",
        "internal.messaging-service-token=test-messaging-token"
})
@AutoConfigureMockMvc
class MessageRestIntegrationTest {

    private static final String PATH =
            "/internal/messages/order-ready";

    private static final String TOKEN = "test-messaging-token";
    private static final String HEADER = "X-Service-Token";

    private static final String PHONE = "+573001234567";

    private static final String MESSAGE =
            "Tu pedido #42 esta listo para recoger. PIN de seguridad: 038192";

    private static final String BODY = """
            {
              "notificationId": "550e8400-e29b-41d4-a716-446655440000",
              "orderId": 42,
              "phoneNumber": "3001234567",
              "pin": "038192"
            }
            """;

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ISmsSenderPort sender;

    @Test
    void shouldSendOrderReadyMessage() throws Exception {

        when(sender.send(PHONE, MESSAGE))
                .thenReturn(new SmsReceipt("SM123", "queued"));

        mvc.perform(authorizedRequest(BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.messageSid").value("SM123"))
                .andExpect(jsonPath("$.status").value("queued"))
                .andExpect(jsonPath("$.pin").doesNotExist())
                .andExpect(jsonPath("$.phoneNumber").doesNotExist())
                .andExpect(jsonPath("$.notificationId").doesNotExist())
                .andExpect(header().doesNotExist("Set-Cookie"));

        verify(sender).send(PHONE, MESSAGE);
        verifyNoMoreInteractions(sender);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            "wrong-token",
            " ",
            "test-messaging-token,test-messaging-token"
    })
    void shouldRejectInvalidCredentials(String token)
            throws Exception {

        var request = post(PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .content(BODY);

        if (token != null) {
            request.header(HEADER, token);
        }

        mvc.perform(request)
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(sender);
    }

    @Test
    void shouldRejectDuplicateCredentials() throws Exception {

        mvc.perform(post(PATH)
                        .header(HEADER, TOKEN, TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BODY))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(sender);
    }

    @Test
    void shouldRejectJwtAuthentication() throws Exception {

        mvc.perform(post(PATH)
                        .header("Authorization", "Bearer fake-jwt")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BODY))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(sender);
    }

    @Test
    void shouldRejectGetRequest() throws Exception {

        mvc.perform(get(PATH).header(HEADER, TOKEN))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(sender);
    }

    @ParameterizedTest
    @CsvSource({
            "'42', '0'",
            "'42', '-1'",
            "'42', 'null'",
            "'038192', '12345'",
            "'038192', 'abcdef'",
            "'038192', '1234567'",
            "'3001234567', '12345'",
            "'3001234567', 'abc123'",
            "'550e8400-e29b-41d4-a716-446655440000', 'invalid'"
    })
    void shouldRejectInvalidRequests(
            String original, String replacement
    ) throws Exception {

        mvc.perform(authorizedRequest(
                        BODY.replace(original, replacement)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(sender);
    }

    @Test
    void shouldRejectMalformedJson() throws Exception {

        mvc.perform(authorizedRequest("{invalid"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(sender);
    }

    @ParameterizedTest
    @CsvSource({
            "true, 503",
            "false, 422"
    })
    void shouldTranslateProviderFailures(
            boolean retryable, int expectedStatus
    ) throws Exception {

        when(sender.send(PHONE, MESSAGE))
                .thenThrow(new SmsDeliveryException(
                        "Sensitive provider error: 038192",
                        retryable
                ));

        mvc.perform(authorizedRequest(BODY))
                .andExpect(status().is(expectedStatus))
                .andExpect(jsonPath("$.message")
                        .value("SMS provider request failed"))
                .andExpect(content().string(
                        not(containsString("038192"))))
                .andExpect(content().string(
                        not(containsString("Sensitive provider error"))));

        verify(sender).send(PHONE, MESSAGE);
    }

    @Test
    void shouldExposeOpenApiDocumentation() throws Exception {

        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath(
                        "$.components.securitySchemes.internalMessagingToken.type")
                        .value("apiKey"))
                .andExpect(jsonPath(
                        "$.components.securitySchemes.internalMessagingToken.name")
                        .value(HEADER))
                .andExpect(jsonPath(
                        "$['paths']['/internal/messages/order-ready']['post']['security'][0]['internalMessagingToken']")
                        .isArray());

        verifyNoInteractions(sender);
    }

    @Test
    void shouldDenyUnknownEndpoints() throws Exception {

        mvc.perform(get("/unknown").header(HEADER, TOKEN))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(sender);
    }

    private MockHttpServletRequestBuilder authorizedRequest(
            String body
    ) {

        return post(PATH)
                .header(HEADER, TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body);
    }
}