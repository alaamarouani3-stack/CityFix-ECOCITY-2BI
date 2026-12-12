package model.utilisateur;

import model.signalement.Signalement;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Agent des services techniques qui traite les signalements.
 */
public class AgentMunicipal extends Utilisateur {

    private final String matricule;
    private String serviceAffectation; // ex : "Voirie", "Environnement"
    private final List<Signalement> interventions = new ArrayList<>();

    public AgentMunicipal(String nom, String email, String motDePasse,
                          String matricule, String serviceAffectation) {
        super(nom, email, motDePasse);
        this.matricule = matricule;
        this.serviceAffectation = serviceAffectation;
    }

    /** Enregistre un signalement pris en charge par cet agent. */
    public void ajouterIntervention(Signalement s) {
        if (s != null && !interventions.contains(s)) {
            interventions.add(s);
        }
    }

    @Override
    public String getRole() {
        return "Agent municipal";
    }

    public String getMatricule() { return matricule; }

    public String getServiceAffectation() { return serviceAffectation; }

    public void setServiceAffectation(String service) { this.serviceAffectation = service; }

    public List<Signalement> getInterventions() {
        return Collections.unmodifiableList(interventions);
    }
}
