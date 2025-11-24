package org.example.banktransfer.repository;

import org.example.banktransfer.entities.TransactionLog;
import org.example.banktransfer.entities.enums.TransactionStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class TransactionLogRepositoryTest {

    @Autowired
    private TransactionLogRepository transactionLogRepository;

    @Test
    @DisplayName("shouldSaveTransactionLog")
    void shouldSaveTransactionLog() {
        // arrange
        TransactionLog log = new TransactionLog(
                1L,
                2L,
                new BigDecimal("200.00"),
                TransactionStatus.SUCCESS,
                null
        );

        // act
        TransactionLog saved = transactionLogRepository.save(log);

        // assert
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getFromAccountId()).isEqualTo(1L);
        assertThat(saved.getToAccountId()).isEqualTo(2L);
        assertThat(saved.getAmount()).isEqualByComparingTo("200.00");
        assertThat(saved.getStatus()).isEqualTo(TransactionStatus.SUCCESS);
        assertThat(saved.getErrorMessage()).isNull();
        assertThat(saved.getCreatedAt()).isNotNull();

        List<TransactionLog> all = transactionLogRepository.findAll();
        assertThat(all).hasSize(1);
    }
}
