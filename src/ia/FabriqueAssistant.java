package ia;

import service.GestionSignalements;
import service.StatistiquesService;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Choisit l'assistant à utiliser au démarrage.
 * Si config.properties contient une clé Gemini -> AssistantGemini, sinon -> AssistantRegles.
 * (Le fichier config.properties est ignoré par Git : la clé ne part jamais sur GitHub.)
 */
public class FabriqueAssistant {

    private static final String FICHIER = "config.properties";
    private static final String MODELE_PAR_DEFAUT = "gemini-3.5-flash-lite";

    private FabriqueAssistant() { } // classe utilitaire : pas d'instance

    public static AssistantIA creer(GestionSignalements gestion, StatistiquesService stats) {
        AssistantRegles regles = new AssistantRegles(gestion, stats);
        Properties config = new Properties();
        try (FileInputStream in = new FileInputStream(FICHIER)) {
            config.load(in);
        } catch (IOException e) {
            return regles; // pas de fichier de configuration : mode hors ligne
        }
        String cle = config.getProperty("gemini.cle", "").trim();
        String modele = config.getProperty("gemini.modele", MODELE_PAR_DEFAUT).trim();
        if (cle.isEmpty()) return regles;
        return new AssistantGemini(cle, modele, regles, gestion); // polymorphisme : même interface
    }
}
