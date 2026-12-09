package Village;

import Village.Character.Capacities.Worker;
import Village.Character.Character;
import Village.Building.Building;
import Village.Building.Type.Reserve;
import Village.Character.Attributes.Food;
import Village.Character.Attributes.SantaClausSingleton;
import Village.Character.Creature;
import Village.Character.Humanoid;
import Village.Character.Types.*;
import Village.exceptions.VillageException;

import java.util.*;

public class SantaVillage {
    SantaClausSingleton santa = SantaClausSingleton.getInstance();
    ArrayList<Building> buildings = new ArrayList<>();
    ArrayList<Character> characters = new ArrayList<>();
    static final int MAX_CAPACITY = 100;
    static final int MAX_SUPERFICY = 100;
    List<VillageObserver> observers = new ArrayList<>();
    public void addObserver(VillageObserver villageObserver){
        if(observers != null)observers.add(villageObserver);
    }
    public void notifyObservers(){};
    public void simulateTick(){};
    public void handleFatalEncounter(Building b){
        for(Humanoid h: b.getHumanoid()){
            h.witnessFatalEncounter();
        }
    }

    public void addFood() {
        Random r = new Random();
        List<Reserve> reserves = buildings.stream()
                .filter(Reserve.class::isInstance)
                .map(Reserve.class::cast)
                .toList();
        if (reserves.isEmpty()) {
            return;
        }
        int i = r.nextInt(reserves.size());
        while (i < reserves.size()) {
            i++;
            Reserve reserve = reserves.get(r.nextInt(reserves.size()));
            try {
                int remain = reserve.getMaxFoodCapacity() - reserve.getTotalFoodCount();
                if(remain > 0) reserve.addFood(Food.randomFood(), r.nextInt(remain) +1);
            } catch (VillageException e) {
                throw new RuntimeException(e);
            }
        }
}
    public void RandomCleanliness(){
        if(buildings.isEmpty()) return;
        Random r = new Random();
        int i = r.nextInt(5);
        while (i < 5  ){
            i++;
            buildings.get(r.nextInt(buildings.size())).deteriorateCleanliness(r.nextInt(2)  +1);
        }
    }
    public void charactersMakeSounds() {
        if (characters.isEmpty()) {
            return;
        }

        Random r = new Random();
        int number = r.nextInt(10) + 1;

        for (int i = 0; i < number; i++) {
            Character c = characters.get(r.nextInt(characters.size()));

            switch (r.nextInt(9)) {
                case 0 -> {
                    if (c instanceof ChildVisitor childVisitor) {
                        childVisitor.makeSound();
                    }
                }
                case 1 -> {
                    if (c instanceof ChristmasElf christmasElf) {
                        christmasElf.makeSound();
                    }
                }
                case 2 -> {
                    if (c instanceof ChristmasFairy christmasFairy) {
                        christmasFairy.makeSound();
                    }
                }
                case 3 -> {
                    if (c instanceof LivingSnowman livingSnowman) {
                        livingSnowman.makeSound();
                    }
                }
                case 4 -> {
                    if (c instanceof Lycanthrope lycanthrope) {
                        lycanthrope.makeSound();
                    }
                }
                case 5 -> {
                    if (c instanceof NorthernSpirit northernSpirit ) {
                        northernSpirit.makeSound();
                    }
                }
                case 6 -> {
                    if (c instanceof PostalElf postalElf) {
                        postalElf.makeSound();
                    }
                }
                case 7 -> {
                    if (c instanceof PranksterElfDecorator pranksterElfDecorator) {
                        pranksterElfDecorator.makeSound();
                    }
                }
                case 8 -> {
                    if (c instanceof Reindeer reindeer) {
                        reindeer.makeSound();
                    }
                }
                default -> throw new IllegalStateException("Cas inattendu");
            }

        }
    }
    public void FuneralMeet(Building b){
        Random r = new Random ();
        if(r.nextInt(100)  > 50){
        if(b == null){
            List<Humanoid> outsidesHumanoids = characters.stream()
                    .filter(Humanoid.class::isInstance)
                    .map(Humanoid.class::cast)
                    .filter(h -> h.getOccupes() == null && h.isAlive())
                    .toList();
            if(outsidesHumanoids.isEmpty()) return;
            List<Creature> outsidesCreatures = characters.stream()
                    .filter(Creature.class::isInstance)
                    .map(Creature.class::cast)
                    .filter(c -> c.getOccupes() == null && c.isAlive())
                    .toList();
            if(outsidesCreatures.isEmpty()) return;
            Humanoid h = outsidesHumanoids.get(r.nextInt(outsidesHumanoids.size()));
            Creature c = outsidesCreatures.get(r.nextInt(outsidesCreatures.size()));
            if(c.devour(h)) outsidesHumanoids.forEach(Humanoid::witnessFatalEncounter);
            removeIfDead(h);


        }
        else {
            List<Humanoid> insideHumanoids = characters.stream()
                    .filter(Humanoid.class::isInstance)
                    .map(Humanoid.class::cast)
                    .filter(h -> h.getOccupes() == b && h.isAlive())
                    .toList();
            if(insideHumanoids.isEmpty()) return;
            List<Creature> insidesCreatures = characters.stream()
                    .filter(Creature.class::isInstance)
                    .map(Creature.class::cast)
                    .filter(c -> c.getOccupes() == b && c.isAlive())
                    .toList();
            if(insidesCreatures.isEmpty()) return;
            Humanoid h = insideHumanoids.get(r.nextInt(insideHumanoids.size()));
            Creature c = insidesCreatures.get(r.nextInt(insidesCreatures.size()));
            c.devour(h);
            removeIfDead(h);
            b.removeDeadOccupants();


        }

        }

    }
    public void charactersMakeActions() {
        if (characters.isEmpty()) {
            return;
        }

        Random r = new Random();
        int number = r.nextInt(10) + 1;
        for (int i = 0; i < number; i++) {
            if (characters.isEmpty()) return;

            Character c = characters.get(r.nextInt(characters.size()));

            switch (r.nextInt(7)) {
                case 0 -> {
                    if (c instanceof Worker w) w.work();
                }
                case 1 -> c.eatFood(Food.randomFood());
                case 2 -> {
                    if(c instanceof Humanoid h){
                        if(!h.isWorking())
                    c.rest();
                    }
                    else if (c.isAlive()) c.rest();
                }
                case 3 -> c.activate();
                case 4 -> c.makeSound();
                case 5 -> c.increaseMagic(r.nextInt(11) + 1);
                case 6 -> c.decreaseMagic(r.nextInt(11) + 1);
                default -> throw new IllegalStateException("Cas inattendu");
            }

            c.passTime();

            if (!c.isAlive()) {
                if (c.getOccupes() != null) {
                    c.getOccupes().remove(c);
                }
                characters.remove(c);
                removeIfDead(c);
            }
        }
    }
    private void removeIfDead(Character c) {
        if (c.isAlive()) return;
        if (c.getOccupes() != null) c.getOccupes().remove(c);
        characters.remove(c);
    }
}




