package Village.Character.Capacities;

/**
 * Capacité des personnages travailleurs du village (lutins, fées, lutins postaux).
 */
public interface Worker {

    /** Met le personnage au travail. */
    void work();

    /** Interrompt le travail et place généralement le personnage au repos. */
    void stopWorking();

    /**
     * Indique si le personnage est actuellement en train de travailler.
     *
     * @return {@code true} si le personnage est actuellement en train de travailler
     */
    boolean isWorking();
}
