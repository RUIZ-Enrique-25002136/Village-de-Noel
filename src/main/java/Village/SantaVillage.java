package Village;

import Village.Building.Building;
import Village.Building.Attributes.CleanlinessLevel;
import Village.Building.Type.*;
import Village.Character.Attributes.Food;
import Village.Character.Attributes.Gender;
import Village.Character.Capacities.Worker;
import Village.Character.Character;
import Village.Character.Types.SantaClausSingleton;
import Village.Character.Creature;
import Village.Character.Humanoid;
import Village.Character.Types.*;
import Village.LycanthropeRessources.Attributes.AgeCategory;
import Village.LycanthropeRessources.Colony;
import Village.LycanthropeRessources.Pack;
import Village.Simulation.SimulationState;
import Village.Sorting.Criteria.BuildingSortCriteria;
import Village.Sorting.Criteria.CharacterSortCriteria;
import Village.Sorting.Algorithm.MergeSort;
import Village.Sorting.SortingStrategy;
import Village.Ressources.ChristmasHumor;
import Village.View.VillageObserver;
import Village.Building.Exceptions.MaintenanceException;
import Village.Exceptions.VillageException;

import java.time.LocalTime;
import java.util.*;

/**
 * Représente le modèle central du Village du Père Noël.
 * <p>
 * Agrège les bâtiments, les personnages, une instance privée du Père Noël
 * ({@link SantaClausSingleton}, incarnant le joueur), une instance privée de la
 * Tour de l'Horloge ({@link ClockTower}), la colonie de lycanthropes ({@link Colony})
 * et les observateurs (pattern Observer) afin d'orchestrer une simulation
 * équilibrée et ludique.
 * </p>
 */
public class SantaVillage {
    /** Seuil de magie totale par défaut déclenchant la tournée du Père Noël (victoire). */
    public static final int DEFAULT_VICTORY_MAGIC_THRESHOLD = 780;
    /** Seuil de magie totale par défaut provoquant la défaite du village. */
    public static final int DEFAULT_DEFEAT_MAGIC_THRESHOLD = 220;
    /** Baisse naturelle de magie due au froid polaire à chaque tour. */
    private static final int NATURAL_MAGIC_DECAY = 3;
    /** Intervalle en tours entre deux saisons des amours des lycanthropes. */
    private static final int LYCANTHROPE_MATING_INTERVAL = 4;

    /** Instance privée du Père Noël supervisant le village (représente le joueur). */
    private final SantaClausSingleton santa = SantaClausSingleton.getInstance();
    /** Tour de l'Horloge privée du village, chargée du suivi de l'heure et de la magie totale. */
    private final ClockTower clockTower = ClockTower.getInstance();
    /** Liste des bâtiments présents dans le village. */
    private ArrayList<Building> buildings = new ArrayList<>();
    /** Liste des personnages enregistrés dans le village. */
    private ArrayList<Character> characters = new ArrayList<>();
    /** Générateur pseudo-aléatoire partagé pour les événements du village. */
    private final static Random r = new Random();
    /** Observateurs notifiés lors des mises à jour du village. */
    private List<VillageObserver> observers = new ArrayList<>();

    /** Colonie de lycanthropes intégrée au village. */
    private final Colony lycanthropeColony = new Colony("Colonie du Pôle Nord", LYCANTHROPE_MATING_INTERVAL);
    /** Seuil de victoire courant. */
    private int victoryMagicThreshold;
    /** Seuil de défaite courant. */
    private int defeatMagicThreshold;
    /** État courant de la simulation. */
    private SimulationState state = SimulationState.RUNNING;
    /** Nombre de tours (ticks) exécutés depuis le début de la partie. */
    private int tickCount = 0;
    /** Indique si la tournée du Père Noël a officiellement décollé. */
    private boolean sleighLaunched = false;
    /** Heure simulée affichée sur la Tour de l'Horloge. */
    private LocalTime simulatedTime = LocalTime.of(18, 0, 0);
    /** Indique si la blague gratuite du tour a déjà été utilisée. */
    private boolean jokeUsedThisTurn = false;
    /** Indique si le Père Noël a apaisé les lycanthropes durant ce tour. */
    private boolean lycanthropesSoothedThisTurn = false;
    /** Journal humoristique des événements du dernier tour. */
    private final List<String> lastTickEvents = new ArrayList<>();
    /** Stratégie de tri active pour les requêtes ordonnées sur le village. */
    private SortingStrategy sortingStrategy = new MergeSort();

    /**
     * Retourne la stratégie de tri actuellement configurée.
     *
     * @return la stratégie de tri courante
     */
    public SortingStrategy getSortingStrategy() {
        return sortingStrategy;
    }

    /**
     * Modifie la stratégie de tri utilisée par les méthodes de tri du village.
     *
     * @param sortingStrategy nouvelle stratégie de tri (ignorée si {@code null})
     */
    public void setSortingStrategy(SortingStrategy sortingStrategy) {
        if (sortingStrategy != null) {
            this.sortingStrategy = sortingStrategy;
        }
    }

    /**
     * Construit un village vide avec les seuils d'équilibre par défaut
     * ({@value #DEFAULT_VICTORY_MAGIC_THRESHOLD} pour gagner, {@value #DEFAULT_DEFEAT_MAGIC_THRESHOLD} pour perdre).
     */
    public SantaVillage() {
        this(DEFAULT_VICTORY_MAGIC_THRESHOLD, DEFAULT_DEFEAT_MAGIC_THRESHOLD);
    }

    /**
     * Construit un village vide avec des seuils personnalisés de victoire et de défaite.
     *
     * @param victoryMagicThreshold seuil de magie déclenchant la tournée du Père Noël
     * @param defeatMagicThreshold  seuil de magie en dessous ou égal auquel la partie est perdue (>= 0)
     * @throws IllegalArgumentException si {@code defeatMagicThreshold < 0} ou {@code victoryMagicThreshold <= defeatMagicThreshold}
     */
    public SantaVillage(int victoryMagicThreshold, int defeatMagicThreshold) {
        if (defeatMagicThreshold < 0 || victoryMagicThreshold <= defeatMagicThreshold) {
            throw new IllegalArgumentException("Seuils de magie invalides : 0 <= defeat < victory requis");
        }
        this.victoryMagicThreshold = victoryMagicThreshold;
        this.defeatMagicThreshold = defeatMagicThreshold;
        this.clockTower.setCurrentTime(simulatedTime);
        this.santa.resetActions();
    }

    /**
     * Crée un village complet, équilibré et peuplé de bâtiments, d'habitants
     * et d'une colonie de lycanthropes prête pour la simulation.
     *
     * @return une instance {@link SantaVillage} prête à jouer
     */
    public static SantaVillage createDefaultVillage() {
        SantaVillage village = new SantaVillage();
        village.santa.resetActions();

        Reserve reserve = new Reserve("Garde-Manger Secret du Père Noël", 60.0, 150);
        try {
            reserve.addFood(Food.OATMEAL, 35);
            reserve.addFood(Food.COOKIE, 25);
            reserve.addFood(Food.HOT_CHOCOLATE, 20);
            reserve.addFood(Food.MARSHMALLOW, 15);
            reserve.addFood(Food.CANDY_CANE, 10);
        } catch (VillageException ignored) {
        }

        Workshop workshop = new Workshop("Atelier des Lutins Surmenés", 120.0, 6, CleanlinessLevel.GOOD, true);
        PostOffice postOffice = new PostOffice("Poste des Lettres au Père Noël", 70.0, 4, CleanlinessLevel.GOOD, true);
        Confectionery confectionery = new Confectionery("Confiserie Choco-Chaud & Bretzels", 85.0, 8, CleanlinessLevel.GOOD, true, Food.OATMEAL, reserve);
        Cottage cottage = new Cottage("Chalet Sieste & Ronflements", 90.0, 6, CleanlinessLevel.GOOD, true, null);
        Playground playground = new Playground("Patinoire des Glissades Épiques", 110.0, 8, CleanlinessLevel.GOOD, true, 1);
        Shop shop = new Shop("Boutique des Jouets Qui Font Pouet", 75.0, 6, CleanlinessLevel.GOOD, true);
        School school = new School("École de Magie des Flocons", 90.0, 6, CleanlinessLevel.GOOD, true);
        Enclosure<Reindeer> stable = new Enclosure<>("Écurie des Rennes Turbo", 95.0, 4, CleanlinessLevel.GOOD, true, Reindeer.class);
        Enclosure<Lycanthrope> wolfDen = new Enclosure<>("Tanière des Loups-Garous de Noël", 160.0, 14, CleanlinessLevel.GOOD, true, Lycanthrope.class);
        Enclosure<Lycanthrope> solitaryGlade = new Enclosure<>("Clairière des Solitaires", 120.0, 10, CleanlinessLevel.GOOD, true, Lycanthrope.class);

        for (Building b : List.of(
                workshop, postOffice, reserve, confectionery, cottage, playground, shop, school,
                stable, wolfDen, solitaryGlade, SantaHouse.getInstance(), village.clockTower)) {
            village.addBuilding(b);
        }

        ChristmasElf biscuit = new ChristmasElf("Biscuit le Stagiaire", Gender.MALE, 120, 15, 10, 35);
        ChristmasElf paillette = new ChristmasElf("Paillette l'Efficace", Gender.FEMALE, 115, 15, 10, 35);
        PranksterElfDecorator farceur = new PranksterElfDecorator(
                new ChristmasElf("Farceur-3000", Gender.MALE, 105, 15, 15, 35));
        PostalElf timbre = new PostalElf("Timbre-Poste Express", Gender.MALE, 95, 15, 10, 35);
        ChristmasFairy scintille = new ChristmasFairy("Fée Scintille", Gender.FEMALE, 210, 10, 10, 35);
        ChildVisitor leo = new ChildVisitor("Léo le Gourmand", Gender.MALE, 8, 15, 10, 35);
        ChildVisitor chloe = new ChildVisitor("Chloé la Curieuse", Gender.FEMALE, 7, 15, 10, 35);
        LivingSnowman olaf = new LivingSnowman("Olaf-du-Dimanche", Gender.MALE, 2, 5, 5, 35);
        NorthernSpirit boreal = new NorthernSpirit("Boréal le Frisson", Gender.MALE, 400, 10, 10, 35);
        Reindeer rudolphe = new Reindeer("Rudolphe-Turbo", Gender.MALE, 6, 15, 15, 35);
        Reindeer tornade = new Reindeer("Tornade-Express", Gender.FEMALE, 5, 15, 15, 35);

        for (Character c : List.of(biscuit, paillette, farceur, timbre, scintille, leo, chloe, olaf, boreal, rudolphe, tornade)) {
            village.addCharacter(c);
        }

        try {
            workshop.admit(biscuit);
            workshop.admit(paillette);
            workshop.admit(farceur);
            postOffice.admit(timbre);
            school.admit(scintille);
            school.admit(boreal);
            shop.admit(leo);
            playground.admit(chloe);
            stable.admit(rudolphe);
            stable.admit(tornade);
            // olaf reste dehors pour ne pas fondre dès le début
        } catch (VillageException ignored) {
        }

        // Colonie de lycanthropes : 1 meute initiale + 2 solitaires adultes prêts à former Pack-1
        Lycanthrope fenrir = new Lycanthrope("Fenrir-du-Traîneau", Gender.MALE, 6, 15, 10, 25, AgeCategory.ADULT, 28, 1.3);
        Lycanthrope luna = new Lycanthrope("Luna-Guirlande", Gender.FEMALE, 5, 15, 10, 25, AgeCategory.ADULT, 25, 1.2);
        Lycanthrope crocs = new Lycanthrope("Crocs-en-Sucre", Gender.MALE, 4, 15, 10, 25, AgeCategory.ADULT, 24, 1.6);
        Lycanthrope toutou = new Lycanthrope("Toutou-de-Noël", Gender.MALE, 4, 15, 10, 25, AgeCategory.ADULT, 10, 0.8);

        Pack mainPack = new Pack("Meute du Sapin Noir", List.of(fenrir, luna, crocs, toutou), wolfDen);
        village.lycanthropeColony.addPack(mainPack);

        Lycanthrope griffe = new Lycanthrope("Griffe-Givrée", Gender.MALE, 5, 15, 10, 25, AgeCategory.ADULT, 22, 1.4);
        Lycanthrope etoile = new Lycanthrope("Étoile-de-Lune", Gender.FEMALE, 5, 15, 10, 25, AgeCategory.ADULT, 21, 1.1);
        village.lycanthropeColony.addSolitaryLycanthrope(griffe);
        village.lycanthropeColony.addSolitaryLycanthrope(etoile);

        for (Lycanthrope l : List.of(fenrir, luna, crocs, toutou)) {
            village.addCharacter(l);
            try {
                wolfDen.admit(l);
            } catch (VillageException ignored) {
            }
        }
        for (Lycanthrope l : List.of(griffe, etoile)) {
            village.addCharacter(l);
            try {
                solitaryGlade.admit(l);
            } catch (VillageException ignored) {
            }
        }

        village.clockTower.computeTotalMagicFromCharacters(village.characters);
        return village;
    }

    // =========================================================================
    // Observateurs
    // =========================================================================

    /**
     * Enregistre un observateur auprès du village.
     *
     * @param villageObserver l'observateur à ajouter
     */
    public void addObserver(VillageObserver villageObserver) {
        if (observers != null && villageObserver != null && !observers.contains(villageObserver)) {
            observers.add(villageObserver);
        }
    }

    /**
     * Notifie l'ensemble des observateurs enregistrés d'une mise à jour du village.
     */
    public void notifyObservers() {
        if (observers == null) {
            return;
        }
        for (VillageObserver observer : new ArrayList<>(observers)) {
            observer.onVillageUpdated(this);
        }
    }

    // =========================================================================
    // Actions encapsulées du Père Noël (instance privée représentant le joueur)
    // =========================================================================

    /**
     * Indique si le Père Noël a déjà raconté sa blague gratuite lors du tour courant.
     *
     * @return {@code true} si le quota de blague du tour est épuisé
     */
    public boolean isJokeUsedThisTurn() {
        return jokeUsedThisTurn;
    }

    /**
     * Retourne le nombre d'actions restantes au Père Noël pour ce tour.
     *
     * @return le nombre d'actions restantes au Père Noël pour ce tour
     */
    public int getSantaActionsLeft() {
        return santa.getActionsLeft();
    }

    /**
     * Indique si le Père Noël dispose encore d'au moins une action pour le tour courant.
     *
     * @return {@code true} si le Père Noël dispose encore d'au moins une action
     */
    public boolean canSantaAct() {
        return santa.canAct();
    }

    /** Réinitialise le quota d'actions du Père Noël. */
    public void resetSantaActions() {
        santa.resetActions();
    }

    /** Termine immédiatement le tour d'actions du Père Noël. */
    public void endSantaTurn() {
        santa.endTurn();
    }

    /**
     * Inspecte un bâtiment via le Père Noël (action gratuite).
     *
     * @param b le bâtiment à inspecter
     * @return la description du bâtiment
     */
    public String santaInspect(Building b) {
        return santa.inspect(b);
    }

    /**
     * Fait nettoyer un bâtiment par le Père Noël (consomme 1 action).
     * <p>
     * Si le bâtiment est ouvert et occupé, ses occupants sont temporairement mis
     * dehors le temps du coup de balai, puis réintégrés automatiquement.
     * </p>
     *
     * @param b le bâtiment à entretenir
     * @return {@code true} si la maintenance a réussi
     * @throws MaintenanceException si le bâtiment ne nécessite pas ou refuse la maintenance
     */
    public boolean santaMaintainBuilding(Building b) throws MaintenanceException {
        if (isGameOver() || b == null || !santa.canAct()) {
            return false;
        }
        if (!b.needsMaintenance() || !b.isOpen()) {
            return santa.maintainBuilding(b);
        }
        List<Character> evicted = b.getOccupants().isEmpty()
                ? Collections.emptyList()
                : b.evictOccupants();
        try {
            boolean cleaned = santa.maintainBuilding(b);
            if (cleaned) {
                addEvent(ChristmasHumor.randomCleanQuote(b.getName(), r));
            }
            return cleaned;
        } finally {
            for (Character occupant : evicted) {
                if (occupant != null && occupant.isAlive()) {
                    try {
                        b.admit(occupant);
                    } catch (VillageException ignored) {
                    }
                }
            }
        }
    }

    /**
     * Approvisionne une réserve alimentaire via le Père Noël (consomme 1 action).
     *
     * @param reserve  la réserve cible
     * @param food     le type d'aliment
     * @param quantity la quantité à livrer
     * @return {@code true} si l'ajout a réussi
     * @throws VillageException si la réserve refuse ou est pleine
     */
    public boolean santaFeedReserve(Reserve reserve, Food food, int quantity) throws VillageException {
        if (isGameOver()) {
            return false;
        }
        boolean fed = santa.feedReserve(reserve, food, quantity);
        if (fed) {
            addEvent("🍪 Le Père Noël livre " + quantity + "x " + food.name() + " dans " + reserve.getName() + ".");
        }
        return fed;
    }

    /**
     * Augmente la magie de Noël d'un personnage via le Père Noël (consomme 1 action).
     *
     * @param c     le personnage ciblé
     * @param delta le bonus de magie positif
     * @return {@code true} si le boost a été appliqué
     */

    public boolean santaBoostMagic(Character c, int delta) {
        if (isGameOver()) {
            return false;
        }
        boolean boosted = santa.boostMagic(c, delta);
        if (boosted) {
            addEvent(ChristmasHumor.randomBoostQuote(c.getName(), r));
            evaluateGameState();
            notifyObservers();
        }
        return boosted;
    }

    /**
     * Transfère un personnage vers un bâtiment via le Père Noël (consomme 1 action).
     *
     * @param c    le personnage à déplacer
     * @param dest le bâtiment de destination
     * @return {@code true} si le transfert a réussi
     * @throws VillageException si le bâtiment refuse l'admission
     */
    public boolean santaTransferCharacter(Character c, Building dest) throws VillageException {
        if (isGameOver()) {
            return false;
        }
        boolean transferred = santa.transferCharacter(c, dest);
        if (transferred) {
            addEvent("🛷 Le Père Noël escorte " + c.getName() + " vers " + dest.getName() + ".");
        }
        return transferred;
    }

    /**
     * Apaise toute la colonie de lycanthropes en leur offrant des sablés chauds
     * et des câlins polaires (consomme 1 action du Père Noël).
     *
     * @return {@code true} si la colonie a été apaisée
     */
    public boolean santaSootheLycanthropes() {
        if (isGameOver() || !santa.canAct()) {
            return false;
        }
        List<Lycanthrope> aliveWolves = lycanthropeColony.getAllLycanthropes().stream()
                .filter(Lycanthrope::isAlive)
                .toList();
        if (aliveWolves.isEmpty()) {
            return false;
        }
        Lycanthrope leader = aliveWolves.getFirst();
        if (!santa.boostMagic(leader, 8)) {
            return false;
        }
        leader.decreaseHunger(20);
        for (int i = 1; i < aliveWolves.size(); i++) {
            Lycanthrope wolf = aliveWolves.get(i);
            wolf.increaseMagic(6);
            wolf.decreaseHunger(20);
        }
        VillageTickCoordinator.returnLooseWolvesToEnclosures(lycanthropeColony, buildings, true);
        lycanthropesSoothedThisTurn = true;
        addEvent(ChristmasHumor.randomSoothePackQuote(r));
        evaluateGameState();
        notifyObservers();
        return true;
    }

    /**
     * Fait raconter une blague de Noël gratuite au Père Noël (1 fois par tour)
     * pour remonter le moral d'un habitant (+5 magie).
     *
     * @return le texte de la blague racontée
     */
    public String santaTellChristmasJoke() {
        if (isGameOver()) {
            return "🎄 La partie est déjà terminée !";
        }
        if (jokeUsedThisTurn) {
            return "😅 Ho ho ho ! Le Père Noël a déjà épuisé son quota de blagues pour ce tour !";
        }
        jokeUsedThisTurn = true;
        String joke = ChristmasHumor.randomJoke(r);
        List<Character> alive = characters.stream().filter(Character::isAlive).toList();
        if (!alive.isEmpty()) {
            Character lucky = alive.get(r.nextInt(alive.size()));
            lucky.increaseMagic(5);
            addEvent("🎤 Blague du Père Noël (" + lucky.getName() + " rigole, +5 magie) : " + joke);
        } else {
            addEvent("🎤 Blague du Père Noël : " + joke);
        }
        evaluateGameState();
        notifyObservers();
        return joke;
    }

    // =========================================================================
    // Accesseurs et état du village / Tour de l'Horloge
    // =========================================================================

    /**
     * Calcule et retourne la magie de Noël totale du village via la Tour de l'Horloge.
     *
     * @return la magie totale des personnages vivants
     */
    public int getTotalMagic() {
        return clockTower.computeTotalMagicFromCharacters(characters);
    }

    /**
     * Retourne l'heure formatée affichée par la Tour de l'Horloge.
     *
     * @return l'heure formatée affichée par la Tour de l'Horloge
     */
    public String getVillageTime() {
        return clockTower.giveTime();
    }

    /**
     * Retourne les détails complets de la Tour de l'Horloge.
     *
     * @return les détails complets de la Tour de l'Horloge
     */
    public String getClockTowerSummary() {
        return clockTower.displayDetails();
    }

    /**
     * Retourne l'état courant de la simulation.
     *
     * @return l'état courant de la simulation
     */
    public SimulationState getState() {
        return state;
    }

    /**
     * Indique si la partie est terminée (victoire ou défaite).
     *
     * @return {@code true} si la partie est terminée (victoire ou défaite)
     */
    public boolean isGameOver() {
        return state != SimulationState.RUNNING;
    }

    /**
     * Indique si la tournée du Père Noël a décollé.
     *
     * @return {@code true} si la tournée du Père Noël a décollé
     */
    public boolean isSleighLaunched() {
        return sleighLaunched;
    }

    /**
     * Retourne le nombre de tours exécutés depuis le début de la simulation.
     *
     * @return le nombre de tours exécutés
     */
    public int getTickCount() {
        return tickCount;
    }

    /**
     * Retourne le seuil de magie requis pour déclencher la victoire.
     *
     * @return le seuil de magie requis pour gagner
     */
    public int getVictoryMagicThreshold() {
        return victoryMagicThreshold;
    }

    /**
     * Retourne le seuil de magie provoquant la défaite.
     *
     * @return le seuil de magie provoquant la défaite
     */
    public int getDefeatMagicThreshold() {
        return defeatMagicThreshold;
    }

    /**
     * Retourne une vue non modifiable des bâtiments du village.
     *
     * @return une vue non modifiable des bâtiments du village
     */
    public List<Building> getBuildings() {
        return Collections.unmodifiableList(buildings);
    }

    /**
     * Retourne une vue non modifiable des personnages du village.
     *
     * @return une vue non modifiable des personnages du village
     */
    public List<Character> getCharacters() {
        return Collections.unmodifiableList(characters);
    }

    /**
     * Retourne la colonie de lycanthropes du village.
     *
     * @return la colonie de lycanthropes du village
     */
    public Colony getLycanthropeColony() {
        return lycanthropeColony;
    }

    /**
     * Retourne la liste non modifiable des événements survenus au dernier tour.
     *
     * @return la liste non modifiable des événements survenus au dernier tour
     */
    public List<String> getLastTickEvents() {
        return Collections.unmodifiableList(lastTickEvents);
    }

    /**
     * Ajoute un bâtiment au village s'il est non nul et absent.
     *
     * @param building le bâtiment à ajouter
     */
    public void addBuilding(Building building) {
        if (building != null && !buildings.contains(building)) {
            buildings.add(building);
        }
    }

    /**
     * Enregistre un personnage dans le village s'il est non nul et absent.
     *
     * @param character le personnage à ajouter
     */
    public void addCharacter(Character character) {
        if (character != null && !characters.contains(character)) {
            characters.add(character);
        }
    }

    private void addEvent(String message) {
        if (message != null && !message.isBlank()) {
            lastTickEvents.add(message);
        }
    }

    // =========================================================================
    // Cœur de la simulation & conditions de victoire / défaite
    // =========================================================================

    /**
     * Réévalue l'état de la partie à partir de la magie totale calculée par la Tour de l'Horloge.
     *
     * @return l'état courant ({@link SimulationState})
     */
    public SimulationState evaluateGameState() {
        int magic = clockTower.computeTotalMagicFromCharacters(characters);
        if (state != SimulationState.RUNNING) {
            return state;
        }
        long aliveCount = characters.stream().filter(Character::isAlive).count();
        if (magic >= victoryMagicThreshold) {
            state = SimulationState.VICTORY;
            sleighLaunched = true;
            addEvent("🎅🛷 Magie totale = " + magic + " (>= " + victoryMagicThreshold
                    + ") : La tournée du Père Noël décolle !");
        } else if (magic <= defeatMagicThreshold || aliveCount == 0) {
            state = SimulationState.DEFEAT;
            sleighLaunched = false;
            addEvent("💔 Magie totale = " + magic + " (<= " + defeatMagicThreshold
                    + ") : La magie de Noël s'est éteinte...");
        }
        return state;
    }

    /**
     * Exécute un tour (tick) complet de simulation sur le village :
     * horloge, besoins autonomes, activités des bâtiments, farces, simulation
     * de la colonie de lycanthropes, événement aléatoire humoristique et vieillissement.
     *
     * @throws VillageException en cas d'erreur métier durant la simulation du tour
     */
    public void simulateTick() throws VillageException {
        if (isGameOver()) {
            return;
        }

        tickCount++;
        lastTickEvents.clear();
        simulatedTime = simulatedTime.plusMinutes(15);
        clockTower.setCurrentTime(simulatedTime);
        jokeUsedThisTurn = false;
        santa.resetActions();

        if (!characters.isEmpty()) {
            VillageTickCoordinator.handleAutonomousNeeds(buildings, characters);
        }

        VillageTickCoordinator.runBuildingActivities(buildings, this::addEvent);
        VillageTickCoordinator.runSnowmanMelting(characters, this::removeIfDead, this::addEvent);
        VillageTickCoordinator.runPranksterElves(characters, r, this::addEvent);
        VillageTickCoordinator.simulateLycanthropeStep(
                lycanthropeColony, buildings, characters, lycanthropesSoothedThisTurn, r,
                this::addCharacter, this::removeIfDead, this::funeralMeet, this::addEvent);

        if (!characters.isEmpty()) {
            VillageTickCoordinator.triggerRandomChristmasEvent(characters, lycanthropeColony, r, this::addEvent);
        }

        applyTimeAndPolarChill();

        lycanthropesSoothedThisTurn = false;
        evaluateGameState();
        notifyObservers();
    }

    private void applyTimeAndPolarChill() {
        for (Character c : new ArrayList<>(characters)) {
            if (c.isAlive()) {
                c.decreaseMagic(NATURAL_MAGIC_DECAY);
                c.passTime();
            }
            if (!c.isAlive()) {
                addEvent(ChristmasHumor.randomEulogy(c.getName(), r));
                removeIfDead(c);
            }
        }
    }

    // =========================================================================
    // Méthodes historiques du village conservées pour compatibilité complète
    // =========================================================================

    /**
     * Déclenche la réaction de tous les humanoïdes présents dans un bâtiment
     * lorsqu'une rencontre fatale y survient.
     *
     * @param b le bâtiment
     *        dans lequel l'événement s'est produit
     */
    public void handleFatalEncounter(Building b) {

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
                if (remain > 0) reserve.addFood(Food.randomFood(), r.nextInt(remain) + 1);
            } catch (VillageException e) {
                throw new RuntimeException(e);
            }
        }
    }


    /**
     * Dégrade aléatoirement la propreté de quelques bâtiments du village.
     */
    public void randomCleanliness() {
        if (buildings.isEmpty()) return;
        int i = r.nextInt(5);
        while (i < 5) {
            i++;
            buildings.get(r.nextInt(buildings.size())).deteriorateCleanliness(r.nextInt(2) + 1);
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
     *
     * @param b le bâtiment concerné, ou {@code null} pour une rencontre en extérieur
     */
    public void funeralMeet(Building b) {
        if (r.nextInt(100) <= 50) {
            return;
        }
        List<Humanoid> humanoids = characters.stream()
                .filter(Humanoid.class::isInstance)
                .map(Humanoid.class::cast)
                .filter(h -> h.getOccupes() == b && h.isAlive())
                .toList();
        if (humanoids.isEmpty()) {
            return;
        }
        List<Creature> creatures = characters.stream()
                .filter(Creature.class::isInstance)
                .map(Creature.class::cast)
                .filter(c -> c.getOccupes() == b && c.isAlive())
                .toList();
        if (creatures.isEmpty()) {
            return;
        }

        Humanoid victim = humanoids.get(r.nextInt(humanoids.size()));
        Creature predator = creatures.get(r.nextInt(creatures.size()));
        if (predator.devour(victim)) {
            if (b == null) {
                humanoids.forEach(Humanoid::witnessFatalEncounter);
            } else {
                handleFatalEncounter(b);
            }
        }
        removeIfDead(victim);
        if (b != null) {
            b.removeDeadOccupants();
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
                    if (c instanceof Humanoid h) {
                        if (!h.isWorking()) c.rest();
                    } else if (c.isAlive()) {
                        c.rest();
                    }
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
    /**
     * Retourne une copie triée de tous les personnages du village.
     *
     * @param criteria  critère de tri (non nul)
     * @param ascending {@code true} pour un tri croissant, {@code false} pour un tri décroissant
     * @return la liste triée des personnages
     */
    public List<Character> getSortedCharacters(CharacterSortCriteria criteria, boolean ascending) {
        Objects.requireNonNull(criteria, "criteria cannot be null");
        return sortCopy(characters, criteria.comparator(ascending));
    }

    /**
     * Retourne une copie triée des personnages vivants du village.
     *
     * @param criteria  critère de tri (non nul)
     * @param ascending {@code true} pour un tri croissant, {@code false} pour un tri décroissant
     * @return la liste triée des personnages vivants
     */
    public List<Character> getSortedAliveCharacters(CharacterSortCriteria criteria, boolean ascending) {
        Objects.requireNonNull(criteria, "criteria cannot be null");
        List<Character> alive = characters.stream()
                .filter(Character::isAlive)
                .toList();
        return sortCopy(alive, criteria.comparator(ascending));
    }

    /**
     * Retourne une copie triée des occupants d'un bâtiment donné.
     *
     * @param b         bâtiment inspecté (retourne une liste vide si {@code null})
     * @param criteria  critère de tri (non nul)
     * @param ascending {@code true} pour un tri croissant, {@code false} pour un tri décroissant
     * @return la liste triée des occupants du bâtiment
     */
    public List<Character> getSortedOccupants(Building b, CharacterSortCriteria criteria, boolean ascending) {
        Objects.requireNonNull(criteria, "criteria cannot be null");
        if (b == null) {
            return new ArrayList<>();
        }
        return sortCopy(b.getOccupants(), criteria.comparator(ascending));
    }

    /**
     * Retourne une copie triée des personnages actuellement à l'extérieur des bâtiments.
     *
     * @param criteria  critère de tri (non nul)
     * @param ascending {@code true} pour un tri croissant, {@code false} pour un tri décroissant
     * @return la liste triée des personnages à l'extérieur
     */
    public List<Character> getSortedOutsideCharacters(CharacterSortCriteria criteria, boolean ascending) {
        Objects.requireNonNull(criteria, "criteria cannot be null");
        List<Character> outside = characters.stream()
                .filter(c -> c.getOccupes() == null)
                .toList();
        return sortCopy(outside, criteria.comparator(ascending));
    }

    /**
     * Retourne une copie triée des bâtiments du village.
     *
     * @param criteria  critère de tri (non nul)
     * @param ascending {@code true} pour un tri croissant, {@code false} pour un tri décroissant
     * @return la liste triée des bâtiments
     */
    public List<Building> getSortedBuildings(BuildingSortCriteria criteria, boolean ascending) {
        Objects.requireNonNull(criteria, "criteria cannot be null");
        return sortCopy(buildings, criteria.comparator(ascending));
    }

    /**
     * Trie sur place la liste interne des personnages du village selon le critère spécifié.
     *
     * @param criteria  critère de tri (non nul)
     * @param ascending {@code true} pour un tri croissant, {@code false} pour un tri décroissant
     */
    public void sortCharactersInPlace(CharacterSortCriteria criteria, boolean ascending) {
        Objects.requireNonNull(criteria, "criteria cannot be null");
        sortingStrategy.sort(characters, criteria.comparator(ascending));
    }

    /**
     * Trie sur place la liste interne des bâtiments du village selon le critère spécifié.
     *
     * @param criteria  critère de tri (non nul)
     * @param ascending {@code true} pour un tri croissant, {@code false} pour un tri décroissant
     */
    public void sortBuildingsInPlace(BuildingSortCriteria criteria, boolean ascending) {
        Objects.requireNonNull(criteria, "criteria cannot be null");
        sortingStrategy.sort(buildings, criteria.comparator(ascending));
    }

    private <T> List<T> sortCopy(Collection<T> source, Comparator<? super T> comparator) {
        List<T> copy = new ArrayList<>(source);
        sortingStrategy.sort(copy, comparator);
        return copy;
    }
}
