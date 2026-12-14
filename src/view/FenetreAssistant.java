package view;

import ia.AssistantIA;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import model.utilisateur.Citoyen;

//Fenêtre de discussion entre le citoyen et l'assistant IA.
//S'ouvre à côté de l'espace citoyen sans le modifier.

public class FenetreAssistant {

    private final AssistantIA assistant;
    private final Citoyen citoyen;
    private final VBox messages = new VBox(8);       // bulles de discussion
    private final ScrollPane defilement = new ScrollPane(messages);
    private final TextField champQuestion = new TextField();

    public FenetreAssistant(AssistantIA assistant, Citoyen citoyen) {
        this.assistant = assistant;
        this.citoyen = citoyen;
    }

    // Ouvre la fenêtre.
    public void afficher() {
        Label titre = new Label(assistant.getNom());
        titre.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: white;");
        HBox entete = new HBox(titre);
        entete.setPadding(new Insets(12));
        entete.setStyle("-fx-background-color: #1d6f42;");

        messages.setPadding(new Insets(10));
        defilement.setFitToWidth(true);
        VBox.setVgrow(defilement, Priority.ALWAYS);

        // Boutons de questions rapides
        HBox rapides = new HBox(6,
                boutonRapide("Mes signalements"),
                boutonRapide("Comment est calculée la priorité ?"),
                boutonRapide("Comment déclarer ?"));
        rapides.setPadding(new Insets(0, 10, 0, 10));

        champQuestion.setPromptText("Écrivez votre question ou décrivez un problème...");
        HBox.setHgrow(champQuestion, Priority.ALWAYS);
        Button btnEnvoyer = new Button("Envoyer");
        btnEnvoyer.setDefaultButton(true);
        btnEnvoyer.setOnAction(e -> envoyer(champQuestion.getText()));
        HBox saisie = new HBox(8, champQuestion, btnEnvoyer);
        saisie.setPadding(new Insets(10));

        ajouterBulle("Bonjour " + citoyen.getNom() + " ! Je peux vous aider à choisir le bon type d'incident "
                + "ou à suivre vos signalements.", false);

        VBox racine = new VBox(entete, defilement, rapides, saisie);
        Stage fenetre = new Stage();
        fenetre.setTitle("CityFix - Assistant");
        fenetre.setScene(new Scene(racine, 440, 560));
        fenetre.show();
    }

    // Envoie la question à l'assistant sans bloquer l'interface.
    private void envoyer(String question) {
        if (question == null || question.isBlank()) return;
        ajouterBulle(question, true);
        champQuestion.clear();
        Label attente = ajouterBulle("…", false);

        // L'appel à l'IA peut prendre quelques secondes : on le fait dans un autre thread
        Thread t = new Thread(() -> {
            String reponse = assistant.repondre(question, citoyen);
            Platform.runLater(() -> attente.setText(reponse)); // retour au thread JavaFX
        });
        t.setDaemon(true);
        t.start();
    }

    private Button boutonRapide(String texte) {
        Button b = new Button(texte);
        b.setStyle("-fx-font-size: 10px;");
        b.setOnAction(e -> envoyer(texte));
        return b;
    }

    // Ajoute une bulle : à droite pour le citoyen, à gauche pour l'assistant.
    private Label ajouterBulle(String texte, boolean citoyenParle) {
        Label bulle = new Label(texte);
        bulle.setWrapText(true);
        bulle.setMaxWidth(320);
        bulle.setPadding(new Insets(8, 12, 8, 12));
        bulle.setStyle(citoyenParle
                ? "-fx-background-color: #1d6f42; -fx-text-fill: white; -fx-background-radius: 12;"
                : "-fx-background-color: #e8f3ec; -fx-text-fill: #1f3b2d; -fx-background-radius: 12;");
        HBox ligne = new HBox(bulle);
        ligne.setAlignment(citoyenParle ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        messages.getChildren().add(ligne);
        defilement.layout();
        defilement.setVvalue(1.0); // descend en bas automatiquement
        return bulle;
    }
}