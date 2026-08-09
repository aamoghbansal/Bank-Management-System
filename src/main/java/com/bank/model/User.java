package com.bank.model;

/**
 * Immutable snapshot of a bank customer, as read from the users table.
 * Used to pass account data between BankService and the Swing UI.
 */
public record User(
        int id,
        String fullName,
        String accountNumber,
        double balance
) {}
