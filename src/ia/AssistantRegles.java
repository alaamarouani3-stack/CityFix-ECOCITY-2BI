package ia;

import model.signalement.AutreIncident;
import model.signalement.Signalement;
import model.signalement.StatutSignalement;
import model.utilisateur.Citoyen;
import service.GestionSignalements;
import service.StatistiquesService;

import java.text.Normalizer;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Assistant "hors ligne" basé sur des mots-clés.
 * Il fonctionne toujours (sans internet) et sert de secours à l'assistant en ligne.
 * Il ne modifie jamais les données : il lit seulement via les services.
 */
public class AssistantRegles implements AssistantIA {

    private final GestionSignalements gestion;
    private final StatistiquesService stats;

    // Mots-clés (sans accents, en minuscules) associés à chaque type
    private final Map<String, String[]> motsCles = new LinkedHashMap<>();

    public AssistantRegles(GestionSignalements gestion, StatistiquesService stats) {
        this.gestion = gestion;
        this.stats = stats;
        motsCles.put("Nid-de-poule", new String[]{"trou", "nid", "chaussee", "bitume", "goudron", "crevasse", "route abimee"});
        motsCles.put("Éclairage en panne", new String[]{"lampadaire", "eclairage", "lumiere", "noir", "sombre", "ampoule", "eteint"});
        motsCles.put("Mobilier dégradé", new String[]{"banc", "abribus", "panneau", "poubelle", "barriere", "vitre", "mobilier", "balancoire", "casse"});
        motsCles.put("Fuite d'eau", new String[]{"fuite", "eau", "coule", "inond", "canalisation", "tuyau", "robinet"});
        motsCles.put("Dépôt sauvage", new String[]{"dechet", "ordure", "gravat", "sac", "decharge", "bidon", "detritus", "encombrant"});
        motsCles.put("Arbre tombé", new String[]{"arbre", "branche", "tronc", "palmier"});
    }

    @Override
    public String getNom() {
        return "Assistant CityFix (hors ligne)";
    }

    // ===================== Assistant citoyen =====================

    @Override
    public String repondre(String question, Citoyen citoyen) {
        String q = normaliser(question);

        if (q.isBlank()) return "Posez-moi une question, par exemple : « Où en est mon signalement n°3 ? »";

        // 1) Question sur un signalement précis : "n°3", "numero 3", "#3"...
        Matcher m = Pattern.compile("(?:n°|no|num|numero|#|signalement)\\s*(\\d+)").matcher(q);
        if (m.find()) return decrireSignalement(Integer.parseInt(m.group(1)), citoyen);

        if (contient(q, "bonjour", "salut", "bonsoir", "hello"))
            return "Bonjour " + citoyen.getNom() + " ! Je peux vous aider à choisir le type d'incident, "
                    + "suivre vos signalements ou comprendre la priorité. Que voulez-vous savoir ?";

        if (contient(q, "mes signalements", "liste", "suivi", "suivre", "historique"))
            return listerSignalements(citoyen);

        if (contient(q, "rejet", "refus"))
            return expliquerRejets(citoyen);

        if (contient(q, "priorit", "score", "urgen", "pourquoi") )
            return "Chaque signalement reçoit un score de 0 à 100 calculé selon son type : profondeur d'un trou, "
                    + "nombre de lampadaires, débit d'une fuite, déchets toxiques, arbre qui bloque la route... "
                    + "Une voie principale ou une zone sensible (école, hôpital) augmente le score, ainsi que "
                    + "l'ancienneté. 70 et plus = CRITIQUE, 40 à 69 = MOYENNE, sinon FAIBLE. "
                    + "Les agents traitent d'abord les plus urgents.";

        if (contient(q, "comment", "declarer", "signaler", "aide"))
            return "Pour déclarer un incident : 1) choisissez le type (ou décrivez-le et cliquez sur « Suggérer »), "
                    + "2) donnez un titre, une description et le lieu, 3) remplissez le critère demandé "
                    + "(profondeur, nombre, débit...), 4) cliquez sur « Envoyer ». Vous suivez ensuite son statut "
                    + "dans le tableau « Mes signalements ».";

        // 2) Sinon, on suppose que le citoyen décrit un problème : on propose un type
        String type = suggererType(question);
        if (!type.equals("Autre incident"))
            return "D'après votre description, je vous conseille le type « " + type + " ». "
                    + "Sélectionnez-le dans le formulaire à gauche.";
        return "Je ne reconnais pas un type précis. Vous pouvez choisir « Autre incident » : "
                + "indiquez la nature du problème et une gravité de 1 à 5. "
                + "Vous pouvez aussi me demander « mes signalements » ou « signalement n°3 ».";
    }

    @Override
    public String suggererType(String description) {
        String d = normaliser(description);
        String meilleur = "Autre incident";
        int meilleurScore = 0;
        // On compte les mots-clés trouvés pour chaque type et on garde le meilleur
        for (Map.Entry<String, String[]> e : motsCles.entrySet()) {
            int score = 0;
            for (String mot : e.getValue()) if (d.contains(mot)) score++;
            if (score > meilleurScore) {
                meilleurScore = score;
                meilleur = e.getKey();
            }
        }
        return meilleur;
    }

    // ===================== Résumé agent =====================

    @Override
    public String resumerPourAgent() {
        List<Signalement> ouverts = new ArrayList<>();
        for (Signalement s : gestion.listerTous()) if (!s.getStatut().estFerme()) ouverts.add(s);
        ouverts = gestion.trierParPriorite(ouverts);

        StringBuilder sb = new StringBuilder();
        sb.append("RÉSUMÉ DE LA SITUATION\n\n");
        sb.append("• ").append(ouverts.size()).append(" signalement(s) ouverts, dont ")
          .append(stats.compterUrgencesCritiques()).append(" critique(s).\n");
        sb.append("• Taux de résolution : ").append(String.format("%.0f %%", stats.calculerTauxResolution())).append(".\n");
        sb.append("• Répartition : ").append(stats.compterParCategorie()).append(".\n\n");

        sb.append("À TRAITER EN PRIORITÉ\n");
        for (int i = 0; i < Math.min(3, ouverts.size()); i++) {
            Signalement s = ouverts.get(i);
            sb.append(i + 1).append(". ").append(s.getTypeLabel()).append(" – ").append(s.getLocalisation())
              .append(" (score ").append(s.calculerScorePriorite()).append(", ").append(s.getNiveauUrgence()).append(")\n");
        }

        // Détection des "Autre incident" qui reviennent souvent
        Map<String, Integer> natures = new HashMap<>();
        for (Signalement s : gestion.listerTous()) {
            if (s instanceof AutreIncident a) natures.merge(a.getNatureIncident(), 1, Integer::sum);
        }
        for (Map.Entry<String, Integer> e : natures.entrySet()) {
            if (e.getValue() >= 2) {
                sb.append("\nRECOMMANDATION\n• « ").append(e.getKey()).append(" » a été signalé ")
                  .append(e.getValue()).append(" fois dans « Autre ». ")
                  .append("Créer un type dédié permettrait un calcul de priorité plus précis.\n");
            }
        }
        return sb.toString();
    }

    // ===================== Outils internes =====================

    private String decrireSignalement(int id, Citoyen citoyen) {
        for (Signalement s : gestion.listerParCitoyen(citoyen)) {
            if (s.getId() == id) {
                String txt = "Signalement n°" + id + " (" + s.getTypeLabel() + ", " + s.getLocalisation() + ") : statut "
                        + s.getStatut().getLibelle() + ", urgence " + s.getNiveauUrgence() + ".";
                if (s.getAgentResponsable() != null) txt += " Pris en charge par " + s.getAgentResponsable().getNom() + ".";
                if (s.getStatut() == StatutSignalement.SOUMIS) txt += " Il attend encore d'être pris en charge.";
                if (s.getMotifRejet() != null) txt += " Motif du rejet : " + s.getMotifRejet() + ".";
                return txt;
            }
        }
        return "Je ne trouve pas de signalement n°" + id + " parmi les vôtres.";
    }

    private String listerSignalements(Citoyen citoyen) {
        List<Signalement> liste = gestion.listerParCitoyen(citoyen);
        if (liste.isEmpty()) return "Vous n'avez encore aucun signalement.";
        StringBuilder sb = new StringBuilder("Vous avez " + liste.size() + " signalement(s) :\n");
        for (Signalement s : liste)
            sb.append("• n°").append(s.getId()).append(" ").append(s.getTypeLabel())
              .append(" – ").append(s.getStatut().getLibelle()).append("\n");
        return sb.toString();
    }

    private String expliquerRejets(Citoyen citoyen) {
        StringBuilder sb = new StringBuilder();
        for (Signalement s : gestion.listerParCitoyen(citoyen))
            if (s.getStatut() == StatutSignalement.REJETE)
                sb.append("• n°").append(s.getId()).append(" : ").append(s.getMotifRejet()).append("\n");
        if (sb.isEmpty()) return "Aucun de vos signalements n'a été rejeté.";
        return "Signalements rejetés et motifs :\n" + sb
                + "Un rejet arrive par exemple si le lieu est privé ou si l'incident est déjà signalé.";
    }

    /** Minuscules + suppression des accents, pour comparer facilement. */
    static String normaliser(String texte) {
        if (texte == null) return "";
        String t = Normalizer.normalize(texte.toLowerCase(), Normalizer.Form.NFD);
        return t.replaceAll("\\p{M}", "");
    }

    private static boolean contient(String texte, String... mots) {
        for (String m : mots) if (texte.contains(m)) return true;
        return false;
    }
}
