package Village.Building.Type;

import Village.Building.Building;
import Village.Building.Attributes.CleanlinessLevel;
import Village.Character.Attributes.Food;
import Village.Character.Character;
import Village.Building.Exceptions.InsufficientFoodException;
import Village.Building.Exceptions.MaintenanceException;
import Village.Building.Exceptions.UnauthorizedException;
import Village.Exceptions.VillageException;

import java.util.ArrayList;
import java.util.List;

/**
 * Confiserie / réfectoire du village permettant de nourrir tous les types de personnages vivants.
 * <p>
 * Peut fonctionner de façon autonome ou puiser ses rations dans une {@link Reserve} associée.
 * </p>
 */
public class Confectionery extends Building {
    private Food defaultFood;
    private Reserve reserve;

    /**
     * Construit une confiserie sans réserve associée.
     *
     * @param name        nom de la confiserie
     * @param area        superficie
     * @param capacity    capacité d'accueil
     * @param cleanliness niveau de propreté initial
     * @param open        ouverture initiale
     * @param defaultFood nourriture servie par défaut ({@link Food#COOKIE} si {@code null})
     */
    public Confectionery(String name, double area, int capacity, CleanlinessLevel cleanliness, boolean open, Food defaultFood) {
        this(name, area, capacity, cleanliness, open, defaultFood, null);
    }

    /**
     * Construit une confiserie liée à une réserve de nourriture.
     *
     * @param name        nom de la confiserie
     * @param area        superficie
     * @param capacity    capacité d'accueil
     * @param cleanliness niveau de propreté initial
     * @param open        ouverture initiale
     * @param defaultFood nourriture servie par défaut ({@link Food#COOKIE} si {@code null})
     * @param reserve     réserve de nourriture associée (peut être {@code null})
     */
    public Confectionery(String name, double area, int capacity, CleanlinessLevel cleanliness, boolean open, Food defaultFood, Reserve reserve) {
        super(name, area, capacity, cleanliness, open);
        this.defaultFood = defaultFood != null ? defaultFood : Food.COOKIE;
        this.reserve = reserve;
    }

    /**
     * Retourne la nourriture servie par défaut lors des activités.
     *
     * @return la nourriture servie par défaut lors des activités
     */
    public Food getDefaultFood() {
        return defaultFood;
    }

    /**
     * Modifie la nourriture servie par défaut.
     *
     * @param defaultFood le nouvel aliment par défaut (non nul)
     * @throws IllegalArgumentException si {@code defaultFood} est {@code null}
     */
    public void setDefaultFood(Food defaultFood) {
        if (defaultFood == null) {
            throw new IllegalArgumentException("Default food cannot be null");
        }
        this.defaultFood = defaultFood;
    }

    /**
     * Retourne la réserve associée à cette confiserie.
     *
     * @return la réserve associée, ou {@code null} s'il n'y en a pas
     */
    public Reserve getReserve() {
        return reserve;
    }

    /**
     * Associe une réserve alimentaire à cette confiserie.
     *
     * @param reserve la réserve à associer à cette confiserie
     */
    public void setReserve(Reserve reserve) {
        this.reserve = reserve;
    }

    @Override
    public boolean canAdmit(Character c) {
        return c != null && c.isAlive();
    }

    /**
     * Sert un aliment précis à un occupant présent dans la confiserie.
     *
     * @param character le personnage à nourrir
     * @param food      l'aliment servi
     * @throws VillageException si le bâtiment est fermé, sale, ou si le personnage est absent/mort
     */
    public void serve(Character character, Food food) throws VillageException {
        if (!open) {
            throw new UnauthorizedException(name + " is closed");
        }
        if (character == null || !occupants.contains(character)) {
            throw new UnauthorizedException("Character must be inside " + name + " to eat");
        }
        if (!character.isAlive()) {
            throw new UnauthorizedException(character.getName() + " is not alive");
        }
        if (food == null) {
            throw new UnauthorizedException("Food cannot be null");
        }
        if (cleanliness == CleanlinessLevel.POOR) {
            throw new MaintenanceException(name + " requires maintenance before serving");
        }
        character.eatFood(food);
        deteriorateCleanliness(1);
    }

    /**
     * Nourrit tous les occupants vivants de la confiserie sans consommer de réserve.
     *
     * @param food l'aliment distribué
     * @throws VillageException si le bâtiment est fermé, sale ou l'aliment nul
     */
    public void feedOccupants(Food food) throws VillageException {
        if (food == null) {
            throw new UnauthorizedException("Food cannot be null");
        }
        if (!open) {
            throw new UnauthorizedException(name + " is closed");
        }
        if (occupants.isEmpty()) {
            return;
        }
        boolean hasAlive = occupants.stream().anyMatch(Character::isAlive);
        if (!hasAlive) {
            return;
        }
        if (cleanliness == CleanlinessLevel.POOR) {
            throw new MaintenanceException(name + " requires maintenance before serving");
        }
        for (Character c : occupants) {
            if (c.isAlive()) {
                c.eatFood(food);
            }
        }
        deteriorateCleanliness(1);
    }

    /**
     * Nourrit tous les occupants vivants en prélevant exactement une ration par occupant
     * dans la réserve fournie.
     *
     * @param reserve la réserve dans laquelle prélever les rations
     * @param food    l'aliment distribué
     * @throws VillageException si le stock est insuffisant ou les conditions d'accès invalides
     */
    public void feedOccupants(Reserve reserve, Food food) throws VillageException {
        if (reserve == null) {
            throw new UnauthorizedException("Reserve cannot be null");
        }
        if (food == null) {
            throw new UnauthorizedException("Food cannot be null");
        }
        if (!open) {
            throw new UnauthorizedException(name + " is closed");
        }
        List<Character> aliveOccupants = new ArrayList<>();
        for (Character c : occupants) {
            if (c.isAlive()) {
                aliveOccupants.add(c);
            }
        }
        if (aliveOccupants.isEmpty()) {
            return;
        }
        if (cleanliness == CleanlinessLevel.POOR) {
            throw new MaintenanceException(name + " requires maintenance before serving");
        }
        if (!reserve.hasFood(food, aliveOccupants.size())) {
            throw new InsufficientFoodException(food);
        }
        reserve.consumeFood(food, aliveOccupants.size());
        for (Character c : aliveOccupants) {
            c.eatFood(food);
        }
        deteriorateCleanliness(1);
    }

    @Override
    public void performActivities() throws VillageException {
        if (!open || occupants.isEmpty()) {
            return;
        }
        if (cleanliness == CleanlinessLevel.POOR) {
            throw new MaintenanceException(name + " requires maintenance before serving");
        }
        if (reserve != null) {
            feedOccupants(reserve, defaultFood);
        } else {
            feedOccupants(defaultFood);
        }
    }
}
