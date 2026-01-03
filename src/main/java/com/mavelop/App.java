package com.mavelop;

import javax.swing.SwingUtilities;

public class App {
    public static void main(String[] args) {
        // Swing doit être lancé dans son propre thread pour que les boutons répondent
        SwingUtilities.invokeLater(() -> {
            Login loginPage = new Login();
            loginPage.show();
        });
    }
}
