package com.pragma.messaging.domain.constants;

public final class MessageErrors {

    public static final String NOTIFICATION_ID_REQUIRED = "Notification ID is required";
    public static final String ORDER_ID_POSITIVE = "Order ID must be positive";
    public static final String PHONE_NUMBER_REQUIRED = "Phone number is required";
    public static final String INVALID_PHONE_NUMBER = "Invalid phone number format";
    public static final String INVALID_PIN = "PIN must contain six digits";
    public static final String MESSAGE_REQUIRED = "Order ready message is required";
    public static final String INVALID_PROVIDER_RESPONSE = "Invalid SMS provider response";

    private MessageErrors() {
    }
}
