package fr.unicaen.iutgon.info.r4_04.dao;

import fr.unicaen.iutgon.info.r4_04.database.DatabaseConnection;
import fr.unicaen.iutgon.info.r4_04.model.Product;

import java.sql.*;
import java.util.List;

/**
 * Classe DAO (Data Access Object) pour gérer les opérations sur les produits en base de données.
 * Fournit les méthodes pour insérer et récupérer les produits.
 */
public class ProductDAO {

    /**
     * Insère un nouveau produit en base de données.
     * Vérifie d'abord si le produit existe déjà par son nom.
     *
     * @param name Le nom du produit
     * @param priceF Le prix fournisseur du produit (non utilisé dans l'insertion)
     * @param priceV Le prix de vente du produit
     * @param quantity La quantité du produit
     */
    public static void insertProduct(String name, double priceF, double priceV, int quantity) {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        String sql = "INSERT INTO produit (nom, prix, quantite) VALUES (?, ?, ?)";

        try {
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, name);
            stmt.setDouble(2, priceV);
            stmt.setInt(3, quantity);

            if (ProductDAO.getProductByName(name) != null) {
                System.out.println("Le produit " + name + " est déjà enregistré.");
                stmt.close();
                return;
            }

            if (stmt.executeUpdate() > 0) {
                System.out.println("Produit enregistré: " + name + " (x" + quantity + ") " + ":\n\t- prix fournisseur: " + priceF + "€\n\t- prix vente: " + priceV + "€.");
            }

            stmt.close();
        }
        catch (SQLException e) {
            System.out.println("Problème lors de l'enregistrement du produit : " + name + ".");
        }
    }

    /**
     * Insère une liste de produits en base de données.
     *
     * @param products La liste des objets Product à insérer
     */
    public static void insertProducts(List<Product> products) {
        if (products.isEmpty()) return;

        for (Product p : products) {
            ProductDAO.insertProduct(p.getName(), p.getPrice(), p.getPrice() * 2, p.getQuantity());
        }
    }

    public static boolean updateProductQuantity(String name, int quantity) {
        Product product = ProductDAO.getProductByName(name);
        if (product == null) {
            return false;
        }

        int prevQuantity = product.getQuantity();

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            String sql = "UPDATE produit SET quantite = ? WHERE id = ?";

            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setDouble(1, quantity);
            stmt.setLong(2, product.getId());

            if (stmt.executeUpdate() > 0) {
                product.setQuantity(quantity);
                System.out.println("\t - Quantité du produit " + product.getName() + " en stock mise à jour. (" + prevQuantity + " -> " + product.getQuantity() + ").");
            }
            stmt.close();

        } catch (SQLException e) {
            System.out.println("Problème de la mise de la quantité du produit " + product.getName() + " dans le stock.");
            return false;
        }

        return true;
    }

    /**
     * Récupère un produit depuis la base de données en utilisant son nom.
     *
     * @param nom Le nom du produit à rechercher
     * @return Un objet Product si trouvé, null sinon
     */
    public static Product getProductByName(String nom) {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        String sql = "SELECT * FROM produit WHERE nom = ?";

        try {
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, nom);

            ResultSet result = stmt.executeQuery();

            if (result.next()) {
                Product product = new Product(result);
                stmt.close();
                return product;
            }
        }
        catch (SQLException e) {
            System.out.println("Problème lors de la récupération du produit : " + nom + ".");
        }

        return null;
    }
}
