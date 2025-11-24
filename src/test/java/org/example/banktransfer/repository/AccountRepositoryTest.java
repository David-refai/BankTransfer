package org.example.banktransfer.repository;

import org.example.banktransfer.entities.Account;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class AccountRepositoryTest {

    @Autowired
    private AccountRepository accountRepository;

    @Test
    @DisplayName("shouldSaveAndFindAccountById")
    void shouldSaveAndFindAccountById() {
        Account account = new Account("Charlie", new BigDecimal("300.00"));
        Account saved = accountRepository.save(account);

        Optional<Account> found = accountRepository.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getOwnerName()).isEqualTo("Charlie");
        assertThat(found.get().getBalance()).isEqualByComparingTo("300.00");
    }

    @Test
    @DisplayName("shouldUpdateAccountBalance")
    void shouldUpdateAccountBalance() {
        Account alice = new Account("Alice", new BigDecimal("1000.00"));
        alice = accountRepository.save(alice);
        Long aliceId = alice.getId();

        BigDecimal newBalance = new BigDecimal("750.00");

        int updatedRows = accountRepository.updateBalance(aliceId, newBalance);
        assertThat(updatedRows).isEqualTo(1);

        Account updatedAlice = accountRepository.findById(aliceId).orElseThrow();
        assertThat(updatedAlice.getBalance()).isEqualByComparingTo("750.00");
    }

}
