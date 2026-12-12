package model.utilisateur;

import model.signalement.Signalement;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Habitant qui déclare des incidents.
 */
public class Citoyen extends Utilisateur {

    private String quartier;
    private final List<Signalement> signalementsCrees = new ArrayList<>();

    public Citoyen(String nom, String email, String motDePasse, String quartier) {
        super(nom, email, motDePasse); // réutilise le constructeur parent
        this.quartier = quartier;
    }

    /** Ajoute un signalement à l'historique du citoyen. */
    public void ajouterSignalement(Signalement s) {
        if (s != null && !signalementsCrees.contains(s)) {
            signalementsCrees.add(s);
        }
    }

    @Override
    public String getRole() {
        return "Citoyen";
    }

    public String getQuartier() { return quartier; }

    public void setQuartier(String quartier) { this.quartier = quartier; }

    /** Liste en lecture seule : on ne peut pas la modifier de l'extérieur. */
    public List<Signalement> getSignalementsCrees() {
        return Collections.unmodifiableList(signalementsCrees);
    }
}
