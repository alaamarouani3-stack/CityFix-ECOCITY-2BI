package model.utilisateur;

/**
 * Classe mère abstraite de tous les acteurs (niveau 1 d'héritage).
 * Regroupe ce qui est commun : identité et authentification.
 */
public abstract class Utilisateur {

    private static int compteur = 0; // sert à générer des id uniques

    // Encapsulation : attributs privés, accès contrôlé par les méthodes
    private final int id;
    private String nom;
    private String email;
    private String motDePasse;

    public Utilisateur(String nom, String email, String motDePasse) {
        this.id = ++compteur;
        setNom(nom);
        setEmail(email);
        this.motDePasse = motDePasse;
    }

    /** Vérifie le mot de passe sans jamais l'exposer (pas de getter). */
    public boolean verifierMotDePasse(String saisie) {
        return motDePasse != null && motDePasse.equals(saisie);
    }

    /** Chaque sous-classe donne son rôle (redéfinie = polymorphisme). */
    public abstract String getRole();

    // ----- Getters / Setters avec contrôle -----

    public int getId() { return id; }

    public String getNom() { return nom; }

    public void setNom(String nom) {
        if (nom == null || nom.isBlank())
            throw new IllegalArgumentException("Le nom est obligatoire.");
        this.nom = nom.trim();
    }

    public String getEmail() { return email; }

    public void setEmail(String email) {
        if (email == null || !email.contains("@"))
            throw new IllegalArgumentException("Email invalide.");
        this.email = email.trim().toLowerCase();
    }

    @Override
    public String toString() {
        return nom + " (" + getRole() + ")";
    }
}
