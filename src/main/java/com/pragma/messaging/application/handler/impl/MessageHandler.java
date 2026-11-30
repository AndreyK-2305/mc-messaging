package com.pragma.messaging.application.handler.impl;

import com.pragma.messaging.application.dto.request.OrderReadyMessageRequestDto;
import com.pragma.messaging.application.dto.response.OrderReadyMessageResponseDto;
import com.pragma.messaging.application.handler.IMessageHandler;
import com.pragma.messaging.application.mapper.IMessageMapper;
import com.pragma.messaging.domain.api.IMessageServicePort;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MessageHandler implements IMessageHandler {

    private final IMessageServicePort messageServicePort;

    private final IMessageMapper messageMapper;

    @Override
    public OrderReadyMessageResponseDto sendOrderReady(
            OrderReadyMessageRequestDto request
    ) {

        return messageMapper.toResponse(
                messageServicePort.sendOrderReady(
                        messageMapper.toModel(request)
                )
        );
    }
}