package com.bank.app.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class AccountRequestDTO {
    @NotBlank(message = "Account holder name cannot be empty")
    private String accountHolderName;

    @NotNull(message = "Opening balance is required")
    @Min(value = 0, message = "Opening balance must be 0 or greater")
    private BigDecimal initialBalance;

    // Getters and Setters
    public String getAccountHolderName() { return accountHolderName; }
    public void setAccountHolderName(String accountHolderName) { this.accountHolderName = accountHolderName; }
    public BigDecimal getInitialBalance() { return initialBalance; }
    public void setInitialBalance(BigDecimal initialBalance) { this.initialBalance = initialBalance; }
}