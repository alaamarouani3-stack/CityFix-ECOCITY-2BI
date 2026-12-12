package model.signalement;

import model.utilisateur.Citoyen;

/**
 * Niveau 2 : incidents liés à la route et à l'espace public.
 * Ajoute l'information "voie principale" (plus de trafic = plus urgent).
 */
public abstract class SignalementVoirie extends Signalement {

    private boolean voiePrincipale;

    public SignalementVoirie(String titre, String description, String localisation,
                             Citoyen auteur, boolean voiePrincipale) {
        super(titre, description, localisation, auteur);
        this.voiePrincipale = voiePrincipale;
    }

    /** Score de base partagé par toute la voirie. */
    protected int scoreBaseVoirie() {
        return (voiePrincipale ? 30 : 10) + bonusAnciennete();
    }

    @Override
    public String getCategorie() {
        return "Voirie";
    }

    public boolean isVoiePrincipale() { return voiePrincipale; }

    public void setVoiePrincipale(boolean voiePrincipale) { this.voiePrincipale = voiePrincipale; }
}
