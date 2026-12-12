package model.signalement;

import model.utilisateur.Citoyen;

/**
 * Niveau 3 : trou dans la chaussée.
 */
public class NidDePoule extends SignalementVoirie {

    private double profondeurCm;

    public NidDePoule(String titre, String description, String localisation,
                      Citoyen auteur, boolean voiePrincipale, double profondeurCm) {
        super(titre, description, localisation, auteur, voiePrincipale);
        setProfondeurCm(profondeurCm);
    }

    /** Plus le trou est profond, plus c'est urgent (3 points par cm). */
    @Override
    public int calculerScorePriorite() {
        return borner(scoreBaseVoirie() + (int) (profondeurCm * 3));
    }

    @Override
    public String getTypeLabel() { return "Nid-de-poule"; }

    @Override
    public String getDetails() {
        return "Profondeur : " + profondeurCm + " cm" + (isVoiePrincipale() ? ", voie principale" : "");
    }

    public double getProfondeurCm() { return profondeurCm; }

    public void setProfondeurCm(double profondeurCm) {
        if (profondeurCm < 0) throw new IllegalArgumentException("Profondeur invalide.");
        this.profondeurCm = profondeurCm;
    }
}
