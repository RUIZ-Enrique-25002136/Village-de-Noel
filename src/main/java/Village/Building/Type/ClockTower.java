package Village.Building.Type;

import Village.Building.Building;
import Village.Building.Attributes.CleanlinessLevel;
import Village.Character.Character;
import Village.Character.Types.PranksterElfDecorator;
import Village.Building.Exceptions.MaintenanceException;
import Village.Exceptions.VillageException;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

/**
 * Tour de l'Horloge du village (Singleton thread-safe).
 * <p>
 * Bâtiment fermé n'accueillant aucun personnage et ne nécessitant jamais de maintenance.
 * Elle maintient l'heure courante du village et agrège la magie de Noël totale
 * des personnages vivants (en dédupliquant les instances décorées).
 * </p>
 */
public class ClockTower extends Building {
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static volatile ClockTower instance;

    private volatile LocalTime currentTime;
    private volatile int totalMagic;

    private ClockTower() {
        super("Clock Tower", 80.0, 0, CleanlinessLevel.GOOD, false);
        this.currentTime = LocalTime.now();
        this.totalMagic = 0;
    }

    /**
     * Retourne l'instance unique de la Tour de l'Horloge (double-checked locking).
     *
     * @return l'instance singleton {@link ClockTower}
     */
    public static ClockTower getInstance() {
        if (instance == null) {
            synchronized (ClockTower.class) {
                if (instance == null) {
                    instance = new ClockTower();
                }
            }
        }
        return instance;
    }

    @Override
    public boolean canAdmit(Character c) {
        return false;
    }

    /** Maintient la Tour de l'Horloge toujours fermée. */
    @Override
    public void setOpen(boolean open) {
        this.open = false;
    }

    @Override
    public boolean needsMaintenance() {
        return false;
    }

    @Override
    public void maintain() throws MaintenanceException {
        throw new MaintenanceException(name + " does not require maintenance");
    }

    /** Met à jour l'heure affichée par l'horloge. */
    @Override
    public void performActivities() throws VillageException {

        updateTime();
    }

    /** @return l'heure courante enregistrée */
    public LocalTime getCurrentTime() {
        return currentTime;
    }

    /**
     * Définit manuellement l'heure de l'horloge si non nulle.
     *
     * @param currentTime la nouvelle heure à afficher
     */
    public void setCurrentTime(LocalTime currentTime) {
        if (currentTime != null) {
            this.currentTime = currentTime;
        }
    }

    /** Actualise l'heure courante avec {@link LocalTime#now()}. */
    public void updateTime() {
        this.currentTime = LocalTime.now();
    }

    /**
     * Retourne l'heure courante formatée au format {@code HH:mm:ss}.
     *
     * @return la chaîne représentant l'heure
     */
    public String giveTime() {
        LocalTime time = currentTime;
        return time.format(TIME_FORMATTER);
    }

    /** @return le dernier total de magie de Noël calculé */
    public int getTotalMagic() {
        return totalMagic;
    }

    /**
     * Calcule et mémorise la somme de magie de Noël de tous les personnages vivants
     * présents dans la collection de bâtiments fournie.
     *
     * @param buildings les bâtiments à inspecter
     * @return la magie totale calculée
     */
    public int computeTotalMagic(Collection<? extends Building> buildings) {
        if (buildings == null) {
            this.totalMagic = 0;
            return 0;
        }
        // IdentityHashMap évite d'appeler equals/hashCode et garantit une déduplication par référence.
        Set<Character> uniqueCharacters = Collections.newSetFromMap(new IdentityHashMap<>());
        for (Building building : buildings) {
            if (building != null) {
                for (Character c : building) {
                    uniqueCharacters.add(c);
                }
            }
        }
        return computeTotalMagicFromCharacters(uniqueCharacters);
    }

    /**
     * Calcule et mémorise la somme de magie de Noël à partir d'une collection de personnages,
     * en déballant les décorateurs pour ne pas compter deux fois le même elfe.
     *
     * @param characters les personnages à additionner
     * @return la magie totale calculée
     */
    public int computeTotalMagicFromCharacters(Collection<? extends Character> characters) {
        if (characters == null) {
            this.totalMagic = 0;
            return 0;
        }
        Set<Character> uniqueCharacters = Collections.newSetFromMap(new IdentityHashMap<>());
        int sum = 0;
        for (Character c : characters) {
            Character actual = unwrapDecorator(c);
            if (actual != null && actual.isAlive() && uniqueCharacters.add(actual)) {
                sum += actual.getChristmasMagic();
            }
        }
        this.totalMagic = sum;
        return this.totalMagic;
    }

    private Character unwrapDecorator(Character c) {
        Character current = c;
        while (current instanceof PranksterElfDecorator decorator) {
            current = decorator.unwrap();
        }
        return current;
    }

    @Override
    public String displayDetails() {
        return super.displayDetails() + String.format(" [time=%s, totalMagic=%d]", giveTime(), totalMagic);
    }
}
