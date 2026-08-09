package com.bank.ui;

import com.bank.model.User;
import com.bank.service.BankService;

import javax.swing.*;
import java.awt.*;

/** First screen shown on launch: account number + password, with a link to registration. */
public class LoginFrame extends JFrame {
    private final JTextField accountField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final BankService service = new BankService();

    public LoginFrame() {
        setTitle("Bank Management System - Login");
        setSize(420, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(5, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 40, 25, 40));

        panel.add(new JLabel("Account Number"));
        panel.add(accountField);
        panel.add(new JLabel("Password"));
        panel.add(passwordField);

        JPanel buttons = new JPanel();
        JButton login = new JButton("Login");
        JButton register = new JButton("Create Account");
        buttons.add(login);
        buttons.add(register);
        panel.add(buttons);

        login.addActionListener(e -> login());
        register.addActionListener(e -> {
            dispose();
            new RegisterFrame().setVisible(true);
        });

        add(panel);
    }

    /** Validates the entered credentials and opens the dashboard on success. */
    private void login() {
        try {
            User user = service.login(
                    accountField.getText().trim(),
                    new String(passwordField.getPassword())
            );

            if (user == null) {
                JOptionPane.showMessageDialog(this, "Invalid account number or password.");
                return;
            }

            dispose();
            new DashboardFrame(user).setVisible(true);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Database error: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
