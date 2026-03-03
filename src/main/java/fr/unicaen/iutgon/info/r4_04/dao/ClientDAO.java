package fr.unicaen.iutgon.info.r4_04.dao;

import fr.unicaen.iutgon.info.r4_04.database.DatabaseConnection;
import fr.unicaen.iutgon.info.r4_04.model.Client;

import java.sql.*;

/**
 * Classe DAO (Data Access Object) pour gérer les opérations sur les clients en base de données.
 * Fournit les méthodes pour insérer et récupérer les clients.
 */
public class ClientDAO {

    /**
     * Insère un nouveau client en base de données.
     * Vérifie d'abord si le client existe déjà via son email.
     * Récupère ensuite l'ID généré et l'ajoute à l'instance du client.
     *
     * @param client L'objet Client à insérer en base de données
     */
    public static boolean insertClient(Client client) {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        String sql = "INSERT INTO client (nom_client, email, ville) VALUES (?, ?, ?)";

        try {
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, client.getName());
            stmt.setString(2, client.getEmail());
            stmt.setString(3, client.getVille());

            if (ClientDAO.getClientByEmail(client.getEmail()) != null) {
                System.out.println("Le client " + client.getName() + " (" + client.getEmail() + ") est déjà enregistré.");
                stmt.close();
                return true;
            }

            if (stmt.executeUpdate() > 0) {
                System.out.println("Client n°" + client.getId() + " enregistré avec le nom " + client.getName() + " (" + client.getEmail() + ").");
            }

            stmt.close();
        }
        catch (SQLException err) {
            System.out.println("Problème lors de l'enregistrement du client " + client.getName() + ".");
            return false;
        }
        return true;
    }

    /**
     * Récupère un client depuis la base de données en utilisant son adresse email.
     *
     * @param email L'adresse email du client à rechercher
     * @return Un objet Client si trouvé, null sinon
     */
    public static Client getClientByEmail(String email) {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        String sql = "SELECT * FROM client WHERE email = ?";

        try {
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, email);

            ResultSet result = stmt.executeQuery();

            if (result.next()) {
                Client client = new Client(
                        result.getLong("id"),
                        result.getString("nom_client"),
                        result.getString("email"),
                        result.getString("ville")
                );

                stmt.close();
                return client;
            }

            stmt.close();
        }
        catch (SQLException e) {
            System.out.println("Problème lors de la récupération du client avec l'email : " + email + ".");
        }

        return null;
    }
}
