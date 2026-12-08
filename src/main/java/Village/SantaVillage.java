package Village;

import Village.Building.Building;
import Village.Character.Humanoid;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public class SantaVillage {
    ArrayList<Building> buildings = new ArrayList<>();
    HashSet<Character> characters = new HashSet<>();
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


}



