package com.pragma.messaging.infrastructure.configuration;

import com.pragma.messaging.infrastructure.constants.HttpConstants;
import jakarta.servlet.http.HttpServletRequest;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Collections;

public class InternalMessagingAuthorization {

    private final byte[] expectedTokenHash;

    public InternalMessagingAuthorization(String serviceToken) {

        if (serviceToken == null || serviceToken.isBlank()) {
            throw new IllegalStateException(
                    "Internal messaging credential must be configured"
            );
        }

        this.expectedTokenHash = hash(serviceToken);
    }

    public boolean isAuthorized(HttpServletRequest request) {

        var values = Collections.list(
                request.getHeaders(HttpConstants.SERVICE_TOKEN_HEADER)
        );

        if (values.size() != 1) {
            return false;
        }

        String token = values.getFirst();

        if (token.isBlank() || token.contains(",")) {
            return false;
        }

        return MessageDigest.isEqual(
                expectedTokenHash,
                hash(token)
        );
    }

    private static byte[] hash(String value) {

        try {
            return MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "SHA-256 is unavailable",
                    exception
            );
        }
    }
}