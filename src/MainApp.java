import ia.AssistantIA;
import ia.FabriqueAssistant;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import model.utilisateur.AgentMunicipal;
import model.utilisateur.Citoyen;
import service.GestionSignalements;
import service.StatistiquesService;
import view.EcranAgent;
import view.EcranCitoyen;
import view.EcranConnexion;
import view.Navigateur;

//Point d'entrée JavaFX : crée les services une seule fois et gère la navigation entre écrans.
 //Implémente Navigateur pour que les écrans puissent demander un changement d'écran.

public class MainApp extends Application implements Navigateur {

    private Stage stage;
    // Services partagés par tous les écrans (mêmes données en mémoire)
    private final GestionSignalements gestion = new GestionSignalements();
    private final StatistiquesService stats = new StatistiquesService(gestion);
    // Bonus IA : Gemini si une clé est configurée, sinon assistant hors ligne
    private final AssistantIA assistant = FabriqueAssistant.creer(gestion, stats);

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("CityFix - Gestion des incidents urbains");
        afficherConnexion();
        stage.show();
    }

    //Écran 1 : connexion.
    @Override
    public void afficherConnexion() {
        changerEcran(new EcranConnexion(this, gestion).getVue(), 480, 420);
    }

    //Écran 2 : espace citoyen.
    @Override
    public void afficherEspaceCitoyen(Citoyen citoyen) {
        changerEcran(new EcranCitoyen(this, gestion, assistant, citoyen).getVue(), 1100, 620);
    }

    // Écran 3 : tableau de bord agent.
    @Override
    public void afficherEspaceAgent(AgentMunicipal agent) {
        changerEcran(new EcranAgent(this, gestion, stats, assistant, agent).getVue(), 1250, 680);
    }

    // Remplace le contenu de la fenêtre.
    private void changerEcran(Parent racine, double largeur, double hauteur) {
        Scene scene = new Scene(racine, largeur, hauteur);
        stage.setScene(scene);
        stage.centerOnScreen();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
