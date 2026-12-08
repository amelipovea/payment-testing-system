package com.payment.transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@Transactional 
abstract class AbstractTransactionRepositoryTest {

    @Autowired
    protected TransactionRepository repository;

    @Autowired
    protected TestEntityManager entityManager;

    private static final LocalDate START_DATE =
            LocalDate.of(2026, 12, 3);

    private static final LocalDate END_DATE =
            LocalDate.of(2026, 12, 6);

    private Transaction createTransaction(LocalDate date) {
        return new Transaction(
                new BigDecimal("150.00"),
                new BigDecimal("3.00"),
                date,
                TransactionStatus.APPROVED
        );
    }

    private Transaction persistTransaction(LocalDate date) {
        return entityManager.persistAndFlush(
                createTransaction(date)
        );
    }

    @Test
    void shouldSaveAndRetrieveTransaction() {
        // Arrange
        Transaction transaction =
                createTransaction(START_DATE);

        // Act
        Transaction saved = repository.saveAndFlush(transaction);
        Long id = saved.getId();

        entityManager.clear();

        Transaction found = repository.findById(id)
                .orElseThrow();

        // Assert
        assertThat(id).isNotNull();
        assertThat(found.getId()).isEqualTo(id);
        assertThat(found.getAmount())
                .isEqualByComparingTo("150.00");
        assertThat(found.getCommission())
                .isEqualByComparingTo("3.00");
        assertThat(found.getDate()).isEqualTo(START_DATE);
        assertThat(found.getStatus())
                .isEqualTo(TransactionStatus.APPROVED);
    }

    @Test
    void shouldFindTransactionsWithinDateRange() {
        // Arrange
        Transaction first =
                persistTransaction(START_DATE.plusDays(1));

        Transaction second =
                persistTransaction(START_DATE.plusDays(2));

        // Act
        List<Transaction> result =
                repository.findByDateBetweenOrderByDateAsc(
                        START_DATE, END_DATE
                );

        // Assert
        assertThat(result)
                .extracting(Transaction::getId)
                .containsExactly(first.getId(), second.getId());
    }

    @Test
    void shouldIncludeStartDate() {
        // Arrange
        Transaction transaction =
                persistTransaction(START_DATE);

        // Act
        List<Transaction> result =
                repository.findByDateBetweenOrderByDateAsc(
                        START_DATE, END_DATE
                );

        // Assert
        assertThat(result)
                .extracting(Transaction::getId)
                .containsExactly(transaction.getId());
    }

    @Test
    void shouldIncludeEndDate() {
        // Arrange
        Transaction transaction =
                persistTransaction(END_DATE);

        // Act
        List<Transaction> result =
                repository.findByDateBetweenOrderByDateAsc(
                        START_DATE, END_DATE
                );

        // Assert
        assertThat(result)
                .extracting(Transaction::getId)
                .containsExactly(transaction.getId());
    }

    @Test
    void shouldExcludeTransactionsOutsideDateRange() {
        // Arrange
        persistTransaction(START_DATE.minusDays(1));

        Transaction inside =
                persistTransaction(START_DATE.plusDays(1));

        persistTransaction(END_DATE.plusDays(1));

        // Act
        List<Transaction> result =
                repository.findByDateBetweenOrderByDateAsc(
                        START_DATE, END_DATE
                );

        // Assert
        assertThat(result)
                .extracting(Transaction::getId)
                .containsExactly(inside.getId());
    }

    @Test
    void shouldFindTransactionsForSingleDay() {
        // Arrange
        persistTransaction(START_DATE.minusDays(1));

        Transaction first =
                persistTransaction(START_DATE);

        Transaction second =
                persistTransaction(START_DATE);

        persistTransaction(START_DATE.plusDays(1));

        // Act
        List<Transaction> result =
                repository.findByDateBetweenOrderByDateAsc(
                        START_DATE, START_DATE
                );

        // Assert
        assertThat(result)
                .extracting(Transaction::getId)
                .containsExactlyInAnyOrder(
                        first.getId(), second.getId()
                );
    }

    @Test
    void shouldReturnEmptyListWhenNoTransactionsMatch() {
        // Arrange
        persistTransaction(START_DATE.minusDays(1));
        persistTransaction(END_DATE.plusDays(1));

        // Act
        List<Transaction> result =
                repository.findByDateBetweenOrderByDateAsc(
                        START_DATE, END_DATE
                );

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    void shouldReturnTransactionsInChronologicalOrder() {
        // Arrange
        Transaction latest =
                persistTransaction(END_DATE);

        Transaction earliest =
                persistTransaction(START_DATE);

        Transaction middle =
                persistTransaction(START_DATE.plusDays(1));

        // Act
        List<Transaction> result =
                repository.findByDateBetweenOrderByDateAsc(
                        START_DATE, END_DATE
                );

        // Assert
        assertThat(result)
                .extracting(Transaction::getId)
                .containsExactly(
                        earliest.getId(),
                        middle.getId(),
                        latest.getId()
                );
    }
}
