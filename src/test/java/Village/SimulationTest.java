package Village;

import Village.Building.Attributes.CleanlinessLevel;
import Village.Building.Type.ClockTower;
import Village.Building.Type.Reserve;
import Village.Building.Type.Workshop;
import Village.Character.Attributes.Food;
import Village.Character.Attributes.Gender;
import Village.Character.Types.SantaClausSingleton;
import Village.Character.Types.ChristmasElf;
import Village.Character.Types.Lycanthrope;
import Village.LycanthropeRessources.Pack;
import Village.Simulation.SimulationEngine;
import Village.Simulation.SimulationState;
import Village.View.ConsoleView;
import Village.Exceptions.VillageException;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests d'intégration et d'équilibre pour la simulation du {@link SantaVillage},
 * incluant les instances privées du Père Noël et de la {@link ClockTower},
 * la colonie de lycanthropes, les seuils victoire/défaite et la vue console.
 */
public class SimulationTest {

    @Test
    void villageHasPrivateSantaAndClockTower() throws NoSuchFieldException, IllegalAccessException, VillageException {
        SantaVillage village = SantaVillage.createDefaultVillage();

        Field santaField = SantaVillage.class.getDeclaredField("santa");
        assertTrue(Modifier.isPrivate(santaField.getModifiers()), "santa doit être privé");
        assertEquals(SantaClausSingleton.class, santaField.getType());
        santaField.setAccessible(true);
        assertSame(SantaClausSingleton.getInstance(), santaField.get(village));

        Field clockField = SantaVillage.class.getDeclaredField("clockTower");
        assertTrue(Modifier.isPrivate(clockField.getModifiers()), "clockTower doit être privé");
        assertEquals(ClockTower.class, clockField.getType());
        clockField.setAccessible(true);
        ClockTower ct = (ClockTower) clockField.get(village);
        assertSame(ClockTower.getInstance(), ct);

        assertTrue(village.getBuildings().contains(ct));
        assertEquals(village.getTotalMagic(), ct.getTotalMagic());

        String initialTime = village.getVillageTime();
        village.simulateTick();
        assertNotEquals(initialTime, village.getVillageTime());
        assertNotNull(village.getClockTowerSummary());
    }

    @Test
    void victoryLaunchesSantaSleighWhenMagicReachesThreshold() {
        SantaVillage village = new SantaVillage(100, 20);
        ChristmasElf elf = new ChristmasElf("Winner", Gender.MALE, 100, 10, 10, 80);
        village.addCharacter(elf);

        assertEquals(SimulationState.RUNNING, village.getState());
        assertFalse(village.isSleighLaunched());

        assertTrue(village.santaBoostMagic(elf, 25));
        assertEquals(SimulationState.VICTORY, village.getState());
        assertTrue(village.isGameOver());
        assertTrue(village.isSleighLaunched());
    }

    @Test
    void defeatTriggersWhenMagicFallsTooLowOrEveryoneDies() {
        SantaVillage lowMagicVillage = new SantaVillage(300, 50);
        ChristmasElf sadElf = new ChristmasElf("Sad", Gender.FEMALE, 100, 10, 10, 40);
        lowMagicVillage.addCharacter(sadElf);

        assertEquals(SimulationState.DEFEAT, lowMagicVillage.evaluateGameState());
        assertTrue(lowMagicVillage.isGameOver());
        assertFalse(lowMagicVillage.isSleighLaunched());

        SantaVillage emptyVillage = new SantaVillage(300, 0);
        assertEquals(SimulationState.DEFEAT, emptyVillage.evaluateGameState());
        assertFalse(emptyVillage.isSleighLaunched());
    }

    @Test
    void santaActionsRespectQuotaAndSmartMaintainWorksWithOccupants() throws VillageException {
        SantaVillage village = new SantaVillage(500, 50);
        village.resetSantaActions();

        Workshop workshop = new Workshop("Atelier", 100.0, 4, CleanlinessLevel.POOR, true);
        ChristmasElf elf = new ChristmasElf("Biscuit", Gender.MALE, 100, 10, 10, 50);
        ChristmasElf elf2 = new ChristmasElf("Paillette", Gender.FEMALE, 100, 10, 10, 50);
        Reserve reserve = new Reserve("Réserve", 50.0, 50);
        workshop.admit(elf);
        village.addBuilding(workshop);
        village.addBuilding(reserve);
        village.addCharacter(elf);
        village.addCharacter(elf2);

        assertEquals(3, village.getSantaActionsLeft());
        assertNotNull(village.santaInspect(workshop));
        assertEquals(3, village.getSantaActionsLeft()); // inspect est gratuit

        // Nettoie un bâtiment occupé en évacuant puis réadmettant l'occupant
        assertTrue(village.santaMaintainBuilding(workshop));
        assertEquals(CleanlinessLevel.GOOD, workshop.getCleanliness());
        assertEquals(1, workshop.getOccupantsCount());
        assertSame(workshop, elf.getOccupes());
        assertEquals(2, village.getSantaActionsLeft());

        // Ravitaillement
        assertTrue(village.santaFeedReserve(reserve, Food.COOKIE, 10));
        assertEquals(10, reserve.getFoodQuantity(Food.COOKIE));
        assertEquals(1, village.getSantaActionsLeft());

        // Transfert
        assertTrue(village.santaTransferCharacter(elf2, workshop));
        assertSame(workshop, elf2.getOccupes());
        assertEquals(0, village.getSantaActionsLeft());

        // Quota épuisé -> actions refusées
        assertFalse(village.canSantaAct());
        assertFalse(village.santaBoostMagic(elf, 20));

        // Blague gratuite 1x/tour
        String joke1 = village.santaTellChristmasJoke();
        assertNotNull(joke1);
        assertFalse(joke1.isBlank());
        String joke2 = village.santaTellChristmasJoke();
        assertTrue(joke2.contains("quota"));

        // simulateTick réinitialise les actions
        village.simulateTick();
        assertEquals(3, village.getSantaActionsLeft());
    }

    @Test
    void lycanthropeSimulationIntegratesColonyPacksMatingAndCleanup() throws VillageException {
        SantaVillage village = SantaVillage.createDefaultVillage();
        int initialSteps = village.getLycanthropeColony().getStepCount();
        assertEquals(1, village.getLycanthropeColony().getPackCount());
        assertEquals(2, village.getLycanthropeColony().getSolitaryLycanthropes().size());

        // Tick 1 : les 2 solitaires forment une nouvelle meute
        village.simulateTick();
        assertEquals(initialSteps + 1, village.getLycanthropeColony().getStepCount());
        assertTrue(village.getLycanthropeColony().getPackCount() >= 2);

        // Apaisement par le Père Noël
        assertTrue(village.santaSootheLycanthropes());

        // Exécute jusqu'à la saison des amours (intervalle = 4)
        for (int i = 0; i < 4 && !village.isGameOver(); i++) {
            village.simulateTick();
        }
        assertTrue(village.getLycanthropeColony().getStepCount() >= 4);

        // Vérifie qu'aucun lycanthrope mort ne traîne dans characters
        for (Village.Character.Character c : village.getCharacters()) {
            if (c instanceof Lycanthrope l) {
                assertTrue(l.isAlive(), "Un lycanthrope mort/transformé doit être retiré du village");
            }
        }
    }

    @Test
    void simulationBalanceActiveSantaWinsAndNeglectedVillageLoses() throws VillageException {
        // Avec un Père Noël actif : la magie atteint le seuil et lance la tournée
        SantaVillage winningVillage = SantaVillage.createDefaultVillage();
        SimulationEngine autoEngine = new SimulationEngine(winningVillage, 0, 35);
        SimulationState winState = autoEngine.runAutoSantaUntilGameOver();
        assertEquals(SimulationState.VICTORY, winState);
        assertTrue(winningVillage.isSleighLaunched());

        // Sans intervention du Père Noël : les bâtiments se salissent, les loups rôdent et la magie chute
        SantaVillage neglectedVillage = SantaVillage.createDefaultVillage();
        SimulationEngine passiveEngine = new SimulationEngine(neglectedVillage, 0, 35);
        SimulationState loseState = passiveEngine.runUntilGameOver();
        assertEquals(SimulationState.DEFEAT, loseState);
        assertFalse(neglectedVillage.isSleighLaunched());
    }

    @Test
    void observerAndConsoleViewRenderCleanly() throws VillageException {
        SantaVillage village = SantaVillage.createDefaultVillage();
        ConsoleView view = new ConsoleView();
        AtomicBoolean updated = new AtomicBoolean(false);
        village.addObserver(view);
        village.addObserver(v -> updated.set(true));

        assertDoesNotThrow(() -> view.render(null));
        assertDoesNotThrow(() -> view.render(village));
        assertDoesNotThrow(view::displayError);
        assertDoesNotThrow(() -> view.displayErrorMessage("Test erreur"));

        village.simulateTick();
        assertTrue(updated.get());

        SantaVillage winVillage = new SantaVillage(100, 10);
        winVillage.addCharacter(new ChristmasElf("Win", Gender.MALE, 100, 10, 10, 100));
        winVillage.evaluateGameState();
        assertDoesNotThrow(() -> view.render(winVillage));

        SantaVillage loseVillage = new SantaVillage(100, 50);
        loseVillage.evaluateGameState();
        assertDoesNotThrow(() -> view.render(loseVillage));
    }

    @Test
    void constructorResetsSantaActionsAcrossGames() {
        SantaVillage first = new SantaVillage(500, 50);
        ChristmasElf elf = new ChristmasElf("E", Gender.MALE, 100, 10, 10, 50);
        first.addCharacter(elf);
        first.endSantaTurn();
        assertEquals(0, first.getSantaActionsLeft());

        SantaVillage second = new SantaVillage(500, 50);
        assertEquals(3, second.getSantaActionsLeft());
        assertTrue(second.canSantaAct());
    }

    @Test
    void jokeVictoryNotifiesObservers() {
        SantaVillage village = new SantaVillage(100, 10);
        ChristmasElf elf = new ChristmasElf("Joker", Gender.MALE, 100, 10, 10, 97);
        village.addCharacter(elf);

        AtomicBoolean victoryObserved = new AtomicBoolean(false);
        village.addObserver(v -> {
            if (v.getState() == SimulationState.VICTORY) {
                victoryObserved.set(true);
            }
        });

        village.santaTellChristmasJoke();
        assertEquals(SimulationState.VICTORY, village.getState());
        assertTrue(village.isSleighLaunched());
        assertTrue(victoryObserved.get(), "L'observateur doit être notifié lors d'une victoire par blague");
    }

    @Test
    void santaActionsAreBlockedAfterGameOver() throws VillageException {
        SantaVillage village = new SantaVillage(100, 10);
        Workshop ws = new Workshop("Atelier", 80.0, 2, CleanlinessLevel.POOR, true);
        Reserve reserve = new Reserve("Réserve", 50.0, 20);
        ChristmasElf elf = new ChristmasElf("Hero", Gender.FEMALE, 100, 10, 10, 100);
        village.addBuilding(ws);
        village.addBuilding(reserve);
        village.addCharacter(elf);
        assertEquals(SimulationState.VICTORY, village.evaluateGameState());

        assertFalse(village.santaMaintainBuilding(ws));
        assertFalse(village.santaFeedReserve(reserve, Food.COOKIE, 5));
        assertFalse(village.santaBoostMagic(elf, 10));
        assertFalse(village.santaTransferCharacter(elf, ws));
        assertFalse(village.santaSootheLycanthropes());
        String jokeResult = village.santaTellChristmasJoke();
        assertTrue(jokeResult.contains("terminée"));
    }

    @Test
    void newlyFormedPackReceivesEnclosureAndLooseWolvesReturn() throws VillageException {
        SantaVillage village = SantaVillage.createDefaultVillage();
        village.simulateTick();

        Pack pack1 = village.getLycanthropeColony().getPack("Pack-1");
        assertNotNull(pack1, "Les deux solitaires doivent former Pack-1 au tour 1");
        assertNotNull(pack1.getEnclosure(), "Pack-1 doit recevoir la Clairière des Solitaires comme enclos");

        Lycanthrope wolf = pack1.getMembers().getFirst();
        if (wolf.getOccupes() != null) {
            wolf.getOccupes().remove(wolf);
        }
        assertNull(wolf.getOccupes());

        assertTrue(village.santaSootheLycanthropes());
        assertNotNull(wolf.getOccupes(), "Un loup errant doit réintégrer un enclos lorsqu'il est apaisé");
    }
}
