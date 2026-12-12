package model.signalement;

import model.utilisateur.Citoyen;

/**
 * Niveau 3 : mobilier urbain abîmé (banc, poubelle, abribus, panneau...).
 */
public class MobilierDegrade extends SignalementVoirie {

    private int nombreElements;       // nombre d'éléments abîmés
    private boolean dangerPietons;    // ex : verre brisé, métal coupant

    public MobilierDegrade(String titre, String description, String localisation, Citoyen auteur,
                           boolean voiePrincipale, int nombreElements, boolean dangerPietons) {
        super(titre, description, localisation, auteur, voiePrincipale);
        setNombreElements(nombreElements);
        this.dangerPietons = dangerPietons;
    }

    /** 6 points par élément abîmé, et +25 s'il présente un danger pour les piétons. */
    @Override
    public int calculerScorePriorite() {
        int score = scoreBaseVoirie() + nombreElements * 6;
        if (dangerPietons) score += 25;
        return borner(score);
    }

    @Override
    public String getTypeLabel() { return "Mobilier dégradé"; }

    @Override
    public String getDetails() {
        return nombreElements + " élément(s)" + (dangerPietons ? ", DANGER piétons" : "")
                + (isVoiePrincipale() ? ", voie principale" : "");
    }

    public int getNombreElements() { return nombreElements; }

    public void setNombreElements(int n) {
        if (n < 1) throw new IllegalArgumentException("Au moins 1 élément.");
        this.nombreElements = n;
    }

    public boolean isDangerPietons() { return dangerPietons; }

    public void setDangerPietons(boolean dangerPietons) { this.dangerPietons = dangerPietons; }
}
