package Village.LycanthropeRessources;

import Village.Character.Attributes.Gender;
import Village.Character.Types.Lycanthrope;
import Village.LycanthropeRessources.Attributes.AgeCategory;
import Village.LycanthropeRessources.Attributes.DominationRank;
import Village.LycanthropeRessources.Attributes.HowlType;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class LycanthropeDomainTest {

    @Test
    void ageCategoryFromAgeBoundariesNextAndLabels() {
        assertEquals(AgeCategory.YOUNG, AgeCategory.fromAge(0));
        assertEquals(AgeCategory.YOUNG, AgeCategory.fromAge(2));
        assertEquals(AgeCategory.ADULT, AgeCategory.fromAge(3));
        assertEquals(AgeCategory.ADULT, AgeCategory.fromAge(10));
        assertEquals(AgeCategory.OLD, AgeCategory.fromAge(11));
        assertEquals(AgeCategory.OLD, AgeCategory.fromAge(40));

        assertEquals(AgeCategory.ADULT, AgeCategory.YOUNG.next());
        assertEquals(AgeCategory.OLD, AgeCategory.ADULT.next());
        assertEquals(AgeCategory.OLD, AgeCategory.OLD.next());

        assertEquals("young", AgeCategory.YOUNG.getLabel());
        assertEquals("adult", AgeCategory.ADULT.getLabel());
        assertEquals("old", AgeCategory.OLD.getLabel());
        assertEquals("adult", AgeCategory.ADULT.toString());
    }

    @Test
    void dominationRankOrderingScoresAndTransitions() {
        assertTrue(DominationRank.ALPHA.dominates(DominationRank.BETA));
        assertTrue(DominationRank.BETA.dominates(DominationRank.OMEGA));
        assertFalse(DominationRank.ALPHA.dominates(DominationRank.ALPHA));
        assertFalse(DominationRank.OMEGA.dominates(DominationRank.ALPHA));
        assertFalse(DominationRank.ALPHA.dominates(null));

        assertEquals(5, DominationRank.ALPHA.getLevelScore());
        assertEquals(4, DominationRank.BETA.getLevelScore());
        assertEquals(3, DominationRank.GAMMA.getLevelScore());
        assertEquals(2, DominationRank.DELTA.getLevelScore());
        assertEquals(1, DominationRank.OMEGA.getLevelScore());

        assertEquals(DominationRank.BETA, DominationRank.ALPHA.nextLower());
        assertEquals(DominationRank.OMEGA, DominationRank.DELTA.nextLower());
        assertEquals(DominationRank.OMEGA, DominationRank.OMEGA.nextLower());

        assertEquals(DominationRank.ALPHA, DominationRank.ALPHA.nextHigher());
        assertEquals(DominationRank.ALPHA, DominationRank.BETA.nextHigher());
        assertEquals(DominationRank.DELTA, DominationRank.OMEGA.nextHigher());

        assertEquals("α", DominationRank.ALPHA.getSymbol());
        assertEquals("ω", DominationRank.OMEGA.toString());
    }

    @Test
    void howlTypeLabelsAndToString() {
        assertEquals("Pack belonging", HowlType.PACK_BELONGING.getLabel());
        assertEquals("Domination", HowlType.DOMINATION.getLabel());
        assertEquals("Submission", HowlType.SUBMISSION.getLabel());
        assertEquals("Aggression", HowlType.AGGRESSION.getLabel());
        assertEquals("Domination", HowlType.DOMINATION.toString());
    }

    @Test
    void howlCapturesEmitterPackResponseAndFormatsToString() {
        Lycanthrope lone = new Lycanthrope("Fenrir", Gender.MALE, 5, 10, 10, 50, AgeCategory.ADULT, 20, 1.0);
        Howl loneHowl = new Howl(lone, HowlType.AGGRESSION, false);

        assertSame(lone, loneHowl.getEmitter());
        assertEquals(HowlType.AGGRESSION, loneHowl.getType());
        assertNull(loneHowl.getPack());
        assertFalse(loneHowl.isResponse());
        assertTrue(loneHowl.toString().contains("Aggression"));
        assertTrue(loneHowl.toString().contains("initial"));
        assertTrue(loneHowl.toString().contains("Fenrir"));
        assertTrue(loneHowl.toString().contains("loner"));

        Pack pack = new Pack("MoonPack", List.of(lone));
        Howl packResponse = new Howl(lone, HowlType.PACK_BELONGING, true);
        assertSame(pack, packResponse.getPack());
        assertTrue(packResponse.isResponse());
        assertTrue(packResponse.toString().contains("response"));
        assertTrue(packResponse.toString().contains("MoonPack"));

        Howl nullEmitterHowl = new Howl(null, HowlType.SUBMISSION, false);
        assertNull(nullEmitterHowl.getEmitter());
        assertNull(nullEmitterHowl.getPack());
        assertTrue(nullEmitterHowl.toString().contains("unknown"));
        assertDoesNotThrow(nullEmitterHowl::displayCharacteristics);
    }

    @Test
    void alphaCoupleProducesValidYoungDeltaPupsAndFormatsToString() {
        Lycanthrope male = new Lycanthrope("AlphaM", Gender.MALE, 5, 10, 10, 50, AgeCategory.ADULT, 25, 1.0);
        Lycanthrope female = new Lycanthrope("AlphaF", Gender.FEMALE, 5, 10, 10, 50, AgeCategory.ADULT, 22, 1.0);
        AlphaCouple couple = new AlphaCouple(male, female);

        assertSame(male, couple.getMale());
        assertSame(female, couple.getFemale());
        assertEquals("Couple α [AlphaM & AlphaF]", couple.toString());
        assertDoesNotThrow(couple::displayCharacteristics);

        List<Lycanthrope> pups = couple.reproduce();
        assertTrue(pups.size() >= 1 && pups.size() <= 7);

        Set<String> names = new HashSet<>();
        for (Lycanthrope pup : pups) {
            assertTrue(pup.getName().startsWith("Young-"));
            assertTrue(names.add(pup.getName()));
            assertEquals(0, pup.getAge());
            assertEquals(AgeCategory.YOUNG, pup.getAgeCategory());
            assertEquals(DominationRank.DELTA, pup.getRank());
            assertTrue(pup.getStrength() >= 1 && pup.getStrength() <= 11);
            assertTrue(pup.getImpetuosityFactor() >= 0.7 && pup.getImpetuosityFactor() <= 1.3);
            assertTrue(pup.isAlive());
            assertFalse(pup.isResting());
        }
    }
}
