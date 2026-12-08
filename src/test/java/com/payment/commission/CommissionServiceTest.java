package com.payment.commission;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
}
