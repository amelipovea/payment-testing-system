package com.payment.transaction;

import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class TransactionRepositoryH2Test
        extends AbstractTransactionRepositoryTest {

    // Ejecuta los escenarios heredados utilizando H2.
}
