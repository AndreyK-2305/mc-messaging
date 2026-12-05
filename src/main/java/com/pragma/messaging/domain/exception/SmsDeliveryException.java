package com.pragma.messaging.domain.exception;

import lombok.Getter;
public class SmsDeliveryException extends DomainException {

    @Getter
    private final boolean retryable;

    public SmsDeliveryException(String message, boolean retryable) {
        super(message);
        this.retryable = retryable;
    }

}