package Village.Character;

import Village.Building.Attributes.CleanlinessLevel;
import Village.Building.Type.Reserve;
import Village.Building.Type.Shop;
import Village.Building.Type.Workshop;
import Village.Character.Attributes.Food;
import Village.Character.Attributes.Gender;
import Village.Character.Attributes.PrankType;
import Village.Character.Types.SantaClausSingleton;
import Village.Character.Exceptions.CharacterRestingException;
import Village.Character.Exceptions.CharacterWorkingException;
import Village.Character.Types.ChildVisitor;
import Village.Character.Types.ChristmasElf;
import Village.Character.Types.Reindeer;
import Village.Building.Exceptions.MaintenanceException;
import Village.Building.Exceptions.UnauthorizedException;
import Village.Exceptions.VillageException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CharacterTest {

    @Test
    void characterConstructorValidAndInvalidArguments() {
        ChristmasElf valid = new ChristmasElf("Buddy", Gender.MALE, 120, 40, 30, 50);
        assertEquals("Buddy", valid.getName());
        assertEquals(Gender.MALE, valid.getGender());
        assertEquals(120, valid.getAge());
        assertEquals(40, valid.getHunger());
        assertEquals(30, valid.getFatigue());
        assertEquals(50, valid.getChristmasMagic());
        assertTrue(valid.isAlive());
        assertFalse(valid.isResting());

        ChristmasElf invalid = new ChristmasElf(null, Gender.MALE, -1, 101, -5, 150);
        assertNull(invalid.getName());
        assertNull(invalid.getGender());
        assertEquals(0, invalid.getAge());
    }

    @Test
    void eatFoodRestActivateMagicFatigueAgeAndAliveBehaviors() {
        ChristmasElf elf = new ChristmasElf("Lutin", Gender.NON_BINARY, 10, 50, 20, 50);

        elf.eatFood(Food.COOKIE);
        assertEquals(40, elf.getHunger());
        assertEquals(21, elf.getFatigue());
        elf.eatFood(Food.CANDY_CANE);
        assertEquals(0, elf.getHunger());
        assertEquals(22, elf.getFatigue());
        assertDoesNotThrow(() -> elf.eatFood(null));
        assertEquals(0, elf.getHunger());
        assertEquals(22, elf.getFatigue());

        elf.rest();
        assertTrue(elf.isResting());
        elf.activate();
        assertFalse(elf.isResting());

        elf.increaseMagic(80);
        assertEquals(100, elf.getChristmasMagic());
        elf.increaseMagic(-10);
        assertEquals(100, elf.getChristmasMagic());
        elf.decreaseMagic(-10);
        assertEquals(100, elf.getChristmasMagic());
        elf.decreaseMagic(150);
        assertEquals(0, elf.getChristmasMagic());
        elf.setChristmasMagic(42);
        assertEquals(42, elf.getChristmasMagic());
        elf.setChristmasMagic(-10);
        assertEquals(0, elf.getChristmasMagic());
        elf.setChristmasMagic(200);
        assertEquals(100, elf.getChristmasMagic());

        elf.increaseFatigue(90);
        assertEquals(100, elf.getFatigue());
        elf.increaseFatigue(-5);
        assertEquals(100, elf.getFatigue());
        elf.decreaseFatigue(35);
        assertEquals(65, elf.getFatigue());
        elf.decreaseFatigue(0);
        assertEquals(65, elf.getFatigue());

        elf.setAge(-3);
        assertEquals(0, elf.getAge());
        elf.setAge(25);
        assertEquals(25, elf.getAge());

        elf.setHunger(50);
        elf.setAlive(false);
        assertFalse(elf.isAlive());
        elf.eatFood(Food.COOKIE);
        assertEquals(50, elf.getHunger());
        elf.rest();
        assertFalse(elf.isResting());
    }

    @Test
    void characterLifecyclePassTimeHungerAndDeathBehaviors() {
        ChristmasElf elf = new ChristmasElf("Cycle", Gender.MALE, 30, 10, 10, 50);

        elf.setGender(Gender.FEMALE);
        assertEquals(Gender.FEMALE, elf.getGender());
        assertTrue(elf.toString().contains("Cycle"));
        assertTrue(elf.toString().contains(" the "));
        assertTrue(elf.toString().contains("ChristmasElf"));

        elf.increaseHunger(20);
        assertEquals(30, elf.getHunger());
        elf.increaseHunger(-5);
        assertEquals(30, elf.getHunger());
        elf.decreaseHunger(10);
        assertEquals(20, elf.getHunger());
        elf.decreaseHunger(0);
        assertEquals(20, elf.getHunger());
        elf.setHunger(150);
        assertEquals(100, elf.getHunger());
        elf.setHunger(-10);
        assertEquals(0, elf.getHunger());

        // Mode actif : +5 fatigue, +5 faim
        elf.passTime();
        assertEquals(15, elf.getFatigue());
        assertEquals(5, elf.getHunger());
        assertEquals(50, elf.getChristmasMagic());

        // Mode repos : -10 fatigue, +2 faim et réveil auto quand fatigue == 0
        elf.rest();
        elf.passTime();
        assertEquals(5, elf.getFatigue());
        assertEquals(7, elf.getHunger());
        assertTrue(elf.isResting());
        elf.passTime();
        assertEquals(0, elf.getFatigue());
        assertEquals(9, elf.getHunger());
        assertFalse(elf.isResting());

        // Seuils famine / épuisement et perte de magie (> 80)
        elf.setHunger(80);
        assertTrue(elf.isStarving());
        elf.increaseFatigue(80);
        assertTrue(elf.isExhausted());
        elf.passTime(); // hunger=85, fatigue=85 -> magie -2
        assertEquals(48, elf.getChristmasMagic());

        // Mort à 100 puis no-op de passTime()
        elf.setHunger(100);
        elf.die();
        assertFalse(elf.isAlive());
        int fatigueAtDeath = elf.getFatigue();
        elf.passTime();
        assertEquals(fatigueAtDeath, elf.getFatigue());
    }

    @Test
    void moveToBuildingIsAtomicAndRejectsInvalidTargets() throws VillageException {
        Workshop workshop = new Workshop("Atelier", 100.0, 1, CleanlinessLevel.GOOD, true);
        Shop shop = new Shop("Boutique", 80.0, 1, CleanlinessLevel.GOOD, true);
        Shop closedShop = new Shop("Fermée", 80.0, 1, CleanlinessLevel.GOOD, false);
        ChristmasElf elf = new ChristmasElf("Mover", Gender.FEMALE, 80, 10, 10, 30);

        assertDoesNotThrow(() -> elf.moveToBuiliding(null));
        assertNull(elf.getOccupes());

        elf.moveToBuiliding(workshop);
        assertSame(workshop, elf.getOccupes());
        assertEquals(1, workshop.getOccupantsCount());

        // Refused move must preserve existing building occupancy
        assertThrows(UnauthorizedException.class, () -> elf.moveToBuiliding(closedShop));
        assertSame(workshop, elf.getOccupes());
        assertEquals(1, workshop.getOccupantsCount());

        elf.moveToBuiliding(shop);
        assertSame(shop, elf.getOccupes());
        assertEquals(0, workshop.getOccupantsCount());
        assertEquals(1, shop.getOccupantsCount());
    }

    @Test
    void compareToHandlesNullIdentityEqualAndDifferentCharacters() {
        ChristmasElf a = new ChristmasElf("Same", Gender.MALE, 10, 20, 30, 40);
        ChristmasElf b = new ChristmasElf("Same", Gender.MALE, 10, 20, 30, 40);
        ChristmasElf diff = new ChristmasElf("Other", Gender.MALE, 10, 20, 30, 40);

        assertFalse(a.compareTo(null));
        assertTrue(a.compareTo(a));
        assertTrue(a.compareTo(b));
        assertFalse(a.compareTo(diff));

        b.rest();
        assertFalse(a.compareTo(b));
    }

    @Test
    void humanoidBehaviorsWorkProperly() {
        ChristmasElf elf = new ChristmasElf("Hum", Gender.MALE, 50, 10, 10, 50);
        elf.perceivePrank(PrankType.GOOGLY_EYES);
        assertEquals(53, elf.getChristmasMagic());
        assertDoesNotThrow(() -> elf.perceivePrank(null));

        elf.work(); // working = true, magic = 63
        assertTrue(elf.isWorking());
        elf.perceivePrank(PrankType.ZIPLINE);
        assertEquals(63, elf.getChristmasMagic()); // ignored while working
        elf.setRest(); // ignored while working
        assertFalse(elf.isResting());

        elf.stopWorking(); // working = false, resting = true
        assertFalse(elf.isWorking());
        assertTrue(elf.isResting());

        elf.activate();
        elf.setRest();
        assertTrue(elf.isResting());

        elf.witnessFatalEncounter();
        assertEquals(0, elf.getChristmasMagic());
    }

    @Test
    void creaturePerceivePrankAndDevourDeterministicAndInvariantChecks() {
        Reindeer reindeer = new Reindeer("Comet", Gender.MALE, 5, 10, 10, 50);
        ChildVisitor child = new ChildVisitor("Tim", Gender.MALE, 7, 10, 10, 20);

        reindeer.perceivePrank(PrankType.SOCK_SOUP);
        assertEquals(48, reindeer.getChristmasMagic());

        assertFalse(reindeer.devour(null));

        reindeer.rest();
        assertFalse(reindeer.devour(child));
        assertTrue(child.isAlive());
        reindeer.activate();

        child.setAlive(false);
        assertFalse(reindeer.devour(child));

        ChildVisitor aliveTarget = new ChildVisitor("Sam", Gender.MALE, 7, 10, 10, 20);
        boolean devoured = reindeer.devour(aliveTarget);
        assertEquals(!aliveTarget.isAlive(), devoured);
    }

    @Test
    void attributesEnumsAndCharacterExceptionsExposeExpectedValues() {
        assertEquals(10, Food.COOKIE.getFoodValue());
        assertFalse(Food.COOKIE.isTreat());
        assertTrue(Food.CANDY_CANE.isTreat());
        assertEquals(100, Food.CANDY_CANE.getFoodValue());
        assertNotNull(Food.randomFood());

        assertEquals("M", Gender.MALE.getSex());
        assertEquals("F", Gender.FEMALE.getSex());
        assertEquals("N-B", Gender.NON_BINARY.getSex());

        assertEquals(1, PrankType.MAGIC_MILK.getMagicValue());
        assertEquals("lait magique", PrankType.MAGIC_MILK.getPrankName());
        assertEquals(3, PrankType.ZIPLINE.getMagicValue());

        CharacterRestingException restEx = new CharacterRestingException("resting");
        assertEquals("resting", restEx.getMessage());
        CharacterWorkingException workEx = new CharacterWorkingException("working");
        assertEquals("working", workEx.getMessage());
    }

    @Test
    void santaClausSingletonActionBudgetInspectMaintainAndTransfer() throws VillageException {
        SantaClausSingleton santa = SantaClausSingleton.getInstance();
        assertSame(SantaClausSingleton.SANTA_CLAUS, santa);
        santa.resetActions();
        assertTrue(santa.canAct());
        assertEquals(3, santa.getActionsLeft());

        Workshop src = new Workshop("Src", 100.0, 2, CleanlinessLevel.FAIR, true);
        Shop dest = new Shop("Dest", 100.0, 2, CleanlinessLevel.GOOD, true);
        ChristmasElf elf = new ChristmasElf("Helper", Gender.MALE, 90, 10, 10, 20);

        // inspect() est gratuit et tolère null
        assertEquals("Bâtiment inconnu", santa.inspect(null));
        assertTrue(santa.inspect(src).contains("Src"));
        assertEquals(3, santa.getActionsLeft());

        // maintainBuilding()
        assertFalse(santa.maintainBuilding(null));
        assertEquals(3, santa.getActionsLeft());
        assertTrue(santa.maintainBuilding(src));
        assertEquals(CleanlinessLevel.GOOD, src.getCleanliness());
        assertEquals(2, santa.getActionsLeft());
        assertThrows(MaintenanceException.class, () -> santa.maintainBuilding(src));

        // transferCharacter() depuis l'extérieur puis entre bâtiments
        assertFalse(santa.transferCharacter(null, dest));
        assertFalse(santa.transferCharacter(elf, null));
        assertTrue(santa.transferCharacter(elf, src));
        assertSame(src, elf.getOccupes());
        assertEquals(1, src.getOccupantsCount());
        assertEquals(1, santa.getActionsLeft());

        // Même bâtiment -> false sans consommer d'action
        assertFalse(santa.transferCharacter(elf, src));
        assertEquals(1, santa.getActionsLeft());

        // Destination qui refuse le type/accès via canAdmit() -> false sans consommer d'action
        Reserve reserve = new Reserve("Res", 50.0, 10);
        assertFalse(santa.transferCharacter(elf, reserve));
        assertEquals(1, santa.getActionsLeft());

        // Destination fermée mais canAdmit() == true -> admit() lève UnauthorizedException sans consommer d'action
        dest.close();
        assertThrows(UnauthorizedException.class, () -> santa.transferCharacter(elf, dest));
        assertEquals(1, santa.getActionsLeft());

        dest.open();
        assertTrue(santa.transferCharacter(elf, dest));
        assertSame(dest, elf.getOccupes());
        assertEquals(0, src.getOccupantsCount());
        assertEquals(1, dest.getOccupantsCount());
        assertEquals(0, santa.getActionsLeft());
        assertFalse(santa.canAct());

        // Sans action restante, les opérations retournent false
        assertFalse(santa.maintainBuilding(dest));
        assertFalse(santa.transferCharacter(elf, src));
    }

    @Test
    void santaClausSingletonFeedReserveBoostMagicAndEndTurn() throws VillageException {
        SantaClausSingleton santa = SantaClausSingleton.getInstance();
        santa.resetActions();

        Reserve reserve = new Reserve("Res", 50.0, 20);
        ChristmasElf elf = new ChristmasElf("Elf", Gender.FEMALE, 70, 10, 10, 30);

        // feedReserve()
        assertFalse(santa.feedReserve(null, Food.COOKIE, 2));
        assertFalse(santa.feedReserve(reserve, null, 2));
        assertFalse(santa.feedReserve(reserve, Food.COOKIE, 0));
        assertEquals(3, santa.getActionsLeft());

        assertTrue(santa.feedReserve(reserve, Food.COOKIE, 5));
        assertEquals(5, reserve.getFoodQuantity(Food.COOKIE));
        assertEquals(2, santa.getActionsLeft());

        // boostMagic()
        assertFalse(santa.boostMagic(null, 10));
        assertFalse(santa.boostMagic(elf, 0));
        elf.setAlive(false);
        assertFalse(santa.boostMagic(elf, 10));
        elf.setAlive(true);
        assertEquals(2, santa.getActionsLeft());

        assertTrue(santa.boostMagic(elf, 15));
        assertEquals(45, elf.getChristmasMagic());
        assertEquals(1, santa.getActionsLeft());

        // endTurn() épuise le quota et bloque les actions suivantes
        santa.endTurn();
        assertEquals(0, santa.getActionsLeft());
        assertFalse(santa.canAct());
        assertFalse(santa.feedReserve(reserve, Food.CANDY, 1));
        assertFalse(santa.boostMagic(elf, 10));

        santa.resetActions();
        assertEquals(3, santa.getActionsLeft());
    }
}
