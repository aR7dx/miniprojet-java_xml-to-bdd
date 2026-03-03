package fr.unicaen.iutgon.info.r4_04.model;

import fr.unicaen.iutgon.info.r4_04.dao.ClientDAO;
import org.jdom2.Element;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Classe modèle représentant un client.
 * Contient les informations personnelles et de contact d'un client.
 */
public class Client {

    private Long id = -1L;
    private String name;
    private String email;
    private String ville;

    /**
     * Constructeur qui crée un client à partir d'un élément XML.
     * Extrait les informations du client (nom, email, ville) de l'élément XML.
     *
     * @param clientEl L'élément XML contenant les données du client
     */
    public Client(Element clientEl) {
        setName(clientEl.getChildText("nom-client"));
        setEmail(clientEl.getChildText("email"));
        setVille(clientEl.getChildText("ville"));
    }

    /**
     * Constructeur qui crée un client avec tous ses attributs.
     *
     * @param id L'identifiant unique du client
     * @param name Le nom du client
     * @param email L'adresse email du client
     * @param ville La ville de résidence du client
     */
    public Client(Long id, String name, String email, String ville) {
        setId(id);
        setName(name);
        setEmail(email);
        setVille(ville);
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    /**
     * Retourne l'identifiant du client.
     * Si l'ID n'a pas été défini, récupère l'ID depuis la base de données en utilisant l'email.
     *
     * @return L'identifiant unique du client
     */
    public Long getId() {
        Client client = ClientDAO.getClientByEmail(this.getEmail());
        if (client != null && this.id == -1L) {
            this.id = client.getId();
        }
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public String getEmail() {
        return this.email;
    }

    public String getVille() {
        return this.ville;
    }
}
