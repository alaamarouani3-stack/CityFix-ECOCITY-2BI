package model.contrat;

/**
 * Contrat : tout objet capable de calculer sa propre priorité.
 * Utilisé par le service pour trier les signalements (polymorphisme).
 */
public interface Priorisable {

    /** Score de priorité entre 0 et 100 (chaque sous-classe a sa propre formule). */
    int calculerScorePriorite();

    /** Traduit le score en niveau lisible. Méthode par défaut commune à tous. */
    default String getNiveauUrgence() {
        int score = calculerScorePriorite();
        if (score >= 70) return "CRITIQUE";
        if (score >= 40) return "MOYENNE";
        return "FAIBLE";
    }
}
