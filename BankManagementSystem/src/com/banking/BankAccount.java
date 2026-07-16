package com.banking;
import java.util.ArrayList;
import java.util.List;

public class BankAccount {
    private double balance;
    private final List<String> history = new ArrayList<>();

    public BankAccount(double initialBalance) {
        this.balance = initialBalance;
        this.history.add("Opened with " + initialBalance);
    }

    public void deposit(double amount) {
        balance += amount;
        history.add("Deposited " + amount);
    }

    public void withdraw(double amount) {
        
        if (amount > balance) {
            throw new IllegalArgumentException("Insufficient funds!");
        }
        balance -= amount;
        history.add("Withdrew " + amount);
    }

    public double getBalance() {
        return balance;
    }

    public List<String> getHistory() {
        return history;
    }
}