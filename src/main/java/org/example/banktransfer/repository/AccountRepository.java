package org.example.banktransfer.repository;


import org.example.banktransfer.entities.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;

public interface AccountRepository extends JpaRepository<Account, Long> {

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Account a SET a.balance = :newBalance WHERE a.id = :id")
    int updateBalance(Long id, BigDecimal newBalance);
}
