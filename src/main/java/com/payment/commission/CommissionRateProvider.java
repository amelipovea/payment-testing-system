
package com.payment.commission;

import java.math.BigDecimal;

public interface CommissionRateProvider {

    BigDecimal getRate(CommissionTier tier);
}
