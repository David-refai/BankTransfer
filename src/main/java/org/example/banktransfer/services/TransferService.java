package org.example.banktransfer.services;

import org.example.banktransfer.entities.Account;
import org.example.banktransfer.exceptions.BusinessException;
import org.example.banktransfer.exceptions.InsufficientFundsException;
import org.example.banktransfer.exceptions.ValidationException;
import org.example.banktransfer.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class TransferService {

    private final AccountRepository accountRepository;
    private final TransactionLogService transactionLogService;

    public TransferService(AccountRepository accountRepository,
                           TransactionLogService transactionLogService) {
        this.accountRepository = accountRepository;
        this.transactionLogService = transactionLogService;
    }

    @Transactional(noRollbackFor = BusinessException.class)
    public void transfer(long fromAccountId, long toAccountId, BigDecimal amount) {

        try {
            // 1. Validering
            if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new ValidationException("Amount must be greater than zero");
            }

            if (fromAccountId == toAccountId) {
                throw new ValidationException("fromAccountId and toAccountId must be different");
            }

            Account from = accountRepository.findById(fromAccountId)
                    .orElseThrow(() -> new ValidationException("From account not found: " + fromAccountId));

            Account to = accountRepository.findById(toAccountId)
                    .orElseThrow(() -> new ValidationException("To account not found: " + toAccountId));

            // 2. Otillräckligt saldo
            if (from.getBalance().compareTo(amount) < 0) {
                throw new InsufficientFundsException("Insufficient funds on account " + fromAccountId);
            }

            // 3. Uppdatera saldon
            from.setBalance(from.getBalance().subtract(amount));
            to.setBalance(to.getBalance().add(amount));

            accountRepository.save(from);
            accountRepository.save(to);

            // 3b. Simulerat tekniskt fel (för testfall 3)
            // نستخدم قيمة خاصة (مثلاً 9999) كمفتاح سري لعمل خطأ تقني
            if (amount.compareTo(new BigDecimal("9999.00")) == 0) {
                throw new RuntimeException("Simulated technical failure");
            }

            // 4. Logga SUCCESS (i egen transaction)
            transactionLogService.logSuccess(fromAccountId, toAccountId, amount);

        } catch (BusinessException ex) {
            if (!(ex instanceof ValidationException)) {
                transactionLogService.logFailed(fromAccountId, toAccountId, amount, ex.getMessage());
            }
            // Businessfel (validering, otillräckligt saldo) ska:
            // - loggas som FAILED
            // - INTE orsaka rollback (pga noRollbackFor)
            throw ex;
        } catch (RuntimeException ex) {
            // Tekniskt fel:
            // - logga FAILED i REQUIRES_NEW
            // - låt undantaget orsaka rollback på saldon
            transactionLogService.logFailed(fromAccountId, toAccountId, amount, ex.getMessage());
            throw ex;
        }
    }
}