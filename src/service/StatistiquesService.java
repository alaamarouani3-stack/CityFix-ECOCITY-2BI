package service;

import model.signalement.Signalement;
import model.signalement.StatutSignalement;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Calcule les indicateurs (KPI) affichés dans le tableau de bord de l'agent.
 */
public class StatistiquesService {

    private final GestionSignalements gestion; // source des données

    public StatistiquesService(GestionSignalements gestion) {
        this.gestion = gestion;
    }

    /** Nombre total de signalements. */
    public int compterTotal() {
        return gestion.listerTous().size();
    }

    /** Nombre de signalements ayant un statut donné. */
    public int compterParStatut(StatutSignalement statut) {
        return gestion.filtrerParStatut(gestion.listerTous(), statut).size();
    }

    /** Pourcentage de signalements résolus (0 si aucun). */
    public double calculerTauxResolution() {
        int total = compterTotal();
        if (total == 0) return 0;
        return compterParStatut(StatutSignalement.RESOLU) * 100.0 / total;
    }

    /** Nombre de signalements par catégorie (Voirie / Environnement). */
    public Map<String, Integer> compterParCategorie() {
        Map<String, Integer> resultat = new LinkedHashMap<>();
        for (Signalement s : gestion.listerTous()) {
            resultat.merge(s.getCategorie(), 1, Integer::sum);
        }
        return resultat;
    }

    /** Nombre d'urgences CRITIQUES (score >= 70) encore ouvertes. */
    public int compterUrgencesCritiques() {
        int nb = 0;
        for (Signalement s : gestion.listerTous()) {
            if (!s.getStatut().estFerme() && s.getNiveauUrgence().equals("CRITIQUE")) nb++;
        }
        return nb;
    }

    /** Moyenne des scores de priorité des signalements encore ouverts. */
    public double calculerScoreMoyenOuverts() {
        List<Signalement> tous = gestion.listerTous();
        int somme = 0, nb = 0;
        for (Signalement s : tous) {
            if (!s.getStatut().estFerme()) {
                somme += s.calculerScorePriorite(); // appel polymorphe
                nb++;
            }
        }
        return nb == 0 ? 0 : (double) somme / nb;
    }
}
