package com.pragma.messaging.domain.spi;

import com.pragma.messaging.domain.model.SmsReceipt;

public interface ISmsSenderPort {

    SmsReceipt send(String phoneNumber, String message);
}