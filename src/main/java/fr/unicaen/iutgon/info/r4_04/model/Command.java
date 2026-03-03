package fr.unicaen.iutgon.info.r4_04.model;


import fr.unicaen.iutgon.info.r4_04.dao.CommandDAO;
import org.jdom2.Element;

import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Classe modèle représentant une commande.
 * Contient les informations d'une commande (client, prix, date, produits).
 */
public class Command {

    private DateTimeFormatter format = DateTimeFormatter.ofPattern("dd-M-yyyy", Locale.FRENCH);
    private Long id = null;
    private Long clientId;
    private double totalPrice;
    private Date date;
    private List<Element> productsEl;

    /**
     * Constructeur qui crée une commande à partir des informations de base.
     * Convertit la date textuelle en objet Date SQL.
     *
     * @param clientId L'identifiant du client qui passe la commande
     * @param dateText La date de la commande au format "dd-M-yyyy"
     * @param productsEl La liste des éléments XML contenant les produits de la commande
     */
    public Command(Long clientId, String dateText, List<Element> productsEl) {
        setClientId(clientId);
        setTotalPrice(CommandDAO.findTotalPrice(productsEl));

        LocalDate localDate = LocalDate.parse(dateText, this.format);
        Date date = Date.valueOf(localDate);

        setDate(date);
        setProductsElement(productsEl);
    }

    /**
     * Constructeur qui crée une commande avec tous ses attributs.
     *
     * @param id L'identifiant unique de la commande
     * @param clientId L'identifiant du client qui passe la commande
     * @param date La date de la commande
     * @param productsEl La liste des éléments XML contenant les produits de la commande
     */
    public Command(Long id, Long clientId, Date date, List<Element> productsEl) {
        setId(id);
        setClientId(clientId);
        setTotalPrice(CommandDAO.findTotalPrice(productsEl));
        setDate(date);
        setProductsElement(productsEl);
    }

    public void setId(Long id) { this.id = id; }

    public void setClientId(Long clientId) {
        this.clientId = clientId;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public void setProductsElement(List<Element> productsEl) { this.productsEl = productsEl; }

    public Long getId() { return this.id; }

    public Long getClientId() {
        return this.clientId;
    }

    public double getTotalPrice() {
        return this.totalPrice;
    }

    public Date getDate() { return this.date; }

    public List<Element> getProducts() { return this.productsEl; }
}
