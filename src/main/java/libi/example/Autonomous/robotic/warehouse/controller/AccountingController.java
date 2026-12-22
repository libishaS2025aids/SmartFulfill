package libi.example.Autonomous.robotic.warehouse.controller;

import libi.example.Autonomous.robotic.warehouse.dto.ApiResponse;
import libi.example.Autonomous.robotic.warehouse.entity.Account;
import libi.example.Autonomous.robotic.warehouse.entity.Transaction;
import libi.example.Autonomous.robotic.warehouse.service.AccountService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/accounting")
@CrossOrigin(origins = "*")
public class AccountingController {

    private final AccountService accountService;

    public AccountingController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/accounts")
    public ApiResponse<List<Account>> getAllAccounts() {
        return ApiResponse.ok("Chart of Accounts retrieved successfully", accountService.getAllAccounts());
    }

    @GetMapping("/accounts/{code}")
    public ApiResponse<Account> getAccountByCode(@PathVariable String code) {
        return ApiResponse.ok("Account retrieved successfully", accountService.getAccountByCode(code));
    }

    @GetMapping("/transactions")
    public ApiResponse<List<Transaction>> getAllTransactions() {
        return ApiResponse.ok("Ledger transactions retrieved successfully", accountService.getAllTransactions());
    }

    @GetMapping("/transactions/recent")
    public ApiResponse<List<Transaction>> getRecentTransactions() {
        return ApiResponse.ok("Recent transactions retrieved successfully", accountService.getRecentTransactions());
    }

    @PostMapping("/transactions")
    public ApiResponse<Transaction> recordTransaction(@RequestBody Map<String, Object> body) {
        String txType = (String) body.getOrDefault("transactionType", "MANUAL");
        String refType = (String) body.getOrDefault("referenceType", "GENERAL");
        Long refId = body.get("referenceId") != null ? Long.valueOf(body.get("referenceId").toString()) : null;
        String accountCode = (String) body.getOrDefault("accountCode", "1010");
        Double debit = body.get("debit") != null ? Double.valueOf(body.get("debit").toString()) : 0.0;
        Double credit = body.get("credit") != null ? Double.valueOf(body.get("credit").toString()) : 0.0;
        String description = (String) body.getOrDefault("description", "Manual ledger journal entry");

        Transaction tx = accountService.recordTransaction(txType, refType, refId, accountCode, debit, credit, description);
        return ApiResponse.ok("Transaction recorded successfully", tx);
    }
}
