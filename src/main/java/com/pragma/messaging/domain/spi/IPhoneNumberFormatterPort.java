package com.pragma.messaging.domain.spi;

public interface IPhoneNumberFormatterPort {

    String toFormat(String phoneNumber);
}