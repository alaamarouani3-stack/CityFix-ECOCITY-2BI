package model.signalement;

import model.utilisateur.Citoyen;

/**
 * Niveau 3 : lampadaire(s) en panne.
 */
public class EclairagePanne extends SignalementVoirie {

    private int nombreLampadaires;

    public EclairagePanne(String titre, String description, String localisation,
                          Citoyen auteur, boolean voiePrincipale, int nombreLampadaires) {
        super(titre, description, localisation, auteur, voiePrincipale);
        setNombreLampadaires(nombreLampadaires);
    }

    /** 8 points par lampadaire éteint (zone sombre = risque d'insécurité). */
    @Override
    public int calculerScorePriorite() {
        return borner(scoreBaseVoirie() + nombreLampadaires * 8);
    }

    @Override
    public String getTypeLabel() { return "Éclairage en panne"; }

    @Override
    public String getDetails() {
        return nombreLampadaires + " lampadaire(s)" + (isVoiePrincipale() ? ", voie principale" : "");
    }

    public int getNombreLampadaires() { return nombreLampadaires; }

    public void setNombreLampadaires(int n) {
        if (n < 1) throw new IllegalArgumentException("Au moins 1 lampadaire.");
        this.nombreLampadaires = n;
    }
}
