package com.pragma.messaging.domain.usecase;

import com.pragma.messaging.domain.api.IMessageServicePort;
import com.pragma.messaging.domain.exception.InvalidMessageException;
import com.pragma.messaging.domain.model.OrderReadyMessage;
import com.pragma.messaging.domain.model.SmsReceipt;
import com.pragma.messaging.domain.spi.IPhoneNumberFormatterPort;
import com.pragma.messaging.domain.spi.ISmsSenderPort;

public class MessageUseCase implements IMessageServicePort {

    private final ISmsSenderPort smsSenderPort;

    private final IPhoneNumberFormatterPort phoneNumberFormatterPort;

    public MessageUseCase(
            ISmsSenderPort smsSenderPort,
            IPhoneNumberFormatterPort phoneNumberFormatterPort
    ) {
        this.smsSenderPort = smsSenderPort;
        this.phoneNumberFormatterPort = phoneNumberFormatterPort;
    }

    @Override
    public SmsReceipt sendOrderReady(OrderReadyMessage message) {

        if (message == null) {
            throw new InvalidMessageException(
                    "Order ready message is required"
            );
        }

        String phoneNumber = phoneNumberFormatterPort.toFormat(
                message.phoneNumber()
        );

        String content = """
                Tu pedido #%d esta listo para recoger. PIN de seguridad: %s
                """.strip().formatted(
                message.orderId(),
                message.pin()
        );

        return smsSenderPort.send(phoneNumber, content);
    }
}