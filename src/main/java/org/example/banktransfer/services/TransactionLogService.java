package org.example.banktransfer.services;


import org.example.banktransfer.entities.TransactionLog;
import org.example.banktransfer.entities.enums.TransactionStatus;
import org.example.banktransfer.repository.TransactionLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class TransactionLogService {

    private final TransactionLogRepository transactionLogRepository;

    public TransactionLogService(TransactionLogRepository transactionLogRepository) {
        this.transactionLogRepository = transactionLogRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logSuccess(long fromAccountId, long toAccountId, BigDecimal amount) {
        TransactionLog log = new TransactionLog(
                fromAccountId,
                toAccountId,
                amount,
                TransactionStatus.SUCCESS,
                null
        );
        transactionLogRepository.save(log);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logFailed(long fromAccountId, long toAccountId, BigDecimal amount, String message) {
        TransactionLog log = new TransactionLog(
                fromAccountId,
                toAccountId,
                amount,
                TransactionStatus.FAILED,
                message
        );
        transactionLogRepository.save(log);
    }
}