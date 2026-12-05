package com.pragma.messaging.infrastructure.constants;

public final class HttpConstants {

    public static final String MESSAGE_FIELD = "message";
    public static final String SERVICE_TOKEN_HEADER = "X-Service-Token";
    public static final String MESSAGES_PATH = "/internal/messages";
    public static final String ORDER_READY_PATH = "/order-ready";
    public static final String TOKEN_SCHEME = "internalMessagingToken";
    public static final String ORDER_READY_ENDPOINT = MESSAGES_PATH + ORDER_READY_PATH;

    private HttpConstants() {
    }
}
