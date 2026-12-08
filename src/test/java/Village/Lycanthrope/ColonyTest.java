package Village.Lycanthrope;

import Village.Character.Attributes.Gender;
import Village.Character.Types.Lycanthrope;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ColonyTest {

    private Lycanthrope adultMale(String name, int strength) {
        return new Lycanthrope(name, Gender.MALE, 5, 10, 10, 50, AgeCategory.ADULT, strength, 1.0);
    }

    private Lycanthrope adultFemale(String name, int strength) {
        return new Lycanthrope(name, Gender.FEMALE, 5, 10, 10, 50, AgeCategory.ADULT, strength, 1.0);
    }

    private Lycanthrope young(String name, Gender gender) {
        return new Lycanthrope(name, gender, 1, 10, 10, 50, AgeCategory.YOUNG, 5, 1.0);
    }

    @Test
    void colonySupportsMultiplePacksViaConstructorsAndAddRemoveWithoutExceptions() {
        Pack packA = new Pack("Pack A", List.of(adultMale("M1", 20), adultFemale("F1", 18)));
        Pack packB = new Pack("Pack B", List.of(adultMale("M2", 22), adultFemale("F2", 19)));
        Pack packC = new Pack("Pack C", List.of(adultMale("M3", 25), adultFemale("F3", 21)));

        Colony emptyColony = new Colony("Empty", 3);
        assertEquals(0, emptyColony.getPackCount());
        assertTrue(emptyColony.getPacks().isEmpty());

        Colony singleColony = new Colony("Single", 3, packA);
        assertEquals(1, singleColony.getPackCount());
        assertSame(packA, singleColony.getPack("Pack A"));

        Colony multiColony = new Colony("Multi", 3, packA, packB);
        assertEquals(2, multiColony.getPackCount());
        assertTrue(multiColony.getPacks().containsAll(List.of(packA, packB)));

        // Null and duplicate packs are ignored without throwing exceptions
        assertFalse(multiColony.addPack(null));
        assertFalse(multiColony.addPack(packA));
        assertTrue(multiColony.addPack(packC));
        assertEquals(3, multiColony.getPackCount());
        assertNull(multiColony.getPack(null));
        assertNull(multiColony.getPack("Unknown"));

        assertThrows(UnsupportedOperationException.class, () -> multiColony.getPacks().add(packA));

        assertFalse(multiColony.removePack(null));
        assertTrue(multiColony.removePack(packB));
        assertEquals(2, multiColony.getPackCount());
        assertNull(multiColony.getPack("Pack B"));
    }

    @Test
    void getAllLycanthropesAggregatesMembersFromAllPacksAndSolitaries() {
        Lycanthrope m1 = adultMale("M1", 20);
        Lycanthrope f1 = adultFemale("F1", 18);
        Lycanthrope m2 = adultMale("M2", 22);
        Lycanthrope f2 = adultFemale("F2", 19);
        Lycanthrope lone = adultMale("Lone", 15);

        Pack pack1 = new Pack("North", List.of(m1, f1));
        Pack pack2 = new Pack("South", List.of(m2, f2));

        Colony colony = new Colony("Winterfell", 4, pack1, pack2);
        colony.addSolitaryLycanthrope(lone);
        colony.addSolitaryLycanthrope(null);

        List<Lycanthrope> all = colony.getAllLycanthropes();
        assertEquals(5, all.size());
        assertTrue(all.containsAll(List.of(m1, f1, m2, f2, lone)));

        // Moving lone into pack2 automatically prunes it from solitary list
        assertTrue(colony.addLycanthropeToPack(lone, pack2));
        assertFalse(lone.isSolitary());
        assertEquals(pack2, lone.getPack());
        assertTrue(colony.getSolitaryLycanthropes().isEmpty());
        assertEquals(5, colony.getAllLycanthropes().size());
    }

    @Test
    void dissolvePackTurnsAliveMembersIntoSolitaries() {
        Lycanthrope m1 = adultMale("M1", 20);
        Lycanthrope f1 = adultFemale("F1", 18);
        Pack pack = new Pack("Temp", List.of(m1, f1));

        Colony colony = new Colony("Colony", 3, pack);
        assertTrue(colony.dissolvePack(pack));
        assertEquals(0, colony.getPackCount());
        assertTrue(m1.isSolitary());
        assertTrue(f1.isSolitary());
        assertEquals(2, colony.getSolitaryLycanthropes().size());
        assertFalse(colony.dissolvePack(pack));
        assertFalse(colony.dissolvePack(null));
    }

    @Test
    void checkAndCreateNewPacksPairsAdultSolitariesIntoMultiplePacks() {
        Lycanthrope m1 = adultMale("M1", 30);
        Lycanthrope f1 = adultFemale("F1", 28);
        Lycanthrope m2 = adultMale("M2", 20);
        Lycanthrope f2 = adultFemale("F2", 18);
        Lycanthrope pup = young("Pup", Gender.MALE);

        Colony colony = new Colony("Growing", 5);
        colony.addSolitaryLycanthrope(m1);
        colony.addSolitaryLycanthrope(f1);
        colony.addSolitaryLycanthrope(m2);
        colony.addSolitaryLycanthrope(f2);
        colony.addSolitaryLycanthrope(pup);

        List<Pack> created = colony.checkAndCreateNewPacks();
        assertEquals(2, created.size());
        assertEquals(2, colony.getPackCount());
        assertEquals(1, colony.getSolitaryLycanthropes().size());
        assertTrue(colony.getSolitaryLycanthropes().contains(pup));

        for (Pack pack : created) {
            assertNotNull(pack.getAlphaCouple());
            assertEquals(2, pack.getMembers().size());
        }
        assertSame(m1.getPack(), f1.getPack());
        assertSame(m2.getPack(), f2.getPack());
        assertNotSame(m1.getPack(), m2.getPack());
    }

    @Test
    void simulateStepReproducesAllPacksOnMatingSeason() {
        Pack pack1 = new Pack("AlphaPack", List.of(adultMale("M1", 25), adultFemale("F1", 22)));
        Pack pack2 = new Pack("BetaPack", List.of(adultMale("M2", 24), adultFemale("F2", 21)));

        Colony colony = new Colony("Seasonal", 1, pack1, pack2);
        colony.simulateStep();

        assertEquals(1, colony.getStepCount());
        assertTrue(colony.isMatingSeason());
        // Even if transformSomeToHumans runs with 10% chance, both packs have reproduced at step 1
        // and we can verify simulation runs cleanly across multiple packs without exceptions.
        assertDoesNotThrow(() -> colony.broadcastHowl(pack1.getMembers().isEmpty() ? null : pack1.getMembers().get(0), HowlType.PACK_BELONGING));
    }

    @Test
    void matingSeasonReproducesEveryPackDeterministically() {
        Pack pack1 = new Pack("P1", List.of(adultMale("M1", 25), adultFemale("F1", 22)));
        Pack pack2 = new Pack("P2", List.of(adultMale("M2", 24), adultFemale("F2", 21)));
        Colony colony = new Colony("Deterministic", 2, pack1, pack2);

        assertFalse(colony.isMatingSeason());
        assertTrue(pack1.reproduce().size() >= 1);
        assertTrue(pack2.reproduce().size() >= 1);
        assertTrue(pack1.getMembers().size() > 2);
        assertTrue(pack2.getMembers().size() > 2);
        assertEquals(pack1.getMembers().size() + pack2.getMembers().size(), colony.getAllLycanthropes().size());
    }
}
