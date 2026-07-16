package com.bank.app.controller;

import com.bank.app.dto.AccountRequestDTO;
import com.bank.app.dto.TransferRequestDTO;
import com.bank.app.entity.Account;
import com.bank.app.entity.TransactionHistory;
import com.bank.app.service.BankingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bank")
public class BankingController {

    private final BankingService bankingService;

    public BankingController(BankingService bankingService) {
        this.bankingService = bankingService;
    }

    @PostMapping("/accounts")
    public ResponseEntity<Account> createAccount(@Valid @RequestBody AccountRequestDTO accountDTO) {
        Account newAccount = bankingService.createAccount(accountDTO);
        return new ResponseEntity<>(newAccount, HttpStatus.CREATED); // 201 Status Code
    }

    @GetMapping("/accounts/{id}")
    public ResponseEntity<Account> getAccount(@PathVariable Long id) {
        return ResponseEntity.ok(bankingService.getAccount(id)); // 200 Status Code
    }

    @PostMapping("/transfers")
    public ResponseEntity<String> transferFunds(@Valid @RequestBody TransferRequestDTO transferDTO) {
        bankingService.transferFunds(transferDTO);
        return ResponseEntity.ok("Transfer completed successfully.");
    }

    @GetMapping("/accounts/{id}/transactions")
    public ResponseEntity<List<TransactionHistory>> getHistory(@PathVariable Long id) {
        return ResponseEntity.ok(bankingService.getTransactionHistory(id));
    }
}