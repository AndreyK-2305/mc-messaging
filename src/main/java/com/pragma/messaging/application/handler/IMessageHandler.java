package com.pragma.messaging.application.handler;

import com.pragma.messaging.application.dto.request.OrderReadyMessageRequestDto;
import com.pragma.messaging.application.dto.response.OrderReadyMessageResponseDto;

public interface IMessageHandler {

    OrderReadyMessageResponseDto sendOrderReady(
            OrderReadyMessageRequestDto request
    );
}