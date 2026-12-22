package libi.example.Autonomous.robotic.warehouse.service;

import libi.example.Autonomous.robotic.warehouse.entity.Account;
import libi.example.Autonomous.robotic.warehouse.entity.Transaction;
import libi.example.Autonomous.robotic.warehouse.exception.ResourceNotFoundException;
import libi.example.Autonomous.robotic.warehouse.repository.AccountRepository;
import libi.example.Autonomous.robotic.warehouse.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final AuditService auditService;

    public AccountService(AccountRepository accountRepository,
                          TransactionRepository transactionRepository,
                          AuditService auditService) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.auditService = auditService;
    }

    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    public Account getAccountByCode(String code) {
        return accountRepository.findByAccountCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with code: " + code));
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAllByOrderByTransactionDateDesc();
    }

    public List<Transaction> getRecentTransactions() {
        return transactionRepository.findTop10ByOrderByTransactionDateDesc();
    }

    public List<Transaction> getTransactionsByDateRange(LocalDateTime start, LocalDateTime end) {
        return transactionRepository.findByTransactionDateBetweenOrderByTransactionDateDesc(start, end);
    }

    @Transactional
    public Transaction recordTransaction(String transactionType, String referenceType, Long referenceId,
                                         String accountCode, Double debit, Double credit, String description) {
        Account account = accountRepository.findByAccountCode(accountCode)
                .orElseGet(() -> accountRepository.findByAccountName(accountCode)
                        .orElse(null));

        Transaction tx = new Transaction(transactionType, referenceType, referenceId, account, debit, credit, description);
        Transaction saved = transactionRepository.save(tx);

        auditService.logAction(null, "system", "TRANSACTION", "ACCOUNTING", saved.getTransactionId(),
                "Posted transaction: " + transactionType + " [" + description + "] Debit=" + debit + ", Credit=" + credit);

        return saved;
    }
}

