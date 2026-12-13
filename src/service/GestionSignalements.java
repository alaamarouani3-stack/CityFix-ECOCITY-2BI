package service;

import model.contrat.Priorisable;
import model.contrat.Traitable;
import model.signalement.*;
import model.utilisateur.AgentMunicipal;
import model.utilisateur.Citoyen;
import model.utilisateur.Utilisateur;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Cœur applicatif : stocke les données en mémoire et applique les traitements.
 * Les écrans JavaFX passent TOUJOURS par cette classe (jamais de logique dans la vue).
 */
public class GestionSignalements {

    // Listes de types parents : elles contiennent des objets de sous-classes différentes
    private final List<Utilisateur> utilisateurs = new ArrayList<>();
    private final List<Signalement> signalements = new ArrayList<>();

    public GestionSignalements() {
        initialiserDonneesDemo();
    }

    // ===================== Utilisateurs =====================

    /** Retourne l'utilisateur si email + mot de passe corrects, sinon null. */
    public Utilisateur authentifier(String email, String motDePasse) {
        if (email == null) return null;
        for (Utilisateur u : utilisateurs) {
            if (u.getEmail().equalsIgnoreCase(email.trim()) && u.verifierMotDePasse(motDePasse)) {
                return u;
            }
        }
        return null;
    }

    public void ajouterUtilisateur(Utilisateur u) {
        utilisateurs.add(u);
    }

    public List<Utilisateur> getUtilisateurs() {
        return new ArrayList<>(utilisateurs); // copie : protège la liste interne
    }

    // ===================== Signalements =====================

    /** Enregistre un nouveau signalement et le rattache à son auteur. */
    public void creerSignalement(Signalement s) {
        if (s == null) throw new IllegalArgumentException("Signalement vide.");
        signalements.add(s);
        s.getAuteur().ajouterSignalement(s);
    }

    public List<Signalement> listerTous() {
        return new ArrayList<>(signalements);
    }

    /** Signalements créés par un citoyen donné. */
    public List<Signalement> listerParCitoyen(Citoyen c) {
        List<Signalement> resultat = new ArrayList<>();
        for (Signalement s : signalements) {
            if (s.getAuteur() == c) resultat.add(s);
        }
        return resultat;
    }

    /**
     * Trie du plus urgent au moins urgent.
     * Polymorphisme : on manipule des Priorisable, chaque objet calcule son score à sa façon.
     */
    public List<Signalement> trierParPriorite(List<Signalement> liste) {
        List<Signalement> copie = new ArrayList<>(liste);
        copie.sort(Comparator.comparingInt(Priorisable::calculerScorePriorite).reversed());
        return copie;
    }

    /** Filtre par statut (null = tous). */
    public List<Signalement> filtrerParStatut(List<Signalement> liste, StatutSignalement statut) {
        if (statut == null) return new ArrayList<>(liste);
        List<Signalement> resultat = new ArrayList<>();
        for (Signalement s : liste) {
            if (s.getStatut() == statut) resultat.add(s);
        }
        return resultat;
    }

    /** Filtre par catégorie "Voirie" / "Environnement" (null = toutes). */
    public List<Signalement> filtrerParCategorie(List<Signalement> liste, String categorie) {
        if (categorie == null) return new ArrayList<>(liste);
        List<Signalement> resultat = new ArrayList<>();
        for (Signalement s : liste) {
            if (s.getCategorie().equals(categorie)) resultat.add(s);
        }
        return resultat;
    }

    /**
     * Change le statut via l'interface Traitable.
     * Les règles (transitions autorisées) sont dans le modèle : une exception est levée si interdit.
     */
    public void changerStatut(Traitable t, StatutSignalement nouveau, AgentMunicipal agent, String motif) {
        switch (nouveau) {
            case EN_COURS -> t.demarrerTraitement(agent);
            case RESOLU -> t.cloturer();
            case REJETE -> t.rejeter(motif);
            default -> throw new IllegalArgumentException("Transition non autorisée.");
        }
    }

    // ===================== Données de démonstration =====================

    /** Remplit l'application avec quelques comptes et incidents pour tester. */
    private void initialiserDonneesDemo() {
        Citoyen amira = new Citoyen("Amira Ben Ali", "amira@cityfix.tn", "1234", "El Menzah");
        Citoyen youssef = new Citoyen("Youssef Trabelsi", "youssef@cityfix.tn", "1234", "Lafayette");
        AgentMunicipal agent = new AgentMunicipal("Karim Haddad", "agent@cityfix.tn", "admin",
                "AG-001", "Services techniques");
        ajouterUtilisateur(amira);
        ajouterUtilisateur(youssef);
        ajouterUtilisateur(agent);

        creerSignalement(new NidDePoule("Trou dangereux", "Trou profond devant la pharmacie",
                "Av. Habib Bourguiba", amira, true, 12));
        creerSignalement(new EclairagePanne("Rue dans le noir", "3 lampadaires éteints depuis une semaine",
                "Rue de Marseille", youssef, false, 3));
        creerSignalement(new FuiteEau("Fuite importante", "L'eau coule sur le trottoir",
                "Près de l'école primaire", amira, true, 15));
        creerSignalement(new DepotSauvage("Gravats abandonnés", "Tas de déchets de chantier",
                "Terrain vague, rue 12", youssef, false, 2, false));
        creerSignalement(new DepotSauvage("Bidons suspects", "Bidons d'huile usagée",
                "Parc municipal", amira, true, 0.5, true));
        creerSignalement(new NidDePoule("Petit trou", "Trou peu profond dans une impasse",
                "Impasse des Oliviers", youssef, false, 3));
        creerSignalement(new EclairagePanne("Carrefour sombre", "Le carrefour n'est plus éclairé",
                "Carrefour de la République", amira, true, 5));
        creerSignalement(new FuiteEau("Borne qui goutte", "Petite fuite sur une borne d'arrosage",
                "Jardin public", youssef, false, 2));
        creerSignalement(new MobilierDegrade("Abribus cassé", "Vitre de l'abribus brisée, éclats au sol",
                "Arrêt de bus Bab Saadoun", amira, true, 1, true));
        creerSignalement(new ArbreTombe("Arbre sur la route", "Un grand arbre est tombé après l'orage",
                "Route de la Marsa", youssef, false, 8, true));
        creerSignalement(new AutreIncident("Chiens errants", "Meute de chiens près de l'école",
                "Rue de l'école, El Menzah", amira, "Animal errant", 4));
        creerSignalement(new AutreIncident("Chien agressif", "Un chien errant aboie sur les passants",
                "Jardin public", youssef, "Animal errant", 3));

        // Quelques statuts variés pour la démo
        changerStatut(signalements.get(1), StatutSignalement.EN_COURS, agent, null);
        changerStatut(signalements.get(7), StatutSignalement.EN_COURS, agent, null);
        changerStatut(signalements.get(7), StatutSignalement.RESOLU, agent, null);
        changerStatut(signalements.get(5), StatutSignalement.REJETE, agent, "Voie privée, hors compétence municipale");
    }
}
