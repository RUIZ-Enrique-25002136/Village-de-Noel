package Village;

import Village.Building.Building;
import Village.Building.Attributes.CleanlinessLevel;
import Village.Building.Type.Confectionery;
import Village.Building.Type.Reserve;
import Village.Building.Type.Workshop;
import Village.Character.Attributes.Food;
import Village.Character.Attributes.Gender;
import Village.Character.Character;
import Village.Character.Types.ChildVisitor;
import Village.Character.Types.ChristmasElf;
import Village.Character.Types.Reindeer;
import Village.Exceptions.VillageException;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires pour les méthodes de simulation et de gestion ajoutées dans {@link SantaVillage}.
 */
public class SantaVillageTest {

    @SuppressWarnings("unchecked")
    private static List<Building> getBuildings(SantaVillage village) {
        try {
            Field f = SantaVillage.class.getDeclaredField("buildings");
            f.setAccessible(true);
            return (List<Building>) f.get(village);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    @SuppressWarnings("unchecked")
    private static List<Character> getCharacters(SantaVillage village) {
        try {
            Field f = SantaVillage.class.getDeclaredField("characters");
            f.setAccessible(true);
            return (List<Character>) f.get(village);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    @Test
    void addFoodHandlesEmptyFullAndPartialReservesSafely() throws VillageException {
        SantaVillage village = new SantaVillage();
        // Aucune réserve -> no-op sans exception
        assertDoesNotThrow(village::addFood);

        // Uniquement un bâtiment non-réserve -> no-op
        getBuildings(village).add(new Workshop("Atelier", 80.0, 4, CleanlinessLevel.GOOD, true));
        assertDoesNotThrow(village::addFood);

        // Réserve pleine (remain == 0) -> ne doit pas lever d'exception
        Reserve fullReserve = new Reserve("Pleine", 40.0, 5);
        fullReserve.addFood(Food.COOKIE, 5);
        getBuildings(village).add(fullReserve);
        assertDoesNotThrow(village::addFood);
        assertEquals(5, fullReserve.getTotalFoodCount());

        // Réserve avec capacité restante -> augmente le stock sans jamais dépasser la capacité
        Reserve partialReserve = new Reserve("Partielle", 40.0, 10);
        partialReserve.addFood(Food.COOKIE, 9);
        getBuildings(village).clear();
        getBuildings(village).add(partialReserve);

        for (int i = 0; i < 15; i++) {
            assertDoesNotThrow(village::addFood);
            assertTrue(partialReserve.getTotalFoodCount() <= 10);
        }
        assertTrue(partialReserve.getTotalFoodCount() >= 9);
    }

    @Test
    void randomCleanlinessHandlesEmptyAndDeterioratesBuildings() {
        SantaVillage village = new SantaVillage();
        assertDoesNotThrow(village::randomCleanliness);

        Workshop workshop = new Workshop("Propre", 60.0, 3, CleanlinessLevel.GOOD, true);
        getBuildings(village).add(workshop);

        village.randomCleanliness();
        assertNotEquals(CleanlinessLevel.GOOD, workshop.getCleanliness());
    }

    @Test
    void charactersMakeSoundsHandlesEmptyAndAliveOrDeadCharacters() {
        SantaVillage village = new SantaVillage();
        assertDoesNotThrow(village::charactersMakeSounds);

        ChristmasElf aliveElf = new ChristmasElf("Vivant", Gender.MALE, 100, 10, 10, 50);
        ChildVisitor deadChild = new ChildVisitor("Mort", Gender.FEMALE, 8, 10, 10, 50);
        deadChild.setAlive(false);
        Reindeer reindeer = new Reindeer("Comet", Gender.MALE, 5, 10, 10, 50);

        getCharacters(village).addAll(List.of(aliveElf, deadChild, reindeer));
        assertDoesNotThrow(village::charactersMakeSounds);
    }

    @Test
    void funeralMeetOutsideTriggersWitnessesAndRemovesDeadVictim() {
        SantaVillage village = new SantaVillage();
        assertDoesNotThrow(() -> village.funeralMeet(null));

        ChildVisitor h1 = new ChildVisitor("H1", Gender.MALE, 8, 10, 10, 80);
        ChildVisitor h2 = new ChildVisitor("H2", Gender.FEMALE, 8, 10, 10, 80);
        h1.rest();
        h2.rest();
        getCharacters(village).addAll(List.of(h1, h2));

        // Sans créature -> no-op
        assertDoesNotThrow(() -> village.funeralMeet(null));
        assertEquals(2, getCharacters(village).size());

        Reindeer predator = new Reindeer("Pred", Gender.MALE, 6, 10, 10, 50);
        getCharacters(village).add(predator);

        boolean victimKilled = false;
        for (int i = 0; i < 100 && !victimKilled; i++) {
            village.funeralMeet(null);
            victimKilled = !h1.isAlive() || !h2.isAlive();
        }
        assertTrue(victimKilled, "Un humanoïde endormi à l'extérieur devrait finir par être dévoré");

        Character dead = !h1.isAlive() ? h1 : h2;
        Character survivor = !h1.isAlive() ? h2 : h1;
        assertFalse(getCharacters(village).contains(dead));
        assertTrue(getCharacters(village).contains(survivor));
        assertEquals(0, survivor.getChristmasMagic());
    }

    @Test
    void funeralMeetInsideBuildingNotifiesWitnessesAndCleansBuilding() throws VillageException {
        SantaVillage village = new SantaVillage();
        Confectionery cafe = new Confectionery("Café", 100.0, 5, CleanlinessLevel.GOOD, true, Food.COOKIE);
        getBuildings(village).add(cafe);

        // Bâtiment vide -> no-op
        assertDoesNotThrow(() -> village.funeralMeet(cafe));

        ChildVisitor h1 = new ChildVisitor("In1", Gender.MALE, 8, 10, 10, 80);
        ChildVisitor h2 = new ChildVisitor("In2", Gender.FEMALE, 8, 10, 10, 80);
        h1.rest();
        h2.rest();
        Reindeer predator = new Reindeer("PredIn", Gender.MALE, 6, 10, 10, 50);

        cafe.admit(h1);
        cafe.admit(h2);
        cafe.admit(predator);
        getCharacters(village).addAll(List.of(h1, h2, predator));

        boolean victimKilled = false;
        for (int i = 0; i < 100 && !victimKilled; i++) {
            village.funeralMeet(cafe);
            victimKilled = !h1.isAlive() || !h2.isAlive();
        }
        assertTrue(victimKilled, "Un humanoïde endormi dans un bâtiment devrait finir par être dévoré");

        Character dead = !h1.isAlive() ? h1 : h2;
        Character survivor = !h1.isAlive() ? h2 : h1;
        assertFalse(getCharacters(village).contains(dead));
        assertFalse(cafe.getOccupants().contains(dead));
        assertNull(dead.getOccupes());
        assertTrue(cafe.getOccupants().contains(survivor));
        assertEquals(0, survivor.getChristmasMagic());
    }

    @Test
    void charactersMakeActionsExecutesSafelyAndRemovesDeadCharacters() throws VillageException {
        SantaVillage village = new SantaVillage();
        assertDoesNotThrow(village::charactersMakeActions);

        ChristmasElf elf = new ChristmasElf("Worker", Gender.MALE, 100, 10, 10, 50);
        ChildVisitor child = new ChildVisitor("Child", Gender.FEMALE, 8, 10, 10, 50);
        Reindeer reindeer = new Reindeer("Reindeer", Gender.MALE, 5, 10, 10, 50);
        getCharacters(village).addAll(List.of(elf, child, reindeer));

        for (int i = 0; i < 10; i++) {
            assertDoesNotThrow(village::charactersMakeActions);
        }
        for (Character c : List.of(elf, child, reindeer)) {
            assertTrue(c.getChristmasMagic() >= 0 && c.getChristmasMagic() <= 100);
            assertTrue(c.getHunger() >= 0 && c.getHunger() <= 100);
            assertTrue(c.getFatigue() >= 0 && c.getFatigue() <= 100);
        }

        // Personnage sur le point de mourir -> passTime() le tue et removeIfDead() le retire partout
        SantaVillage dyingVillage = new SantaVillage();
        Workshop workshop = new Workshop("WS", 60.0, 2, CleanlinessLevel.GOOD, true);
        ChristmasElf dyingElf = new ChristmasElf("Dying", Gender.MALE, 90, 99, 99, 50);
        workshop.admit(dyingElf);
        getBuildings(dyingVillage).add(workshop);
        getCharacters(dyingVillage).add(dyingElf);

        dyingVillage.charactersMakeActions();
        assertFalse(dyingElf.isAlive());
        assertFalse(getCharacters(dyingVillage).contains(dyingElf));
        assertFalse(workshop.getOccupants().contains(dyingElf));
        assertNull(dyingElf.getOccupes());
    }
}
