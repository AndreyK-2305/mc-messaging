package com.pragma.messaging.infrastructure.out.twilio;

import com.pragma.messaging.domain.exception.SmsDeliveryException;
import com.pragma.messaging.domain.model.SmsReceipt;
import com.pragma.messaging.domain.spi.ISmsSenderPort;

import com.twilio.exception.ApiConnectionException;
import com.twilio.exception.ApiException;
import com.twilio.http.TwilioRestClient;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;

public class TwilioSmsAdapter implements ISmsSenderPort {

    private final TwilioRestClient client;
    private final PhoneNumber fromNumber;

    public TwilioSmsAdapter(
            TwilioRestClient client,
            String fromNumber
    ) {
        this.client = client;
        this.fromNumber = new PhoneNumber(fromNumber);
    }

    @Override
    public SmsReceipt send(String phoneNumber, String message) {

        Message response;

        try {
            response = Message.creator(
                    new PhoneNumber(phoneNumber),
                    fromNumber,
                    message
            ).create(client);

        } catch (ApiConnectionException exception) {

            throw new SmsDeliveryException(
                    "Could not communicate with SMS provider",
                    true
            );

        } catch (ApiException exception) {

            Integer status = exception.getHttpStatusCode();

            if (status == null) {
                status = exception.getStatusCode();
            }

            boolean retryable = status == null
                    || status == 408
                    || status == 429
                    || (status >= 500 && status <= 599);

            throw new SmsDeliveryException(
                    "SMS provider rejected the request",
                    retryable
            );
        }

        if (response == null || response.getStatus() == null) {
            throw new SmsDeliveryException(
                    "Invalid SMS provider response",
                    false
            );
        }

        return new SmsReceipt(
                response.getSid(),
                response.getStatus().toString()
        );
    }
}