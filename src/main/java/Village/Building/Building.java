package Village.Building;

import Village.Character.Character;
import Village.Building.Attributes.CleanlinessLevel;
import Village.Character.Humanoid;
import Village.Character.Types.PranksterElfDecorator;
import Village.Building.Exceptions.BuildingFullException;
import Village.Building.Exceptions.MaintenanceException;
import Village.Building.Exceptions.UnauthorizedException;
import Village.Exceptions.VillageException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

/**
 * Classe abstraite racine représentant un bâtiment du Village de Noël.
 * <p>
 * Gère la capacité d'accueil, l'ouverture/fermeture, le niveau de propreté
 * ({@link CleanlinessLevel}), l'admission/expulsion des occupants avec synchronisation
 * bidirectionnelle sur {@link Character#getOccupes()}, ainsi que le déballage des
 * décorateurs ({@link PranksterElfDecorator}).
 * </p>
 */
public abstract class Building implements Iterable<Character> {
    protected String name;
    protected double area;
    protected int capacity;
    protected CleanlinessLevel cleanliness;
    protected boolean open;
    protected ArrayList<Character> occupants;

    /**
     * Construit un bâtiment avec ses caractéristiques validées.
     *
     * @param name        nom non nul et non vide
     * @param area        surface strictement positive et finie
     * @param capacity    capacité maximale (>= 0)
     * @param cleanliness niveau de propreté initial (par défaut {@link CleanlinessLevel#GOOD})
     * @param open        indique si le bâtiment est initialement ouvert
     */
    public Building(String name, double area, int capacity, CleanlinessLevel cleanliness, boolean open) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Building name cannot be null or blank");
        }
        if (area <= 0 || !Double.isFinite(area)) {
            throw new IllegalArgumentException("Building area must be a finite non-negative number");
        }
        if (capacity < 0) {
            throw new IllegalArgumentException("Building capacity cannot be negative");
        }
        this.name = name;
        this.area = area;
        this.capacity = capacity;
        this.cleanliness = cleanliness != null ? cleanliness : CleanlinessLevel.GOOD;
        this.open = open;
        this.occupants = new ArrayList<>();
    }

    /**
     * Admet un personnage dans le bâtiment après vérification de toutes les préconditions
     * (ouverture, vie, absence de doublon, type autorisé et capacité disponible).
     * <p>Retire automatiquement le personnage de son bâtiment précédent le cas échéant.</p>
     *
     * @param character le personnage à admettre
     * @throws VillageException si l'admission est refusée ou le bâtiment plein
     */
    public final void admit(Character character) throws VillageException {
        if (character == null) {
            throw new UnauthorizedException("Character cannot be null");
        }
        if (!open) {
            throw new UnauthorizedException(name + " is closed");
        }
        if (!character.isAlive()) {
            throw new UnauthorizedException(character.getName() + " is not alive");
        }
        if (containsCharacter(character)) {
            throw new UnauthorizedException(character.getName() + " is already in " + name);
        }
        if (!canAdmit(character)) {
            throw new UnauthorizedException(character.getName() + " cannot enter " + name);
        }
        if (occupants.size() >= capacity) {
            throw new BuildingFullException(name);
        }
        Building previous = character.getOccupes();
        if (previous != null && previous != this) {
            previous.remove(character);
        }
        occupants.add(character);
        character.setOccupes(this);
    }

    protected static Character unwrapCharacter(Character c) {
        Character current = c;
        while (current instanceof PranksterElfDecorator decorator) {
            current = decorator.unwrap();
        }
        return current;
    }

    private boolean containsCharacter(Character character) {
        Character target = unwrapCharacter(character);
        for (Character occupant : occupants) {
            if (unwrapCharacter(occupant) == target) {
                return true;
            }
        }
        return false;
    }

    public boolean remove(Character c) {
        if (c == null) {
            return false;
        }
        Character target = unwrapCharacter(c);
        Iterator<Character> iterator = occupants.iterator();
        while (iterator.hasNext()) {
            Character occupant = iterator.next();
            if (occupant == c || unwrapCharacter(occupant) == target) {
                iterator.remove();
                if (occupant.getOccupes() == this) {
                    occupant.setOccupes(null);
                }
                return true;
            }
        }
        return false;
    }

    public abstract boolean canAdmit(Character c);

    public boolean needsMaintenance() {
        return cleanliness.needsMaintenance();
    }

    /**
     * Dégrade la propreté du bâtiment d'un nombre donné d'étapes.
     *
     * @param steps nombre d'étapes de dégradation
     */
    public void deteriorateCleanliness(int steps) {
        for (int i = 0; i < steps; i++) {
            this.cleanliness = this.cleanliness.deteriorate();
        }
    }

    /**
     * Retire tous les occupants morts (ou nuls) du bâtiment et réinitialise leur référence {@code occupes}.
     *
     * @return la liste des personnages retirés
     */
    public List<Character> removeDeadOccupants() {
        List<Character> removed = new ArrayList<>();
        Iterator<Character> iterator = occupants.iterator();
        while (iterator.hasNext()) {
            Character c = iterator.next();
            if (c == null || !c.isAlive()) {
                iterator.remove();
                if (c != null) {
                    if (c.getOccupes() == this) {
                        c.setOccupes(null);
                    }
                    removed.add(c);
                }
            }
        }
        return removed;
    }

    /**
     * Effectue la maintenance du bâtiment (nettoyage à {@link CleanlinessLevel#GOOD}).
     *
     * @throws MaintenanceException si le bâtiment n'est pas vide ou est déjà propre
     */
    public void maintain() throws MaintenanceException {
        removeDeadOccupants();
        if (!occupants.isEmpty()) {
            throw new MaintenanceException(name + " must be empty for maintenance");
        }
        if (cleanliness == CleanlinessLevel.GOOD) {
            throw new MaintenanceException(name + " is already clean");
        }
        this.cleanliness = CleanlinessLevel.GOOD;
    }

    /**
     * Exécute les activités propres à ce type de bâtiment.
     *
     * @throws VillageException en cas d'erreur métier durant l'activité
     */
    public abstract void performActivities() throws VillageException;

    /**
     * Retourne les occupants de type {@link Humanoid} actuellement présents.
     *
     * @return la liste des humanoïdes occupants
     */
    public ArrayList<Humanoid> getHumanoid(){
        ArrayList<Humanoid> humanoids = new ArrayList<>();
            for (Character c: occupants ){
                if(c instanceof Humanoid){
                    humanoids.add((Humanoid) c);
                }
            }
        return humanoids;
    }
    @Override
    public Iterator<Character> iterator() {
        return Collections.unmodifiableList(occupants).iterator();
    }

    public String getName() {
        return name;
    }

    public double getArea() {
        return area;
    }

    public int getCapacity() {
        return capacity;
    }

    public CleanlinessLevel getCleanliness() {
        return cleanliness;
    }

    public boolean isOpen() {
        return open;
    }

    public List<Character> evictOccupants() {
        List<Character> evicted = new ArrayList<>(occupants);
        for (Character c : evicted) {
            remove(c);
        }
        return evicted;
    }

    public void setOpen(boolean open) {
        this.open = open;
        if (!open) {
            evictOccupants();
        }
    }

    public void open() {
        setOpen(true);
    }

    public void close() {
        setOpen(false);
    }

    public List<Character> getOccupants() {
        return Collections.unmodifiableList(occupants);
    }

    public int getOccupantsCount() {
        return occupants.size();
    }

    public String displayDetails() {
        return String.format(
                Locale.ROOT,
                "%s (%s) [area=%.1f, capacity=%d/%d, cleanliness=%s, open=%s]",
                name,
                getClass().getSimpleName(),
                area,
                occupants.size(),
                capacity,
                cleanliness.getLabel(),
                open ? "yes" : "no"

        );
    }

    @Override
    public String toString() {
        return displayDetails();
    }
}