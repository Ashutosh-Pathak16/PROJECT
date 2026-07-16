package com.banking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BankAccountTest {

    private BankAccount account;

    @BeforeEach
    void setUp() {
        account = new BankAccount(100.0); 
    }

    @Test
    void testDeposit() {
        account.deposit(50.0);
        assertEquals(150.0, account.getBalance());
    }

    @Test
    void testWithdrawal() {
        account.withdraw(40.0);
        assertEquals(60.0, account.getBalance());
    }

    @Test
    void testBalanceInquiry() {
        assertEquals(100.0, account.getBalance());
    }

    @Test
    void testTransactionHistory() {
        account.deposit(50.0);
        account.withdraw(30.0);
        
        assertEquals(3, account.getHistory().size());
    }

    @Test
    void testWithdrawMoreThanBalance() {
        
        assertThrows(IllegalArgumentException.class, () -> {
            account.withdraw(150.0); 
        });
    }
}