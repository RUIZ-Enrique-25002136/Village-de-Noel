package Village.Building;

import Village.Character.Character;
import Village.exceptions.BuildingFullException;
import Village.exceptions.MaintenanceException;
import Village.exceptions.UnauthorizedException;
import Village.exceptions.VillageException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public abstract class Building implements Iterable<Character> {
    protected String name;
    protected double area;
    protected int capacity;
    protected CleanlinessLevel cleanliness;
    protected boolean open;
    protected ArrayList<Character> occupants;

    public Building(String name, double area, int capacity, CleanlinessLevel cleanliness, boolean open) {
        this.name = name;
        this.area = area;
        this.capacity = capacity;
        this.cleanliness = cleanliness != null ? cleanliness : CleanlinessLevel.GOOD;
        this.open = open;
        this.occupants = new ArrayList<>();
    }

    public final void admit(Character character) throws VillageException {
        if (character == null) {
            throw new UnauthorizedException("Character cannot be null");
        }
        if (!character.isAlive()) {
            throw new UnauthorizedException(character.getName() + " is not alive");
        }
        if (occupants.contains(character)) {
            throw new UnauthorizedException(character.getName() + " is already in " + name);
        }
        if (!canAdmit(character)) {
            throw new UnauthorizedException(character.getName() + " cannot enter " + name);
        }
        if (occupants.size() >= capacity) {
            throw new BuildingFullException(name);
        }
        occupants.add(character);
    }

    public boolean remove(Character c) {
        return occupants.remove(c);
    }

    public abstract boolean canAdmit(Character c);

    public boolean needsMaintenance() {
        return cleanliness.needsMaintenace();
    }

    protected void deteriorateCleanliness(int steps) {
        for (int i = 0; i < steps; i++) {
            this.cleanliness = this.cleanliness.deteriorate();
        }
    }

    public void maintain() throws MaintenanceException {
        if (!occupants.isEmpty()) {
            throw new MaintenanceException(name + " must be empty for maintenance");
        }
        if (cleanliness == CleanlinessLevel.GOOD) {
            throw new MaintenanceException(name + " is already clean");
        }
        this.cleanliness = CleanlinessLevel.GOOD;
    }

    public abstract void performActivities() throws VillageException;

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

    public List<Character> getOccupants() {
        return Collections.unmodifiableList(occupants);
    }

    public int getOccupantsCount() {
        return occupants.size();
    }

    public String displayDetails() {
        return String.format(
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