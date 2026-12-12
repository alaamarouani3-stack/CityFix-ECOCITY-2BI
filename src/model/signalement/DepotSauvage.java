package model.signalement;

import model.utilisateur.Citoyen;

/**
 * Niveau 3 : déchets abandonnés sur la voie publique.
 */
public class DepotSauvage extends SignalementEnvironnement {

    private double volumeM3;
    private boolean dechetsToxiques;

    public DepotSauvage(String titre, String description, String localisation,
                        Citoyen auteur, boolean zoneSensible, double volumeM3, boolean dechetsToxiques) {
        super(titre, description, localisation, auteur, zoneSensible);
        setVolumeM3(volumeM3);
        this.dechetsToxiques = dechetsToxiques;
    }

    /** 10 points par m3, et +40 si les déchets sont toxiques. */
    @Override
    public int calculerScorePriorite() {
        int score = scoreBaseEnvironnement() + (int) (volumeM3 * 10);
        if (dechetsToxiques) score += 40;
        return borner(score);
    }

    @Override
    public String getTypeLabel() { return "Dépôt sauvage"; }

    @Override
    public String getDetails() {
        return "Volume : " + volumeM3 + " m3" + (dechetsToxiques ? ", TOXIQUE" : "")
                + (isZoneSensible() ? ", zone sensible" : "");
    }

    public double getVolumeM3() { return volumeM3; }

    public void setVolumeM3(double volumeM3) {
        if (volumeM3 < 0) throw new IllegalArgumentException("Volume invalide.");
        this.volumeM3 = volumeM3;
    }

    public boolean isDechetsToxiques() { return dechetsToxiques; }

    public void setDechetsToxiques(boolean dechetsToxiques) { this.dechetsToxiques = dechetsToxiques; }
}
