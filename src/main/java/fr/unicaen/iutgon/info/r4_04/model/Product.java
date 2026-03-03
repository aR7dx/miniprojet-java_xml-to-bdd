package fr.unicaen.iutgon.info.r4_04.model;

import org.jdom2.Element;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe modèle représentant un produit.
 * Contient les informations d'un produit (nom, prix, quantité).
 */
public class Product {

    private Long id;
    private String name;
    private double price;
    private int quantity;

    /**
     * Constructeur qui crée un produit à partir d'un ResultSet de la base de données.
     *
     * @param result Le ResultSet contenant les données du produit
     * @throws SQLException Si une erreur SQL se produit lors de la récupération des données
     */
    public Product(ResultSet result) throws SQLException {
        setId(result.getLong("id"));
        setName(result.getString("nom"));
        setPrice(result.getDouble("prix"));
        setQuantity(result.getInt("quantite"));
    }

    /**
     * Constructeur qui crée un produit avec tous ses attributs.
     *
     * @param id L'identifiant unique du produit
     * @param name Le nom du produit
     * @param price Le prix du produit
     * @param quantity La quantité du produit
     */
    public Product(Long id, String name, double price, int quantity) {
        setId(id);
        setName(name);
        setPrice(price);
        setQuantity(quantity);
    }

    /**
     * Convertit une liste d'éléments XML en une liste d'objets Product.
     * Les produits en doublon sont ignorés et un message est affiché.
     *
     * @param productsEl La liste des éléments XML contenant les données des produits
     * @return Une ArrayList contenant les objets Product créés à partir des éléments XML
     */
    public static ArrayList<Product> toList(List<Element> productsEl) {
        ArrayList<Product> productList = new ArrayList<Product>();

        for (Element productEl : productsEl) {
            String name = productEl.getChildText("nom");
            double price = Double.parseDouble(productEl.getChildText("prix"));
            int quantity = Integer.parseInt(productEl.getChildText("quantité"));

            Product product = new Product(null, name, price, quantity);
            if (productList.contains(product)) {
                System.out.println("Le produit " + name + " est déjà enregistré.");
                continue;
            }

            productList.add(product);
        }

        return productList;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public Long getId() { return this.id; }

    public String getName() {
        return this.name;
    }

    public double getPrice() {
        return this.price;
    }

    public int getQuantity() {
        return this.quantity;
    }
}
