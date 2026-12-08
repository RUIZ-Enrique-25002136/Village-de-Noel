package Village.Building.Type;

import Village.Building.Building;
import Village.Building.CleanlinessLevel;
import Village.Character.Attributes.Food;
import Village.Character.Character;
import Village.exceptions.BuildingFullException;
import Village.exceptions.InsufficientFoodException;
import Village.exceptions.MaintenanceException;
import Village.exceptions.UnauthorizedException;
import Village.exceptions.VillageException;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public class Reserve extends Building {
    public static final int DEFAULT_MAX_FOOD_CAPACITY = 100;

    private final int maxFoodCapacity;
    private final EnumMap<Food, Integer> stock;

    public Reserve(String name, double area) {
        this(name, area, DEFAULT_MAX_FOOD_CAPACITY);
    }

    public Reserve(String name, double area, int maxFoodCapacity) {
        super(name, area, 0, CleanlinessLevel.GOOD, false);
        if (maxFoodCapacity < 0) {
            throw new IllegalArgumentException("Max food capacity cannot be negative");
        }
        this.maxFoodCapacity = maxFoodCapacity;
        this.stock = new EnumMap<>(Food.class);
    }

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

    public int getFoodQuantity(Food food) {
        if (food == null) {
            return 0;
        }
        return stock.getOrDefault(food, 0);
    }

    public int getTotalFoodCount() {
        int total = 0;
        for (int qty : stock.values()) {
            total += qty;
        }
        return total;
    }

    public int getMaxFoodCapacity() {
        return maxFoodCapacity;
    }

    public boolean hasFood(Food food, int quantity) {
        return food != null && quantity > 0 && getFoodQuantity(food) >= quantity;
    }

    public Map<Food, Integer> getStock() {
        return Collections.unmodifiableMap(stock);
    }

    @Override
    public String displayDetails() {
        return super.displayDetails() + String.format(" [foodStock=%d/%d]", getTotalFoodCount(), maxFoodCapacity);
    }
}
