package com.pragma.messaging;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "twilio.account-sid=AC00000000000000000000000000000000",
        "twilio.auth-token=test-auth-token",
        "twilio.from-number=+15005550006",
        "internal.messaging-service-token=test-messaging-token"
})
class MessagingApplicationTests {

    @Test
    void contextLoads() {
    }
}