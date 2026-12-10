package Village.LycanthropeRessources;

import Village.Building.Attributes.CleanlinessLevel;
import Village.Building.Type.Enclosure;
import Village.Character.Attributes.Gender;
import Village.Character.Types.Lycanthrope;
import Village.Exceptions.VillageException;
import Village.LycanthropeRessources.Attributes.AgeCategory;
import Village.LycanthropeRessources.Attributes.DominationRank;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PackTest {

    private Lycanthrope adult(String name, Gender gender, int strength) {
        return new Lycanthrope(name, gender, 5, 10, 10, 50, AgeCategory.ADULT, strength, 1.0);
    }

    private Lycanthrope young(String name, Gender gender, int strength) {
        return new Lycanthrope(name, gender, 1, 10, 10, 50, AgeCategory.YOUNG, strength, 1.0);
    }

    @Test
    void createHierarchyFiltersInvalidMembersAssignsRanksAndDeclaresOmegas() {
        Lycanthrope alphaM = adult("AlphaM", Gender.MALE, 40);
        Lycanthrope alphaF = adult("AlphaF", Gender.FEMALE, 38);
        Lycanthrope beta1 = adult("Beta1", Gender.MALE, 35);
        Lycanthrope beta2 = adult("Beta2", Gender.FEMALE, 34);
        Lycanthrope gamma1 = adult("Gamma1", Gender.MALE, 32);
        Lycanthrope gamma2 = adult("Gamma2", Gender.FEMALE, 31);
        Lycanthrope delta1 = adult("Delta1", Gender.MALE, 30);
        Lycanthrope omega = adult("Omega", Gender.MALE, 10);
        Lycanthrope dead = adult("Dead", Gender.MALE, 50);
        dead.setAlive(false);

        Pack pack = new Pack("GreatPack", Arrays.asList(
                alphaM, alphaF, beta1, beta2, gamma1, gamma2, delta1, omega, dead, null, alphaM
        ));

        assertEquals("GreatPack", pack.getName());
        assertEquals(8, pack.getMembers().size());
        assertThrows(UnsupportedOperationException.class, () -> pack.getMembers().add(dead));

        assertNotNull(pack.getAlphaCouple());
        assertTrue(pack.isAlphaMale(alphaM));
        assertTrue(pack.isAlphaFemale(alphaF));
        assertTrue(pack.isAlpha(alphaM));
        assertTrue(pack.isAlpha(alphaF));
        assertFalse(pack.isAlpha(beta1));
        assertEquals(DominationRank.ALPHA, alphaM.getRank());
        assertEquals(DominationRank.ALPHA, alphaF.getRank());

        assertEquals(DominationRank.BETA, beta1.getRank());
        assertEquals(DominationRank.BETA, beta2.getRank());
        assertEquals(DominationRank.GAMMA, gamma1.getRank());
        assertEquals(DominationRank.GAMMA, gamma2.getRank());
        assertEquals(DominationRank.DELTA, delta1.getRank());
        // Average strength = (40+38+35+34+32+31+30+10)/8 = 31.25; 75% = 23.4375 -> 10 is OMEGA
        assertEquals(DominationRank.OMEGA, omega.getRank());

        // Rebuilding hierarchy with empty list clears existing members and resets their pack/rank
        pack.createHierarchy(null);
        assertTrue(pack.getMembers().isEmpty());
        assertNull(pack.getAlphaCouple());
        assertNull(alphaM.getPack());
        assertNull(alphaM.getRank());
    }

    @Test
    void createHierarchyTransfersMembersFromOtherPacksAndHandlesMissingAlphaGender() {
        Lycanthrope m1 = adult("M1", Gender.MALE, 25);
        Lycanthrope f1 = adult("F1", Gender.FEMALE, 24);
        Pack oldPack = new Pack("OldPack", List.of(m1, f1));

        Lycanthrope m2 = adult("M2", Gender.MALE, 20);
        Lycanthrope pup = young("Pup", Gender.FEMALE, 15);
        // No adult female -> no alpha couple formed
        Pack newPack = new Pack("NewPack", List.of(m1, m2, pup));

        assertNull(newPack.getAlphaCouple());
        assertSame(newPack, m1.getPack());
        assertEquals(1, oldPack.getMembers().size());
        assertNull(oldPack.getAlphaCouple());
        assertEquals(DominationRank.BETA, m1.getRank());
        assertEquals(DominationRank.BETA, m2.getRank());
        assertEquals(DominationRank.GAMMA, pup.getRank());
    }

    @Test
    void constituteAlphaCoupleDemotesOldPairAndPicksHighestLevelFemale() {
        Lycanthrope oldM = adult("OldM", Gender.MALE, 30);
        Lycanthrope oldF = adult("OldF", Gender.FEMALE, 30);
        Lycanthrope challengerM = adult("ChallengerM", Gender.MALE, 28);
        Lycanthrope higherLevelF = adult("HigherLevelF", Gender.FEMALE, 25);
        higherLevelF.setDominationFactor(10); // level 25 + 20 > oldF level 30 + 10

        Pack pack = new Pack("Succession", List.of(oldM, oldF, challengerM, higherLevelF));
        assertTrue(pack.isAlphaMale(oldM));
        assertTrue(pack.isAlphaFemale(oldF));

        // Invalid candidates are ignored
        pack.constituteAlphaCouple(null);
        pack.constituteAlphaCouple(oldF);
        Lycanthrope outsider = adult("Outsider", Gender.MALE, 50);
        pack.constituteAlphaCouple(outsider);
        assertTrue(pack.isAlphaMale(oldM));

        // Valid challenger replaces old alpha male and pairs with highest-level female
        DominationRank challengerOldRank = challengerM.getRank();
        pack.constituteAlphaCouple(challengerM);

        assertTrue(pack.isAlphaMale(challengerM));
        assertTrue(pack.isAlphaFemale(higherLevelF));
        assertEquals(DominationRank.ALPHA, challengerM.getRank());
        assertEquals(DominationRank.ALPHA, higherLevelF.getRank());
        assertEquals(challengerOldRank, oldM.getRank());
        assertEquals(challengerOldRank, oldF.getRank());
    }

    @Test
    void addAndRemoveLycanthropeUpdatesRanksAndAlphaCoupleAutomatically() {
        Pack pack = new Pack("Dynamic");
        Lycanthrope m1 = adult("M1", Gender.MALE, 25);
        Lycanthrope f1 = adult("F1", Gender.FEMALE, 22);
        Lycanthrope f2 = adult("F2", Gender.FEMALE, 20);
        Lycanthrope pup = young("Pup", Gender.MALE, 5);
        Lycanthrope dead = adult("Dead", Gender.MALE, 30);
        dead.setAlive(false);

        pack.addLycanthrope(null);
        pack.addLycanthrope(dead);
        assertTrue(pack.getMembers().isEmpty());

        pack.addLycanthrope(m1);
        assertEquals(DominationRank.BETA, m1.getRank());
        assertNull(pack.getAlphaCouple());

        pack.addLycanthrope(pup);
        assertEquals(DominationRank.DELTA, pup.getRank());

        // Adding first adult female forms the alpha couple
        pack.addLycanthrope(f1);
        assertNotNull(pack.getAlphaCouple());
        assertTrue(pack.isAlphaMale(m1));
        assertTrue(pack.isAlphaFemale(f1));

        // Adding another adult female when no BETA exists assigns BETA
        pack.addLycanthrope(f2);
        assertEquals(DominationRank.BETA, f2.getRank());

        // Removing alpha female promotes f2 to alpha female
        pack.removeLycanthrope(f1);
        assertNull(f1.getPack());
        assertNull(f1.getRank());
        assertTrue(pack.isAlphaFemale(f2));

        // Removing remaining alpha female dissolves alpha couple and demotes alpha male to BETA
        pack.removeLycanthrope(f2);
        assertNull(pack.getAlphaCouple());
        assertEquals(DominationRank.BETA, m1.getRank());
    }

    @Test
    void reproduceRequiresValidAlphaCoupleAndAddsPupsToPack() {
        Lycanthrope soloM = adult("SoloM", Gender.MALE, 20);
        Pack packWithoutCouple = new Pack("NoCouple", List.of(soloM));
        assertTrue(packWithoutCouple.reproduce().isEmpty());

        Lycanthrope m = adult("M", Gender.MALE, 25);
        Lycanthrope f = adult("F", Gender.FEMALE, 22);
        Pack fertilePack = new Pack("Fertile", List.of(m, f));

        List<Lycanthrope> pups = fertilePack.reproduce();
        assertFalse(pups.isEmpty());
        for (Lycanthrope pup : pups) {
            assertSame(fertilePack, pup.getPack());
            assertTrue(fertilePack.getMembers().contains(pup));
        }
        assertEquals(2 + pups.size(), fertilePack.getMembers().size());
        assertDoesNotThrow(fertilePack::displayCharacteristics);
    }

    @Test
    void packEnclosureAvailabilityChecksWhetherOccupantsAlreadyBelongToAPack() throws VillageException {
        Enclosure<Lycanthrope> enclosure = new Enclosure<>("Wolf Pen", 200.0, 5, CleanlinessLevel.GOOD, true, Lycanthrope.class);
        Lycanthrope lone = adult("Lone", Gender.MALE, 18);
        enclosure.admit(lone);

        Lycanthrope m = adult("M", Gender.MALE, 25);
        Lycanthrope f = adult("F", Gender.FEMALE, 22);
        Pack pack1 = new Pack("Pack1", List.of(m, f), enclosure);
        assertTrue(pack1.isEnclosureAvaible(enclosure));
        assertSame(enclosure, pack1.getEnclosure());

        // Once a pack member occupies the enclosure, another pack cannot claim it
        enclosure.admit(m);
        Lycanthrope otherM = adult("OtherM", Gender.MALE, 20);
        Pack pack2 = new Pack("Pack2", List.of(otherM), enclosure);
        assertFalse(pack2.isEnclosureAvaible(enclosure));
        assertNull(pack2.getEnclosure());

        pack2.setEnclosure(enclosure);
        assertNull(pack2.getEnclosure());
    }
}
