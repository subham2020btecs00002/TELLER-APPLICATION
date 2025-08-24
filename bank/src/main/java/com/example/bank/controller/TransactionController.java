package com.example.bank.controller;
import com.example.bank.dto.TransactionDTO;
import com.example.bank.model.Account;
import com.example.bank.model.Transaction;
import com.example.bank.repository.AccountRepository;
import com.example.bank.repository.TransactionRepository;
import com.example.bank.service.TransactionService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {
    private final TransactionService transactionService;
    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;

 // Fetch all pending transactions
    @GetMapping("/pending")
    public ResponseEntity<List<TransactionDTO>> getPendingTransactions(
            @RequestHeader(value = "X-User-Email", required = false) String email,
            @RequestHeader(value = "X-User-Roles", required = false) String roles) {
        
        System.out.println("TransactionController - getPendingTransactions - Received headers:");
        System.out.println("X-User-Email: " + (email != null ? email : "not provided"));
        System.out.println("X-User-Roles: " + (roles != null ? roles : "not provided"));
        
        List<Transaction> pendingTransactions = transactionRepository.findByStatus("PENDING");
        List<TransactionDTO> transactionDTOs = pendingTransactions.stream()
                .map(transaction -> new TransactionDTO(
                        transaction.getTransactionId(),
                        transaction.getAmount(),
                        transaction.getType(),
                        transaction.getAccount().getAccountId(),
                        transaction.getStatus() // Include status here
                ))
                .collect(Collectors.toList());
        return ResponseEntity.ok(transactionDTOs);
    }

    // Approve/Reject a transaction
    @PutMapping("/{transactionId}/approve")
    public ResponseEntity<String> approveTransaction(
            @PathVariable Long transactionId,
            @RequestParam boolean approve,
            @RequestHeader("X-User-Email") String email,
            @RequestHeader(value = "X-User-Roles", required = false) String roles) {
        
        System.out.println("TransactionController - approveTransaction - Received headers:");
        System.out.println("X-User-Email: " + email);
        System.out.println("X-User-Roles: " + (roles != null ? roles : "not provided"));
        
        transactionService.approveTransaction(transactionId, approve, email);
        return ResponseEntity.ok(approve ? "Transaction approved" : "Transaction rejected");
    }
    
    @PostMapping
    public ResponseEntity<Object> createTransaction(
            @RequestBody Transaction transaction, 
            @RequestHeader("X-User-Email") String email,
            @RequestHeader(value = "X-User-Roles", required = false) String roles) {
        // Fetch the latest Account from the database
    	
        System.out.println("TransactionController - createTransaction - Received headers:");
        System.out.println("X-User-Email: " + email);
        System.out.println("X-User-Roles: " + (roles != null ? roles : "not provided"));

        
        Account account = accountRepository.findById(transaction.getAccount().getAccountId())
                .orElseThrow(() -> new RuntimeException("Account not found"));

        // Use the fetched account to ensure closingBalance is accurate
        double closingBalance = account.getClosingBalance();
        System.out.print(closingBalance);
        if ("WITHDRAWAL".equalsIgnoreCase(transaction.getType())) {
            
            // Check for sufficient balance
            System.out.println(closingBalance);
            System.out.println(transaction.getAmount());

            if (closingBalance < transaction.getAmount()) {
                return ResponseEntity.badRequest().body("Insufficient balance for this withdrawal.");
            }
        }


        Transaction createdTransaction = transactionService.createTransaction(transaction, true, email);
        TransactionDTO transactionDTO = new TransactionDTO(
                createdTransaction.getTransactionId(),
                createdTransaction.getAmount(),
                createdTransaction.getType(),
                createdTransaction.getAccount().getAccountId(),
                createdTransaction.getStatus()
        );
        return ResponseEntity.ok(transactionDTO);
    }

    @GetMapping("/account/{accountId}")
    public ResponseEntity<List<TransactionDTO>> getTransactionsByAccountId(@PathVariable Long accountId) {
        List<Transaction> transactions = transactionService.getTransactionsByAccountId(accountId);
        List<TransactionDTO> transactionDTOs = transactions.stream()
                .map(transaction -> new TransactionDTO(
                        transaction.getTransactionId(),
                        transaction.getAmount(),
                        transaction.getType(),
                        transaction.getAccount().getAccountId(),
                        transaction.getStatus()
                ))
                .collect(Collectors.toList());
        return ResponseEntity.ok(transactionDTOs);
    }
}
