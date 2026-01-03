package com.mavelop;

import javax.mail.*;
import javax.mail.internet.*;
import java.util.Properties;
import java.io.File;


public class EmailService {
    public static void envoyerMailReel(String destinataire, File fichier) throws Exception {
        // Configuration SMTP pour Gmail
        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true"); // Utilise JCE pour sécuriser la connexion

        final String monEmail = "ton.email@gmail.com";
        final String monCodeApp = "uyni urvq vftt guzl"; // Ton mot de passe d'application Google

        Session session = Session.getInstance(props, new Authenticator() {
       

            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(monEmail, monCodeApp);
            }
        });
        session.setDebug(true); // <--- AJOUTE CETTE LIGNE
        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(monEmail));
        message.setRecipient(Message.RecipientType.TO, new InternetAddress(destinataire));
        message.setSubject("Fichier Sécurisé AWISHA");

        // Corps + Pièce jointe
        Multipart multipart = new MimeMultipart();
        MimeBodyPart texte = new MimeBodyPart();
        texte.setText("Voici le fichier chiffré via RSA/AES.");
        
        MimeBodyPart piece = new MimeBodyPart();
        piece.attachFile(fichier);

        multipart.addBodyPart(texte);
        multipart.addBodyPart(piece);
        message.setContent(multipart);

        Transport.send(message);
    }
  
}
