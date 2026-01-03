package com.mavelop;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    // Utilisation du nom exact en minuscules
    private static final String URL = "jdbc:postgresql://localhost:5432/awisha_db";
    private static final String USER = "postgres"; // Vérifiez votre utilisateur pgAdmin
    private static final String PASS = "1234"; // Mettez votre vrai mot de passe ici

    public static Connection getConnection() {
        try {
            // Charge explicitement le driver présent dans votre dossier lib
            Class.forName("org.postgresql.Driver");
            return DriverManager.getConnection(URL, USER, PASS);
        } catch (ClassNotFoundException | SQLException e) {
            System.out.println("Erreur de connexion : " + e.getMessage());
            return null;
        }
    }
}