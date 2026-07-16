package com.bank.app.service;

import com.bank.app.dto.AccountRequestDTO;
import com.bank.app.dto.TransferRequestDTO;
import com.bank.app.entity.Account;
import com.bank.app.entity.TransactionHistory;
import com.bank.app.entity.TransactionHistory.TransactionType;
import com.bank.app.repository.AccountRepository;
import com.bank.app.repository.TransactionHistoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BankingService {

    private final AccountRepository accountRepository;
    private final TransactionHistoryRepository transactionRepository;

    public BankingService(AccountRepository accountRepository, TransactionHistoryRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public Account createAccount(AccountRequestDTO dto) {
        Account account = new Account(dto.getAccountHolderName(), dto.getInitialBalance());
        Account savedAccount = accountRepository.save(account);
        
        // Audit Initial Deposit
        transactionRepository.save(new TransactionHistory(
            savedAccount.getId(), TransactionType.DEPOSIT, dto.getInitialBalance(), "Initial Account Opening Deposit"
        ));
        
        return savedAccount;
    }

    public Account getAccount(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Account not found with ID: " + id));
    }

    @Transactional
    public void transferFunds(TransferRequestDTO transferDTO) {
        Account source = accountRepository.findById(transferDTO.getSourceAccountId())
                .orElseThrow(() -> new IllegalArgumentException("Source account not found"));
        Account target = accountRepository.findById(transferDTO.getTargetAccountId())
                .orElseThrow(() -> new IllegalArgumentException("Target account not found"));

        if (source.getBalance().compareTo(transferDTO.getAmount()) < 0) {
            throw new IllegalStateException("Insufficient funds for this transfer");
        }

        // Deduct & Add
        source.setBalance(source.getBalance().subtract(transferDTO.getAmount()));
        target.setBalance(target.setBalance().add(transferDTO.getAmount()));

        accountRepository.save(source);
        accountRepository.save(target);

        // Audit Trails
        transactionRepository.save(new TransactionHistory(
            source.getId(), TransactionType.TRANSFER_OUT, transferDTO.getAmount(), "Transferred to Account ID: " + target.getId()
        ));
        transactionRepository.save(new TransactionHistory(
            target.getId(), TransactionType.TRANSFER_IN, transferDTO.getAmount(), "Transferred from Account ID: " + source.getId()
        ));
    }

    public List<TransactionHistory> getTransactionHistory(Long accountId) {
        // Ensure account exists first
        if(!accountRepository.existsById(accountId)) {
            throw new IllegalArgumentException("Account not found");
        }
        return transactionRepository.findByAccountIdOrderByTimestampDesc(accountId);
    }
}