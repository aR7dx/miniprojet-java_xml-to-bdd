package fr.unicaen.iutgon.info.r4_04.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Classe singleton pour gérer la connexion à la base de données.
 * Assure qu'une seule instance de connexion existe et la réutilise pour toutes les opérations.
 */
public class DatabaseConnection {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/miniprojet";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "root";

    private static DatabaseConnection instance;
    private Connection connection;

    /**
     * Constructeur privé qui établit la connexion à la base de données.
     * Utilise le pattern Singleton pour créer une seule instance.
     */
    private DatabaseConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            this.connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        }
        catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Retourne l'unique instance de DatabaseConnection (pattern Singleton).
     * Crée une nouvelle instance si elle n'existe pas encore.
     *
     * @return L'instance unique de DatabaseConnection
     */
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    /**
     * Retourne la connexion à la base de données.
     * Vérifie que la connexion est valide, sinon la réétablit.
     *
     * @return La connexion SQL à la base de données
     */
    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                this.connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return connection;
    }

    /**
     * Ferme la connexion à la base de données.
     * Vérifie que la connexion n'est pas déjà fermée avant de la fermer.
     */
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
