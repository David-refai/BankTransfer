package org.example.banktransfer.repository;


import org.example.banktransfer.entities.TransactionLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

public interface TransactionLogRepository extends JpaRepository<TransactionLog, Long> {
}
