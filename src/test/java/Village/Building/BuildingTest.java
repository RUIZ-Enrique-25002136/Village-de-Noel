package Village.Building;

import Village.Building.Type.*;
import Village.Character.Attributes.Food;
import Village.Character.Attributes.Gender;
import Village.Character.Types.*;
import Village.exceptions.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class BuildingTest {

    @Test
    void buildingConstructorValidatesArguments() {
        assertThrows(IllegalArgumentException.class,
                () -> new Workshop(null, 50.0, 5, CleanlinessLevel.GOOD, true));
        assertThrows(IllegalArgumentException.class,
                () -> new Workshop("   ", 50.0, 5, CleanlinessLevel.GOOD, true));
        assertThrows(IllegalArgumentException.class,
                () -> new Workshop("W", -1.0, 5, CleanlinessLevel.GOOD, true));
        assertThrows(IllegalArgumentException.class,
                () -> new Workshop("W", Double.NaN, 5, CleanlinessLevel.GOOD, true));
        assertThrows(IllegalArgumentException.class,
                () -> new Workshop("W", 50.0, -1, CleanlinessLevel.GOOD, true));
    }

    @Test
    void buildingOpenCloseAndBidirectionalSync() throws VillageException {
        Workshop workshop = new Workshop("Toy Workshop", 100.0, 1, CleanlinessLevel.GOOD, false);
        Shop shop = new Shop("Toy Shop", 80.0, 2, CleanlinessLevel.GOOD);
        ChristmasElf elf = new ChristmasElf("Buddy", Gender.MALE, 120, 30, 10, 40);

        assertFalse(workshop.isOpen());
        assertThrows(UnauthorizedException.class, () -> workshop.admit(elf));

        workshop.open();
        assertTrue(workshop.isOpen());
        workshop.admit(elf);
        assertEquals(workshop, elf.getOccupes());
        assertEquals(1, workshop.getOccupantsCount());

        // Transferring to another building removes from the previous one
        shop.setOpen(true);
        shop.admit(elf);
        assertEquals(shop, elf.getOccupes());
        assertEquals(0, workshop.getOccupantsCount());
        assertEquals(1, shop.getOccupantsCount());

        // Removing clears Character.occupes
        assertTrue(shop.remove(elf));
        assertNull(elf.getOccupes());

        shop.close();
        assertFalse(shop.isOpen());
        assertThrows(UnauthorizedException.class, () -> shop.admit(elf));
    }

    @Test
    void playgroundIsPublicRespectsOpenAndDeterioratesByDirtRate() throws VillageException {
        Playground closedPg = new Playground("Closed Park", 100.0, 5, CleanlinessLevel.GOOD, false);
        ChildVisitor child = new ChildVisitor("Alice", Gender.FEMALE, 8, 20, 10, 30);
        assertThrows(UnauthorizedException.class, () -> closedPg.admit(child));

        Playground openPg = new Playground("Snow Park", 120.0, 5, CleanlinessLevel.GOOD, true, 2);
        assertEquals(2, openPg.getDirtRate());
        openPg.admit(child);
        openPg.performActivities();
        assertEquals(CleanlinessLevel.POOR, openPg.getCleanliness());
        assertEquals(40, child.getChristmasMagic());

        assertThrows(MaintenanceException.class, openPg::performActivities);
    }

    @Test
    void reserveValidatesNullOverflowAndUnmodifiableStock() throws VillageException {
        Reserve reserve = new Reserve("Main Reserve", 80.0, 10);
        assertThrows(UnauthorizedException.class, () -> reserve.addFood(null, 2));
        assertThrows(UnauthorizedException.class, () -> reserve.addFood(Food.COOKIE, 0));
        assertThrows(BuildingFullException.class, () -> reserve.addFood(Food.COOKIE, Integer.MAX_VALUE));

        reserve.addFood(Food.COOKIE, 5);
        assertEquals(5, reserve.getTotalFoodCount());
        assertTrue(reserve.hasFood(Food.COOKIE, 5));
        assertFalse(reserve.hasFood(null, 1));

        Map<Food, Integer> stockView = reserve.getStock();
        assertThrows(UnsupportedOperationException.class, () -> stockView.put(Food.CANDY, 1));

        reserve.consumeFood(Food.COOKIE, 3);
        assertEquals(2, reserve.getFoodQuantity(Food.COOKIE));
        assertThrows(InsufficientFoodException.class, () -> reserve.consumeFood(Food.COOKIE, 5));
        assertThrows(MaintenanceException.class, reserve::maintain);
    }

    @Test
    void confectioneryNullGuardsAndAtomicReserveConsumption() throws VillageException {
        Confectionery confectionery = new Confectionery("Sweet Spot", 60.0, 3, CleanlinessLevel.GOOD, true, Food.COOKIE);
        Reserve reserve = new Reserve("Reserve", 50.0, 10);
        ChristmasElf elf1 = new ChristmasElf("E1", Gender.MALE, 100, 50, 10, 20);
        ChristmasElf elf2 = new ChristmasElf("E2", Gender.FEMALE, 100, 50, 10, 20);

        confectionery.admit(elf1);
        confectionery.admit(elf2);

        assertThrows(UnauthorizedException.class, () -> confectionery.serve(elf1, null));
        assertThrows(UnauthorizedException.class, () -> confectionery.feedOccupants((Food) null));
        assertThrows(UnauthorizedException.class, () -> confectionery.feedOccupants(null, Food.COOKIE));
        assertThrows(UnauthorizedException.class, () -> confectionery.feedOccupants(reserve, null));

        // Only 1 cookie in reserve, 2 occupants -> atomic failure, 0 consumed, hunger unchanged
        reserve.addFood(Food.COOKIE, 1);
        assertThrows(InsufficientFoodException.class, () -> confectionery.feedOccupants(reserve, Food.COOKIE));
        assertEquals(1, reserve.getFoodQuantity(Food.COOKIE));
        assertEquals(50, elf1.getHunger());
        assertEquals(50, elf2.getHunger());
        assertEquals(CleanlinessLevel.GOOD, confectionery.getCleanliness());

        // Add 1 more cookie -> succeeds atomically
        reserve.addFood(Food.COOKIE, 1);
        confectionery.feedOccupants(reserve, Food.COOKIE);
        assertEquals(0, reserve.getFoodQuantity(Food.COOKIE));
        assertEquals(40, elf1.getHunger());
        assertEquals(40, elf2.getHunger());
        assertEquals(CleanlinessLevel.FAIR, confectionery.getCleanliness());

        // serve() also deteriorates cleanliness and rejects dead characters
        confectionery.serve(elf1, Food.COOKIE);
        assertEquals(30, elf1.getHunger());
        assertEquals(CleanlinessLevel.POOR, confectionery.getCleanliness());

        elf2.setAlive(false);
        assertThrows(UnauthorizedException.class, () -> confectionery.serve(elf2, Food.COOKIE));
    }

    @Test
    void cottageRestAndPranksterElfDecoratorDelegation() throws VillageException {
        Cottage cottage = new Cottage("Boys Cottage", 90.0, 2, CleanlinessLevel.GOOD, true, Gender.MALE);
        ChristmasElf baseElf = new ChristmasElf("Prank", Gender.MALE, 110, 20, 40, 30);
        PranksterElfDecorator decorator = new PranksterElfDecorator(baseElf);
        ChristmasFairy femaleFairy = new ChristmasFairy("Tink", Gender.FEMALE, 80, 20, 10, 40);

        assertThrows(UnauthorizedException.class, () -> cottage.admit(femaleFairy));

        decorator.activate();
        decorator.work();
        assertTrue(baseElf.isWorking());
        assertTrue(decorator.isWorking());

        cottage.admit(decorator);
        cottage.performActivities();

        assertFalse(baseElf.isWorking());
        assertTrue(baseElf.isResting());
        assertEquals(20, baseElf.getFatigue());
        assertEquals(20, decorator.getFatigue());
    }

    @Test
    void workshopAndPostOfficeCheckFatigueAndPoorCleanliness() throws VillageException {
        Workshop workshop = new Workshop("Workshop", 100.0, 2, CleanlinessLevel.GOOD, true);
        ChristmasElf exhausted = new ChristmasElf("Tired", Gender.MALE, 100, 10, 100, 20);
        ChristmasElf fresh = new ChristmasElf("Fresh", Gender.FEMALE, 100, 10, 20, 20);

        workshop.admit(exhausted);
        workshop.admit(fresh);
        workshop.performActivities();

        assertTrue(exhausted.isResting());
        assertFalse(fresh.isResting());
        assertEquals(30, fresh.getFatigue());
        assertEquals(CleanlinessLevel.FAIR, workshop.getCleanliness());

        workshop.performActivities(); // now POOR
        assertEquals(CleanlinessLevel.POOR, workshop.getCleanliness());
        assertThrows(MaintenanceException.class, workshop::performActivities);

        PostOffice po = new PostOffice("Post Office", 70.0, 1, CleanlinessLevel.POOR, true);
        PostalElf postalElf = new PostalElf("Posty", Gender.MALE, 90, 10, 10, 20);
        po.admit(postalElf);
        assertThrows(MaintenanceException.class, po::performActivities);
    }

    @Test
    void shopClosedByDefaultAndSkipsWorkingHumanoids() throws VillageException {
        Shop shop = new Shop("Toy Shop", 80.0, 2, CleanlinessLevel.GOOD);
        assertFalse(shop.isOpen());

        shop.open();
        ChristmasElf workingElf = new ChristmasElf("Worker", Gender.MALE, 100, 10, 10, 20);
        workingElf.work(); // work() adds +10 magic -> 30
        ChildVisitor child = new ChildVisitor("Bob", Gender.MALE, 7, 10, 10, 20);

        shop.admit(workingElf);
        shop.admit(child);
        shop.performActivities();

        assertEquals(30, workingElf.getChristmasMagic()); // skipped because working
        assertEquals(30, child.getChristmasMagic()); // had fun (+10)
    }

    @Test
    void schoolEnclosureSantaHouseAndClockTowerWorkProperly() throws VillageException {
        School school = new School("Magic School", 90.0, 2, CleanlinessLevel.GOOD, true);
        LivingSnowman snowman = new LivingSnowman("Frosty", Gender.MALE, 1, 0, 0, 50);
        school.admit(snowman);
        school.performActivities();
        assertEquals(60, snowman.getChristmasMagic());

        Enclosure<Reindeer> enclosure = new Enclosure<>("Reindeer Pen", 150.0, 2, CleanlinessLevel.GOOD, true, Reindeer.class);
        Reindeer rudolph = new Reindeer("Rudolph", Gender.MALE, 5, 20, 30, 50);
        enclosure.admit(rudolph);
        assertThrows(UnauthorizedException.class, () -> enclosure.admit(snowman));
        enclosure.performActivities();
        assertEquals(10, rudolph.getFatigue());

        SantaHouse sh = SantaHouse.getInstance();
        assertSame(sh, SantaHouse.getInstance());
        assertFalse(sh.canAdmit(rudolph));
        assertThrows(UnauthorizedException.class, () -> sh.admit(rudolph));

        ClockTower ct = ClockTower.getInstance();
        assertSame(ct, ClockTower.getInstance());
        assertFalse(ct.canAdmit(rudolph));
        assertEquals(110, ct.computeTotalMagic(List.of(school, enclosure)));
    }
}
