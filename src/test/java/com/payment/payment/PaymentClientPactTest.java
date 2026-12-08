package com.payment.payment;

import java.math.BigDecimal;
import java.util.Map;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.PactDslJsonBody;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.PactSpecVersion;
import au.com.dius.pact.core.model.RequestResponsePact;
import au.com.dius.pact.core.model.annotations.Pact;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(PactConsumerTestExt.class)
@PactTestFor(
        providerName = "PaymentGateway",
        pactVersion = PactSpecVersion.V3
)
class PaymentClientPactTest {

    private static final String CONSUMER =
            "PaymentTestingSystem";

    private static final String PROVIDER =
            "PaymentGateway";

    private static final String ENDPOINT =
            "/payments/authorize";

    private static final Map<String, String> REQUEST_HEADERS =
            Map.of(
                    "Content-Type", "application/json",
                    "Accept", "application/json"
            );

    private static final Map<String, String> RESPONSE_HEADERS =
            Map.of("Content-Type", "application/json");

    private PactDslJsonBody requestBody(String amount) {
        return new PactDslJsonBody()
                .stringValue("transactionId", "TX-001")
                .numberValue("amount", new BigDecimal(amount))
                .stringValue("currency", "USD");
    }

    private PaymentAuthorizationRequest createRequest(String amount) {
        return new PaymentAuthorizationRequest(
                "TX-001",
                new BigDecimal(amount),
                "USD"
        );
    }

    private PaymentClient createClient(MockServer mockServer) {
        return new PaymentClient(
                RestClient.builder(),
                mockServer.getUrl()
        );
    }

    // CONTRATO 1: Pago autorizado

    @Pact(consumer = CONSUMER, provider = PROVIDER)
    public RequestResponsePact approvedPaymentPact(
            PactDslWithProvider builder) {

        return builder
                .given("The customer has sufficient funds")
                .uponReceiving("A valid payment authorization request")
                .path(ENDPOINT)
                .method("POST")
                .headers(REQUEST_HEADERS)
                .body(requestBody("150.00"))
                .willRespondWith()
                .status(200)
                .headers(RESPONSE_HEADERS)
                .body(new PactDslJsonBody()
                        .stringValue("transactionId", "TX-001")
                        .stringValue("status", "APPROVED")
                        .stringType("authorizationCode", "AUTH-123"))
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "approvedPaymentPact")
    void shouldAuthorizePayment(MockServer mockServer) {

        // Arrange
        PaymentClient client = createClient(mockServer);

        PaymentAuthorizationRequest request =
                createRequest("150.00");

        // Act
        ResponseEntity<PaymentAuthorizationResponse> response =
                client.authorize(request);

        // Assert
        assertThat(response.getStatusCode().value())
                .isEqualTo(200);

        assertThat(response.getBody()).isNotNull();

        assertThat(response.getBody().transactionId())
                .isEqualTo("TX-001");

        assertThat(response.getBody().status())
                .isEqualTo("APPROVED");

        assertThat(response.getBody().authorizationCode())
                .isEqualTo("AUTH-123");
    }

    // CONTRATO 2: Pago rechazado

    @Pact(consumer = CONSUMER, provider = PROVIDER)
    public RequestResponsePact rejectedPaymentPact(
            PactDslWithProvider builder) {

        return builder
                .given("The customer has insufficient funds")
                .uponReceiving("A payment request with insufficient funds")
                .path(ENDPOINT)
                .method("POST")
                .headers(REQUEST_HEADERS)
                .body(requestBody("150.00"))
                .willRespondWith()
                .status(402)
                .headers(RESPONSE_HEADERS)
                .body(new PactDslJsonBody()
                        .stringValue("transactionId", "TX-001")
                        .stringValue("status", "REJECTED")
                        .stringValue("reason", "INSUFFICIENT_FUNDS"))
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "rejectedPaymentPact")
    void shouldHandleRejectedPayment(MockServer mockServer) {

        // Arrange
        PaymentClient client = createClient(mockServer);

        PaymentAuthorizationRequest request =
                createRequest("150.00");

        // Act
        ResponseEntity<PaymentAuthorizationResponse> response =
                client.authorize(request);

        // Assert
        assertThat(response.getStatusCode().value())
                .isEqualTo(402);

        assertThat(response.getBody()).isNotNull();

        assertThat(response.getBody().transactionId())
                .isEqualTo("TX-001");

        assertThat(response.getBody().status())
                .isEqualTo("REJECTED");

        assertThat(response.getBody().reason())
                .isEqualTo("INSUFFICIENT_FUNDS");

        assertThat(response.getBody().authorizationCode())
                .isNull();
    }

    // CONTRATO 3: Solicitud invalida

    @Pact(consumer = CONSUMER, provider = PROVIDER)
    public RequestResponsePact invalidPaymentPact(
            PactDslWithProvider builder) {

        return builder
                .given("The payment amount is invalid")
                .uponReceiving("A payment request with a zero amount")
                .path(ENDPOINT)
                .method("POST")
                .headers(REQUEST_HEADERS)
                .body(requestBody("0.00"))
                .willRespondWith()
                .status(400)
                .headers(RESPONSE_HEADERS)
                .body(new PactDslJsonBody()
                        .stringValue("status", "ERROR")
                        .stringValue("message", "Invalid payment amount"))
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "invalidPaymentPact")
    void shouldHandleInvalidPaymentRequest(MockServer mockServer) {

        // Arrange
        PaymentClient client = createClient(mockServer);

        PaymentAuthorizationRequest request =
                createRequest("0.00");

        // Act
        ResponseEntity<PaymentAuthorizationResponse> response =
                client.authorize(request);

        // Assert
        assertThat(response.getStatusCode().value())
                .isEqualTo(400);

        assertThat(response.getBody()).isNotNull();

        assertThat(response.getBody().status())
                .isEqualTo("ERROR");

        assertThat(response.getBody().message())
                .isEqualTo("Invalid payment amount");

        assertThat(response.getBody().authorizationCode())
                .isNull();
    }
}
