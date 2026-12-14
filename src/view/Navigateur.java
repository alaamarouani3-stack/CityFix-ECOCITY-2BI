package view;

import model.utilisateur.AgentMunicipal;
import model.utilisateur.Citoyen;

//Contrat de navigation entre les écrans, implémenté par MainApp.
//Les écrans ne connaissent que cette interface (faible couplage).

public interface Navigateur {

    void afficherConnexion();

    void afficherEspaceCitoyen(Citoyen citoyen);

    void afficherEspaceAgent(AgentMunicipal agent);
}

