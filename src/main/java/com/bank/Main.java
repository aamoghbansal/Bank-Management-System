package com.bank;

import com.bank.ui.LoginFrame;
import javax.swing.SwingUtilities;

/**
 * Application entry point.
 * Launches the Swing UI starting from the login screen.
 */
public class Main {
    public static void main(String[] args) {
        // Swing components must be created/updated on the Event Dispatch
        // Thread (EDT), not the main thread, so the whole UI is started here.
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
