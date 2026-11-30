package com.pragma.messaging.domain.exception;

public class SmsDeliveryException extends DomainException {

    private final boolean retryable;

    public SmsDeliveryException(String message, boolean retryable) {
        super(message);
        this.retryable = retryable;
    }

    public boolean isRetryable() {
        return retryable;
    }
}