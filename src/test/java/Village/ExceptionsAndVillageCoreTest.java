package Village;

import Village.Building.Attributes.CleanlinessLevel;
import Village.Building.Exceptions.BuildingFullException;
import Village.Building.Exceptions.InsufficientFoodException;
import Village.Building.Exceptions.MaintenanceException;
import Village.Building.Exceptions.UnauthorizedException;
import Village.Building.Type.Shop;
import Village.Character.Attributes.Food;
import Village.Character.Attributes.Gender;
import Village.Character.Exceptions.NotAliveException;
import Village.Character.Types.ChildVisitor;
import Village.Character.Types.ChristmasElf;
import Village.Simulation.SimulationEngine;
import Village.Sorting.Algorithm.MergeSort;
import Village.Sorting.Algorithm.QuickSort;
import Village.Sorting.SortingStrategy;
import Village.View.ConsoleView;
import Village.JavaFx.JavaFXView;
import Village.View.VillageObserver;
import Village.View.VillageView;
import Village.Exceptions.*;
import org.junit.jupiter.api.Test;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

public class ExceptionsAndVillageCoreTest {

    @Test
    void allVillageExceptionsPreserveMessagesAndHierarchy() {
        BuildingFullException full = new BuildingFullException("Atelier");
        assertTrue(full instanceof VillageException);
        assertTrue(full.getMessage().contains("Atelier"));

        InsufficientFoodException foodEx = new InsufficientFoodException(Food.COOKIE);
        assertTrue(foodEx instanceof VillageException);
        assertTrue(foodEx.getMessage().contains("COOKIE"));

        InsufficientFoodException nullFoodEx = new InsufficientFoodException(null);
        assertTrue(nullFoodEx.getMessage().contains("unknown"));

        MaintenanceException maintEx = new MaintenanceException("dirty");
        assertTrue(maintEx instanceof VillageException);
        assertEquals("dirty", maintEx.getMessage());

        UnauthorizedException unauthEx = new UnauthorizedException("forbidden");
        assertTrue(unauthEx instanceof VillageException);
        assertEquals("forbidden", unauthEx.getMessage());

        NotAliveException deadEx = new NotAliveException("dead");
        assertTrue(deadEx instanceof RuntimeException);
        assertEquals("dead", deadEx.getMessage());
    }

    @Test
    void santaVillageHandlesFatalEncounterAndObservers() throws VillageException {
        SantaVillage village = new SantaVillage();
        AtomicBoolean notified = new AtomicBoolean(false);
        VillageObserver observer = v -> notified.set(true);
        village.addObserver(observer);
        assertDoesNotThrow(village::notifyObservers);
        assertDoesNotThrow(village::simulateTick);

        Shop shop = new Shop("Shop", 100.0, 5, CleanlinessLevel.GOOD, true);
        ChristmasElf elfInside = new ChristmasElf("ElfIn", Gender.MALE, 100, 0, 0, 80);
        ChildVisitor childInside = new ChildVisitor("ChildIn", Gender.FEMALE, 8, 0, 0, 60);
        ChristmasElf elfOutside = new ChristmasElf("ElfOut", Gender.MALE, 100, 0, 0, 75);
        shop.admit(elfInside);
        shop.admit(childInside);

        village.handleFatalEncounter(shop);
        assertEquals(0, elfInside.getChristmasMagic());
        assertEquals(0, childInside.getChristmasMagic());
        assertEquals(75, elfOutside.getChristmasMagic());
    }

    @Test
    void architectureStubsInstantiateAndExecuteWithoutErrors() {
        SantaVillage village = new SantaVillage();

        SimulationEngine engine = new SimulationEngine();
        assertDoesNotThrow(engine::start);
        assertDoesNotThrow(engine::stop);
        assertDoesNotThrow(engine::run);

        ConsoleView consoleView = new ConsoleView();
        assertTrue(consoleView instanceof VillageView);
        assertTrue(consoleView instanceof VillageObserver);
        assertDoesNotThrow(() -> consoleView.onVillageUpdated(village));
        assertDoesNotThrow(() -> consoleView.render(village));
        assertDoesNotThrow(consoleView::displayError);

        JavaFXView fxView = new JavaFXView();
        assertTrue(fxView instanceof VillageView);
        assertTrue(fxView instanceof VillageObserver);
        assertDoesNotThrow(() -> fxView.onVillageUpdated(village));
        assertDoesNotThrow(() -> fxView.render(village));
        assertDoesNotThrow(fxView::displayError);

        SortingStrategy mergeSort = new MergeSort();
        SortingStrategy quickSort = new QuickSort();
        List<Integer> items = new ArrayList<>(List.of(3, 1, 2));
        assertDoesNotThrow(() -> quickSort.sort(items, Comparator.naturalOrder()));
        assertDoesNotThrow(() -> mergeSort.sort(items, Comparator.naturalOrder()));

        InputStream originalIn = System.in;
        try {
            System.setIn(new ByteArrayInputStream("0\n".getBytes(StandardCharsets.UTF_8)));
            assertDoesNotThrow(Main::main);
        } finally {
            System.setIn(originalIn);
        }
    }
}
