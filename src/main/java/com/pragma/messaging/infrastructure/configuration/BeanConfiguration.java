package com.pragma.messaging.infrastructure.configuration;

import com.pragma.messaging.infrastructure.constants.InfrastructureProperties;
import com.pragma.messaging.domain.api.IMessageServicePort;
import com.pragma.messaging.domain.spi.IPhoneNumberFormatterPort;
import com.pragma.messaging.domain.spi.ISmsSenderPort;
import com.pragma.messaging.domain.usecase.MessageUseCase;
import com.pragma.messaging.infrastructure.out.formatter.PhoneNumberFormatter;
import com.pragma.messaging.infrastructure.out.twilio.TwilioSmsAdapter;

import com.twilio.http.TwilioRestClient;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {

    @Bean
    public IPhoneNumberFormatterPort phoneNumberFormatterPort() {
        return new PhoneNumberFormatter();
    }

    @Bean
    public ISmsSenderPort smsSenderPort(
            TwilioRestClient client,
            @Value(InfrastructureProperties.TWILIO_FROM_NUMBER) String fromNumber
    ) {

        if (!fromNumber.matches("\\+[1-9][0-9]{7,14}")) {
            throw new IllegalStateException(
                    "Twilio sender number must use E.164 format"
            );
        }

        return new TwilioSmsAdapter(client, fromNumber);
    }

    @Bean
    public IMessageServicePort messageServicePort(
            ISmsSenderPort smsSenderPort,
            IPhoneNumberFormatterPort phoneNumberFormatterPort
    ) {
        return new MessageUseCase(
                smsSenderPort,
                phoneNumberFormatterPort
        );
    }
}