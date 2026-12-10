package Village.Character;

import Village.Building.Attributes.CleanlinessLevel;
import Village.Building.Type.Shop;
import Village.Building.Type.Workshop;
import Village.Character.Attributes.Food;
import Village.Character.Attributes.Gender;
import Village.Character.Attributes.PrankType;
import Village.Character.Types.*;
import Village.LycanthropeRessources.Attributes.AgeCategory;
import Village.Exceptions.VillageException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CharacterTypesAndFactoryTest {

    @Test
    void childVisitorHasFunAndIsHumanoidEntertainable() {
        ChildVisitor child = new ChildVisitor("Lea", Gender.FEMALE, 9, 10, 10, 95);
        assertTrue(child instanceof Humanoid);
        child.haveFun();
        assertEquals(100, child.getChristmasMagic());
        assertDoesNotThrow(child::makeSound);
    }

    @Test
    void workerTypesHaveConsistentWorkingAndRestingStates() {
        ChristmasElf elf = new ChristmasElf("Elf", Gender.MALE, 100, 10, 10, 20);
        ChristmasFairy fairy = new ChristmasFairy("Fairy", Gender.FEMALE, 100, 10, 10, 20);
        PostalElf postal = new PostalElf("Postal", Gender.NON_BINARY, 100, 10, 10, 20);

        for (Humanoid h : List.of(elf, fairy, postal)) {
            var worker = (Village.Character.Capacities.Worker) h;
            assertFalse(worker.isWorking());
            worker.work();
            assertTrue(worker.isWorking());
            assertEquals(30, h.getChristmasMagic());

            worker.stopWorking();
            assertFalse(worker.isWorking());
            assertTrue(h.isResting());

            // Cannot start working while resting
            worker.work();
            assertFalse(worker.isWorking());
            assertDoesNotThrow(h::makeSound);
        }

        elf.actFantastically();
        assertEquals(40, elf.getChristmasMagic());
        fairy.actFantastically();
        assertEquals(40, fairy.getChristmasMagic());
        assertDoesNotThrow(() -> elf.performPrank(PrankType.MAGIC_MILK, List.of(), List.of()));
    }

    @Test
    void pranksterElfDecoratorDelegatesAndPerformsPranks() throws VillageException {
        assertThrows(NullPointerException.class, () -> new PranksterElfDecorator(null));

        ChristmasElf base = new ChristmasElf("Base", Gender.MALE, 80, 40, 30, 10);
        PranksterElfDecorator deco = new PranksterElfDecorator(base);
        assertSame(base, deco.unwrap());
        assertEquals("Base", deco.getName());
        assertEquals(Gender.MALE, deco.getGender());
        assertEquals(80, deco.getAge());

        deco.work();
        assertTrue(base.isWorking());
        assertTrue(deco.isWorking());
        deco.stopWorking();
        assertFalse(base.isWorking());
        assertTrue(base.isResting());
        deco.activate();
        assertFalse(base.isResting());
        deco.setRest();
        assertTrue(base.isResting());
        deco.activate();

        deco.actFantastically();
        assertEquals(30, base.getChristmasMagic());
        deco.setChristmasMagic(25);
        assertEquals(25, base.getChristmasMagic());
        deco.increaseMagic(5);
        assertEquals(30, deco.getChristmasMagic());
        deco.decreaseMagic(10);
        assertEquals(20, base.getChristmasMagic());

        deco.increaseFatigue(15);
        assertEquals(45, base.getFatigue());
        deco.decreaseFatigue(5);
        assertEquals(40, deco.getFatigue());
        deco.eatFood(Food.COOKIE);
        assertEquals(30, deco.getHunger());
        assertEquals(30, deco.getHunger());

        Workshop ws = new Workshop("WS", 100.0, 2, CleanlinessLevel.GOOD, true);
        deco.moveToBuiliding(ws);
        assertSame(ws, base.getOccupes());
        assertSame(ws, deco.getOccupes());

        ChristmasElf workingElf = new ChristmasElf("W", Gender.FEMALE, 50, 0, 0, 20);
        workingElf.work(); // magic = 30
        Reindeer aliveCreature = new Reindeer("R1", Gender.MALE, 4, 0, 0, 20);
        Reindeer deadCreature = new Reindeer("R2", Gender.FEMALE, 4, 0, 0, 20);
        deadCreature.setAlive(false);

        deco.performPrank(PrankType.ZIPLINE, List.of(workingElf), List.of(aliveCreature, deadCreature));
        assertEquals(70, base.getChristmasMagic());
        assertEquals(17, aliveCreature.getChristmasMagic());
        assertEquals(20, deadCreature.getChristmasMagic());

        assertDoesNotThrow(() -> deco.performPrank(null, List.of(), List.of()));
        assertDoesNotThrow(deco::makeSound);

        deco.witnessFatalEncounter();
        assertEquals(0, base.getChristmasMagic());
        deco.perceivePrank(PrankType.GOOGLY_EYES);
        assertEquals(3, base.getChristmasMagic());

        deco.setAlive(false);
        assertFalse(base.isAlive());
        assertFalse(deco.isAlive());
    }

    @Test
    void livingSnowmanMeltsIndoorsAndResetsOutdoors() throws VillageException {
        LivingSnowman snowman = new LivingSnowman("Olaf", Gender.NON_BINARY, 2, 0, 0, 20);
        snowman.actFantastically();
        assertEquals(30, snowman.getChristmasMagic());
        assertDoesNotThrow(snowman::makeSound);

        // Outdoors -> resets
        snowman.melt();
        assertTrue(snowman.isAlive());

        Shop shop = new Shop("Warm", 50.0, 2, CleanlinessLevel.GOOD, true);
        snowman.setOccupes(shop);
        for (int i = 0; i < 9; i++) {
            snowman.melt();
            assertTrue(snowman.isAlive());
        }
        snowman.melt();
        assertFalse(snowman.isAlive());

        snowman.setOccupes(null);
        snowman.melt(); // resets thresholds when outside
    }

    @Test
    void northernSpiritAndReindeerBehaveCorrectly() {
        NorthernSpirit spirit = new NorthernSpirit("Boreal", Gender.NON_BINARY, 300, 0, 0, 40);
        spirit.actFantastically();
        assertEquals(50, spirit.getChristmasMagic());
        assertDoesNotThrow(spirit::makeSound);

        Reindeer reindeer = new Reindeer("Dasher", Gender.MALE, 6, 0, 0, 10);
        assertDoesNotThrow(reindeer::makeSound);
    }

    @Test
    void characterFactoryCreatesAllSupportedTypesAndRejectsUnknown() {
        assertInstanceOf(ChristmasElf.class, CharacterFactory.createHumanoid("elf", "A", Gender.MALE, 10, 0, null, 0));
        assertInstanceOf(PostalElf.class, CharacterFactory.createHumanoid("POSTALELF", "B", Gender.FEMALE, 10, 0, null, 0));
        assertInstanceOf(ChristmasFairy.class, CharacterFactory.createHumanoid("Fairy", "C", Gender.FEMALE, 10, 0, null, 0));
        assertInstanceOf(ChildVisitor.class, CharacterFactory.createHumanoid("child", "D", Gender.MALE, 7, 0, null, 0));
        assertInstanceOf(PranksterElfDecorator.class, CharacterFactory.createHumanoid("PRANKSTERELF", "E", Gender.MALE, 10, 0, null, 0));
        assertThrows(IllegalArgumentException.class, () -> CharacterFactory.createHumanoid("UNKNOWN", "X", Gender.MALE, 10, 0, null, 0));

        assertInstanceOf(LivingSnowman.class, CharacterFactory.createCreature("snowman", "S", Gender.NON_BINARY, 1, 0, null, 0));
        Creature werewolf = CharacterFactory.createCreature("werewolf", "W", Gender.MALE, 5, 25, AgeCategory.ADULT, 1.5);
        Lycanthrope lycan = assertInstanceOf(Lycanthrope.class, werewolf);
        assertEquals(25, lycan.getStrength());
        assertEquals(AgeCategory.ADULT, lycan.getAgeCategory());
        assertEquals(1.5, lycan.getImpetuosityFactor());
        assertInstanceOf(NorthernSpirit.class, CharacterFactory.createCreature("NORTHERNSPIRIT", "N", Gender.NON_BINARY, 100, 0, null, 0));
        assertInstanceOf(Reindeer.class, CharacterFactory.createCreature("reindeer", "R", Gender.MALE, 4, 0, null, 0));
        assertThrows(IllegalArgumentException.class, () -> CharacterFactory.createCreature("DRAGON", "X", Gender.MALE, 10, 0, null, 0));
    }

    @Test
    void pranksterElfDecoratorDelegatesLifecycleAndHungerMethods() {
        ChristmasElf base = new ChristmasElf("Base", Gender.MALE, 80, 10, 20, 50);
        PranksterElfDecorator deco = new PranksterElfDecorator(base);

        deco.setHunger(50);
        assertEquals(50, base.getHunger());
        assertEquals(50, deco.getHunger());

        deco.increaseHunger(35);
        assertEquals(85, base.getHunger());
        assertTrue(deco.isStarving());

        deco.decreaseHunger(15);
        assertEquals(70, base.getHunger());
        assertFalse(deco.isStarving());

        base.increaseFatigue(65); // fatigue = 85
        assertTrue(deco.isExhausted());

        deco.setGender(Gender.NON_BINARY);
        assertEquals(Gender.NON_BINARY, base.getGender());

        assertTrue(deco.compareTo(base));
        assertEquals(base.toString(), deco.toString());

        deco.passTime();
        assertEquals(90, base.getFatigue());
        assertEquals(75, base.getHunger());
        assertEquals(48, base.getChristmasMagic());

        base.increaseFatigue(10); // fatigue = 100
        deco.die();
        assertFalse(base.isAlive());
        assertFalse(deco.isAlive());
    }
}
