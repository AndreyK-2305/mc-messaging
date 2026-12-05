package com.pragma.messaging.infrastructure.configuration;

import com.pragma.messaging.infrastructure.constants.HttpConstants;
import com.pragma.messaging.infrastructure.constants.InfrastructureProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

    @Bean
    public InternalMessagingAuthorization internalMessagingAuthorization(
            @Value(InfrastructureProperties.MESSAGING_SERVICE_TOKEN)
            String serviceToken
    ) {

        return new InternalMessagingAuthorization(serviceToken);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            InternalMessagingAuthorization authorization
    ) throws Exception {

        http
                // Stateless service authenticated exclusively by an internal header.
                .csrf(AbstractHttpConfigurer::disable)

                .httpBasic(AbstractHttpConfigurer::disable)

                .formLogin(AbstractHttpConfigurer::disable)

                .logout(AbstractHttpConfigurer::disable)

                .requestCache(AbstractHttpConfigurer::disable)

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .exceptionHandling(exception ->
                        exception.authenticationEntryPoint(
                                new HttpStatusEntryPoint(
                                        HttpStatus.UNAUTHORIZED
                                )
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.POST,
                                HttpConstants.ORDER_READY_ENDPOINT
                        ).access((authentication, context) ->
                                new AuthorizationDecision(
                                        authorization.isAuthorized(
                                                context.getRequest()
                                        )
                                )
                        )

                        .anyRequest().denyAll()
                );

        return http.build();
    }
}