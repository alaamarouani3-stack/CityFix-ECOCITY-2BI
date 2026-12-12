package model.signalement;

import model.utilisateur.Citoyen;

public class AutreIncident extends Signalement {

    private String natureIncident;
    private int gravite; // 1 (faible) à 5 (très grave)

    public AutreIncident(String titre, String description, String localisation, Citoyen auteur,
                         String natureIncident, int gravite) {
        super(titre, description, localisation, auteur);
        setNatureIncident(natureIncident);
        setGravite(gravite);
    }

    //calcule le score de priorité selon la gravité et l'ancienneté
    @Override
    public int calculerScorePriorite() {
        return borner(gravite * 15 + bonusAnciennete());
    }

    @Override
    public String getTypeLabel() { return "Autre : " + natureIncident; }

    @Override
    public String getCategorie() { return "Autre"; }

    @Override
    public String getDetails() { return "Gravité estimée : " + gravite + "/5"; }

    public String getNatureIncident() { return natureIncident; }

    public void setNatureIncident(String nature) {
        if (nature == null || nature.isBlank())
            throw new IllegalArgumentException("Précisez la nature de l'incident.");
        this.natureIncident = nature.trim();
    }

    public int getGravite() { return gravite; }

    public void setGravite(int gravite) {
        if (gravite < 1 || gravite > 5)
            throw new IllegalArgumentException("La gravité doit être entre 1 et 5.");
        this.gravite = gravite;
    }
}
