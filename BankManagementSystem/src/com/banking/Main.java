
package com.banking;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("========================================");
        System.out.println("    WELCOME TO THE APEX BANK SYSTEM     ");
        System.out.println("========================================");
        
        // Setup initial account state
        System.out.print("Enter starting balance to open account: $");
        double initialBalance = scanner.nextDouble();
        BankAccount account = new BankAccount(initialBalance);
        
        boolean running = true;
        while (running) {
            System.out.println("\n----------------------------------------");
            System.out.println("1. Check Balance");
            System.out.println("2. Deposit Money");
            System.out.println("3. Withdraw Money");
            System.out.println("4. View Transaction History");
            System.out.println("5. Exit");
            System.out.print("Choose an option (1-5): ");
            
            int choice = scanner.nextInt();
            System.out.println("----------------------------------------");
            
            switch (choice) {
                case 1:
                    System.out.println("CURRENT BALANCE: $" + account.getBalance());
                    break;
                    
                case 2:
                    System.out.print("Enter deposit amount: $");
                    double depAmount = scanner.nextDouble();
                    account.deposit(depAmount);
                    System.out.println("SUCCESS: Deposited $" + depAmount);
                    System.out.println("NEW BALANCE: $" + account.getBalance());
                    break;
                    
                case 3:
                    System.out.print("Enter withdrawal amount: $");
                    double witAmount = scanner.nextDouble();
                    
                    
                    try {
                        account.withdraw(witAmount);
                        System.out.println("SUCCESS: Withdrew $" + witAmount);
                        System.out.println("NEW BALANCE: $" + account.getBalance());
                    } catch (IllegalArgumentException e) {
                        System.out.println("❌ TRANSACTION DENIED!");
                        System.out.println("REASON: " + e.getMessage());
                    }
                    break;
                    
                case 4:
                    System.out.println("📋 COMPLETE TRANSACTION LOG:");
                    int step = 1;
                    for (String log : account.getHistory()) {
                        System.out.println("  " + step + ". " + log);
                        step++;
                    }
                    break;
                    
                case 5:
                    System.out.println("Thank you for choosing Apex Bank. Goodbye!");
                    running = false;
                    break;
                    
                default:
                    System.out.println("Invalid option. Please choose between 1 and 5.");
            }
        }
        scanner.close();
    }
}