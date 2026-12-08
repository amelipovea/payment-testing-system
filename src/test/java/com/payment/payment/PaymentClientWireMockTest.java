package com.payment.payment;

import java.math.BigDecimal;

import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import com.github.tomakehurst.wiremock.junit5.WireMockRuntimeInfo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@WireMockTest
class PaymentClientWireMockTest {

    private static final String ENDPOINT =
            "/payments/authorize";

    private PaymentClient client;

    @BeforeEach
    void setUp(WireMockRuntimeInfo wireMockInfo) {
        client = new PaymentClient(
                RestClient.builder(),
                wireMockInfo.getHttpBaseUrl()
        );
    }

    private PaymentAuthorizationRequest createRequest(String amount) {
        return new PaymentAuthorizationRequest(
                "TX-001",
                new BigDecimal(amount),
                "USD"
        );
    }

    private String requestJson(String amount) {
        return """
                {
                    "transactionId": "TX-001",
                    "amount": %s,
                    "currency": "USD"
                }
                """.formatted(amount);
    }

    private void stubPaymentResponse(
            String amount,
            int status,
            String responseBody) {

        stubFor(post(urlEqualTo(ENDPOINT))
                .withHeader("Content-Type",
                        containing("application/json"))
                .withHeader("Accept",
                        containing("application/json"))
                .withRequestBody(equalToJson(requestJson(amount)))
                .willReturn(aResponse()
                        .withStatus(status)
                        .withHeader("Content-Type", "application/json")
                        .withBody(responseBody)));
    }

    private void verifyPaymentRequest(String amount) {
        verify(1, postRequestedFor(urlEqualTo(ENDPOINT))
                .withHeader("Content-Type",
                        containing("application/json"))
                .withHeader("Accept",
                        containing("application/json"))
                .withRequestBody(equalToJson(requestJson(amount))));
    }

    @Test
    void shouldAuthorizePaymentSuccessfully() {

        // Arrange
        stubPaymentResponse("150.00", 200, """
                {
                    "transactionId": "TX-001",
                    "status": "APPROVED",
                    "authorizationCode": "AUTH-123"
                }
                """);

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

        verifyPaymentRequest("150.00");
    }

    @Test
    void shouldHandleInsufficientFunds() {

        // Arrange
        stubPaymentResponse("150.00", 402, """
                {
                    "transactionId": "TX-001",
                    "status": "REJECTED",
                    "reason": "INSUFFICIENT_FUNDS"
                }
                """);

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

        verifyPaymentRequest("150.00");
    }

    @Test
    void shouldHandleInvalidPaymentAmount() {

        // Arrange
        stubPaymentResponse("0.00", 400, """
                {
                    "status": "ERROR",
                    "message": "Invalid payment amount"
                }
                """);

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

        verifyPaymentRequest("0.00");
    }

    @Test
    void shouldThrowExceptionWhenGatewayFails() {

        // Arrange
        stubPaymentResponse("150.00", 500, """
                {
                    "status": "ERROR",
                    "message": "Internal server error"
                }
                """);

        PaymentAuthorizationRequest request =
                createRequest("150.00");

        // Act
        HttpServerErrorException exception = assertThrows(
                HttpServerErrorException.class,
                () -> client.authorize(request)
        );

        // Assert
        assertThat(exception.getStatusCode().value())
                .isEqualTo(500);

        assertThat(exception.getResponseBodyAsString())
                .contains("Internal server error");

        verifyPaymentRequest("150.00");
    }
}
