package com.payment.commission;

import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class DefaultCommissionRateProvider
        implements CommissionRateProvider {

    @Override
    public BigDecimal getRate(CommissionTier tier) {
        return switch (tier) {
            case BASIC -> new BigDecimal("0.03");
            case STANDARD -> new BigDecimal("0.02");
            case PREMIUM -> new BigDecimal("0.01");
        };
    }
}
