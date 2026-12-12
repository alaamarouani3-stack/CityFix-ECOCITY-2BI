package ia;

import model.utilisateur.Citoyen;

/**
 * Contrat d'un assistant intelligent.
 * Deux implémentations : AssistantRegles (hors ligne) et AssistantGemini (vraie IA en ligne).
 * Les écrans ne connaissent que cette interface : on peut changer d'IA sans toucher aux écrans.
 */
public interface AssistantIA {

    /** Libellés des types proposés dans le formulaire citoyen (doivent rester identiques). */
    String[] TYPES = {
            "Nid-de-poule", "Éclairage en panne", "Mobilier dégradé",
            "Fuite d'eau", "Dépôt sauvage", "Arbre tombé", "Autre incident"
    };

    /** Nom affiché dans la fenêtre (ex : "Assistant hors ligne"). */
    String getNom();

    /** Répond à une question d'un citoyen (il peut parler de ses propres signalements). */
    String repondre(String question, Citoyen citoyen);

    /** Propose un type d'incident (un des TYPES) à partir d'une description libre. */
    String suggererType(String description);

    /** Produit un résumé de la situation pour l'agent municipal. */
    String resumerPourAgent();
}
