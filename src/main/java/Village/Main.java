package Village;

/**
 * Point d'entrée principal de l'application du Village de Noël.
 * <p>
 * Ce squelette minimal sert actuellement de point de lancement pour la simulation.
 * </p>
 */
public class Main {
    /**
     * Méthode principale exécutée au démarrage du programme.
     */
    static void main() {
        IO.println(String.format("Hello and welcome!"));

        for (int i = 1; i <= 5; i++) {
            IO.println("i = " + i);
        }
    }
}
