package Village.Building.Type;

import Village.Building.Building;
import Village.Building.Attributes.CleanlinessLevel;
import Village.Character.Attributes.Food;
import Village.Character.Character;
import Village.Building.Exceptions.BuildingFullException;
import Village.Building.Exceptions.InsufficientFoodException;
import Village.Building.Exceptions.MaintenanceException;
import Village.Building.Exceptions.UnauthorizedException;
import Village.Exceptions.VillageException;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/**
 * Réserve alimentaire du village stockant des rations par type de {@link Food}.
 * <p>
 * Bâtiment toujours fermé aux personnages et ne nécessitant pas de maintenance,
 * dédié à la gestion des stocks de nourriture.
 * </p>
 */
public class Reserve extends Building {
    /** Capacité maximale de stockage par défaut. */
    public static final int DEFAULT_MAX_FOOD_CAPACITY = 100;

    private final int maxFoodCapacity;
    private final EnumMap<Food, Integer> stock;

    /**
     * Construit une réserve avec la capacité par défaut ({@value #DEFAULT_MAX_FOOD_CAPACITY}).
     *
     * @param name nom de la réserve
     * @param area superficie
     */
    public Reserve(String name, double area) {
        this(name, area, DEFAULT_MAX_FOOD_CAPACITY);
    }

    /**
     * Construit une réserve avec une capacité maximale de stockage donnée.
     *
     * @param name            nom de la réserve
     * @param area            superficie
     * @param maxFoodCapacity capacité maximale en nombre total de rations (>= 0)
     * @throws IllegalArgumentException si {@code maxFoodCapacity < 0}
     */
    public Reserve(String name, double area, int maxFoodCapacity) {
        super(name, area, 0, CleanlinessLevel.GOOD, false);
        if (maxFoodCapacity < 0) {
            throw new IllegalArgumentException("Max food capacity cannot be negative");
        }
        this.maxFoodCapacity = maxFoodCapacity;
        this.stock = new EnumMap<>(Food.class);
    }

    /** Maintient la réserve toujours fermée aux occupants. */
    @Override
    public void setOpen(boolean open) {
        this.open = false;
    }

    @Override
    public boolean canAdmit(Character c) {
        return false;
    }

    @Override
    public boolean needsMaintenance() {
        return false;
    }

    @Override
    public void maintain() throws MaintenanceException {
        throw new MaintenanceException(name + " does not require maintenance");
    }

    @Override
    public void performActivities() throws VillageException {
    }

    /**
     * Ajoute une quantité donnée d'un aliment au stock.
     *
     * @param food     le type d'aliment (non nul)
     * @param quantity la quantité à ajouter (> 0)
     * @throws VillageException si l'aliment est nul, la quantité invalide ou la réserve pleine
     */
    public void addFood(Food food, int quantity) throws VillageException {
        if (food == null) {
            throw new UnauthorizedException("Food cannot be null");
        }
        if (quantity <= 0) {
            throw new UnauthorizedException("Food quantity to add must be positive");
        }
        if ((long) getTotalFoodCount() + quantity > maxFoodCapacity) {
            throw new BuildingFullException(name);
        }
        stock.merge(food, quantity, Integer::sum);
    }

    /**
     * Retire une quantité donnée d'un aliment du stock.
     *
     * @param food     l'aliment à consommer (non nul)
     * @param quantity la quantité à prélever (> 0)
     * @throws VillageException si le stock est insuffisant ou les paramètres invalides
     */
    public void consumeFood(Food food, int quantity) throws VillageException {
        if (food == null) {
            throw new UnauthorizedException("Food cannot be null");
        }
        if (quantity <= 0) {
            throw new UnauthorizedException("Food quantity to consume must be positive");
        }
        int available = getFoodQuantity(food);
        if (available < quantity) {
            throw new InsufficientFoodException(food);
        }
        if (available == quantity) {
            stock.remove(food);
        } else {
            stock.put(food, available - quantity);
        }
    }

    /**
     * Retourne la quantité disponible pour un aliment donné.
     *
     * @param food l'aliment recherché
     * @return la quantité en stock (0 si absent ou {@code null})
     */
    public int getFoodQuantity(Food food) {
        if (food == null) {
            return 0;
        }
        return stock.getOrDefault(food, 0);
    }

    /**
     * Retourne le nombre total de rations actuellement stockées.
     *
     * @return le nombre total de rations actuellement stockées
     */
    public int getTotalFoodCount() {
        int total = 0;
        for (int qty : stock.values()) {
            total += qty;
        }
        return total;
    }

    /**
     * Retourne la capacité maximale de rations de la réserve.
     *
     * @return la capacité maximale de rations de la réserve
     */
    public int getMaxFoodCapacity() {
        return maxFoodCapacity;
    }

    /**
     * Vérifie si la réserve dispose d'au moins {@code quantity} rations de {@code food}.
     *
     * @param food     l'aliment recherché
     * @param quantity la quantité requise
     * @return {@code true} si le stock est suffisant
     */
    public boolean hasFood(Food food, int quantity) {
        return food != null && quantity > 0 && getFoodQuantity(food) >= quantity;
    }

    /**
     * Retourne une vue non modifiable du stock par aliment.
     *
     * @return une vue non modifiable du stock par aliment
     */
    public Map<Food, Integer> getStock() {
        return Collections.unmodifiableMap(stock);
    }

    @Override
    public String displayDetails() {
        return super.displayDetails() + String.format(" [foodStock=%d/%d]", getTotalFoodCount(), maxFoodCapacity);
    }
}
