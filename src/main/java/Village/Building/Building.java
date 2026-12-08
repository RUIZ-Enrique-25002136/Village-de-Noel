package Village.Building;

import Village.Character.Character;
import Village.Building.CleanlinessLevel;
import Village.Character.Humanoid;
import Village.exceptions.BuildingFullException;
import Village.exceptions.MaintenanceException;
import Village.exceptions.UnauthorizedException;
import Village.exceptions.VillageException;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;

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
        this.cleanliness = cleanliness;
        this.open = open;
        this.occupants = new ArrayList<>();
    }

    public final void admit(Character character) throws VillageException {
        if (character == null) {
            throw new UnauthorizedException("Character cannot be null");
        }
        if (occupants.size() >= capacity) {
            throw new BuildingFullException(name);
        }
        if (!canAdmit(character)) {
            throw new UnauthorizedException(character.getName() + " cannot enter " + name);
        }
        occupants.add(character);
    }

    public boolean remove(Character c) {
        return occupants.remove(c);
    }

    public abstract boolean canAdmit(Character c);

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

    public int getOccupantsCount() {
        return occupants.size();
    }
}