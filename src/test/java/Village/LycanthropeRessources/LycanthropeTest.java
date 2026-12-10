package Village.LycanthropeRessources;

import Village.Character.Attributes.Gender;
import Village.Character.Types.ChristmasElf;
import Village.Character.Types.Lycanthrope;
import Village.LycanthropeRessources.Attributes.AgeCategory;
import Village.LycanthropeRessources.Attributes.DominationRank;
import Village.LycanthropeRessources.Attributes.HowlType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class LycanthropeTest {

    private Lycanthrope wolf(String name, Gender gender, int age, AgeCategory category, int strength, double impetuosity) {
        return new Lycanthrope(name, gender, age, 10, 10, 50, category, strength, impetuosity);
    }

    @Test
    void constructorClampsValuesDerivesAgeCategoryAndInitializesState() {
        Lycanthrope derived = new Lycanthrope("Luna", Gender.FEMALE, 2, 10, 10, 50, null, -5, 0.0);

        assertEquals(AgeCategory.YOUNG, derived.getAgeCategory());
        assertEquals(1, derived.getStrength());
        assertEquals(0.1, derived.getImpetuosityFactor(), 1e-9);
        assertEquals(0, derived.getDominationFactor());
        assertNull(derived.getRank());
        assertNull(derived.getPack());
        assertTrue(derived.isSolitary());
        assertFalse(derived.isResting());
        assertTrue(derived.canHear());
        assertFalse(derived.hasFailedAlphaChallenge());

        derived.setStrength(0);
        assertEquals(1, derived.getStrength());
        derived.setImpetuosityFactor(-2.0);
        assertEquals(0.1, derived.getImpetuosityFactor(), 1e-9);
    }

    @Test
    void getLevelCombinesStrengthDominationFactorAndRankBonus() {
        Lycanthrope l = wolf("Grey", Gender.MALE, 5, AgeCategory.ADULT, 20, 1.0);
        assertEquals(20, l.getLevel());

        l.setDominationFactor(3);
        assertEquals(26, l.getLevel());

        l.setRank(DominationRank.ALPHA); // score 5 * 2 = 10
        assertEquals(36, l.getLevel());

        l.setRank(DominationRank.OMEGA); // score 1 * 2 = 2
        l.setDominationFactor(-1);
        assertEquals(20, l.getLevel());
    }

    @Test
    void howlAndHearHowlRespectPackStateRestingAndHowlTypes() {
        Lycanthrope alpha = wolf("Alpha", Gender.MALE, 5, AgeCategory.ADULT, 25, 1.0);
        Lycanthrope beta = wolf("Beta", Gender.FEMALE, 5, AgeCategory.ADULT, 20, 1.0);
        Lycanthrope restingMate = wolf("Sleepy", Gender.MALE, 4, AgeCategory.ADULT, 18, 1.0);
        Lycanthrope loner = wolf("Loner", Gender.MALE, 4, AgeCategory.ADULT, 18, 1.0);
        Pack pack = new Pack("SnowPack", List.of(alpha, beta, restingMate));

        restingMate.rest();
        assertFalse(restingMate.canHear());
        assertNull(restingMate.howl(HowlType.PACK_BELONGING, List.of(alpha)));

        Howl defaultHowl = alpha.howl(null, List.of(beta, restingMate, alpha));
        assertNotNull(defaultHowl);
        assertEquals(HowlType.PACK_BELONGING, defaultHowl.getType());
        assertFalse(defaultHowl.isResponse());
        assertSame(pack, defaultHowl.getPack());

        // Same pack active listener always returns a PACK_BELONGING response
        Howl betaResponse = beta.hearHowl(defaultHowl);
        assertNotNull(betaResponse);
        assertTrue(betaResponse.isResponse());
        assertEquals(HowlType.PACK_BELONGING, betaResponse.getType());
        assertSame(beta, betaResponse.getEmitter());

        // Does not respond to self, null, resting, response howls, non-PACK_BELONGING, or solitary
        assertNull(alpha.hearHowl(defaultHowl));
        assertNull(beta.hearHowl(null));
        assertNull(restingMate.hearHowl(defaultHowl));
        assertNull(beta.hearHowl(betaResponse));
        assertNull(loner.hearHowl(defaultHowl));

        Howl dominationHowl = alpha.howl(HowlType.DOMINATION, List.of(beta));
        assertNotNull(dominationHowl);
        assertNull(beta.hearHowl(dominationHowl));

        alpha.setAlive(false);
        assertFalse(alpha.canHear());
        assertNull(alpha.howl(HowlType.PACK_BELONGING, List.of(beta)));
    }

    @Test
    void considersInferiorOrEqualUsesStrengthTimesImpetuosity() {
        Lycanthrope cautious = wolf("Cautious", Gender.MALE, 5, AgeCategory.ADULT, 10, 1.0);
        Lycanthrope bold = wolf("Bold", Gender.MALE, 5, AgeCategory.ADULT, 10, 1.5);
        Lycanthrope target = wolf("Target", Gender.MALE, 5, AgeCategory.ADULT, 15, 1.0);

        assertFalse(cautious.considersInferiorOrEqual(null));
        assertFalse(cautious.considersInferiorOrEqual(target));
        assertTrue(bold.considersInferiorOrEqual(target));
    }

    @Test
    void attemptDominationEnforcesGuardsAndSwapsRanksOnSuccess() {
        Lycanthrope alphaM = wolf("AlphaM", Gender.MALE, 6, AgeCategory.ADULT, 40, 1.0);
        Lycanthrope alphaF = wolf("AlphaF", Gender.FEMALE, 6, AgeCategory.ADULT, 38, 1.0);
        Lycanthrope sub1 = wolf("Sub1", Gender.MALE, 5, AgeCategory.ADULT, 30, 1.0);
        Lycanthrope sub2 = wolf("Sub2", Gender.MALE, 5, AgeCategory.ADULT, 20, 2.0);
        Lycanthrope outsider = wolf("Outsider", Gender.MALE, 5, AgeCategory.ADULT, 5, 1.0);
        Pack pack = new Pack("Clan", List.of(alphaM, alphaF, sub1, sub2));

        // Guard checks
        assertFalse(sub2.attemptDomination(null));
        assertFalse(sub2.attemptDomination(sub2));
        assertFalse(sub2.attemptDomination(outsider));
        assertFalse(sub2.attemptDomination(alphaF)); // Alpha female cannot be dominated

        sub2.rest();
        assertFalse(sub2.attemptDomination(sub1));
        sub2.activate();

        // Give sub2 higher level via dominationFactor so sub2 (GAMMA) beats sub1 (BETA)
        sub2.setDominationFactor(10);
        DominationRank sub1RankBefore = sub1.getRank();
        DominationRank sub2RankBefore = sub2.getRank();
        assertTrue(sub2RankBefore.ordinal() > sub1RankBefore.ordinal());

        assertTrue(sub2.attemptDomination(sub1));
        assertEquals(sub1RankBefore, sub2.getRank());
        assertEquals(sub2RankBefore, sub1.getRank());
        assertEquals(11, sub2.getDominationFactor());
        assertEquals(-1, sub1.getDominationFactor());

        // Dominating a lower-ranked member does not swap ranks down
        assertTrue(sub2.attemptDomination(sub1));
        assertEquals(sub1RankBefore, sub2.getRank());
        assertEquals(sub2RankBefore, sub1.getRank());

        // Dead target cannot be dominated
        sub1.setAlive(false);
        assertFalse(sub2.attemptDomination(sub1));
    }

    @Test
    void attemptDominationSucceedsAgainstOmegaRegardlessOfLevel() {
        Lycanthrope alphaM = wolf("AlphaM", Gender.MALE, 6, AgeCategory.ADULT, 40, 1.0);
        Lycanthrope alphaF = wolf("AlphaF", Gender.FEMALE, 6, AgeCategory.ADULT, 40, 1.0);
        Lycanthrope omega = wolf("Omega", Gender.MALE, 5, AgeCategory.ADULT, 10, 1.0);
        Lycanthrope challenger = wolf("Challenger", Gender.MALE, 5, AgeCategory.ADULT, 12, 1.0);
        Pack pack = new Pack("OmegaPack", List.of(alphaM, alphaF, omega, challenger));

        assertEquals(DominationRank.OMEGA, omega.getRank());
        // Boost omega's domination factor so its level exceeds challenger's level
        omega.setDominationFactor(10);
        assertTrue(omega.getLevel() > challenger.getLevel());

        assertTrue(challenger.attemptDomination(omega));
        assertEquals(1, challenger.getDominationFactor());
        assertEquals(9, omega.getDominationFactor());
    }

    @Test
    void alphaChallengeFailureBlocksRetryWhileSuccessConstitutesNewAlphaCouple() {
        Lycanthrope alphaM = wolf("AlphaM", Gender.MALE, 6, AgeCategory.ADULT, 30, 1.0);
        Lycanthrope alphaF = wolf("AlphaF", Gender.FEMALE, 6, AgeCategory.ADULT, 30, 1.0);
        Lycanthrope adultChallenger = wolf("AdultChallenger", Gender.MALE, 5, AgeCategory.ADULT, 25, 2.0);
        Lycanthrope femaleChallenger = wolf("FemaleChallenger", Gender.FEMALE, 5, AgeCategory.ADULT, 35, 2.0);
        Lycanthrope youngChallenger = wolf("YoungChallenger", Gender.MALE, 1, AgeCategory.YOUNG, 35, 2.0);
        Pack pack = new Pack("AlphaTest", List.of(alphaM, alphaF, adultChallenger, femaleChallenger, youngChallenger));

        // Female and young males cannot challenge the alpha male
        assertFalse(femaleChallenger.attemptDomination(alphaM));
        assertFalse(youngChallenger.attemptDomination(alphaM));

        // Adult male with lower level fails and gets failedAlphaChallenge = true
        assertFalse(adultChallenger.attemptDomination(alphaM));
        assertTrue(adultChallenger.hasFailedAlphaChallenge());
        assertEquals(-1, adultChallenger.getDominationFactor());

        // Even if boosted afterwards, failedAlphaChallenge blocks retrying alpha male
        adultChallenger.setDominationFactor(20);
        assertFalse(adultChallenger.attemptDomination(alphaM));

        // Resetting flag (or winning another domination) allows successful alpha challenge
        adultChallenger.setFailedAlphaChallenge(false);
        assertTrue(adultChallenger.attemptDomination(alphaM));
        assertFalse(adultChallenger.hasFailedAlphaChallenge());
        assertTrue(pack.isAlphaMale(adultChallenger));
        assertEquals(DominationRank.ALPHA, adultChallenger.getRank());
        assertNotEquals(DominationRank.ALPHA, alphaM.getRank());
    }

    @Test
    void ageUpTransitionsCategoriesAdjustsStrengthAndUpdatesAlphaCouple() {
        Lycanthrope young = wolf("Pup", Gender.MALE, 2, AgeCategory.YOUNG, 5, 1.0);
        young.ageUp(); // age 3 -> ADULT
        assertEquals(3, young.getAge());
        assertEquals(AgeCategory.ADULT, young.getAgeCategory());
        assertTrue(young.getStrength() >= 15);

        int adultStrength = young.getStrength();
        young.ageUp(); // age 4 -> stays ADULT, strength unchanged
        assertEquals(4, young.getAge());
        assertEquals(AgeCategory.ADULT, young.getAgeCategory());
        assertEquals(adultStrength, young.getStrength());

        Lycanthrope alphaM = wolf("AlphaM", Gender.MALE, 10, AgeCategory.ADULT, 25, 1.0);
        Lycanthrope alphaF = wolf("AlphaF", Gender.FEMALE, 6, AgeCategory.ADULT, 25, 1.0);
        Lycanthrope successorM = wolf("SuccessorM", Gender.MALE, 5, AgeCategory.ADULT, 20, 1.0);
        Pack pack = new Pack("AgingPack", List.of(alphaM, alphaF, successorM));

        alphaM.ageUp(); // age 11 -> OLD, strength drops by 3, successor becomes alpha male
        assertEquals(11, alphaM.getAge());
        assertEquals(AgeCategory.OLD, alphaM.getAgeCategory());
        assertEquals(22, alphaM.getStrength());
        assertTrue(pack.isAlphaMale(successorM));
        assertFalse(pack.isAlphaMale(alphaM));

        // Dead lycanthrope does not age
        alphaM.setAlive(false);
        alphaM.ageUp();
        assertEquals(11, alphaM.getAge());
    }

    @Test
    void leavePackSetAliveAndSpecialActionsBehaveCorrectly() {
        Lycanthrope alphaM = wolf("AlphaM", Gender.MALE, 6, AgeCategory.ADULT, 25, 1.0);
        Lycanthrope alphaF = wolf("AlphaF", Gender.FEMALE, 6, AgeCategory.ADULT, 25, 1.0);
        Lycanthrope backupM = wolf("BackupM", Gender.MALE, 5, AgeCategory.ADULT, 20, 1.0);
        Pack pack = new Pack("LeavePack", List.of(alphaM, alphaF, backupM));

        alphaM.setAlive(false);
        assertTrue(pack.isAlphaMale(backupM));

        backupM.leavePack();
        assertNull(backupM.getPack());
        assertNull(backupM.getRank());
        assertTrue(backupM.isSolitary());
        assertNull(pack.getAlphaCouple());

        // actFantastically increases magic by 10 clamped to 100
        backupM.setChristmasMagic(95);
        backupM.actFantastically();
        assertEquals(100, backupM.getChristmasMagic());
        assertDoesNotThrow(backupM::makeSound);
        assertDoesNotThrow(backupM::displayCharacteristics);
        assertTrue(backupM.toString().contains("BackupM"));
        assertTrue(backupM.toString().contains("pack=lone"));

        // transformToHuman does nothing when resting or dead
        backupM.rest();
        assertFalse(backupM.transformToHuman());
        assertEquals(100, backupM.getChristmasMagic());
        backupM.activate();

        ChristmasElf elf = new ChristmasElf("Buddy", Gender.MALE, 100, 10, 10, 50);
        backupM.rest();
        assertFalse(backupM.devour(elf));
        backupM.activate();
        assertFalse(backupM.devour(null));
        elf.setAlive(false);
        assertFalse(backupM.devour(elf));
    }
}
