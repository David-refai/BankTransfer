package org.example.banktransfer.services;


import org.example.banktransfer.entities.Account;
import org.example.banktransfer.entities.TransactionLog;
import org.example.banktransfer.entities.enums.TransactionStatus;
import org.example.banktransfer.exceptions.InsufficientFundsException;
import org.example.banktransfer.exceptions.ValidationException;
import org.example.banktransfer.repository.AccountRepository;
import org.example.banktransfer.repository.TransactionLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
//@Transactional  // rollback efter varje test
class TransferServiceTest {

    @Autowired
    private TransferService transferService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionLogRepository transactionLogRepository;

    private Account accountA;
    private Account accountB;

    @BeforeEach
    void setUp() {
        transactionLogRepository.deleteAll();
        accountRepository.deleteAll();

        accountA = accountRepository.save(new Account("A", new BigDecimal("1000.00")));
        accountB = accountRepository.save(new Account("B", new BigDecimal("500.00")));
    }

    @Test
    @DisplayName("1) Lyckad överföring")
    void successfulTransfer() {
        // när
        transferService.transfer(accountA.getId(), accountB.getId(), new BigDecimal("200.00"));

        // då – saldon
        Account updatedA = accountRepository.findById(accountA.getId()).orElseThrow();
        Account updatedB = accountRepository.findById(accountB.getId()).orElseThrow();

        assertThat(updatedA.getBalance()).isEqualByComparingTo("800.00");
        assertThat(updatedB.getBalance()).isEqualByComparingTo("700.00");

        // och logg
        List<TransactionLog> logs = transactionLogRepository.findAll();
        assertThat(logs).hasSize(1);

        TransactionLog log = logs.get(0);
        assertThat(log.getStatus()).isEqualTo(TransactionStatus.SUCCESS);
        assertThat(log.getAmount()).isEqualByComparingTo("200.00");
        assertThat(log.getFromAccountId()).isEqualTo(accountA.getId());
        assertThat(log.getToAccountId()).isEqualTo(accountB.getId());
    }

    @Test
    @DisplayName("2) Otillräckligt saldo -> FAILED log + inga saldoändringar")
    void insufficientFunds() {
        // arrange: A har 100, B har 500
        accountA.setBalance(new BigDecimal("100.00"));
        accountRepository.save(accountA);

        // när + då – exception
        assertThatThrownBy(() ->
                transferService.transfer(accountA.getId(), accountB.getId(), new BigDecimal("200.00"))
        ).isInstanceOf(InsufficientFundsException.class);

        // saldon ska vara oförändrade
        Account updatedA = accountRepository.findById(accountA.getId()).orElseThrow();
        Account updatedB = accountRepository.findById(accountB.getId()).orElseThrow();

        assertThat(updatedA.getBalance()).isEqualByComparingTo("100.00");
        assertThat(updatedB.getBalance()).isEqualByComparingTo("500.00");

        // logg ska ha FAILED
        List<TransactionLog> logs = transactionLogRepository.findAll();
        assertThat(logs).hasSize(1);
        TransactionLog log = logs.get(0);

        assertThat(log.getStatus()).isEqualTo(TransactionStatus.FAILED);
        assertThat(log.getErrorMessage()).containsIgnoringCase("Insufficient");
    }

    @Test
    @DisplayName("4) Valideringsfel (negativt belopp) -> ValidationException, inga saldo, ingen logg")
    void negativeAmountValidationError() {
        assertThatThrownBy(() ->
                transferService.transfer(accountA.getId(), accountB.getId(), new BigDecimal("-10.00"))
        ).isInstanceOf(ValidationException.class);

        Account updatedA = accountRepository.findById(accountA.getId()).orElseThrow();
        Account updatedB = accountRepository.findById(accountB.getId()).orElseThrow();

        assertThat(updatedA.getBalance()).isEqualByComparingTo("1000.00");
        assertThat(updatedB.getBalance()).isEqualByComparingTo("500.00");

        List<TransactionLog> logs = transactionLogRepository.findAll();
        assertThat(logs).isEmpty();  // أو لو قررت logga FAILED även här تقدر تغيّر هذا في README
    }


    @Test
    @DisplayName("3) Tekniskt fel mitt i transaktionen -> rollback på saldon, FAILED-log kvar")
    void technicalFailureRollsBackBalancesButKeepsFailedLog() {
        // 👈 أولاً: نضمن إن A عنده رصيد يكفي لمبلغ 9999
        accountA.setBalance(new BigDecimal("20000.00"));
        accountRepository.save(accountA);

        // when + then – förväntar oss RuntimeException (tekniskt fel)
        Throwable thrown = catchThrowable(() ->
                transferService.transfer(
                        accountA.getId(),
                        accountB.getId(),
                        new BigDecimal("9999.00")   // هذا هو التريجر اللي حطيناه في service
                )
        );

        assertThat(thrown)
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Simulated technical failure");

        // saldon ska INTE ha ändrats (rollback)
        Account updatedA = accountRepository.findById(accountA.getId()).orElseThrow();
        Account updatedB = accountRepository.findById(accountB.getId()).orElseThrow();

        assertThat(updatedA.getBalance()).isEqualByComparingTo("20000.00");
        assertThat(updatedB.getBalance()).isEqualByComparingTo("500.00");

        // transaction_log ska ha en FAILED-rad
//        var logs = transactionLogRepository.findAll();
//        assertThat(logs).hasSize(1);
        List<TransactionLog> logs = transactionLogRepository.findAll();
        assertThat(logs).hasSize(1);
        var log = logs.get(0);
        assertThat(log.getStatus()).isEqualTo(TransactionStatus.FAILED);
        assertThat(log.getFromAccountId()).isEqualTo(accountA.getId());
        assertThat(log.getToAccountId()).isEqualTo(accountB.getId());
        assertThat(log.getAmount()).isEqualByComparingTo("9999.00");
        assertThat(log.getErrorMessage()).containsIgnoringCase("Simulated technical failure");
    }


}
