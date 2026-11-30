package com.pragma.messaging.domain.api;

import com.pragma.messaging.domain.model.OrderReadyMessage;
import com.pragma.messaging.domain.model.SmsReceipt;

public interface IMessageServicePort {

    SmsReceipt sendOrderReady(OrderReadyMessage message);
}