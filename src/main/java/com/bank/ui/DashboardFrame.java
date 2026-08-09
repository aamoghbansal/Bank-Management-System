package com.bank.ui;

import com.bank.model.User;
import com.bank.service.BankService;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;

/** Main screen after login: shows balance and lets the user deposit, withdraw, and view history. */
public class DashboardFrame extends JFrame {
    private final User user;
    private final BankService service = new BankService();
    private final JLabel balanceLabel = new JLabel();

    public DashboardFrame(User user) {
        this.user = user;

        setTitle("Bank Management System - Dashboard");
        setSize(520, 380);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(7, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 50, 25, 50));

        JLabel welcome = new JLabel("Welcome, " + user.fullName(), SwingConstants.CENTER);
        JLabel account = new JLabel("Account: " + user.accountNumber(), SwingConstants.CENTER);
        balanceLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JButton deposit = new JButton("Deposit");
        JButton withdraw = new JButton("Withdraw");
        JButton history = new JButton("Transaction History");
        JButton logout = new JButton("Logout");

        panel.add(welcome);
        panel.add(account);
        panel.add(balanceLabel);
        panel.add(deposit);
        panel.add(withdraw);
        panel.add(history);
        panel.add(logout);

        deposit.addActionListener(e -> transaction(true));
        withdraw.addActionListener(e -> transaction(false));
        history.addActionListener(e -> showHistory());
        logout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        add(panel);
        refreshBalance();
    }

    private void refreshBalance() {
        try {
            User latest = service.getUser(user.accountNumber());
            if (latest != null) {
                balanceLabel.setText(String.format("Balance: ₹%.2f", latest.balance()));
            }
        } catch (Exception e) {
            balanceLabel.setText("Balance unavailable");
        }
    }

    private void transaction(boolean deposit) {
        String input = JOptionPane.showInputDialog(
                this,
                "Enter amount:",
                deposit ? "Deposit" : "Withdraw",
                JOptionPane.PLAIN_MESSAGE
        );

        if (input == null) return;

        try {
            BigDecimal amount = new BigDecimal(input);
            boolean success = deposit
                    ? service.deposit(user.accountNumber(), amount)
                    : service.withdraw(user.accountNumber(), amount);

            if (success) {
                JOptionPane.showMessageDialog(this, "Transaction successful.");
                refreshBalance();
            } else {
                JOptionPane.showMessageDialog(this,
                        deposit ? "Invalid amount." : "Invalid amount or insufficient balance.");
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Enter a valid amount.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Transaction failed: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showHistory() {
        try {
            String[] columns = {"Type", "Amount", "Balance After", "Date"};
            var rows = service.getTransactions(user.accountNumber());

            String[][] data = rows.toArray(new String[0][]);
            JTable table = new JTable(data, columns);
            table.setAutoCreateRowSorter(true);

            JScrollPane scroll = new JScrollPane(table);
            scroll.setPreferredSize(new Dimension(650, 300));

            JOptionPane.showMessageDialog(
                    this,
                    scroll,
                    "Transaction History",
                    JOptionPane.PLAIN_MESSAGE
            );
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Could not load history: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
