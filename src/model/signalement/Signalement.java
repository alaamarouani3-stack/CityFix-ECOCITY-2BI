package model.signalement;

import model.contrat.Priorisable;
import model.contrat.Traitable;
import model.utilisateur.AgentMunicipal;
import model.utilisateur.Citoyen;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Classe mère abstraite de tous les incidents (niveau 1 d'héritage).
 * Implémente les 2 interfaces : Priorisable et Traitable.
 * calculerScorePriorite() reste abstraite : chaque sous-classe la redéfinit.
 */
public abstract class Signalement implements Priorisable, Traitable {

    private static int compteur = 0;
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final int id;
    private String titre;
    private String description;
    private String localisation;
    private final LocalDateTime dateCreation;
    private StatutSignalement statut;
    private final Citoyen auteur;
    private AgentMunicipal agentResponsable; // null tant que non pris en charge
    private String motifRejet;               // rempli seulement si rejeté

    public Signalement(String titre, String description, String localisation, Citoyen auteur) {
        if (auteur == null) throw new IllegalArgumentException("Un signalement doit avoir un auteur.");
        this.id = ++compteur;
        setTitre(titre);
        this.description = description == null ? "" : description.trim();
        setLocalisation(localisation);
        this.auteur = auteur;
        this.dateCreation = LocalDateTime.now();
        this.statut = StatutSignalement.SOUMIS; // statut initial
    }

    // ----- Méthodes abstraites (redéfinies dans les sous-classes) -----

    /** Nom du type d'incident, ex : "Nid-de-poule". */
    public abstract String getTypeLabel();

    /** Grande famille : "Voirie" ou "Environnement". */
    public abstract String getCategorie();

    /** Résumé des attributs propres à la sous-classe (affiché dans les tableaux). */
    public abstract String getDetails();

    // ----- Implémentation de Traitable (règles de transition) -----

    @Override
    public void demarrerTraitement(AgentMunicipal agent) {
        if (statut != StatutSignalement.SOUMIS)
            throw new IllegalStateException("Seul un signalement SOUMIS peut être pris en charge.");
        if (agent == null)
            throw new IllegalArgumentException("Un agent est requis.");
        this.agentResponsable = agent;
        agent.ajouterIntervention(this);
        this.statut = StatutSignalement.EN_COURS;
    }

    @Override
    public void cloturer() {
        if (statut != StatutSignalement.EN_COURS)
            throw new IllegalStateException("Seul un signalement EN COURS peut être clôturé.");
        this.statut = StatutSignalement.RESOLU;
    }

    @Override
    public void rejeter(String motif) {
        if (statut.estFerme())
            throw new IllegalStateException("Ce signalement est déjà fermé.");
        if (motif == null || motif.isBlank())
            throw new IllegalArgumentException("Le motif de rejet est obligatoire.");
        this.motifRejet = motif.trim();
        this.statut = StatutSignalement.REJETE;
    }

    /** Petit bonus commun : +1 point par jour d'attente (max 10). */
    protected int bonusAnciennete() {
        long jours = java.time.Duration.between(dateCreation, LocalDateTime.now()).toDays();
        return (int) Math.min(jours, 10);
    }

    /** Garde un score entre 0 et 100. */
    protected static int borner(int score) {
        return Math.max(0, Math.min(100, score));
    }

    // ----- Getters / Setters -----

    public int getId() { return id; }

    public String getTitre() { return titre; }

    public void setTitre(String titre) {
        if (titre == null || titre.isBlank())
            throw new IllegalArgumentException("Le titre est obligatoire.");
        this.titre = titre.trim();
    }

    public String getDescription() { return description; }

    public void setDescription(String description) { this.description = description; }

    public String getLocalisation() { return localisation; }

    public void setLocalisation(String localisation) {
        if (localisation == null || localisation.isBlank())
            throw new IllegalArgumentException("La localisation est obligatoire.");
        this.localisation = localisation.trim();
    }

    public LocalDateTime getDateCreation() { return dateCreation; }

    public String getDateFormatee() { return dateCreation.format(FORMAT); }

    public StatutSignalement getStatut() { return statut; } // pas de setStatut : on passe par Traitable

    public Citoyen getAuteur() { return auteur; }

    public AgentMunicipal getAgentResponsable() { return agentResponsable; }

    public String getMotifRejet() { return motifRejet; }

    @Override
    public String toString() {
        return "#" + id + " [" + getTypeLabel() + "] " + titre + " - " + statut;
    }
}
