package com.pragma.messaging.domain.constants;

import java.util.Set;

public final class MessageConstants {

    public static final String PIN_PATTERN = "[0-9]{6}";
    public static final int MAX_MESSAGE_SID_LENGTH = 64;
    public static final Set<String> ACCEPTED_SMS_STATUSES =
            Set.of("accepted", "queued", "sending", "sent", "delivered");
    public static final String ORDER_READY_SMS =
            "Tu pedido #%d esta listo para recoger. PIN de seguridad: %s";

    private MessageConstants() {
    }
}
