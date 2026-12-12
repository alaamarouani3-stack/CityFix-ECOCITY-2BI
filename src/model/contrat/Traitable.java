package model.contrat;

import model.utilisateur.AgentMunicipal;

/**
 * Contrat : cycle de vie d'un élément traité par un agent municipal.
 * SOUMIS -> EN_COURS -> RESOLU, ou SOUMIS/EN_COURS -> REJETE.
 */
public interface Traitable {

    /** L'agent prend en charge l'élément (passage à EN_COURS). */
    void demarrerTraitement(AgentMunicipal agent);

    /** Clôture l'élément une fois réparé (passage à RESOLU). */
    void cloturer();

    /** Rejette l'élément avec un motif obligatoire (passage à REJETE). */
    void rejeter(String motif);
}
