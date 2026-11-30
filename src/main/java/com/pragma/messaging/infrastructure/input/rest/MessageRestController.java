package com.pragma.messaging.infrastructure.input.rest;

import com.pragma.messaging.application.dto.request.OrderReadyMessageRequestDto;
import com.pragma.messaging.application.dto.response.OrderReadyMessageResponseDto;
import com.pragma.messaging.application.handler.IMessageHandler;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/internal/messages")
@RequiredArgsConstructor
@Tag(name = "Internal Messaging") @SecurityRequirement(name = "internalMessagingToken")
public class MessageRestController {

    private final IMessageHandler messageHandler;

    @PostMapping("/order-ready")
    @Operation(
            summary = "Send an order-ready SMS",
            description = """
                    Sends the delivery PIN to the customer's phone.
                    A successful response indicates provider acceptance,
                    not guaranteed SMS delivery.
                    """
    )
    @ApiResponse(responseCode = "200",
            description = "SMS accepted by provider")
    @ApiResponse(responseCode = "400",
            description = "Invalid request")
    @ApiResponse(responseCode = "401",
            description = "Invalid or missing service credential")
    @ApiResponse(responseCode = "422",
            description = "Permanent SMS provider failure")
    @ApiResponse(responseCode = "503",
            description = "Temporary SMS provider failure")
    public ResponseEntity<OrderReadyMessageResponseDto> sendOrderReady(

            @Valid @RequestBody OrderReadyMessageRequestDto request

    ) {

        return ResponseEntity.ok(
                messageHandler.sendOrderReady(request)
        );
    }
}