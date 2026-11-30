# Messaging Microservice

`mc-messaging` is the SMS messaging microservice for the Pragma Power-Up backend challenge. The Gradle project and Spring Boot application are named `ms-messaging`.

The service receives order-ready notification requests from Plazoleta, normalizes the customer's phone number, builds the SMS content, and submits the message through Twilio Programmable Messaging.

## Technology

| Component | Version |
| --- | --- |
| Java | 21 |
| Spring Boot | 3.5.14 |
| Gradle Wrapper | 8.14.3 |
| Spring Dependency Management | 1.1.7 |
| Twilio Java SDK | 13.2.1 |
| Apache HttpClient | 5 |
| MapStruct | 1.6.3 |
| Springdoc OpenAPI | 2.8.17 |
| JaCoCo | 0.8.13 |

Spring Boot manages the versions of Spring Security, Apache HttpClient, Lombok, JUnit, and Mockito.

## Architecture

The base package is `com.pragma.messaging`.

The service follows hexagonal architecture:

- `domain`: business models, validation, use cases, and ports.
- `application`: request and response DTOs, handlers, and mappers.
- `infrastructure`: REST controllers, security configuration, phone number normalization, and the Twilio adapter.

The domain depends only on Java. External dependencies are injected through explicit port implementations.

Messaging has no database and does not communicate directly with Users. Order state management, delivery PIN generation, notification persistence, and retry scheduling belong to Plazoleta.

## Local setup

Install JDK 21 and clone the repository. The Gradle Wrapper provides the required Gradle version.

Copy the environment template:

```powershell
Copy-Item .env.example .env
```

Configure the following environment variables:

| Variable | Purpose |
| --- | --- |
| `INTERNAL_MESSAGING_SERVICE_TOKEN` | Shared internal credential used by Plazoleta. |
| `TWILIO_ACCOUNT_SID` | Twilio account identifier. |
| `TWILIO_AUTH_TOKEN` | Twilio authentication credential. |
| `TWILIO_FROM_NUMBER` | SMS-capable Twilio sender number in E.164 format. |

All four variables must be configured before starting the application. The internal service credential must match the value configured in Plazoleta.

Never commit credentials to source control. The local `.env` file is ignored by Git.

## Run the application

Load the environment variables from `.env` into the current PowerShell process:

```powershell
$variables = @(
    "INTERNAL_MESSAGING_SERVICE_TOKEN",
    "TWILIO_ACCOUNT_SID",
    "TWILIO_AUTH_TOKEN",
    "TWILIO_FROM_NUMBER"
)

foreach ($variable in $variables) {
    $line = Get-Content .env |
        Where-Object { $_ -match "^$variable=" } |
        Select-Object -First 1

    if ($null -ne $line) {
        [Environment]::SetEnvironmentVariable(
            $variable,
            ($line -replace "^$variable=", ""),
            "Process"
        )
    }
}

.\gradlew.bat bootRun
```

The application listens on port `8086`.

Docker and database services are not required.

- Swagger UI: http://localhost:8086/swagger-ui/index.html
- OpenAPI JSON: http://localhost:8086/v3/api-docs

## Internal authentication

The internal messaging endpoint requires a dedicated credential through the `X-Service-Token` header.

Authentication is stateless. Missing, invalid, blank, and duplicated credentials are rejected. Credential verification uses SHA-256 and constant-time digest comparison.

JWTs, session cookies, HTTP Basic authentication, and form-based authentication are not supported.

Swagger and OpenAPI documentation are accessible without the internal credential. All other routes are denied.

Use HTTPS or an appropriately secured internal transport when deploying the service.

## Send an order-ready notification

`POST /internal/messages/order-ready`

The request must include the `X-Service-Token` header and an `application/json` body.

```json
{
    "notificationId": "550e8400-e29b-41d4-a716-446655440000",
    "orderId": 42,
    "phoneNumber": "3001234567",
    "pin": "038192"
}
```

The notification ID identifies the notification registered by Plazoleta. The order ID must be positive. The PIN is supplied as a six-digit string to preserve leading zeros.

Example successful response:

```json
{
    "messageSid": "SM00000000000000000000000000000000",
    "status": "queued"
}
```

| Status | Meaning |
| --- | --- |
| `200 OK` | The provider accepted the SMS request. |
| `400 Bad Request` | Invalid request or phone number. |
| `401 Unauthorized` | Missing or invalid internal credential. |
| `422 Unprocessable Entity` | Permanent SMS provider failure. |
| `503 Service Unavailable` | Temporary SMS provider failure. |

Successful provider statuses include `accepted`, `queued`, `sending`, `sent`, and `delivered`.

A successful HTTP response does not guarantee delivery to the customer's handset.

## Phone number normalization

Messaging converts supported Colombian mobile numbers to E.164 format.

| Input | Normalized value |
| --- | --- |
| `3001234567` | `+573001234567` |
| `573001234567` | `+573001234567` |
| `+573001234567` | `+573001234567` |
| `+14155552671` | `+14155552671` |

International numbers must include the country prefix and a leading plus sign, except for the supported Colombian format.

Validation is syntactic and does not guarantee that a number exists or can receive SMS messages.

## SMS provider integration

The Twilio adapter uses Programmable Messaging through an injected `TwilioRestClient`.

The SMS contains the order ID and delivery PIN supplied by Plazoleta.

Connection failures, HTTP 408, HTTP 429, and provider 5xx errors are classified as retryable. Other provider errors are treated as permanent failures.

Automatic HTTP retries and redirects are disabled. Retry scheduling belongs exclusively to Plazoleta.

The HTTP client configures connection, connection-pool acquisition, socket, and response timeouts.

Messaging does not persist notifications or implement independent idempotency guarantees. Repeated requests may produce duplicate SMS messages.

Phone numbers, delivery PINs, message bodies, and authentication credentials must not be exposed through application logs or error responses.

## Run tests

```powershell
.\gradlew.bat clean test jacocoTestReport bootJar
```

Tests cover:

- Domain validation and message construction.
- Phone number normalization.
- Twilio adapter behavior and provider error translation.
- Internal credential validation.
- REST contracts and Spring Security integration.
- OpenAPI documentation.

Automated tests use simulated provider responses and isolated test credentials. No real SMS messages are sent.

Coverage reports are available at:

- `build/reports/jacoco/test/html/index.html`
- `build/reports/jacoco/test/jacocoTestReport.xml`

Test execution reports are available at `build/reports/tests/test/index.html`.

Live communication with Plazoleta, Users, and Twilio is verified separately during end-to-end integration.