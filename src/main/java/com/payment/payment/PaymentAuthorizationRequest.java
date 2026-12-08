package com.payment.payment;

import java.math.BigDecimal;

public record PaymentAuthorizationRequest(
        String transactionId,
        BigDecimal amount,
        String currency
) {
}
