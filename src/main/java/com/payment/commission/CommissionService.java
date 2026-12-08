package com.payment.commission;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Service;

@Service
public class CommissionService {

    private static final BigDecimal FIRST_THRESHOLD =
            new BigDecimal("100.00");

    private static final BigDecimal SECOND_THRESHOLD =
            new BigDecimal("500.00");

    private final CommissionRateProvider rateProvider;

    public CommissionService(CommissionRateProvider rateProvider) {
        this.rateProvider = rateProvider;
    }

    public BigDecimal calculateCommission(BigDecimal amount) {

        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException(
                    "El monto de la transacción debe ser mayor a cero"
            );
        }

        CommissionTier tier = determineTier(amount);

        BigDecimal rate = rateProvider.getRate(tier);

        return amount.multiply(rate)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private CommissionTier determineTier(BigDecimal amount) {

        if (amount.compareTo(FIRST_THRESHOLD) < 0) {
            return CommissionTier.BASIC;
        }

        if (amount.compareTo(SECOND_THRESHOLD) < 0) {
            return CommissionTier.STANDARD;
        }

        return CommissionTier.PREMIUM;
    }
}
