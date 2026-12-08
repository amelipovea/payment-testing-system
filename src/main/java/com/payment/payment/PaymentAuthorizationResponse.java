
package com.payment.payment;

public record PaymentAuthorizationResponse(
        String transactionId,
        String status,
        String authorizationCode,
        String reason,
        String message
) {
}
