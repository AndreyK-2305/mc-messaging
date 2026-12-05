package com.pragma.messaging.domain.usecase;

import com.pragma.messaging.domain.constants.MessageConstants;
import com.pragma.messaging.domain.constants.MessageErrors;
import lombok.RequiredArgsConstructor;
import com.pragma.messaging.domain.api.IMessageServicePort;
import com.pragma.messaging.domain.exception.InvalidMessageException;
import com.pragma.messaging.domain.model.OrderReadyMessage;
import com.pragma.messaging.domain.model.SmsReceipt;
import com.pragma.messaging.domain.spi.IPhoneNumberFormatterPort;
import com.pragma.messaging.domain.spi.ISmsSenderPort;

@RequiredArgsConstructor
public class MessageUseCase implements IMessageServicePort {

    private final ISmsSenderPort smsSenderPort;

    private final IPhoneNumberFormatterPort phoneNumberFormatterPort;

    @Override
    public SmsReceipt sendOrderReady(OrderReadyMessage message) {

        if (message == null) {
            throw new InvalidMessageException(
                    MessageErrors.MESSAGE_REQUIRED
            );
        }

        String phoneNumber = phoneNumberFormatterPort.toFormat(
                message.phoneNumber()
        );

        String content = MessageConstants.ORDER_READY_SMS.formatted(
                message.orderId(),
                message.pin()
        );

        return smsSenderPort.send(phoneNumber, content);
    }
}