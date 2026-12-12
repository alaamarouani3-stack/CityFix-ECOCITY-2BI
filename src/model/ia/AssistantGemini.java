package ia;

import model.signalement.Signalement;
import model.utilisateur.Citoyen;
import service.GestionSignalements;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Arrays;

/**
 * Assistant connecté à une vraie IA (API Google Gemini).
 * En cas de problème (pas d'internet, clé invalide, quota dépassé), il utilise
 * automatiquement l'assistant hors ligne : la démo ne plante jamais.
 */
public class AssistantGemini implements AssistantIA {

    private static final String URL =
            "https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent";

    private final String cleApi;
    private final String modele;
    private final AssistantRegles secours;   // utilisé si l'IA en ligne échoue
    private final GestionSignalements gestion;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();

    public AssistantGemini(String cleApi, String modele, AssistantRegles secours, GestionSignalements gestion) {
        this.cleApi = cleApi;
        this.modele = modele;
        this.secours = secours;
        this.gestion = gestion;
    }

    @Override
    public String getNom() {
        return "Assistant CityFix (IA Gemini)";
    }

    @Override
    public String repondre(String question, Citoyen citoyen) {
        // On donne à l'IA le contexte : règles de l'application + signalements du citoyen
        String prompt = """
                Tu es l'assistant de CityFix, application municipale de signalement d'incidents urbains.
                Réponds en français, poliment, en 5 phrases maximum, sans markdown.
                Types disponibles : %s.
                Statuts : Soumis, En cours, Résolu, Rejeté. Score de priorité 0-100 :
                70+ CRITIQUE, 40-69 MOYENNE, sinon FAIBLE.
                Si l'incident ne correspond à aucun type, conseille « Autre incident » avec une gravité de 1 à 5.
                Le citoyen s'appelle %s. Ses signalements :
                %s
                Question du citoyen : %s
                """.formatted(String.join(", ", TYPES), citoyen.getNom(),
                resumerSignalements(gestion.listerParCitoyen(citoyen)), question);
        try {
            return appelerGemini(prompt);
        } catch (Exception e) {
            return "[Mode hors ligne] " + secours.repondre(question, citoyen);
        }
    }

    @Override
    public String suggererType(String description) {
        String prompt = "Classe cet incident urbain dans UN de ces types et réponds UNIQUEMENT par le libellé exact : "
                + String.join(" | ", TYPES) + ".\nIncident : " + description;
        try {
            String reponse = appelerGemini(prompt).trim();
            // On vérifie que l'IA a bien répondu un type connu, sinon on passe au secours
            for (String t : TYPES) if (reponse.contains(t)) return t;
            return secours.suggererType(description);
        } catch (Exception e) {
            return secours.suggererType(description);
        }
    }

    @Override
    public String resumerPourAgent() {
        // L'IA reçoit le résumé chiffré calculé par nos services et le reformule avec des conseils
        String donnees = secours.resumerPourAgent();
        String prompt = """
                Tu assistes un agent municipal. À partir des données ci-dessous, rédige en français
                un résumé de la situation en 8 lignes maximum, sans markdown : priorités du jour,
                risques pour les habitants, et une recommandation d'organisation.
                Données :
                %s
                """.formatted(donnees);
        try {
            return appelerGemini(prompt);
        } catch (Exception e) {
            return "[Mode hors ligne]\n" + donnees;
        }
    }

    // ===================== Appel HTTP =====================

    /** Envoie le texte à Gemini et renvoie la réponse (lève une exception en cas d'échec). */
    private String appelerGemini(String prompt) throws Exception {
        String corps = "{\"contents\":[{\"parts\":[{\"text\":\"" + echapperJson(prompt) + "\"}]}]}";
        HttpRequest requete = HttpRequest.newBuilder()
                .uri(URI.create(String.format(URL, modele)))
                .timeout(Duration.ofSeconds(20))
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", cleApi)
                .POST(HttpRequest.BodyPublishers.ofString(corps))
                .build();
        HttpResponse<String> reponse = http.send(requete, HttpResponse.BodyHandlers.ofString());
        if (reponse.statusCode() != 200)
            throw new IllegalStateException("Erreur API " + reponse.statusCode());
        return extraireTexte(reponse.body());
    }

    /** Résumé texte d'une liste de signalements (une ligne par signalement). */
    private String resumerSignalements(java.util.List<Signalement> liste) {
        if (liste.isEmpty()) return "(aucun)";
        StringBuilder sb = new StringBuilder();
        for (Signalement s : liste) {
            sb.append("- n°").append(s.getId()).append(" ").append(s.getTypeLabel()).append(", ")
              .append(s.getLocalisation()).append(", statut ").append(s.getStatut().getLibelle())
              .append(", urgence ").append(s.getNiveauUrgence());
            if (s.getMotifRejet() != null) sb.append(", motif du rejet : ").append(s.getMotifRejet());
            sb.append("\n");
        }
        return sb.toString();
    }

    /** Protège les caractères spéciaux pour les mettre dans du JSON. */
    private static String echapperJson(String s) {
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> sb.append(c);
            }
        }
        return sb.toString();
    }

    /** Récupère le premier champ "text" de la réponse JSON (lecture simple, sans librairie). */
    private static String extraireTexte(String json) {
        int i = json.indexOf("\"text\"");
        if (i < 0) throw new IllegalStateException("Réponse vide");
        i = json.indexOf('"', json.indexOf(':', i) + 1) + 1; // début de la valeur
        StringBuilder sb = new StringBuilder();
        while (i < json.length()) {
            char c = json.charAt(i);
            if (c == '"') break;                      // fin de la chaîne
            if (c == '\\') {                          // caractère échappé
                char n = json.charAt(++i);
                switch (n) {
                    case 'n' -> sb.append('\n');
                    case 't' -> sb.append('\t');
                    case 'u' -> { sb.append((char) Integer.parseInt(json.substring(i + 1, i + 5), 16)); i += 4; }
                    default -> sb.append(n);
                }
            } else {
                sb.append(c);
            }
            i++;
        }
        return sb.toString().trim();
    }

    /** Pour affichage/débogage : liste des types gérés. */
    @Override
    public String toString() {
        return getNom() + " " + Arrays.toString(TYPES);
    }
}
