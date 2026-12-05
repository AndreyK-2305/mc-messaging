package com.pragma.messaging.application.mapper;

import org.mapstruct.MappingConstants;
import com.pragma.messaging.application.dto.request.OrderReadyMessageRequestDto;
import com.pragma.messaging.application.dto.response.OrderReadyMessageResponseDto;
import com.pragma.messaging.domain.model.OrderReadyMessage;
import com.pragma.messaging.domain.model.SmsReceipt;

import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface IMessageMapper {

    OrderReadyMessage toModel(
            OrderReadyMessageRequestDto request
    );

    OrderReadyMessageResponseDto toResponse(
            SmsReceipt receipt
    );
}