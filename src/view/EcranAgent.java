package view;

import ia.AssistantIA;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import model.signalement.Signalement;
import model.signalement.StatutSignalement;
import model.utilisateur.AgentMunicipal;
import service.GestionSignalements;
import service.StatistiquesService;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/**
 * Écran 3 : tableau de bord de l'agent municipal.
 * Liste triée par urgence, filtres, actions de traitement et compteurs (KPI).
 * Bonus IA : bouton « Résumé IA » qui synthétise la situation.
 */
public class EcranAgent {

    private static final String TOUS = "Tous";
    // Dépendances reçues par le constructeur
    private final Navigateur navigateur;
    private final GestionSignalements gestion;
    private final StatistiquesService stats;
    private final AssistantIA assistant;
    private final AgentMunicipal agent; // utilisateur connecté

    private final TableView<Signalement> table = new TableView<>();
    private final ComboBox<String> filtreStatut = new ComboBox<>();
    private final ComboBox<String> filtreCategorie = new ComboBox<>();
    private final HBox zoneCompteurs = new HBox(12);
    private final Label message = new Label();

    public EcranAgent(Navigateur navigateur, GestionSignalements gestion,
                      StatistiquesService stats, AssistantIA assistant, AgentMunicipal agent) {
        this.navigateur = navigateur;
        this.gestion = gestion;
        this.stats = stats;
        this.assistant = assistant;
        this.agent = agent;
    }

    /** Construit l'écran complet. */
    public Parent getVue() {
        VBox centre = new VBox(10, creerFiltres(), creerTableau(), creerActions(), message);
        centre.setPadding(new Insets(15));
        // Le tableau occupe la hauteur disponible
        VBox.setVgrow(table, Priority.ALWAYS);

        BorderPane racine = new BorderPane();
        racine.setTop(new VBox(creerEntete(), zoneCompteurs));
        racine.setCenter(centre);
        rafraichir();
        return racine;
    }

    /** Bandeau du haut : nom de l'agent + déconnexion. */
    private HBox creerEntete() {
        Label info = new Label("Agent : " + agent.getNom() + "  ·  " + agent.getMatricule()
                + "  ·  " + agent.getServiceAffectation());
        info.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;");
        Button btnResume = new Button("Résumé IA");
        btnResume.setOnAction(e -> afficherResumeIA());
        Button btnDeconnexion = new Button("Déconnexion");
        btnDeconnexion.setOnAction(e -> navigateur.afficherConnexion());
        // Espace extensible : pousse les boutons vers la droite
        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);
        HBox entete = new HBox(10, info, espace, btnResume, btnDeconnexion);
        entete.setAlignment(Pos.CENTER_LEFT);
        entete.setPadding(new Insets(12));
        entete.setStyle("-fx-background-color: #1f4e79;");
        return entete;
    }

    /** Listes déroulantes de filtrage. */
    private HBox creerFiltres() {
        filtreStatut.getItems().add(TOUS);
        for (StatutSignalement st : StatutSignalement.values()) filtreStatut.getItems().add(st.getLibelle());
        filtreStatut.setValue(TOUS);
        // Chaque changement de filtre recharge le tableau
        filtreStatut.setOnAction(e -> rafraichir());

        filtreCategorie.getItems().addAll(TOUS, "Voirie", "Environnement", "Autre");
        filtreCategorie.setValue(TOUS);
        filtreCategorie.setOnAction(e -> rafraichir());

        HBox filtres = new HBox(10, new Label("Statut :"), filtreStatut,
                new Label("Catégorie :"), filtreCategorie,
                new Label("  (tri automatique : plus urgent en haut)"));
        filtres.setAlignment(Pos.CENTER_LEFT);
        return filtres;
    }

    /** Tableau de tous les signalements. */
    private TableView<Signalement> creerTableau() {
        table.getColumns().add(colonne("Score", 60, s -> String.valueOf(s.calculerScorePriorite())));
        table.getColumns().add(colonne("Urgence", 85, Signalement::getNiveauUrgence));
        table.getColumns().add(colonne("Type", 135, Signalement::getTypeLabel));
        table.getColumns().add(colonne("Titre", 160, Signalement::getTitre));
        table.getColumns().add(colonne("Lieu", 160, Signalement::getLocalisation));
        table.getColumns().add(colonne("Détails", 230, Signalement::getDetails));
        table.getColumns().add(colonne("Citoyen", 130, s -> s.getAuteur().getNom()));
        table.getColumns().add(colonne("Date", 115, Signalement::getDateFormatee));
        table.getColumns().add(colonne("Statut", 80, s -> s.getStatut().getLibelle()));
        table.setPlaceholder(new Label("Aucun signalement ne correspond aux filtres."));

        // Rouge = critique, jaune = moyenne ; les signalements fermés ne sont pas colorés

        table.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Signalement s, boolean vide) {
                super.updateItem(s, vide);
                if (vide || s == null || s.getStatut().estFerme()) setStyle("");
                else if (s.getNiveauUrgence().equals("CRITIQUE")) setStyle("-fx-background-color: #fde2e1;");
                else if (s.getNiveauUrgence().equals("MOYENNE")) setStyle("-fx-background-color: #fff4d6;");
                else setStyle("");
            }
        });
        return table;
    }

    /** Boutons d'action sur la ligne sélectionnée. */
    private HBox creerActions() {
        Button btnPrendre = new Button("Prendre en charge");
        Button btnCloturer = new Button("Clôturer (résolu)");
        Button btnRejeter = new Button("Rejeter");

        btnPrendre.setOnAction(e -> traiter(StatutSignalement.EN_COURS, null));
        btnCloturer.setOnAction(e -> traiter(StatutSignalement.RESOLU, null));
        btnRejeter.setOnAction(e -> {
            // Demande du motif avant de rejeter

            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Rejet du signalement");
            dialog.setHeaderText("Indiquez le motif du rejet :");
            Optional<String> motif = dialog.showAndWait();
            motif.ifPresent(m -> traiter(StatutSignalement.REJETE, m));
        });

        HBox actions = new HBox(10, btnPrendre, btnCloturer, btnRejeter);
        actions.setAlignment(Pos.CENTER_LEFT);
        return actions;
    }

    /** Applique une action sur le signalement sélectionné. */    private void traiter(StatutSignalement nouveau, String motif) {
        Signalement s = table.getSelectionModel().getSelectedItem();
        if (s == null) {
            afficherMessage("Sélectionnez d'abord un signalement.", true);
            return;
        }
        try {
            gestion.changerStatut(s, nouveau, agent, motif);
            afficherMessage("Signalement #" + s.getId() + " → " + s.getStatut().getLibelle(), false);
            rafraichir();
        } catch (IllegalStateException | IllegalArgumentException ex) {
            afficherMessage(ex.getMessage(), true);
        }
    }

    /** Recharge le tableau (filtres + tri) et les compteurs. */
    private void rafraichir() {
        List<Signalement> liste = gestion.listerTous();
        liste = gestion.filtrerParStatut(liste, statutChoisi());
        String cat = filtreCategorie.getValue();
        liste = gestion.filtrerParCategorie(liste, TOUS.equals(cat) ? null : cat);
        liste = gestion.trierParPriorite(liste);
        table.setItems(FXCollections.observableArrayList(liste));
        mettreAJourCompteurs();
    }

    /** Convertit le libellé choisi en valeur de l'enum (null = tous). */
    private StatutSignalement statutChoisi() {
        String choix = filtreStatut.getValue();
        for (StatutSignalement st : StatutSignalement.values()) {
            if (st.getLibelle().equals(choix)) return st;
        }
        return null;
    }

    /** Les compteurs portent sur tous les signalements, indépendamment des filtres. */    private void mettreAJourCompteurs() {
        zoneCompteurs.getChildren().setAll(
                carte("Total", String.valueOf(stats.compterTotal())),
                carte("Soumis", String.valueOf(stats.compterParStatut(StatutSignalement.SOUMIS))),
                carte("En cours", String.valueOf(stats.compterParStatut(StatutSignalement.EN_COURS))),
                carte("Résolus", String.valueOf(stats.compterParStatut(StatutSignalement.RESOLU))),
                carte("Rejetés", String.valueOf(stats.compterParStatut(StatutSignalement.REJETE))),
                carte("Taux de résolution", String.format("%.0f %%", stats.calculerTauxResolution())),
                carte("Urgences critiques", String.valueOf(stats.compterUrgencesCritiques())),
                carte("Voirie / Env. / Autre", stats.compterParCategorie().getOrDefault("Voirie", 0)
                        + " / " + stats.compterParCategorie().getOrDefault("Environnement", 0)
                        + " / " + stats.compterParCategorie().getOrDefault("Autre", 0))
        );
        zoneCompteurs.setPadding(new Insets(12, 15, 0, 15));
    }

    /** Crée une petite carte "valeur + libellé". */
    private VBox carte(String libelle, String valeur) {
        Label v = new Label(valeur);
        v.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #1f4e79;");
        Label l = new Label(libelle);
        l.setStyle("-fx-text-fill: #555;");
        VBox carte = new VBox(2, v, l);
        carte.setPadding(new Insets(8, 14, 8, 14));
        carte.setStyle("-fx-background-color: #eef3f8; -fx-background-radius: 8;");
        return carte;
    }

    /** Ouvre une fenêtre avec le résumé produit par l'assistant IA. */
    private void afficherResumeIA() {
        TextArea zone = new TextArea("Analyse en cours...");
        zone.setWrapText(true);
        zone.setEditable(false);
        zone.setPrefSize(520, 340);

        Alert fenetre = new Alert(Alert.AlertType.INFORMATION);
        fenetre.setTitle("Résumé IA");
        fenetre.setHeaderText(assistant.getNom());
        fenetre.getDialogPane().setContent(zone);
        fenetre.show();

        // Calcul dans un autre thread pour ne pas figer l'écran
        Thread t = new Thread(() -> {
            String resume = assistant.resumerPourAgent();
            Platform.runLater(() -> zone.setText(resume));
        });
        t.setDaemon(true);
        t.start();
    }

    /** Utilitaire : crée une colonne texte à partir d'une fonction. */
    private TableColumn<Signalement, String> colonne(String nom, double largeur,
                                                     Function<Signalement, String> valeur) {
        TableColumn<Signalement, String> col = new TableColumn<>(nom);
        col.setPrefWidth(largeur);
        col.setCellValueFactory(c -> new SimpleStringProperty(valeur.apply(c.getValue())));
        return col;
    }

    private void afficherMessage(String texte, boolean erreur) {
        // Rouge pour une erreur, vert pour un succès
        message.setText(texte);
        message.setStyle(erreur ? "-fx-text-fill: #c0392b;" : "-fx-text-fill: #1d6f42;");
    }
}
