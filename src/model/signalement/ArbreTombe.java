package model.signalement;

import model.utilisateur.Citoyen;

/**
 * Niveau 3 : arbre tombé ou menaçant de tomber.
 */
public class ArbreTombe extends SignalementEnvironnement {

    private double hauteurEstimeeM;     // hauteur de l'arbre en mètres
    private boolean bloqueCirculation;  // l'arbre gêne la route ou le trottoir

    public ArbreTombe(String titre, String description, String localisation, Citoyen auteur,
                      boolean zoneSensible, double hauteurEstimeeM, boolean bloqueCirculation) {
        super(titre, description, localisation, auteur, zoneSensible);
        setHauteurEstimeeM(hauteurEstimeeM);
        this.bloqueCirculation = bloqueCirculation;
    }

    /** 5 points par mètre de hauteur, et +35 si la circulation est bloquée. */
    @Override
    public int calculerScorePriorite() {
        int score = scoreBaseEnvironnement() + (int) (hauteurEstimeeM * 5);
        if (bloqueCirculation) score += 35;
        return borner(score);
    }

    @Override
    public String getTypeLabel() { return "Arbre tombé"; }

    @Override
    public String getDetails() {
        return "Hauteur : " + hauteurEstimeeM + " m" + (bloqueCirculation ? ", BLOQUE la circulation" : "")
                + (isZoneSensible() ? ", zone sensible" : "");
    }

    public double getHauteurEstimeeM() { return hauteurEstimeeM; }

    public void setHauteurEstimeeM(double h) {
        if (h < 0) throw new IllegalArgumentException("Hauteur invalide.");
        this.hauteurEstimeeM = h;
    }

    public boolean isBloqueCirculation() { return bloqueCirculation; }

    public void setBloqueCirculation(boolean b) { this.bloqueCirculation = b; }
}
