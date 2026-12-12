package model.signalement;

import model.utilisateur.Citoyen;

/**
 * Niveau 3 : fuite d'eau sur le réseau public.
 */
public class FuiteEau extends SignalementEnvironnement {

    private double debitEstime; // en litres par minute

    public FuiteEau(String titre, String description, String localisation,
                    Citoyen auteur, boolean zoneSensible, double debitEstime) {
        super(titre, description, localisation, auteur, zoneSensible);
        setDebitEstime(debitEstime);
    }

    /** 2 points par L/min : gaspillage d'eau = enjeu écologique fort. */
    @Override
    public int calculerScorePriorite() {
        return borner(scoreBaseEnvironnement() + (int) (debitEstime * 2));
    }

    @Override
    public String getTypeLabel() { return "Fuite d'eau"; }

    @Override
    public String getDetails() {
        return "Débit : " + debitEstime + " L/min" + (isZoneSensible() ? ", zone sensible" : "");
    }

    public double getDebitEstime() { return debitEstime; }

    public void setDebitEstime(double debitEstime) {
        if (debitEstime < 0) throw new IllegalArgumentException("Débit invalide.");
        this.debitEstime = debitEstime;
    }
}
