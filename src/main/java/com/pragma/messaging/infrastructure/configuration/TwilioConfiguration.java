package com.pragma.messaging.infrastructure.configuration;

import com.pragma.messaging.infrastructure.constants.InfrastructureProperties;
import com.twilio.http.NetworkHttpClient;
import com.twilio.http.TwilioRestClient;

import org.apache.hc.client5.http.config.ConnectionConfig;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.core5.util.Timeout;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TwilioConfiguration {

    @Bean(destroyMethod = "close")
    public PoolingHttpClientConnectionManager twilioConnectionManager() {

        return PoolingHttpClientConnectionManagerBuilder.create()
                .setDefaultConnectionConfig(
                        ConnectionConfig.custom()
                                .setConnectTimeout(Timeout.ofSeconds(2))
                                .setSocketTimeout(Timeout.ofSeconds(5))
                                .build()
                )
                .build();
    }

    @Bean
    public TwilioRestClient twilioRestClient(
            @Value(InfrastructureProperties.TWILIO_ACCOUNT_SID) String accountSid,
            @Value(InfrastructureProperties.TWILIO_AUTH_TOKEN) String authToken,
            PoolingHttpClientConnectionManager connectionManager
    ) {

        if (accountSid.isBlank() || authToken.isBlank()) {
            throw new IllegalStateException(
                    "Twilio credentials must be configured"
            );
        }

        RequestConfig requestConfig = RequestConfig.custom()
                .setConnectionRequestTimeout(Timeout.ofSeconds(1))
                .setResponseTimeout(Timeout.ofSeconds(5))
                .build();

        HttpClientBuilder builder = HttpClientBuilder.create()
                .setConnectionManager(connectionManager)
                .setConnectionManagerShared(true)
                .setDefaultRequestConfig(requestConfig)
                .disableAutomaticRetries()
                .disableRedirectHandling();

        return new TwilioRestClient.Builder(accountSid, authToken)
                .httpClient(new NetworkHttpClient(builder))
                .build();
    }
}