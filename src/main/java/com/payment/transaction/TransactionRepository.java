package com.payment.transaction;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {

    List<Transaction> findByDateBetweenOrderByDateAsc(
            LocalDate startDate,
            LocalDate endDate
    );
}
