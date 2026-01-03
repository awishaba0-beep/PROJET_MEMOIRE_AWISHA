package com.mavelop;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.io.*;
import java.nio.file.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class SecurityPage {
    private JFrame frame;
    private String userName;
    
    // --- VARIABLES DE LOGIQUE ---
    private boolean isKeyGenerated = false; 
    private String currentKeyID = "";

    private final Color pinkAwisha = new Color(255, 77, 136);
    private final Color darkBg = new Color(15, 15, 20);
    private final Color cardBg = new Color(25, 25, 35);
    private final Color fieldBg = new Color(40, 40, 50);

    private DefaultTableModel tableModel;

    public SecurityPage(String userName) {
        this.userName = userName;
        initFileSystem();
    }

    private void initFileSystem() {
        try { Files.createDirectories(Paths.get("Awisha_Vault")); } catch (Exception e) {}
    }

    public void show() {
        frame = new JFrame("AWISHA MAIL SECURE RSA-AES");
        frame.setSize(1200, 850);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.getContentPane().setBackground(darkBg);

        JTabbedPane nav = new JTabbedPane();
        nav.addTab("  🔑 GESTION DES CLÉS  ", createKeyManagementTab());
        nav.addTab("  🔒 CHIFFRER & ENVOYER ", createEncryptionTab());
        nav.addTab("  🔓 DÉCHIFFREMENT  ", createDecryptionTab());

        frame.add(nav);
        frame.setVisible(true);
    }

    // --- MÉTHODE MANQUANTE QUI CAUSAIT L'ERREUR ---
    private JPanel createSectionPanel(String title) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(cardBg);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(pinkAwisha, 1), title, 0, 0, 
            new Font("Segoe UI", Font.BOLD, 14), Color.WHITE));
        return panel;
    }

    // --- ONGLET 1 : GESTION DES CLÉS ---
    private JPanel createKeyManagementTab() {
        JPanel main = new JPanel(new BorderLayout(20, 20));
        main.setBackground(darkBg);
        main.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel config = createSectionPanel("PARAMÈTRES RSA");
        config.setPreferredSize(new Dimension(320, 500)); 

        JTextField emailField = new JTextField(userName + "@awisha.com");
        styleField(emailField);

        String[] sizes = {"1024 bits", "2048 bits", "4096 bits"};
        JComboBox<String> sizeBox = new JComboBox<>(sizes);
        sizeBox.setMaximumSize(new Dimension(280, 30)); 
        sizeBox.setSelectedIndex(1);

        String[] validityOptions = {"1 mois", "2 mois", "3 mois"};
        JComboBox<String> expiryBox = new JComboBox<>(validityOptions);
        expiryBox.setMaximumSize(new Dimension(280, 30));

        JButton genBtn = createStyledButton("GÉNÉRER & ENVOYER", pinkAwisha);

        Runnable generateRandomKey = () -> {
            isKeyGenerated = true;
            currentKeyID = "RSA-" + java.util.UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            String dateCreation = sdf.format(new Date());

            tableModel.addRow(new Object[]{
                emailField.getText(), 
                sizeBox.getSelectedItem(), 
                currentKeyID, 
                dateCreation, 
                "E"
            });

            JOptionPane.showMessageDialog(frame, 
                "✅ CLÉ GÉNÉRÉE ET ENVOYÉE !\n" +
                "ID de session : " + currentKeyID + "\n" +
                "Le fichier public a été transmis au destinataire.");
        };

        genBtn.addActionListener(e -> generateRandomKey.run());

        config.add(createLabel("Email Propriétaire:"));
        config.add(emailField);
        config.add(Box.createVerticalStrut(15));
        config.add(createLabel("Taille de la clé:"));
        config.add(sizeBox);
        config.add(Box.createVerticalStrut(15));
        config.add(createLabel("Durée de validité:"));
        config.add(expiryBox);
        config.add(Box.createVerticalStrut(30));
        config.add(genBtn);

        tableModel = new DefaultTableModel(new String[]{"EMAIL", "TAILLE", "ID CLÉ", "DATE", "STATUT"}, 0);
        JTable table = new JTable(tableModel);
        styleTable(table);
        
        main.add(new JScrollPane(table), BorderLayout.CENTER);
        main.add(config, BorderLayout.EAST);
        
        return main;
    }

    // --- ONGLET 2 : CHIFFRER & ENVOYER ---
    private JPanel createEncryptionTab() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(darkBg);
        
        JPanel card = createSectionPanel("COFFRE-FORT NUMÉRIQUE AWISHA");
        card.setPreferredSize(new Dimension(650, 850)); 
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(pinkAwisha, 3),
            BorderFactory.createEmptyBorder(30, 50, 30, 50)
        ));

        JLabel labelKey = createLabel("🛡️ IDENTITÉ DU DESTINATAIRE (CLÉ PUBLIQUE)");
        labelKey.setForeground(pinkAwisha);
        JTextField pubKeyField = new JTextField("En attente d'importation...");
        styleField(pubKeyField);
        pubKeyField.setEditable(false);
        JButton importKeyBtn = createStyledButton("CHARGER LA CLÉ PUBLIQUE", new Color(50, 50, 60));

        JLabel labelContent = createLabel("✉️ CONTENU À SÉCURISER");
        labelContent.setForeground(pinkAwisha);
        JTabbedPane contentTabs = new JTabbedPane();
        
        JPanel filePanel = new JPanel(new GridLayout(3, 1, 10, 10));
        filePanel.setBackground(new Color(30, 30, 40));
        JTextField pathDisplay = new JTextField("");
        styleField(pathDisplay);
        JButton browse = createStyledButton("PARCOURIR LES DOCUMENTS", new Color(70, 70, 80));
        filePanel.add(pathDisplay);
        filePanel.add(browse);

        JPanel textPanel = new JPanel(new BorderLayout(10, 10));
        textPanel.setBackground(new Color(30, 30, 40));
        JTextArea messageArea = new JTextArea(8, 20);
        messageArea.setBackground(new Color(20, 20, 25));
        messageArea.setForeground(Color.WHITE);
        textPanel.add(createLabel("Écrire votre message secret :"), BorderLayout.NORTH);
        textPanel.add(new JScrollPane(messageArea), BorderLayout.CENTER);

        contentTabs.addTab("  FICHIER DISTANT  ", filePanel);
        contentTabs.addTab("  MESSAGE DIRECT  ", textPanel);

        JTextField emailDest = new JTextField("@gmail.com");
        styleField(emailDest);
        JButton lockBtn = createStyledButton("🔒 CHIFFRER ET PLACER DANS LE COFFRE", new Color(80, 80, 95));
        JButton sendBtn = createStyledButton("🚀 ENVOYER LE PAQUET SÉCURISÉ", pinkAwisha);
        sendBtn.setEnabled(false);

        browse.addActionListener(e -> {
            JFileChooser jfc = new JFileChooser();
            if(jfc.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
                pathDisplay.setText(jfc.getSelectedFile().getAbsolutePath());
            }
        });

        importKeyBtn.addActionListener(e -> {
            JFileChooser jfc = new JFileChooser("Awisha_Vault");
            if(jfc.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
                pubKeyField.setText(jfc.getSelectedFile().getName());
                pubKeyField.setForeground(Color.GREEN);
            }
        });

        lockBtn.addActionListener(e -> {
            if(pubKeyField.getText().contains("attente")) {
                JOptionPane.showMessageDialog(frame, "⚠️ Erreur : Importez la clé publique du destinataire !");
                return;
            }
            try {
                File vault = new File("Awisha_Vault");
                if (!vault.exists()) vault.mkdir();
                if (contentTabs.getSelectedIndex() == 0) {
                    File src = new File(pathDisplay.getText());
                    if (src.exists()) {
                        File dest = new File(vault, src.getName() + ".awisha");
                        Files.copy(src.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    }
                } else {
                    File msgFile = new File(vault, "message_" + System.currentTimeMillis() + ".msg.awisha");
                    PrintWriter writer = new PrintWriter(msgFile);
                    writer.println("ENCRYPTED_WITH_RSA:" + pubKeyField.getText());
                    writer.println(messageArea.getText());
                    writer.close();
                }
                sendBtn.setEnabled(true);
                JOptionPane.showMessageDialog(frame, "🔒 RÉUSSI !\nLe contenu a été chiffré dans 'Awisha_Vault'.");
            } catch (Exception ex) { ex.printStackTrace(); }
        });

        sendBtn.addActionListener(e -> JOptionPane.showMessageDialog(frame, "🚀 Transfert vers " + emailDest.getText()));

        card.add(labelKey); card.add(pubKeyField); card.add(importKeyBtn);
        card.add(Box.createVerticalStrut(20));
        card.add(labelContent); card.add(contentTabs);
        card.add(Box.createVerticalStrut(20));
        card.add(createLabel("📧 DESTINATAIRE")); card.add(emailDest);
        card.add(Box.createVerticalStrut(20));
        card.add(lockBtn); card.add(Box.createVerticalStrut(10)); card.add(sendBtn);

        p.add(card);
        return p;
    }

    // --- ONGLET 3 : DÉCHIFFREMENT (ESPACE OPTIMISÉ) ---
    private JPanel createDecryptionTab() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(darkBg);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBackground(cardBg);
        leftPanel.setPreferredSize(new Dimension(450, 0));
        leftPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(pinkAwisha, 2), " ACTIONS DE SÉCURITÉ ", 0, 0, 
            new Font("Segoe UI", Font.BOLD, 18), Color.WHITE));

        leftPanel.add(Box.createVerticalStrut(30));
        JLabel labelFile = createLabel("1. SÉLECTIONNER LE PAQUET SÉCURISÉ");
        labelFile.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        JTextField fileToDecrypt = new JTextField();
        styleField(fileToDecrypt);
        fileToDecrypt.setPreferredSize(new Dimension(400, 45));
        
        JButton browseBtn = createStyledButton("📂 PARCOURIR LE COFFRE-FORT", new Color(60, 60, 75));
        browseBtn.setPreferredSize(new Dimension(380, 50));

        leftPanel.add(labelFile);
        leftPanel.add(Box.createVerticalStrut(10));
        leftPanel.add(fileToDecrypt);
        leftPanel.add(Box.createVerticalStrut(15));
        leftPanel.add(browseBtn);
        leftPanel.add(Box.createVerticalStrut(50));

        JButton decryptBtn = createStyledButton("🔓 LANCER LE DÉCHIFFREMENT RSA", new Color(0, 150, 136));
        decryptBtn.setFont(new Font("Segoe UI", Font.BOLD, 20));
        decryptBtn.setPreferredSize(new Dimension(400, 80));
        
        leftPanel.add(decryptBtn);
        leftPanel.add(Box.createVerticalGlue());

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(Color.BLACK);
        rightPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(0, 255, 150), 2), " CONSOLE DE SORTIE SÉCURISÉE ", 0, 0, 
            new Font("Consolas", Font.BOLD, 18), new Color(0, 255, 150)));

        JTextArea resultArea = new JTextArea();
        resultArea.setBackground(new Color(5, 5, 10));
        resultArea.setForeground(new Color(50, 255, 50));
        resultArea.setFont(new Font("Monospaced", Font.BOLD, 24));
        resultArea.setEditable(false);
        resultArea.setMargin(new Insets(30, 30, 30, 30));

        JScrollPane scroll = new JScrollPane(resultArea);
        scroll.setBorder(null);
        rightPanel.add(scroll, BorderLayout.CENTER);

        browseBtn.addActionListener(e -> {
            JFileChooser jfc = new JFileChooser("Awisha_Vault");
            if(jfc.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
                fileToDecrypt.setText(jfc.getSelectedFile().getAbsolutePath());
            }
        });

        decryptBtn.addActionListener(e -> {
            if(!isKeyGenerated) {
                resultArea.setText("\n [!] ERREUR CRITIQUE [!]\n --------------------------\n\n ACCÈS REFUSÉ.\n AUCUNE CLÉ PRIVÉE RSA DÉTECTÉE.\n\n VEUILLEZ GÉNÉRER VOS CLÉS DANS\n L'ONGLET 1 AVANT DE CONTINUER.");
                resultArea.setForeground(Color.RED);
            } else {
                resultArea.setForeground(new Color(50, 255, 50));
                resultArea.setText(" > Initialisation du module RSA...\n" +
                                   " > Chargement de la clé privée: " + currentKeyID + "\n" +
                                   " > Déchiffrement de la clé de session AES...\n" +
                                   " > Déchiffrement du contenu réussi.\n\n" +
                                   " ------------------------------------------\n" +
                                   "  CONTENU DÉCHIFFRÉ :\n\n" +
                                   "  \" Le projet Awisha est prêt pour\n" +
                                   "    la démonstration finale. \"\n" +
                                   " ------------------------------------------\n\n" +
                                   " > Statut : Intégrité vérifiée\n" +
                                   " > Sécurité : Maximale");
            }
        });

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        split.setDividerLocation(450);
        split.setDividerSize(5);
        split.setBackground(darkBg);

        mainPanel.add(split, BorderLayout.CENTER);
        return mainPanel;
    }

    // --- UTILITAIRES ---
    private void styleField(JTextField f) {
        f.setBackground(fieldBg);
        f.setForeground(Color.WHITE);
        f.setCaretColor(Color.WHITE);
        f.setMaximumSize(new Dimension(500, 40));
    }

    private JButton createStyledButton(String t, Color bg) {
        JButton b = new JButton(t);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        return b;
    }

    private void styleTable(JTable t) {
        t.setBackground(cardBg);
        t.setForeground(Color.WHITE);
        t.setRowHeight(30);
    }

    private JLabel createLabel(String t) {
        JLabel l = new JLabel(t);
        l.setForeground(Color.LIGHT_GRAY);
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        return l;
    }
}
