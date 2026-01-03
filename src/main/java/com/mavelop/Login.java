package com.mavelop;

import java.awt.*;
import java.io.File;
import java.sql.*;
import javax.swing.*;
import com.mavelop.*;

                 
public class Login {
    private JFrame frame;
    private JTextField nomField, prenomField, emailField;
    private JPasswordField passField;
    private JLabel messageLabel;

    public void show() {
        frame = new JFrame("Awisha Mail - Inscription & Connexion");
        frame.setSize(500, 800); // Fenêtre agrandie pour tous les champs
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setBackground(new Color(15, 15, 20));
        frame.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // --- 1. LOGO ---
        try {
            File imgFile = new File("resources/logo.png");
            if (imgFile.exists()) {
                ImageIcon logoIcon = new ImageIcon(imgFile.getAbsolutePath());
                Image img = logoIcon.getImage().getScaledInstance(150, 150, Image.SCALE_SMOOTH);
                JLabel logoLabel = new JLabel(new ImageIcon(img));
                gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
                frame.add(logoLabel, gbc);
            }
        } catch (Exception e) {
            JLabel title = new JLabel("Awisha Mail", SwingConstants.CENTER);
            title.setForeground(new Color(255, 77, 136));
            title.setFont(new Font("Arial", Font.BOLD, 28));
            gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
            frame.add(title, gbc);
        }

        // --- 2. CHAMPS DE SAISIE (AGRANDIS) ---
        gbc.gridwidth = 1;

        // Nom
        addLabel("Nom:", 1, gbc);
        nomField = createStyledField();
        gbc.gridx = 1; frame.add(nomField, gbc);

        // Prénom
        addLabel("Prénom:", 2, gbc);
        prenomField = createStyledField();
        gbc.gridx = 1; frame.add(prenomField, gbc);

        // Email
        addLabel("Email:", 3, gbc);
        emailField = createStyledField();
        gbc.gridx = 1; frame.add(emailField, gbc);

        // Mot de passe
        addLabel("Mot de passe:", 4, gbc);
        passField = new JPasswordField();
        passField.setPreferredSize(new Dimension(250, 40));
        passField.setBackground(new Color(42, 42, 53));
        passField.setForeground(Color.WHITE);
        passField.setCaretColor(Color.WHITE);
        gbc.gridx = 1; frame.add(passField, gbc);

        // --- 3. MESSAGES ET BOUTONS ---
        gbc.gridy = 5; gbc.gridx = 0; gbc.gridwidth = 2;
        messageLabel = new JLabel("Remplissez tout pour créer un compte", SwingConstants.CENTER);
        messageLabel.setForeground(Color.LIGHT_GRAY);
        frame.add(messageLabel, gbc);

        // Bouton Connexion
        gbc.gridy = 6;
        JButton loginButton = new JButton("Connexion (Email + Pass)");
        loginButton.setPreferredSize(new Dimension(0, 45));
        loginButton.setBackground(new Color(255, 77, 136));
        loginButton.setForeground(Color.WHITE);
        frame.add(loginButton, gbc);

        // Bouton Créer compte
        gbc.gridy = 7;
        JButton registerButton = new JButton("Créer mon compte");
        registerButton.setPreferredSize(new Dimension(0, 40));
        registerButton.setBackground(new Color(80, 80, 100));
        registerButton.setForeground(Color.WHITE);
        frame.add(registerButton, gbc);

        // Actions
        loginButton.addActionListener(e -> handleLogin());
        registerButton.addActionListener(e -> handleRegister());

        frame.setVisible(true);
    }

    // Méthode pour créer des étiquettes grises
    private void addLabel(String text, int y, GridBagConstraints gbc) {
        gbc.gridy = y; gbc.gridx = 0;
        JLabel lbl = new JLabel(text);
        lbl.setForeground(Color.GRAY);
        frame.add(lbl, gbc);
    }

    // Méthode pour créer des champs de texte agrandis
    private JTextField createStyledField() {
        JTextField field = new JTextField();
        field.setPreferredSize(new Dimension(250, 40)); // Taille des "carrés" agrandie
        field.setBackground(new Color(42, 42, 53));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        return field;
    }
    private void handleLogin() {
        String email = emailField.getText().trim();
        String pass = new String(passField.getPassword());

        if (email.isEmpty() || pass.isEmpty()) {
            messageLabel.setText("Erreur : Email ou Mot de passe vide !");
            messageLabel.setForeground(Color.ORANGE);
            return;
        }

        String sql = "SELECT prenom FROM users WHERE email = ? AND password_hash = ?";
        try (Connection conn = DBConnection.getConnection()) {
            String hashedPassword = hashPassword(pass); 
            if (conn != null) {
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, email);
                pstmt.setString(2, hashedPassword);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    frame.dispose();
                    new Dashboard(rs.getString("prenom")).show();
                } else {
                    messageLabel.setText("Identifiants incorrects !");
                    messageLabel.setForeground(Color.RED);
                }
            }
        } catch (SQLException ex) { ex.printStackTrace(); }
    }

    private void handleRegister() {
    String nom = nomField.getText().trim();
    String prenom = prenomField.getText().trim();
    String email = emailField.getText().trim();
    String pass = new String(passField.getPassword());

    if (nom.isEmpty() || prenom.isEmpty() || email.isEmpty() || pass.isEmpty()) {
        messageLabel.setText("Veuillez remplir TOUS les champs !");
        messageLabel.setForeground(Color.YELLOW);
        return;
    }

    // --- ÉTAPE DE HACHAGE ---
    // On transforme le mot de passe en clair "A" en une empreinte sécurisée "H"
    String hashedPassword = hashPassword(pass); 

    String sql = "INSERT INTO users (nom, prenom, email, password_hash, username) VALUES (?, ?, ?, ?, ?)";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        
        pstmt.setString(1, nom);
        pstmt.setString(2, prenom);
        pstmt.setString(3, email);
        pstmt.setString(4, hashedPassword); // On enregistre le HASH, pas le mot de passe !
        pstmt.setString(5, email); 
        
        pstmt.executeUpdate();
        messageLabel.setText("Compte créé ! Vous pouvez vous connecter.");
        messageLabel.setForeground(Color.GREEN);
    } catch (SQLException ex) {
        messageLabel.setText("Erreur : Email déjà utilisé.");
        messageLabel.setForeground(Color.RED);
    }
}

// --- LA MÉTHODE DE HACHAGE (100% JAVA PUR) ---
private String hashPassword(String password) {
    try {
        // On utilise SHA-256
        java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
        byte[] hash = md.digest(password.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        
        // Conversion des octets en hexadécimal
        StringBuilder hexString = new StringBuilder();
        for (byte b : hash) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) hexString.append('0');
            hexString.append(hex);
        }
        return hexString.toString(); // Retourne une chaîne de 64 caractères
    } catch (java.security.NoSuchAlgorithmException e) {
        throw new RuntimeException("Erreur de hachage", e);
    }
}
}

