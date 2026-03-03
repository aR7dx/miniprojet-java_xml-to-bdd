package fr.unicaen.iutgon.info.r4_04.validator;

import org.jdom2.JDOMException;
import org.jdom2.input.SAXBuilder;

import java.io.File;
import java.io.IOException;

/**
 * Classe pour valider les fichiers XML contre une DTD.
 * Utilise SAXBuilder de JDOM avec validation DTD activée.
 */
public class Validator {

    /**
     * Valide un fichier XML contre une DTD.
     *
     * @param xmlFilePath Le chemin du fichier XML à valider
     * @return true si le fichier est valide, false sinon
     */
    public static boolean validateXMLWithDTD(String xmlFilePath) {
        try {
            SAXBuilder saxBuilder = new SAXBuilder(true);
            saxBuilder.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", true);
            saxBuilder.setFeature("http://xml.org/sax/features/validation", true);

            File xmlFile = new File(xmlFilePath);
            saxBuilder.build(xmlFile);

            System.out.println("Fichier XML valide : " + xmlFilePath);
            return true;
        }
        catch (JDOMException e) {
            System.out.println("Fichier rejeté car la validation DTD échouée : " + e.getMessage());
            return false;
        }
        catch (IOException e) {
            System.out.println("Fichier rejeté car la validation DTD échouée : " + e.getMessage());
            return false;
        }
    }
}

