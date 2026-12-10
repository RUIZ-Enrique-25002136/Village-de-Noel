package Village;

import Village.Building.Type.ClockTower;
import Village.Building.Type.SantaHouse;
import Village.Character.Capacities.Worker;
import Village.Character.Character;
import Village.Building.Building;
import Village.Building.Type.Reserve;
import Village.Character.Attributes.Food;
import Village.Character.Attributes.SantaClausSingleton;
import Village.Character.Creature;
import Village.Character.Humanoid;
import Village.exceptions.VillageException;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Représente le modèle central du Village du Père Noël.
 * <p>
 * Agrège les bâtiments, les personnages, le Père Noël et les observateurs (pattern Observer)
 * afin d'orchestrer les cycles de simulation et les événements du village.
 * </p>
 */
public class SantaVillage {
    /** Instance unique du Père Noël supervisant le village. */
    private SantaClausSingleton santa = SantaClausSingleton.getInstance();
    /** Liste des bâtiments présents dans le village. */
    private ClockTower clock = new ClockTower();
    private ArrayList<Building> buildings = new ArrayList<>();
    /** Liste des personnages enregistrés dans le village. */
    private ArrayList<Character> characters = new ArrayList<>();
    /** Capacité maximale de référence du village. */
    private static final int MAX_CAPACITY = 100;
    /** Surface maximale de référence du village. */
    private static final int MAX_AREA = 100;
    /** Générateur pseudo-aléatoire partagé pour les événements du village. */
    private final static Random r = new Random();
    /** Observateurs notifiés lors des mises à jour du village. */
    private List<VillageObserver> observers = new ArrayList<>();

    /**
     * Enregistre un observateur auprès du village.
     *
     * @param villageObserver l'observateur à ajouter
     */
    public void addObserver(VillageObserver villageObserver){
        if(observers != null)observers.add(villageObserver);
    }

    /**
     * Notifie l'ensemble des observateurs enregistrés d'une mise à jour du village.
     * <p>Note : squelette d'architecture à implémenter.</p>
     */
    public void notifyObservers(){};

    /**
     * Exécute un pas (tick) de simulation sur le village.
     * <p>Note : squelette d'architecture à implémenter.</p>
     */
    public void simulateTick(){
        charactersMakeActions();
        randomCleanliness();
        addFood();
        charactersMakeSounds();
        funeralMeet(buildings.get(r.nextInt(buildings.size())));
    };

    /**
     * Déclenche la réaction de tous les humanoïdes présents dans un bâtiment
     * lorsqu'une rencontre fatale y survient.
     *
     * @param b le bâtiment
     *        dans lequel l'événement s'est produit
     */
    public void handleFatalEncounter(Building b){

        b.getOccupants().stream().filter(Humanoid.class::isInstance).map(Humanoid.class::cast).forEach(Humanoid::witnessFatalEncounter);

    }

    /**
     * Approvisionne aléatoirement une ou plusieurs {@link Reserve}s du village
     * dans la limite de leur capacité restante.
     */
    public void addFood() {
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
                // Ajoute entre 1 et remain unités pour respecter Reserve.addFood(food, qty > 0)
                if(remain > 0) reserve.addFood(Food.randomFood(), r.nextInt(remain) +1);
            } catch (VillageException e) {
                throw new RuntimeException(e);
            }
        }
}


    /**
     * Dégrade aléatoirement la propreté de quelques bâtiments du village.
     */
    public void randomCleanliness(){
        if(buildings.isEmpty()) return;
        int i = r.nextInt(5);
        while (i < 5  ){
            i++;
            buildings.get(r.nextInt(buildings.size())).deteriorateCleanliness(r.nextInt(2)  +1);
        }
    }

    /**
     * Fait émettre leur son caractéristique à un échantillon aléatoire de personnages vivants.
     */
    public void charactersMakeSounds() {
        if (characters.isEmpty()) {
            return;
        }
        int number = r.nextInt(10) + 1;
        for (int i = 0; i < number; i++) {
            Character c = characters.get(r.nextInt(characters.size()));
            if (c.isAlive()) c.makeSound();
        }
    }

    /**
     * Simule une rencontre potentiellement fatale entre une créature et un humanoïde
     * à l'extérieur ({@code b == null}) ou à l'intérieur d'un bâtiment {@code b}.
     * <p>
     * Si l'humanoïde est dévoré, les témoins perdent leur magie et la victime
     * est retirée du village et du bâtiment.
     * </p>
     *
     * @param b le bâtiment concerné, ou {@code null} pour une rencontre en extérieur
     */
    public void funeralMeet(Building b){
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
            if(c.devour(h)) handleFatalEncounter(b);
            removeIfDead(h);
            b.removeDeadOccupants();
        }
        }
    }

    /**
     * Fait exécuter des actions aléatoires à un échantillon de personnages,
     * puis applique l'écoulement du temps et nettoie ceux qui meurent.
     */
    public void charactersMakeActions() {
        if (characters.isEmpty()) {
            return;
        }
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
                removeIfDead(c);
            }
        }
    }

    /**
     * Retire un personnage mort de son bâtiment (le cas échéant) et de la liste du village.
     *
     * @param c le personnage à vérifier et nettoyer
     */
    private void removeIfDead(Character c) {
        if (c.isAlive()) return;
        if (c.getOccupes() != null) c.getOccupes().remove(c);
        characters.remove(c);
    }
    public List<Character> getSortedCharacters(CharacterSortCriteria criteria, boolean ascending) {
        return sortCopy(characters, criteria.comparator(ascending));
    }

    public List<Character> getSortedAliveCharacters(CharacterSortCriteria criteria, boolean ascending) {
        List<Character> alive = characters.stream()
                .filter(Character::isAlive)
                .collect(Collectors.toCollection(ArrayList::new));
        SortingStrategy.sort(alive, criteria.comparator(ascending));
        return alive;
    }
    public List<Character> getSortedOccupants(Building b, CharacterSortCriteria criteria, boolean ascending) {
        if (b == null) return new ArrayList<>();
        return sortCopy(b.getOccupants(), criteria.comparator(ascending));
    }
    public List<Character> getSortedOutsideCharacters(CharacterSortCriteria criteria, boolean ascending) {
        List<Character> outside = characters.stream()
                .filter(c -> c.getOccupes() == null)
                .collect(Collectors.toCollection(ArrayList::new));
        SortingStrategy.sort(outside, criteria.comparator(ascending));
        return outside;
    }
    public List<Building> getSortedBuildings(BuildingSortCriteria criteria, boolean ascending) {
        return sortCopy(buildings, criteria.comparator(ascending));
    }
    public void sortCharactersInPlace(CharacterSortCriteria criteria, boolean ascending) {
        SortingStrategy.sort(characters, criteria.comparator(ascending));
    }
    public void sortBuildingsInPlace(BuildingSortCriteria criteria, boolean ascending) {
        SortingStrategy.sort(buildings, criteria.comparator(ascending));
    }
    private <T> List<T> sortCopy(java.util.Collection<T> source, Comparator<? super T> comparator) {
        List<T> copy = new ArrayList<>(source);
        SortingStrategy.sort(copy, comparator);
        return copy;
    }
}




