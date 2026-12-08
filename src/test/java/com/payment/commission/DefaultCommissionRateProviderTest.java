package com.payment.commission;

import java.math.BigDecimal;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DefaultCommissionRateProviderTest {

    @ParameterizedTest(name = "Tramo {0}: tasa esperada {1}")
    @CsvSource({
        "BASIC, 0.03",
        "STANDARD, 0.02",
        "PREMIUM, 0.01"
    })
    void shouldReturnCorrectRateForEachTier(
            CommissionTier tier, String expectedRate) {

        // Arrange
        DefaultCommissionRateProvider rateProvider =
                new DefaultCommissionRateProvider();

        BigDecimal expected = new BigDecimal(expectedRate);

        // Act
        BigDecimal result = rateProvider.getRate(tier);

        // Assert
        assertEquals(expected, result);
    }
}
