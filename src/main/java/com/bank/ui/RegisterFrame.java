package com.bank.ui;

import com.bank.service.BankService;

import javax.swing.*;
import java.awt.*;

/** Account creation screen: name, account number, and password. */
public class RegisterFrame extends JFrame {
    private final JTextField nameField = new JTextField();
    private final JTextField accountField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final BankService service = new BankService();

    public RegisterFrame() {
        setTitle("Create Bank Account");
        setSize(430, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(7, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 40, 25, 40));

        panel.add(new JLabel("Full Name"));
        panel.add(nameField);
        panel.add(new JLabel("Account Number"));
        panel.add(accountField);
        panel.add(new JLabel("Password"));
        panel.add(passwordField);

        JButton create = new JButton("Create Account");
        JButton back = new JButton("Back to Login");
        JPanel buttons = new JPanel();
        buttons.add(create);
        buttons.add(back);
        panel.add(buttons);

        create.addActionListener(e -> register());
        back.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        add(panel);
    }

    /** Validates the form and creates the account, then returns to the login screen. */
    private void register() {
        String name = nameField.getText().trim();
        String account = accountField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (name.isEmpty() || account.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.");
            return;
        }

        try {
            service.register(name, account, password);
            JOptionPane.showMessageDialog(this, "Account created successfully.");
            dispose();
            new LoginFrame().setVisible(true);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Could not create account: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
