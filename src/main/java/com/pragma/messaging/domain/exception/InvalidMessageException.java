package com.pragma.messaging.domain.exception;

public class InvalidMessageException extends DomainException {

    public InvalidMessageException(String message) {
        super(message);
    }
}