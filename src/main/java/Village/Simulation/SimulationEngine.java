package Village.Simulation;

import Village.Building.Building;
import Village.Building.Attributes.CleanlinessLevel;
import Village.Building.Type.Reserve;
import Village.Character.Attributes.Food;
import Village.Character.Character;
import Village.SantaVillage;
import Village.Exceptions.VillageException;

import java.util.Comparator;
import java.util.Optional;

/**
 * Moteur d'exécution cadencé de la simulation du {@link SantaVillage}.
 * <p>
 * Gère la boucle de simulation périodique (démarrage, arrêt, exécution automatique
 * ou avec pilote automatique du Père Noël).
 * </p>
 */
public class SimulationEngine {
    /** Instance du village pilotée par le moteur. */
    SantaVillage village;
    /** Indique si la boucle de simulation est active. */
    volatile boolean running;
    /** Intervalle en millisecondes entre deux ticks de simulation. */
    long tickIntervalMs;
    /** Nombre maximal de tours à exécuter. */
    private int maxTicks = 50;

    /**
     * Construit un moteur par défaut (architecture sans village attaché).
     */
    public SimulationEngine() {
    }

    /**
     * Construit un moteur de simulation configuré pour un village donné.
     *
     * @param village        le village à simuler
     * @param tickIntervalMs pause en millisecondes entre deux tours (>= 0)
     * @param maxTicks       nombre maximal de tours (>= 1)
     */
    public SimulationEngine(SantaVillage village, long tickIntervalMs, int maxTicks) {
        this.village = village;
        this.tickIntervalMs = Math.max(0, tickIntervalMs);
        this.maxTicks = Math.max(1, maxTicks);
    }

    /**
     * Démarre le moteur de simulation si un village est attaché.
     */
    public void start() {
        if (village != null) {
            running = true;
        }
    }

    /**
     * Arrête le moteur de simulation.
     */
    public void stop() {
        running = false;
    }

    /**
     * Exécute la boucle principale de simulation sans intervention du joueur.
     *
     * @throws VillageException en cas d'erreur métier lors d'un tour de simulation
     */
    public void run() throws VillageException {
        if (village == null) {
            return;
        }
        int executed = 0;
        while (running && !village.isGameOver() && executed < maxTicks) {
            village.simulateTick();
            executed++;
            pauseIfNeeded();
        }
        running = false;
    }

    /**
     * Démarre et exécute la simulation jusqu'à la fin de la partie (ou {@code maxTicks})
     * sans actions du Père Noël.
     *
     * @return l'état final de la simulation
     * @throws VillageException en cas d'erreur métier lors d'un tour de simulation
     */
    public SimulationState runUntilGameOver() throws VillageException {
        if (village == null) {
            return SimulationState.RUNNING;
        }
        start();
        run();
        return village.getState();
    }

    /**
     * Exécute une partie complète avec un Père Noël automatique jouant ses 3 actions
     * à chaque tour (nettoyage, ravitaillement, apaisement des lycanthropes, boost magie, blague).
     *
     * @return l'état final de la simulation
     * @throws VillageException en cas d'erreur métier lors d'un tour de simulation
     */
    public SimulationState runAutoSantaUntilGameOver() throws VillageException {
        if (village == null) {
            return SimulationState.RUNNING;
        }
        start();
        int executed = 0;
        while (running && !village.isGameOver() && executed < maxTicks) {
            playSmartSantaTurn();
            if (village.isGameOver()) {
                break;
            }
            village.simulateTick();
            executed++;
            pauseIfNeeded();
        }
        running = false;
        return village.getState();
    }

    private void playSmartSantaTurn() {
        village.santaTellChristmasJoke();
        int safety = 0;
        while (village.canSantaAct() && !village.isGameOver() && safety < 5) {
            safety++;
            if (tryCleanDirtyBuilding(CleanlinessLevel.POOR)) {
                continue;
            }
            if (tryRestockLowReserve()) {
                continue;
            }
            if (trySootheHungryWolves()) {
                continue;
            }
            if (!tryBoostLowestMagicCharacter()) {
                break;
            }
        }
    }

    private boolean tryCleanDirtyBuilding(CleanlinessLevel targetLevel) {
        for (Building b : village.getBuildings()) {
            if (b.isOpen() && !(b instanceof Village.Building.Type.Enclosure)
                    && b.getCleanliness() == targetLevel && b.needsMaintenance()) {
                try {
                    if (village.santaMaintainBuilding(b)) {
                        return true;
                    }
                } catch (VillageException ignored) {
                }
            }
        }
        return false;
    }

    private boolean tryRestockLowReserve() {
        for (Building b : village.getBuildings()) {
            if (b instanceof Reserve res && res.getTotalFoodCount() < 15) {
                int space = res.getMaxFoodCapacity() - res.getTotalFoodCount();
                int amount = Math.min(15, space);
                if (amount > 0) {
                    try {
                        if (village.santaFeedReserve(res, Food.OATMEAL, amount)) {
                            return true;
                        }
                    } catch (VillageException ignored) {
                    }
                }
            }
        }
        return false;
    }

    private boolean trySootheHungryWolves() {
        boolean anyHungry = village.getLycanthropeColony().getAllLycanthropes().stream()
                .anyMatch(l -> l.isAlive() && l.getHunger() >= 35);
        if (anyHungry) {
            return village.santaSootheLycanthropes();
        }
        return false;
    }

    private boolean tryBoostLowestMagicCharacter() {
        Optional<Character> target = village.getCharacters().stream()
                .filter(Character::isAlive)
                .filter(c -> c.getChristmasMagic() < 100)
                .min(Comparator.comparingInt(Character::getChristmasMagic));
        return target.map(c -> village.santaBoostMagic(c, 25)).orElse(false);
    }

    private void pauseIfNeeded() {
        if (tickIntervalMs > 0 && running && !village.isGameOver()) {
            try {
                Thread.sleep(tickIntervalMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                running = false;
            }
        }
    }
}
