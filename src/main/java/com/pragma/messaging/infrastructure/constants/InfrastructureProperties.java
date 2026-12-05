package com.pragma.messaging.infrastructure.constants;

public final class InfrastructureProperties {

    public static final String MESSAGING_SERVICE_TOKEN = "${internal.messaging-service-token}";
    public static final String TWILIO_FROM_NUMBER = "${twilio.from-number}";
    public static final String TWILIO_ACCOUNT_SID = "${twilio.account-sid}";
    public static final String TWILIO_AUTH_TOKEN = "${twilio.auth-token}";
    public static final String APP_DESCRIPTION = "${app.description}";
    public static final String APP_VERSION = "${app.version}";

    private InfrastructureProperties() {
    }
}
