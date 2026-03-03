package fr.unicaen.iutgon.info.r4_04;

import fr.unicaen.iutgon.info.r4_04.database.DatabaseConnection;
import fr.unicaen.iutgon.info.r4_04.dao.ClientDAO;
import fr.unicaen.iutgon.info.r4_04.dao.CommandDAO;
import fr.unicaen.iutgon.info.r4_04.dao.ProductDAO;
import fr.unicaen.iutgon.info.r4_04.export.Exporter;
import fr.unicaen.iutgon.info.r4_04.model.Client;
import fr.unicaen.iutgon.info.r4_04.model.Command;
import fr.unicaen.iutgon.info.r4_04.model.Product;
import fr.unicaen.iutgon.info.r4_04.resource.Resource;
import fr.unicaen.iutgon.info.r4_04.resource.ResourceDir;
import fr.unicaen.iutgon.info.r4_04.validator.Validator;

import java.io.*;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;

import org.jdom2.*;

/**
 * Classe principale du projet de gestion de commandes.
 * Orchestrate le chargement et l'insertion des produits et commandes depuis les fichiers XML.
 */
public class Main {

    /**
     * Point d'entrée du programme.
     * Exécute l'insertion des produits et des commandes.
     *
     * @param args Paramètres de la ligne de commande (non utilisés)
     * @throws IOException Si une erreur d'entrée/sortie se produit
     * @throws JDOMException Si une erreur JDOM se produit lors du traitement XML
     */
    public static void main(String[] args) throws IOException, JDOMException {
        processProducts(); // insere les produits
        processCommands(); // insere et vérifie les commandes et els clients correspondant
        exportDataToXML(); // exporte les données dans un fichier XML
    }

    /**
     * Charge et insère les produits depuis le fichier produits.xml.
     * Affiche le contenu du fichier XML et procède à l'insertion des produits en base de données.
     *
     * @throws IOException Si une erreur d'entrée/sortie se produit lors de la lecture du fichier
     * @throws JDOMException Si une erreur JDOM se produit lors du traitement XML
     */
    public static void processProducts() throws IOException, JDOMException {
        System.out.println("\n=========== FICHIER PRODUITS.XML ===========");

        Resource src = new Resource("src/main/resources/products/produits.xml");
        src.displayDocument();

        Element racine = src.getDocument().getRootElement();
        List<Element> productsEl = racine.getChildren("produit");

        System.out.println("\n=========== INSERTION DES PRODUITS ===========");
        ProductDAO.insertProducts(Product.toList(productsEl));

        DatabaseConnection.getInstance().closeConnection();
    }

    /**
     * Charge et insère tous les clients et commandes depuis les fichiers XML du dossier commands/.
     * Traite chaque fichier XML du dossier de manière individuelle avec gestion des transactions.
     *
     * @throws IOException Si une erreur d'entrée/sortie se produit lors de la lecture des fichiers
     * @throws JDOMException Si une erreur JDOM se produit lors du traitement XML
     */
    public static void processCommands() throws IOException, JDOMException {
        ResourceDir resourceDir = new ResourceDir("src/main/resources/commands");

        for (File xmlFile : resourceDir.getXmlFiles()) {
            processCommandFile(xmlFile);
        }

        DatabaseConnection.getInstance().closeConnection();
    }

    /**
     * Traite un fichier de commande individuel avec gestion des transactions.
     * Insère le client et sa commande avec ses produits associés.
     *
     * @param xmlFile Le fichier XML de la commande à traiter
     * @throws IOException Si une erreur d'entrée/sortie se produit
     * @throws JDOMException Si une erreur JDOM se produit
     */
    private static void processCommandFile(File xmlFile) throws IOException, JDOMException {
        System.out.println("\n=========== FICHIER : " + xmlFile.getName().toUpperCase() + " ===========");

        if (!Validator.validateXMLWithDTD(xmlFile.getPath())) return;

        Connection conn = DatabaseConnection.getInstance().getConnection();

        Resource src = new Resource(xmlFile.getPath());
        src.displayDocument();

        Element racine = src.getDocument().getRootElement();
        Element clientEl = racine.getChild("client");

        System.out.println("\n=========== INSERTION DU CLIENT ===========");
        Client client = new Client(clientEl);

        try {
            conn.setAutoCommit(false);

            if (!ClientDAO.insertClient(client)) {
                conn.rollback();
                return;
            }

            System.out.println("\n=========== INSERTION DE LA COMMANDE ===========");
            List<Element> productsEl = racine.getChild("produits").getChildren("produit");
            String date = racine.getChild("date").getText();

            Command command = new Command(client.getId(), date, productsEl);

            if (!CommandDAO.insertCommand(command)) {
                conn.rollback();
                return;
            }
            if (!CommandDAO.insertProductsInCommand(command.getId(), command.getProducts())) {
                conn.rollback();
                return;
            }

            conn.commit();
        }
        catch (SQLException e) {
            try {
                conn.rollback();
                System.out.println("Enregistrement annulé");
            } catch (SQLException err) {
                err.printStackTrace();
            }
        }
        finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Exporte toutes les données des commandes depuis la base de données dans un fichier XML.
     * Utilise la classe Exporter pour générer le fichier.
     */
    public static void exportDataToXML() {
        System.out.println("\n=========== EXPORT DES DONNÉES ===========");
        Exporter.exportCommandsToXML("src/main/resources/export");
    }
}
