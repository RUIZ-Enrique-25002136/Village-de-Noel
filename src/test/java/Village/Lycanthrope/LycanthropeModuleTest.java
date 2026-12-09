package Village.Lycanthrope;

import Village.Building.CleanlinessLevel;
import Village.Building.Type.Enclosure;
import Village.Character.Attributes.Gender;
import Village.Character.Types.Lycanthrope;
import Village.exceptions.VillageException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class LycanthropeModuleTest {

    private Lycanthrope male(String name, int age, AgeCategory cat, int strength) {
        return new Lycanthrope(name, Gender.MALE, age, 0, 0, 50, cat, strength, 1.0);
    }

    private Lycanthrope female(String name, int age, AgeCategory cat, int strength) {
        return new Lycanthrope(name, Gender.FEMALE, age, 0, 0, 50, cat, strength, 1.0);
    }

    @Test
    void ageCategoryAndDominationRankAndHowlEnumsWork() {
        assertEquals("young", AgeCategory.YOUNG.getLabel());
        assertEquals("adult", AgeCategory.ADULT.toString());
        assertEquals(AgeCategory.YOUNG, AgeCategory.fromAge(0));
        assertEquals(AgeCategory.YOUNG, AgeCategory.fromAge(2));
        assertEquals(AgeCategory.ADULT, AgeCategory.fromAge(3));
        assertEquals(AgeCategory.ADULT, AgeCategory.fromAge(10));
        assertEquals(AgeCategory.OLD, AgeCategory.fromAge(11));
        assertEquals(AgeCategory.ADULT, AgeCategory.YOUNG.next());
        assertEquals(AgeCategory.OLD, AgeCategory.ADULT.next());
        assertEquals(AgeCategory.OLD, AgeCategory.OLD.next());

        assertEquals("α", DominationRank.ALPHA.getSymbol());
        assertEquals("ω", DominationRank.OMEGA.toString());
        assertTrue(DominationRank.ALPHA.dominates(DominationRank.BETA));
        assertFalse(DominationRank.BETA.dominates(DominationRank.ALPHA));
        assertFalse(DominationRank.ALPHA.dominates(null));
        assertEquals(5, DominationRank.ALPHA.getLevelScore());
        assertEquals(1, DominationRank.OMEGA.getLevelScore());
        assertEquals(DominationRank.BETA, DominationRank.ALPHA.nextLower());
        assertEquals(DominationRank.OMEGA, DominationRank.OMEGA.nextLower());
        assertEquals(DominationRank.ALPHA, DominationRank.BETA.nextHigher());
        assertEquals(DominationRank.ALPHA, DominationRank.ALPHA.nextHigher());

        assertEquals("Pack belonging", HowlType.PACK_BELONGING.getLabel());
        assertEquals("Domination", HowlType.DOMINATION.toString());
    }

    @Test
    void alphaCoupleAndHowlBehaviors() {
        Lycanthrope m = male("AlphaM", 5, AgeCategory.ADULT, 30);
        Lycanthrope f = female("AlphaF", 5, AgeCategory.ADULT, 25);
        AlphaCouple couple = new AlphaCouple(m, f);

        assertSame(m, couple.getMale());
        assertSame(f, couple.getFemale());
        assertTrue(couple.toString().contains("AlphaM"));
        assertTrue(couple.toString().contains("AlphaF"));
        assertDoesNotThrow(couple::displayCharacteristics);

        List<Lycanthrope> pups = couple.reproduce();
        assertTrue(pups.size() >= 1 && pups.size() <= 7);
        for (Lycanthrope pup : pups) {
            assertEquals(AgeCategory.YOUNG, pup.getAgeCategory());
            assertEquals(DominationRank.DELTA, pup.getRank());
        }

        Howl howl = new Howl(m, HowlType.PACK_BELONGING, false);
        assertSame(m, howl.getEmitter());
        assertEquals(HowlType.PACK_BELONGING, howl.getType());
        assertNull(howl.getPack());
        assertFalse(howl.isResponse());
        assertTrue(howl.toString().contains("AlphaM"));
        assertDoesNotThrow(howl::displayCharacteristics);
    }

    @Test
    void packHierarchyAlphaReelectionEnclosureAndDisplayWorkWithoutRecursion() throws VillageException {
        Lycanthrope m1 = male("M1", 5, AgeCategory.ADULT, 30);
        Lycanthrope f1 = female("F1", 5, AgeCategory.ADULT, 28);
        Lycanthrope m2 = male("M2", 5, AgeCategory.ADULT, 22);
        Lycanthrope weak = male("Weak", 5, AgeCategory.ADULT, 5);
        Lycanthrope pup = male("Pup", 1, AgeCategory.YOUNG, 4);

        Enclosure<Lycanthrope> enclosure = new Enclosure<>("Den", 200.0, 10, CleanlinessLevel.GOOD, true, Lycanthrope.class);
        Pack pack = new Pack("FrostPack", List.of(m1, f1, m2, weak), enclosure);

        assertEquals("FrostPack", pack.getName());
        assertSame(enclosure, pack.getEnclosure());
        assertTrue(pack.isEnclosureAvaible(enclosure));
        pack.setEnclosure(enclosure);
        assertNotNull(pack.getAlphaCouple());
        assertTrue(pack.isAlpha(m1));
        assertTrue(pack.isAlphaMale(m1));
        assertTrue(pack.isAlphaFemale(f1));
        assertEquals(DominationRank.OMEGA, weak.getRank());
        assertThrows(UnsupportedOperationException.class, () -> pack.getMembers().add(pup));

        // Display must not cause StackOverflowError
        assertDoesNotThrow(pack::displayCharacteristics);
        assertDoesNotThrow(pack::displayLycanthropes);

        pack.addLycanthrope(pup);
        assertEquals(DominationRank.DELTA, pup.getRank());
        assertSame(pack, pup.getPack());

        // Removing alpha male triggers re-election with m2
        pack.removeLycanthrope(m1);
        assertNull(m1.getPack());
        assertNull(m1.getRank());
        assertNotNull(pack.getAlphaCouple());
        assertSame(m2, pack.getAlphaCouple().getMale());

        // Removing alpha female leaves no adult female -> alpha couple dissolved, m2 demoted to BETA
        pack.removeLycanthrope(f1);
        assertNull(pack.getAlphaCouple());
        assertEquals(DominationRank.BETA, m2.getRank());
        assertTrue(pack.reproduce().isEmpty());
    }

    @Test
    void lycanthropeHowlDominationAgingAndDeath() {
        Lycanthrope m1 = male("Alpha", 5, AgeCategory.ADULT, 30);
        Lycanthrope f1 = female("Luna", 5, AgeCategory.ADULT, 25);
        Lycanthrope challenger = male("Challenger", 5, AgeCategory.ADULT, 35);
        challenger.setImpetuosityFactor(2.0);
        Lycanthrope omega = male("Omega", 5, AgeCategory.ADULT, 5);
        Lycanthrope pup = male("Pup", 2, AgeCategory.YOUNG, 4);

        Pack pack = new Pack("Moon", List.of(m1, f1, omega));
        pack.addLycanthrope(challenger);
        pack.addLycanthrope(pup);

        // Resting or dead lycanthrope cannot howl
        challenger.rest();
        assertNull(challenger.howl(HowlType.DOMINATION, pack.getMembers()));
        assertFalse(challenger.transformToHuman());
        challenger.activate();

        Howl emitted = m1.howl(null, pack.getMembers());
        assertNotNull(emitted);
        assertEquals(HowlType.PACK_BELONGING, emitted.getType());

        // Alpha female cannot be dominated
        assertFalse(challenger.attemptDomination(f1));
        // Young cannot dominate alpha male
        assertFalse(pup.attemptDomination(m1));
        // Self or null or cross-pack domination rejected
        assertFalse(challenger.attemptDomination(null));
        assertFalse(challenger.attemptDomination(challenger));

        // Challenger beats omega (rank swap or domination factor increase)
        assertTrue(challenger.attemptDomination(omega));
        assertTrue(challenger.getDominationFactor() > 0);

        // Challenger beats alpha male because higher level (strength 35 + domination > 30)
        assertTrue(challenger.attemptDomination(m1));
        assertTrue(pack.isAlphaMale(challenger));

        // Aging up transitions YOUNG -> ADULT and updates strength
        pup.ageUp(); // age 3 -> ADULT
        assertEquals(AgeCategory.ADULT, pup.getAgeCategory());
        assertTrue(pup.getStrength() >= 12);

        // Death of alpha triggers ensureAlphaCouple
        challenger.setAlive(false);
        assertFalse(pack.isAlphaMale(challenger));

        // Act fantastically and sound
        m1.actFantastically();
        assertEquals(60, m1.getChristmasMagic());
        assertDoesNotThrow(m1::makeSound);
        assertDoesNotThrow(m1::displayCharacteristics);
        assertTrue(m1.toString().contains("Alpha"));
    }

    @Test
    void colonyAdditionalOperationsAndMultiStepSimulation() {
        Pack pack1 = new Pack("P1", List.of(male("M1", 5, AgeCategory.ADULT, 25), female("F1", 5, AgeCategory.ADULT, 22)));
        Pack pack2 = new Pack("P2", List.of(male("M2", 5, AgeCategory.ADULT, 24), female("F2", 5, AgeCategory.ADULT, 21)));
        Colony colony = new Colony("North", 2);

        assertEquals(0, colony.addPacks(null));
        assertEquals(2, colony.addPacks(List.of(pack1, pack2)));
        assertEquals(2, colony.getPackCount());

        assertFalse(colony.addLycanthropeToPack(null, pack1));
        Lycanthrope dead = male("Dead", 5, AgeCategory.ADULT, 10);
        dead.setAlive(false);
        assertFalse(colony.addLycanthropeToPack(dead, pack1));
        assertFalse(colony.addLycanthropeToPack(male("Solo", 5, AgeCategory.ADULT, 10), new Pack("Foreign")));

        assertDoesNotThrow(colony::displayPacks);
        assertDoesNotThrow(colony::displayAllLycanthropes);
        assertDoesNotThrow(() -> colony.broadcastHowl(null, HowlType.AGGRESSION));

        colony.simulateStep();
        colony.simulateStep();
        assertEquals(2, colony.getStepCount());
        assertTrue(colony.isMatingSeason());
    }
}
