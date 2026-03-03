package fr.unicaen.iutgon.info.r4_04.dao;

import fr.unicaen.iutgon.info.r4_04.database.DatabaseConnection;
import fr.unicaen.iutgon.info.r4_04.model.Command;
import fr.unicaen.iutgon.info.r4_04.model.Product;
import org.jdom2.Element;

import java.sql.*;
import java.util.List;

/**
 * Classe DAO (Data Access Object) pour gérer les opérations sur les commandes en base de données.
 * Fournit les méthodes pour insérer les commandes et leurs produits associés.
 */
public class CommandDAO {

    /**
     * Insère une nouvelle commande en base de données.
     * Récupère l'ID généré et l'ajoute à l'instance de la commande.
     *
     * @param command L'objet Command à insérer en base de données
     */
    public static boolean insertCommand(Command command) {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        String sql = "INSERT INTO commande (client_id, prix_total, date_commande) VALUES (?, ?, ?)";

        try {
            PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setLong(1, command.getClientId());
            stmt.setDouble(2, command.getTotalPrice());
            stmt.setDate(3, command.getDate());

            if (stmt.executeUpdate() > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();

                if (generatedKeys.next()) {
                    long id = generatedKeys.getLong(1);
                    command.setId(id);
                }

                System.out.println("Commande n°" + command.getId() + " de " + command.getTotalPrice() + "€ effectué par le client n°" + command.getClientId() + " enregistrée.");
            }

            stmt.close();
        }
        catch (SQLException err) {
            System.out.println("Problème lors de l'enregistrement de la commande du client n°" + command.getClientId() + ".");
            return false;
        }

        return true;
    }

    /**
     * Insère les produits associés à une commande en base de données.
     * Vérifie d'abord que la commande existe, puis insère chaque produit dans la table de liaison.
     * Si un produit n'existe pas, il est créé automatiquement.
     *
     * @param commandId L'identifiant de la commande
     * @param productsEl La liste des éléments XML contenant les produits à insérer
     */
    public static boolean insertProductsInCommand(Long commandId, List<Element> productsEl) {
        if (commandId == null) {
            System.out.println("Problème lors de l'enregistrement de la commande car l'id est nul.");
            return false;
        }

        if (!CommandDAO.isCommandExisting(commandId)) return false;
        Connection conn = DatabaseConnection.getInstance().getConnection();

        for (Element productEl : productsEl) {
            String sql = "INSERT INTO liste_de_commandes (commande_id, produit_id, quantite) VALUES (?, ?, ?)";

            String name = productEl.getChildText("nom");
            double price = Double.parseDouble(productEl.getChildText("prix"));
            int quantity = Integer.parseInt(productEl.getChildText("quantité"));

            // Si on essaye de commander un produit qui n'est pas enregistré alors on retourne false pour annuler la commande
            Product product = ProductDAO.getProductByName(name);
            if (product == null || quantity <= 0 || quantity > product.getQuantity() || price != product.getPrice()) {
                System.out.println("Commande non valide, enregistrement refusé et annulé.");
                return false;
            }

            try {
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setLong(1, commandId);
                stmt.setLong(2, product.getId());
                stmt.setInt(3, quantity);

                if (stmt.executeUpdate() > 0) {
                    // Mise à jour des stocks
                    ProductDAO.updateProductQuantity(product.getName(), product.getQuantity() - quantity);
                    System.out.println("Produit " + product.getName() + " enregistré pour la commande n°" + commandId + ".");
                }
                stmt.close();
            }
            catch (SQLException e) {
                System.out.println("Problème lors de l'enregistrement du produit " + name + " pour la commande n°" + commandId);
                return false;
            }

        }
        return true;
    }

    /**
     * Calcule le prix total d'une commande en fonction des produits et leurs quantités.
     *
     * @param productsEl La liste des éléments XML contenant les produits
     * @return Le prix total de la commande
     */
    public static double findTotalPrice(List<Element> productsEl) {
        double totalPrice = 0f;

        for (Element productEl : productsEl) {
            double price = Double.parseDouble(productEl.getChildText("prix"));
            int quantity = Integer.parseInt(productEl.getChildText("quantité"));

            totalPrice += price * quantity;
        }

        return totalPrice;
    }

    private static boolean isCommandExisting(Long commandId) {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        String sqlCommandVerify = "SELECT * FROM commande WHERE id = ?";

        try {
            PreparedStatement stmt = conn.prepareStatement(sqlCommandVerify);
            stmt.setLong(1, commandId);

            ResultSet result = stmt.executeQuery();

            if (!result.next()) {
                return false;
            }

            stmt.close();
        }
        catch (SQLException e) {
            System.out.println("Problème car la commande n°" + commandId + " n'existe pas.");
            return false;
        }

        return true;
    }
}
