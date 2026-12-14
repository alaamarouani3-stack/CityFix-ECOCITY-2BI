//Classe de lancement de secours.
//Si "MainApp" affiche l'erreur "JavaFX runtime components are missing",
//lancez plutôt cette classe : elle ne dépend pas de JavaFX et appelle MainApp.

public class Lanceur {
    public static void main(String[] args) {
        MainApp.main(args);
    }
}