package Village;

import Village.Building.Building;
import Village.Building.Attributes.CleanlinessLevel;
import Village.Building.Type.Confectionery;
import Village.Building.Type.Shop;
import Village.Building.Type.Workshop;
import Village.Character.Attributes.Food;
import Village.Character.Attributes.Gender;
import Village.Character.Character;
import Village.Character.CharacterFactory;
import Village.Character.Types.ChildVisitor;
import Village.Character.Types.ChristmasElf;
import Village.Character.Types.Lycanthrope;
import Village.Character.Types.PranksterElfDecorator;
import Village.LycanthropeRessources.Attributes.AgeCategory;
import Village.LycanthropeRessources.Colony;
import Village.LycanthropeRessources.Pack;
import Village.Sorting.Algorithm.MergeSort;
import Village.Sorting.Algorithm.QuickSort;
import Village.Sorting.Criteria.BuildingSortCriteria;
import Village.Sorting.Criteria.CharacterSortCriteria;
import Village.Sorting.SortingStrategy;
import Village.Exceptions.VillageException;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires pour les stratégies de tri ({@link MergeSort}, {@link QuickSort}),
 * les critères de tri ({@link CharacterSortCriteria}, {@link BuildingSortCriteria}),
 * l'intégration dans {@link SantaVillage}, ainsi que les cas de non-régression
 * issus de la revue de code.
 */
public class SortingStrategyTest {

    private record Item(int key, String tag) {
    }

    @Test
    void mergeSortAndQuickSortHandleEdgeCasesAndOrder() {
        List<SortingStrategy> strategies = List.of(new MergeSort(), new QuickSort());
        for (SortingStrategy strategy : strategies) {
            assertDoesNotThrow(() -> strategy.sort(null, Comparator.naturalOrder()));
            assertDoesNotThrow(() -> strategy.sort(new ArrayList<>(List.of(1, 2)), null));

            List<Integer> empty = new ArrayList<>();
            strategy.sort(empty, Comparator.naturalOrder());
            assertTrue(empty.isEmpty());

            List<Integer> single = new ArrayList<>(List.of(42));
            strategy.sort(single, Comparator.naturalOrder());
            assertEquals(List.of(42), single);

            List<Integer> alreadySorted = new ArrayList<>(List.of(1, 2, 3, 4, 5));
            strategy.sort(alreadySorted, Comparator.naturalOrder());
            assertEquals(List.of(1, 2, 3, 4, 5), alreadySorted);

            List<Integer> reversed = new ArrayList<>(List.of(5, 4, 3, 2, 1));
            strategy.sort(reversed, Comparator.naturalOrder());
            assertEquals(List.of(1, 2, 3, 4, 5), reversed);

            List<Integer> duplicates = new ArrayList<>(List.of(3, 1, 2, 3, 1, 2));
            strategy.sort(duplicates, Comparator.naturalOrder());
            assertEquals(List.of(1, 1, 2, 2, 3, 3), duplicates);
        }
    }

    @Test
    void mergeSortIsStable() {
        MergeSort mergeSort = new MergeSort();
        List<Item> items = new ArrayList<>(List.of(
                new Item(2, "first-2"),
                new Item(1, "first-1"),
                new Item(2, "second-2"),
                new Item(1, "second-1"),
                new Item(2, "third-2")
        ));
        mergeSort.sort(items, Comparator.comparingInt(Item::key));
        assertEquals(List.of("first-1", "second-1", "first-2", "second-2", "third-2"),
                items.stream().map(Item::tag).toList());
    }

    @Test
    void allCharacterAndBuildingSortCriteriaWorkAscendingAndDescending() {
        SantaVillage village = SantaVillage.createDefaultVillage();

        for (CharacterSortCriteria criteria : CharacterSortCriteria.values()) {
            List<Character> asc = village.getSortedCharacters(criteria, true);
            List<Character> desc = village.getSortedCharacters(criteria, false);
            assertEquals(village.getCharacters().size(), asc.size());
            assertEquals(village.getCharacters().size(), desc.size());
        }

        for (BuildingSortCriteria criteria : BuildingSortCriteria.values()) {
            List<Building> asc = village.getSortedBuildings(criteria, true);
            List<Building> desc = village.getSortedBuildings(criteria, false);
            assertEquals(village.getBuildings().size(), asc.size());
            assertEquals(village.getBuildings().size(), desc.size());
        }
    }

    @Test
    void santaVillageSortingMethodsAndStrategySwitchingWork() throws VillageException {
        SantaVillage village = new SantaVillage();
        assertTrue(village.getSortingStrategy() instanceof MergeSort);

        QuickSort quickSort = new QuickSort();
        village.setSortingStrategy(quickSort);
        assertSame(quickSort, village.getSortingStrategy());

        village.setSortingStrategy(null);
        assertSame(quickSort, village.getSortingStrategy());

        Workshop ws = new Workshop("Atelier", 100.0, 5, CleanlinessLevel.GOOD, true);
        Shop shop = new Shop("Boutique", 50.0, 4, CleanlinessLevel.FAIR, true);
        village.addBuilding(ws);
        village.addBuilding(shop);

        ChristmasElf alice = new ChristmasElf("Alice", Gender.FEMALE, 100, 10, 10, 90);
        ChristmasElf bob = new ChristmasElf("Bob", Gender.MALE, 120, 20, 5, 30);
        ChildVisitor charlie = new ChildVisitor("Charlie", Gender.MALE, 8, 5, 15, 60);
        charlie.setAlive(false);

        ws.admit(alice);
        ws.admit(bob);
        village.addCharacter(bob);
        village.addCharacter(charlie);
        village.addCharacter(alice);

        List<Character> aliveAsc = village.getSortedAliveCharacters(CharacterSortCriteria.CHRISTMAS_MAGIC, true);
        assertEquals(List.of("Bob", "Alice"), aliveAsc.stream().map(Character::getName).toList());

        List<Character> occupantsDesc = village.getSortedOccupants(ws, CharacterSortCriteria.NAME, false);
        assertEquals(List.of("Bob", "Alice"), occupantsDesc.stream().map(Character::getName).toList());
        assertTrue(village.getSortedOccupants(null, CharacterSortCriteria.NAME, true).isEmpty());

        List<Character> outside = village.getSortedOutsideCharacters(CharacterSortCriteria.NAME, true);
        assertEquals(List.of("Charlie"), outside.stream().map(Character::getName).toList());

        village.sortCharactersInPlace(CharacterSortCriteria.NAME, true);
        assertEquals(Arrays.asList("Alice", "Bob", "Charlie"),
                village.getCharacters().stream().map(Character::getName).toList());

        village.sortBuildingsInPlace(BuildingSortCriteria.AREA, true);
        assertEquals(List.of("Boutique", "Atelier"),
                village.getBuildings().stream().map(Building::getName).toList());

        assertThrows(NullPointerException.class, () -> village.getSortedCharacters(null, true));
        assertThrows(NullPointerException.class, () -> village.getSortedBuildings(null, true));
    }

    @Test
    void nonRegressionFixesForPackColonyFactoryAndDecorator() throws VillageException {
        // 1. Pack.isEnclosureAvaible(null) ne doit pas lever de NullPointerException
        Pack pack = new Pack("TestPack");
        assertFalse(pack.isEnclosureAvaible(null));

        // 2. Colony.simulateStep() ne doit pas lever de ClassCastException si un solitaire est dans une Confiserie
        Confectionery confectionery = new Confectionery("Confiserie", 80.0, 5, CleanlinessLevel.GOOD, true, Food.COOKIE);
        Lycanthrope alphaM = new Lycanthrope("AlphaM", Gender.MALE, 5, 10, 10, 30, AgeCategory.ADULT, 25, 1.0);
        Lycanthrope alphaF = new Lycanthrope("AlphaF", Gender.FEMALE, 5, 10, 10, 30, AgeCategory.ADULT, 24, 1.0);
        Lycanthrope solitary = new Lycanthrope("SolitaireGourmand", Gender.MALE, 4, 10, 10, 30, AgeCategory.ADULT, 18, 1.0);
        confectionery.admit(solitary);

        Colony colony = new Colony("TestColony", 4, new Pack("Main", List.of(alphaM, alphaF)));
        colony.addSolitaryLycanthrope(solitary);
        for (int i = 0; i < 5; i++) {
            assertDoesNotThrow(colony::simulateStep);
        }

        // 3. CharacterFactory gère null proprement
        assertThrows(IllegalArgumentException.class,
                () -> CharacterFactory.createHumanoid(null, "X", Gender.MALE, 10, 10, AgeCategory.ADULT, 1.0));
        assertThrows(IllegalArgumentException.class,
                () -> CharacterFactory.createCreature(null, "Y", Gender.FEMALE, 10, 10, AgeCategory.ADULT, 1.0));

        // 4. PranksterElfDecorator délègue getName/getGender/getAge/setAge et rejette null
        assertThrows(NullPointerException.class, () -> new PranksterElfDecorator(null));
        ChristmasElf base = new ChristmasElf("Lutin", Gender.FEMALE, 50, 10, 10, 40);
        PranksterElfDecorator decorator = new PranksterElfDecorator(base);
        decorator.setAge(51);
        assertEquals(51, base.getAge());
        assertEquals(51, decorator.getAge());
        assertEquals("Lutin", decorator.getName());
        assertEquals(Gender.FEMALE, decorator.getGender());
    }
}
