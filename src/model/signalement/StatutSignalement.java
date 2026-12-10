package model.signalement;

/**
 * Les 4 états possibles d'un signalement.
 */
public enum StatutSignalement {
    SOUMIS("Soumis"),
    EN_COURS("En cours"),
    RESOLU("Résolu"),
    REJETE("Rejeté");

    private final String libelle; // texte affiché dans l'interface

    StatutSignalement(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    /** Un signalement est "fermé" s'il est résolu ou rejeté. */
    public boolean estFerme() {
        return this == RESOLU || this == REJETE;
    }

    @Override
    public String toString() {
        return libelle;
    }
}
