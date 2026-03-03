package fr.unicaen.iutgon.info.r4_04.resource;

import org.jdom2.JDOMException;

import java.io.File;
import java.io.IOException;

public class ResourceDir {

    private String path;
    private File[] xmlFiles;

    public ResourceDir(String resourceDir) throws IOException, JDOMException {
        this.path = resourceDir;

        File directory = new File(this.path);
        if (!directory.exists() || !directory.isDirectory()) {
            System.out.println("Le dossier commands n'existe pas ou n'est pas un dossier");
            return;
        }

        this.xmlFiles = directory.listFiles((dir, name) -> name.endsWith(".xml"));
        if (this.isEmpty()) {
            System.out.println("Aucun fichier XML trouvé dans le dossier commands");
        }
    }

    public boolean isEmpty() {
        return this.xmlFiles == null || this.xmlFiles.length == 0;
    }

    public File[] getXmlFiles() {
        return this.xmlFiles;
    }

    public String getPath() {
        return this.path;
    }

}
