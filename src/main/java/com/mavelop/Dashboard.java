package com.mavelop;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Dashboard {
    private JFrame frame;
    private String userName;
    
    // Couleurs officielles de ton interface
    private Color pinkAwisha = new Color(255, 77, 136); 
    private Color darkBg = new Color(15, 15, 20);      
    private Color menuBg = new Color(25, 25, 35);

    public Dashboard(String userName) {
        this.userName = userName;
    }

    public void show() {
        frame = new JFrame("Awisha Mail - Dashboard");
        frame.setSize(1200, 750);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setBackground(darkBg);
        frame.setLayout(new BorderLayout());

        // --- 1. BARRE LATÉRALE (SIDEBAR) ---
        JPanel sideMenu = new JPanel(new GridBagLayout());
        sideMenu.setPreferredSize(new Dimension(280, 0));
        sideMenu.setBackground(menuBg);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        // Section Logo/Image
        File logoFile = new File("resources/logo.png");
        if (logoFile.exists()) {
            ImageIcon logoIcon = new ImageIcon(new ImageIcon(logoFile.getAbsolutePath()).getImage()
                .getScaledInstance(100, 100, Image.SCALE_SMOOTH));
            JLabel logoLabel = new JLabel(logoIcon);
            gbc.gridy = 0; gbc.insets = new Insets(30, 0, 10, 0);
            sideMenu.add(logoLabel, gbc);
        }

        // Label Utilisateur
        JLabel userLbl = new JLabel("Utilisateur : " + userName, SwingConstants.CENTER);
        userLbl.setForeground(Color.WHITE);
        userLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        gbc.gridy = 1; gbc.insets = new Insets(0, 15, 40, 15);
        sideMenu.add(userLbl, gbc);

        // Boutons de navigation
        JButton qrBtn = createStyledButton("Mon QR Code", pinkAwisha);
        JButton securityBtn = createStyledButton("Sécurité RSA-AES", pinkAwisha);
        JButton storageBtn = createStyledButton("Coffre-fort Fichiers", pinkAwisha);
        JButton logoutBtn = createStyledButton("Déconnexion", new Color(60, 60, 75));

        gbc.gridy = 2; sideMenu.add(qrBtn, gbc);
        gbc.gridy = 3; sideMenu.add(securityBtn, gbc);
        gbc.gridy = 4; sideMenu.add(storageBtn, gbc);
        
        // Pousse le bouton déconnexion vers le bas
        gbc.gridy = 5; gbc.weighty = 1.0; 
        gbc.anchor = GridBagConstraints.SOUTH;
        sideMenu.add(Box.createGlue(), gbc);
        
        gbc.gridy = 6; gbc.weighty = 0; gbc.insets = new Insets(10, 15, 30, 15);
        sideMenu.add(logoutBtn, gbc);

        // --- 2. ZONE DE CONTENU CENTRAL (MINIMALISTE) ---
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBackground(darkBg);

        // Texte de bienvenue centré
        JLabel welcomeMsg = new JLabel("<html><center>Bienvenue dans votre espace sécurisé<br>" +
                "<font color='#FF4D88' size='7'>" + userName.toUpperCase() + "</font></center></html>");
        welcomeMsg.setFont(new Font("Segoe UI Semilight", Font.PLAIN, 32));
        welcomeMsg.setForeground(Color.WHITE);
        
        contentPanel.add(welcomeMsg); 

        // --- 3. ACTIONS DES BOUTONS ---

        // QR CODE DYNAMIQUE POUR IMPRESSIONNER LE JURY
        qrBtn.addActionListener(e -> {
            // Logique de changement temporel
            String timeStamp = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date());
            String uniqueSeed = userName + timeStamp;
            String fingerprint = "SIG-" + Integer.toHexString(uniqueSeed.hashCode()).toUpperCase();

            String qrData = "--- AWISHA SECURE IDENTITY ---\n" +
                            "PROPRIÉTAIRE : " + userName.toUpperCase() + "\n" +
                            "SESSION ID   : " + fingerprint + "\n" +
                            "GÉNÉRÉ LE    : " + timeStamp + "\n" +
                            "STATUT       : AUTHENTIFIÉ";

            ImageIcon icon = QRGenerator.generateQRCode(qrData, 350, 350);
            if(icon != null) {
                JOptionPane.showMessageDialog(frame, new JLabel(icon), 
                    "Certificat Dynamique de " + userName, JOptionPane.PLAIN_MESSAGE);
            }
        });

        // Ouvre la page de sécurité RSA-AES
        securityBtn.addActionListener(e -> new SecurityPage(userName).show());

        // Affiche les fichiers du coffre-fort
        storageBtn.addActionListener(e -> openVault());

        // Retour au Login
        logoutBtn.addActionListener(e -> { 
            frame.dispose(); 
            new Login().show(); 
        });

        frame.add(sideMenu, BorderLayout.WEST);
        frame.add(contentPanel, BorderLayout.CENTER);
        frame.setVisible(true);
    }

    private void openVault() {
        File vaultDir = new File("Awisha_Vault");
        if (!vaultDir.exists()) vaultDir.mkdir();
        
        String[] files = vaultDir.list();
        String list = (files == null || files.length == 0) ? "Le coffre est vide." : String.join("\n- ", files);
        
        JTextArea textArea = new JTextArea("Fichiers protégés :\n- " + list);
        textArea.setEditable(false);
        textArea.setBackground(new Color(240, 240, 240));
        
        JOptionPane.showMessageDialog(frame, new JScrollPane(textArea), "Coffre-fort Awisha", JOptionPane.INFORMATION_MESSAGE);
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg); 
        btn.setForeground(Color.WHITE);
        btn.setPreferredSize(new Dimension(240, 48));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false); 
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Effet de survol simple
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(bg.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(bg);
            }
        });
        
        return btn;
    }
}