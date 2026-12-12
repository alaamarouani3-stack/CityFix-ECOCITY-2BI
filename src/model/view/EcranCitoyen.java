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
import model.signalement.*;
import model.utilisateur.Citoyen;
import service.GestionSignalements;

import java.util.function.Function;

/**
 * Écran 2 : espace citoyen.
 * À gauche : formulaire dynamique de déclaration. À droite : tableau de suivi.
 * Bonus IA : bouton « Assistant IA » et suggestion automatique du type.
 */
public class EcranCitoyen {

    // Types proposés dans la liste déroulante (mêmes libellés que AssistantIA.TYPES)
    private static final String NID = "Nid-de-poule";
    private static final String ECLAIRAGE = "Éclairage en panne";
    private static final String MOBILIER = "Mobilier dégradé";
    private static final String FUITE = "Fuite d'eau";
    private static final String DEPOT = "Dépôt sauvage";
    private static final String ARBRE = "Arbre tombé";
    private static final String AUTRE = "Autre incident";

    private final Navigateur navigateur;
    private final GestionSignalements gestion;
    private final AssistantIA assistant;
    private final Citoyen citoyen; // utilisateur connecté

    private final TableView<Signalement> table = new TableView<>();

    // Champs du formulaire
    private final ComboBox<String> choixType = new ComboBox<>();
    private final TextField champTitre = new TextField();
    private final TextArea champDescription = new TextArea();
    private final TextField champLocalisation = new TextField();
    private final Label labelNature = new Label("Nature de l'incident");
    private final TextField champNature = new TextField();     // seulement pour « Autre »
    private final Label labelValeur = new Label();              // change selon le type
    private final TextField champValeur = new TextField();
    private final CheckBox caseOption = new CheckBox();         // voie principale / zone sensible
    private final CheckBox caseSupplementaire = new CheckBox(); // toxique / danger / bloque la route
    private final Label message = new Label();

    public EcranCitoyen(Navigateur navigateur, GestionSignalements gestion, AssistantIA assistant, Citoyen citoyen) {
        this.navigateur = navigateur;
        this.gestion = gestion;
        this.assistant = assistant;
        this.citoyen = citoyen;
    }

    /** Construit l'écran complet. */
    public Parent getVue() {
        BorderPane racine = new BorderPane();
        racine.setTop(creerEntete());
        ScrollPane defilement = new ScrollPane(creerFormulaire()); // formulaire défilant si fenêtre petite
        defilement.setFitToWidth(true);
        defilement.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        racine.setLeft(defilement);
        racine.setCenter(creerTableau());
        rafraichirTableau();
        return racine;
    }

    /** Bandeau du haut : bienvenue, assistant IA, déconnexion. */
    private HBox creerEntete() {
        Label bienvenue = new Label("Bonjour " + citoyen.getNom() + "  ·  Quartier : " + citoyen.getQuartier());
        bienvenue.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;");
        Button btnAssistant = new Button("Assistant IA");
        btnAssistant.setOnAction(e -> new FenetreAssistant(assistant, citoyen).afficher());
        Button btnDeconnexion = new Button("Déconnexion");
        btnDeconnexion.setOnAction(e -> navigateur.afficherConnexion());

        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);
        HBox entete = new HBox(10, bienvenue, espace, btnAssistant, btnDeconnexion);
        entete.setAlignment(Pos.CENTER_LEFT);
        entete.setPadding(new Insets(12));
        entete.setStyle("-fx-background-color: #1d6f42;");
        return entete;
    }

    /** Formulaire de déclaration (les champs s'adaptent au type choisi). */
    private VBox creerFormulaire() {
        Label titre = new Label("Nouveau signalement");
        titre.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

        choixType.setItems(FXCollections.observableArrayList(NID, ECLAIRAGE, MOBILIER, FUITE, DEPOT, ARBRE, AUTRE));
        choixType.setMaxWidth(Double.MAX_VALUE);
        choixType.setOnAction(e -> adapterFormulaire()); // formulaire dynamique
        choixType.getSelectionModel().selectFirst();
        adapterFormulaire();

        champTitre.setPromptText("Titre court");
        champDescription.setPromptText("Décrivez le problème avec vos mots");
        champDescription.setPrefRowCount(3);
        champDescription.setWrapText(true);
        champLocalisation.setPromptText("Adresse / lieu");
        champNature.setPromptText("ex : Animal errant, Tag sur un mur...");

        // Bonus IA : l'assistant lit la description et choisit le type
        Button btnSuggerer = new Button("Suggérer le type à partir de la description (IA)");
        btnSuggerer.setMaxWidth(Double.MAX_VALUE);
        btnSuggerer.setOnAction(e -> suggererType());

        Button btnEnvoyer = new Button("Envoyer le signalement");
        btnEnvoyer.setMaxWidth(Double.MAX_VALUE);
        btnEnvoyer.setStyle("-fx-background-color: #1d6f42; -fx-text-fill: white; -fx-font-weight: bold;");
        btnEnvoyer.setOnAction(e -> envoyer());

        message.setWrapText(true);

        VBox form = new VBox(7, titre, new Label("Description"), champDescription, btnSuggerer,
                new Label("Type"), choixType, labelNature, champNature, new Label("Titre"), champTitre,
                new Label("Localisation"), champLocalisation,
                labelValeur, champValeur, caseOption, caseSupplementaire, btnEnvoyer, message);
        form.setPadding(new Insets(15));
        form.setPrefWidth(330);
        form.setStyle("-fx-background-color: #f4f7f5;");
        return form;
    }

    /** Change les libellés et champs visibles selon le type sélectionné. */
    private void adapterFormulaire() {
        String type = choixType.getValue();
        boolean estVoirie = NID.equals(type) || ECLAIRAGE.equals(type) || MOBILIER.equals(type);
        boolean estAutre = AUTRE.equals(type);

        caseOption.setText(estVoirie ? "Voie principale (fort trafic)" : "Zone sensible (école, hôpital...)");
        afficher(caseOption, !estAutre);
        afficher(labelNature, estAutre);
        afficher(champNature, estAutre);

        // Case supplémentaire : seulement pour 3 types
        if (DEPOT.equals(type)) caseSupplementaire.setText("Déchets toxiques");
        else if (MOBILIER.equals(type)) caseSupplementaire.setText("Danger pour les piétons");
        else if (ARBRE.equals(type)) caseSupplementaire.setText("Bloque la circulation");
        afficher(caseSupplementaire, DEPOT.equals(type) || MOBILIER.equals(type) || ARBRE.equals(type));

        if (NID.equals(type)) labelValeur.setText("Profondeur (cm)");
        else if (ECLAIRAGE.equals(type)) labelValeur.setText("Nombre de lampadaires");
        else if (MOBILIER.equals(type)) labelValeur.setText("Nombre d'éléments abîmés");
        else if (FUITE.equals(type)) labelValeur.setText("Débit estimé (L/min)");
        else if (DEPOT.equals(type)) labelValeur.setText("Volume estimé (m3)");
        else if (ARBRE.equals(type)) labelValeur.setText("Hauteur estimée de l'arbre (m)");
        else labelValeur.setText("Gravité estimée (1 à 5)");
    }

    /** Montre ou cache un élément (sans laisser d'espace vide). */
    private static void afficher(javafx.scene.Node n, boolean visible) {
        n.setVisible(visible);
        n.setManaged(visible);
    }

    /** Demande à l'assistant IA le type correspondant à la description. */
    private void suggererType() {
        String description = champDescription.getText();
        if (description == null || description.isBlank()) {
            afficherMessage("Écrivez d'abord une description.", true);
            return;
        }
        afficherMessage("Analyse en cours...", false);
        Thread t = new Thread(() -> {                 // l'IA peut être lente : autre thread
            String type = assistant.suggererType(description);
            Platform.runLater(() -> {
                choixType.setValue(type);
                adapterFormulaire();
                afficherMessage("Type suggéré : " + type + " (vous pouvez le changer).", false);
            });
        });
        t.setDaemon(true);
        t.start();
    }

    /** Crée l'objet de la bonne sous-classe puis le confie au service. */
    private void envoyer() {
        try {
            String t = champTitre.getText();
            String d = champDescription.getText();
            String l = champLocalisation.getText();
            double valeur = Double.parseDouble(champValeur.getText().trim().replace(',', '.'));
            boolean option = caseOption.isSelected();
            boolean supp = caseSupplementaire.isSelected();

            // Polymorphisme : on crée la bonne sous-classe, le reste du programme la traite comme un Signalement
            Signalement s = switch (choixType.getValue()) {
                case NID -> new NidDePoule(t, d, l, citoyen, option, valeur);
                case ECLAIRAGE -> new EclairagePanne(t, d, l, citoyen, option, (int) valeur);
                case MOBILIER -> new MobilierDegrade(t, d, l, citoyen, option, (int) valeur, supp);
                case FUITE -> new FuiteEau(t, d, l, citoyen, option, valeur);
                case DEPOT -> new DepotSauvage(t, d, l, citoyen, option, valeur, supp);
                case ARBRE -> new ArbreTombe(t, d, l, citoyen, option, valeur, supp);
                default -> new AutreIncident(t, d, l, citoyen, champNature.getText(), (int) valeur);
            };
            gestion.creerSignalement(s);

            afficherMessage("Signalement envoyé ! Urgence : " + s.getNiveauUrgence(), false);
            viderFormulaire();
            rafraichirTableau();
        } catch (NumberFormatException ex) {
            afficherMessage("Veuillez saisir un nombre valide pour : " + labelValeur.getText(), true);
        } catch (IllegalArgumentException ex) {
            afficherMessage(ex.getMessage(), true); // erreurs de validation du modèle
        }
    }

    /** Tableau des signalements du citoyen connecté. */
    private VBox creerTableau() {
        Label titre = new Label("Mes signalements");
        titre.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

        table.getColumns().add(colonne("N°", 50, s -> String.valueOf(s.getId())));
        table.getColumns().add(colonne("Type", 140, Signalement::getTypeLabel));
        table.getColumns().add(colonne("Titre", 170, Signalement::getTitre));
        table.getColumns().add(colonne("Lieu", 170, Signalement::getLocalisation));
        table.getColumns().add(colonne("Date", 120, Signalement::getDateFormatee));
        table.getColumns().add(colonne("Urgence", 90, Signalement::getNiveauUrgence));
        table.getColumns().add(colonne("Statut", 90, s -> s.getStatut().getLibelle()));
        table.setPlaceholder(new Label("Aucun signalement pour l'instant."));

        // Détail de la ligne sélectionnée (motif de rejet, agent...)
        Label detail = new Label();
        detail.setWrapText(true);
        table.getSelectionModel().selectedItemProperty().addListener((obs, ancien, s) -> {
            if (s == null) { detail.setText(""); return; }
            String txt = s.getDetails();
            if (s.getAgentResponsable() != null) txt += "\nPris en charge par : " + s.getAgentResponsable().getNom();
            if (s.getMotifRejet() != null) txt += "\nMotif du rejet : " + s.getMotifRejet();
            detail.setText(txt);
        });

        VBox.setVgrow(table, Priority.ALWAYS);
        VBox zone = new VBox(10, titre, table, detail);
        zone.setPadding(new Insets(15));
        return zone;
    }

    /** Petit utilitaire : crée une colonne texte à partir d'une fonction. */
    private TableColumn<Signalement, String> colonne(String nom, double largeur,
                                                     Function<Signalement, String> valeur) {
        TableColumn<Signalement, String> col = new TableColumn<>(nom);
        col.setPrefWidth(largeur);
        col.setCellValueFactory(c -> new SimpleStringProperty(valeur.apply(c.getValue())));
        return col;
    }

    private void rafraichirTableau() {
        table.setItems(FXCollections.observableArrayList(gestion.listerParCitoyen(citoyen)));
    }

    private void viderFormulaire() {
        champTitre.clear();
        champDescription.clear();
        champLocalisation.clear();
        champValeur.clear();
        champNature.clear();
        caseOption.setSelected(false);
        caseSupplementaire.setSelected(false);
    }

    private void afficherMessage(String texte, boolean erreur) {
        message.setText(texte);
        message.setStyle(erreur ? "-fx-text-fill: #c0392b;" : "-fx-text-fill: #1d6f42;");
    }
}
