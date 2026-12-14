package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import model.utilisateur.AgentMunicipal;
import model.utilisateur.Citoyen;
import model.utilisateur.Utilisateur;
import service.GestionSignalements;

//Écran 1 : formulaire de connexion (email + mot de passe).
//Redirige vers l'espace citoyen ou agent selon le type réel de l'utilisateur.

public class EcranConnexion {

    private final Navigateur navigateur;        // pour changer d'écran
    private final GestionSignalements gestion;

    public EcranConnexion(Navigateur navigateur, GestionSignalements gestion) {
        this.navigateur = navigateur;
        this.gestion = gestion;
    }

    // Construit et retourne l'interface de l'écran.
    public Parent getVue() {
        Label titre = new Label("CityFix");
        titre.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #1d6f42;");
        Label sousTitre = new Label("Signalez, suivez, réparez votre ville");

        TextField champEmail = new TextField();
        champEmail.setPromptText("Email");
        PasswordField champMdp = new PasswordField();
        champMdp.setPromptText("Mot de passe");

        Label message = new Label();
        message.setStyle("-fx-text-fill: #c0392b;");

        Button btnConnexion = new Button("Se connecter");
        btnConnexion.setDefaultButton(true); // touche Entrée
        btnConnexion.setMaxWidth(Double.MAX_VALUE);
        btnConnexion.setStyle("-fx-background-color: #1d6f42; -fx-text-fill: white; -fx-font-weight: bold;");

        // Action : on délègue l'authentification au service
        btnConnexion.setOnAction(e -> {
            Utilisateur u = gestion.authentifier(champEmail.getText(), champMdp.getText());
            if (u == null) {
                message.setText("Email ou mot de passe incorrect.");
            } else if (u instanceof Citoyen c) {
                navigateur.afficherEspaceCitoyen(c);
            } else if (u instanceof AgentMunicipal a) {
                navigateur.afficherEspaceAgent(a);
            }
        });

        Label aide = new Label("Comptes de test :\ncitoyen → amira@cityfix.tn / 1234\nagent → agent@cityfix.tn / admin");
        aide.setStyle("-fx-text-fill: #777; -fx-font-size: 11px;");

        VBox formulaire = new VBox(12, titre, sousTitre, champEmail, champMdp, btnConnexion, message, aide);
        formulaire.setAlignment(Pos.CENTER);
        formulaire.setPadding(new Insets(40));
        formulaire.setMaxWidth(360);

        VBox racine = new VBox(formulaire); // centre le formulaire dans la fenêtre
        racine.setAlignment(Pos.CENTER);
        return racine;
    }
}
