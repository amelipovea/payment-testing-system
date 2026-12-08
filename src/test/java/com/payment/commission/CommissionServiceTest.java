package com.payment.commission;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class CommissionServiceTest {

    @Mock
    private CommissionRateProvider rateProvider;

    @InjectMocks
    private CommissionService commissionService;

    @Test
    void shouldCalculateBasicCommission() {
        // Arrange
        BigDecimal amount = new BigDecimal("50.00");

        when(rateProvider.getRate(CommissionTier.BASIC))
                .thenReturn(new BigDecimal("0.03"));

        // Act
        BigDecimal result =
                commissionService.calculateCommission(amount);

        // Assert
        assertEquals(new BigDecimal("1.50"), result);
        verify(rateProvider).getRate(CommissionTier.BASIC);
    }

    @Test
    void shouldCalculateStandardCommission() {
        // Arrange
        BigDecimal amount = new BigDecimal("250.00");

        when(rateProvider.getRate(CommissionTier.STANDARD))
                .thenReturn(new BigDecimal("0.02"));

        // Act
        BigDecimal result =
                commissionService.calculateCommission(amount);

        // Assert
        assertEquals(new BigDecimal("5.00"), result);
        verify(rateProvider).getRate(CommissionTier.STANDARD);
    }

    @Test
    void shouldCalculatePremiumCommission() {
        // Arrange
        BigDecimal amount = new BigDecimal("1000.00");

        when(rateProvider.getRate(CommissionTier.PREMIUM))
                .thenReturn(new BigDecimal("0.01"));

        // Act
        BigDecimal result =
                commissionService.calculateCommission(amount);

        // Assert
        assertEquals(new BigDecimal("10.00"), result);
        verify(rateProvider).getRate(CommissionTier.PREMIUM);
    }
    @ParameterizedTest(name = "Monto {0}: tramo {1}, comision {3}")
    @CsvSource({
        "99.99, BASIC, 0.03, 3.00",
        "100.00, STANDARD, 0.02, 2.00",
        "100.01, STANDARD, 0.02, 2.00",
        "499.99, STANDARD, 0.02, 10.00",
        "500.00, PREMIUM, 0.01, 5.00",
        "500.01, PREMIUM, 0.01, 5.00"
    })
    void shouldCalculateCommissionAtThresholdBoundaries(
            String amountValue,
            CommissionTier expectedTier,
            String rateValue,
            String expectedCommission) {

        // Arrange
        BigDecimal amount = new BigDecimal(amountValue);

        when(rateProvider.getRate(expectedTier))
                .thenReturn(new BigDecimal(rateValue));

        // Act
        BigDecimal result =
                commissionService.calculateCommission(amount);

        // Assert
        assertEquals(new BigDecimal(expectedCommission), result);
        verify(rateProvider).getRate(expectedTier);
    }
        @ParameterizedTest(name = "Monto {0}: comision redondeada {1}")
    @CsvSource({
        "10.50, 0.32",
        "10.10, 0.30",
        "0.01, 0.00"
    })
    void shouldRoundCommissionToTwoDecimalPlaces(
            String amountValue,
            String expectedCommission) {

        // Arrange
        BigDecimal amount = new BigDecimal(amountValue);

        when(rateProvider.getRate(CommissionTier.BASIC))
                .thenReturn(new BigDecimal("0.03"));

        // Act
        BigDecimal result =
                commissionService.calculateCommission(amount);

        // Assert
        assertEquals(new BigDecimal(expectedCommission), result);
        assertEquals(2, result.scale());
        verify(rateProvider).getRate(CommissionTier.BASIC);
    }
        @ParameterizedTest(name = "Monto invalido: {0}")
    @NullSource
    @ValueSource(strings = {"0.00", "-50.00"})
    void shouldRejectInvalidTransactionAmounts(String amountValue) {

        // Arrange
        BigDecimal amount = amountValue == null
                ? null
                : new BigDecimal(amountValue);

        // Act
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> commissionService.calculateCommission(amount)
        );

        // Assert
        assertEquals(
                "El monto de la transacción debe ser mayor a cero",
                exception.getMessage()
        );

        verifyNoInteractions(rateProvider);
    }
}
