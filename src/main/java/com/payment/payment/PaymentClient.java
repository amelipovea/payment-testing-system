
package com.payment.payment;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class PaymentClient {

    private final RestClient restClient;

    public PaymentClient(
            RestClient.Builder builder,
            @Value("${payment.gateway.base-url}") String baseUrl) {

        this.restClient = builder
                .baseUrl(baseUrl)
                .build();
    }

    public ResponseEntity<PaymentAuthorizationResponse> authorize(
            PaymentAuthorizationRequest request) {

        return restClient.post()
                .uri("/payments/authorize")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .onStatus(
                        status -> status.value() == 400
                                || status.value() == 402,
                        (httpRequest, httpResponse) -> {
                            // Permite procesar las respuestas de error
                            // esperadas como parte del contrato.
                        }
                )
                .toEntity(PaymentAuthorizationResponse.class);
    }
}
