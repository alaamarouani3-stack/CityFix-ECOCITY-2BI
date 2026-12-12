package model.signalement;

import model.utilisateur.Citoyen;

/**
 * Niveau 2 : incidents liés à l'environnement et à la salubrité.
 * Ajoute l'information "zone sensible" (près d'une école, d'un hôpital...).
 */
public abstract class SignalementEnvironnement extends Signalement {

    private boolean zoneSensible;

    public SignalementEnvironnement(String titre, String description, String localisation,
                                    Citoyen auteur, boolean zoneSensible) {
        super(titre, description, localisation, auteur);
        this.zoneSensible = zoneSensible;
    }

    /** Score de base partagé par tout l'environnement. */
    protected int scoreBaseEnvironnement() {
        return (zoneSensible ? 25 : 10) + bonusAnciennete();
    }

    @Override
    public String getCategorie() {
        return "Environnement";
    }

    public boolean isZoneSensible() { return zoneSensible; }

    public void setZoneSensible(boolean zoneSensible) { this.zoneSensible = zoneSensible; }
}
