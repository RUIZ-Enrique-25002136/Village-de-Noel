package Village;

/**
 * Moteur d'exécution cadencé de la simulation du {@link SantaVillage}.
 * <p>
 * Prévu pour gérer la boucle de simulation périodique (démarrage, arrêt et exécution).
 * Actuellement défini comme squelette d'architecture.
 * </p>
 */
public class SimulationEngine {
    /** Instance du village pilotée par le moteur. */
    SantaVillage village;
    /** Indique si la boucle de simulation est active. */
    volatile boolean running;
    /** Intervalle en millisecondes entre deux ticks de simulation. */
    long tickIntervalMs;


    /**
     * Démarre le moteur de simulation.
     */
    public void start(){}

    /**
     * Arrête le moteur de simulation.
     */
    public void stop(){}

    /**
     * Exécute la boucle principale de simulation.
     */
    public void run(){}

}
