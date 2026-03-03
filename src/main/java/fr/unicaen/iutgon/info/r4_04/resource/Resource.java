package fr.unicaen.iutgon.info.r4_04.resource;

import org.jdom2.Document;
import org.jdom2.JDOMException;
import org.jdom2.input.SAXBuilder;
import org.jdom2.output.Format;
import org.jdom2.output.XMLOutputter;

import java.io.File;
import java.io.IOException;

/**
 * Classe utilitaire pour la gestion et l'affichage des documents XML.
 * Permet de charger un fichier XML et de l'afficher de manière formatée.
 */
public class Resource {

    String path;
    Document doc;

    /**
     * Constructeur qui charge un document XML à partir d'un chemin de ressource.
     *
     * @param resourceLink Le chemin du fichier XML à charger
     * @throws IOException Si une erreur d'entrée/sortie se produit lors de la lecture du fichier
     * @throws JDOMException Si une erreur JDOM se produit lors du traitement XML
     */
    public Resource(String resourceLink) throws IOException, JDOMException {
        this.path = resourceLink;

        File file = new File(this.path);
        SAXBuilder saxBuilder = new SAXBuilder();
        this.doc = saxBuilder.build(file);
    }

    /**
     * Retourne le document XML chargé.
     *
     * @return Le document JDOM chargé
     */
    public Document getDocument() {
        return this.doc;
    }

    /**
     * Affiche le document XML de manière formatée sur la sortie standard.
     *
     * @throws IOException Si une erreur d'entrée/sortie se produit lors de l'affichage
     */
    public void displayDocument() throws IOException {
        XMLOutputter xmlOutput = new XMLOutputter(Format.getPrettyFormat());
        xmlOutput.output(this.doc, System.out);
    }

}
