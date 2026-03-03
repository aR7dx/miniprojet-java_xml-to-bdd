package fr.unicaen.iutgon.info.r4_04.export;

import fr.unicaen.iutgon.info.r4_04.database.DatabaseConnection;
import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.output.Format;
import org.jdom2.output.XMLOutputter;

import java.io.FileWriter;
import java.io.IOException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Classe pour exporter les commandes depuis la base de données en fichier XML.
 * Génère un fichier XML avec la structure des commandes.
 */
public class Exporter {

    /**
     * Exporte toutes les commandes de la base de données dans un fichier XML.
     * Utilise JDOM pour générer le fichier avec un format pretty-print.
     *
     * @param fileDir Le chemin du dossier pour le fichier XML à générer
     */
    public static void exportCommandsToXML(String fileDir) {
        Connection conn = DatabaseConnection.getInstance().getConnection();

        Element rootElement = new Element("commandes");
        Document document = new Document(rootElement);

        String sql = "SELECT * FROM commande c " +
                     "JOIN client cl ON c.client_id = cl.id " +
                     "JOIN liste_de_commandes lc ON c.id = lc.commande_id " +
                     "JOIN produit p ON lc.produit_id = p.id " +
                     "ORDER BY c.id";

        try {
            Statement stmt = conn.createStatement();
            ResultSet result = stmt.executeQuery(sql);

            Element currentCommandElement = null;
            long currentCommandId = -1;
            Element productsElement = null;
            int productCount = 0;

            while (result.next()) {
                long commandId = result.getLong("id");

                if (commandId != currentCommandId) {
                    currentCommandElement = new Element("commande");
                    currentCommandElement.setAttribute("id", "C"+String.valueOf(commandId));
                    rootElement.addContent(currentCommandElement);

                    Element clientElement = new Element("client");
                    clientElement.addContent(new Element("nom-client").setText(result.getString("nom_client")));
                    clientElement.addContent(new Element("email").setText(result.getString("email")));
                    clientElement.addContent(new Element("ville").setText(result.getString("ville")));
                    currentCommandElement.addContent(clientElement);

                    currentCommandElement.addContent(new Element("date").setText(result.getDate("date_commande").toString()));

                    productsElement = new Element("produits");
                    currentCommandElement.addContent(productsElement);

                    currentCommandId = commandId;
                    productCount = 0;
                }

                Element productElement = new Element("produit");
                productElement.addContent(new Element("nom").setText(result.getString("nom")));
                productElement.addContent(new Element("prix").setText(String.valueOf(result.getDouble("prix"))));
                productElement.addContent(new Element("quantité").setText(String.valueOf(result.getInt("quantite"))));
                productsElement.addContent(productElement);
                productCount++;

                currentCommandElement.setAttribute("nb-produit", String.valueOf(productCount));
            }

            stmt.close();

            XMLOutputter xmlOutputter = new XMLOutputter(Format.getPrettyFormat());

            String fileName = "export_commandes_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("ddMMyyyy_HHmmss", Locale.FRENCH)) + ".xml";
            String filePath = fileDir.endsWith("/") ? (fileDir + fileName) : (fileDir + "/" + fileName);

            try (FileWriter fileWriter = new FileWriter(filePath)) {
                xmlOutputter.output(document, fileWriter);
                System.out.println("Fichier XML exporté avec succès : " + filePath);
            }
        }
        catch (SQLException e) {
            System.out.println("Erreur lors de la récupération des commandes : " + e.getMessage());
        }
        catch (IOException e) {
            System.out.println("Erreur lors de l'écriture du fichier XML : " + e.getMessage());
        }
    }
}
