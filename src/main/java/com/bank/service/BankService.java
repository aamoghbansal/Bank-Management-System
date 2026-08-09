package com.bank.service;

import com.bank.db.DBConnection;
import com.bank.model.User;
import com.bank.util.PasswordUtil;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data access layer for the banking app. All database work (registration,
 * login, deposits, withdrawals, transaction history) lives here, so the
 * Swing UI classes never talk to JDBC directly.
 *
 * Every query uses PreparedStatement placeholders (never string
 * concatenation), so user input can't be used for SQL injection.
 */
public class BankService {

    /** Creates a new account with the given name, account number, and password. */
    public boolean register(String name, String account, String password) throws SQLException {
        String sql = "INSERT INTO users(full_name, account_number, password_hash) VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, account);
            ps.setString(3, PasswordUtil.sha256(password));
            ps.executeUpdate();
            return true;
        }
    }

    /** Returns the matching User if account/password are correct, otherwise null. */
    public User login(String account, String password) throws SQLException {
        String sql = "SELECT id, full_name, account_number, balance FROM users " +
                     "WHERE account_number = ? AND password_hash = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, account);
            ps.setString(2, PasswordUtil.sha256(password));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            rs.getInt("id"),
                            rs.getString("full_name"),
                            rs.getString("account_number"),
                            rs.getDouble("balance")
                    );
                }
            }
        }
        return null;
    }

    /** Looks up the current record for an account, e.g. to refresh the balance shown on screen. */
    public User getUser(String account) throws SQLException {
        String sql = "SELECT id, full_name, account_number, balance FROM users WHERE account_number = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, account);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            rs.getInt("id"),
                            rs.getString("full_name"),
                            rs.getString("account_number"),
                            rs.getDouble("balance")
                    );
                }
            }
        }
        return null;
    }

    /** Adds amount to the account's balance. Fails (returns false) if amount is not positive. */
    public boolean deposit(String account, BigDecimal amount) throws SQLException {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) return false;

        return performTransaction(account, amount, "DEPOSIT");
    }

    /** Subtracts amount from the account's balance. Fails if amount is not positive or exceeds the balance. */
    public boolean withdraw(String account, BigDecimal amount) throws SQLException {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) return false;

        return performTransaction(account, amount, "WITHDRAWAL");
    }

    /**
     * Applies a deposit or withdrawal as a single database transaction:
     * lock the row, check/update the balance, log the transaction, commit.
     * Uses SELECT ... FOR UPDATE to lock the account row for the duration
     * of the transaction, so two simultaneous transactions on the same
     * account can't read a stale balance and corrupt it.
     */
    private boolean performTransaction(String account, BigDecimal amount, String type)
            throws SQLException {

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);

            try {
                // Lock this account's row so no other transaction can read/write
                // its balance until this one commits or rolls back.
                String lockSql = "SELECT balance FROM users WHERE account_number = ? FOR UPDATE";
                BigDecimal currentBalance;

                try (PreparedStatement ps = con.prepareStatement(lockSql)) {
                    ps.setString(1, account);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }
                        currentBalance = rs.getBigDecimal("balance");
                    }
                }

                BigDecimal newBalance;
                if ("DEPOSIT".equals(type)) {
                    newBalance = currentBalance.add(amount);
                } else {
                    if (currentBalance.compareTo(amount) < 0) {
                        con.rollback();
                        return false;
                    }
                    newBalance = currentBalance.subtract(amount);
                }

                String updateSql = "UPDATE users SET balance = ? WHERE account_number = ?";
                try (PreparedStatement ps = con.prepareStatement(updateSql)) {
                    ps.setBigDecimal(1, newBalance);
                    ps.setString(2, account);
                    ps.executeUpdate();
                }

                String transactionSql =
                        "INSERT INTO transactions(account_number, transaction_type, amount, balance_after) " +
                        "VALUES (?, ?, ?, ?)";

                try (PreparedStatement ps = con.prepareStatement(transactionSql)) {
                    ps.setString(1, account);
                    ps.setString(2, type);
                    ps.setBigDecimal(3, amount);
                    ps.setBigDecimal(4, newBalance);
                    ps.executeUpdate();
                }

                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    /** Returns this account's transaction history, most recent first. */
    public List<String[]> getTransactions(String account) throws SQLException {
        String sql = "SELECT transaction_type, amount, balance_after, transaction_time " +
                     "FROM transactions WHERE account_number = ? ORDER BY transaction_time DESC";

        List<String[]> result = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, account);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new String[]{
                            rs.getString("transaction_type"),
                            rs.getBigDecimal("amount").toPlainString(),
                            rs.getBigDecimal("balance_after").toPlainString(),
                            rs.getTimestamp("transaction_time").toString()
                    });
                }
            }
        }

        return result;
    }
}
