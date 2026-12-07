package Village.Building.Type;

import Village.Building.Building;
import Village.Building.CleanlinessLevel;
import Village.Character.Character;
import Village.exceptions.VillageException;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

public class ClockTower extends Building {
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static volatile ClockTower instance;

    private LocalTime currentTime;
    private int totalMagic;

    private ClockTower() {
        super("Clock Tower", 80.0, 0, CleanlinessLevel.GOOD, false);
        this.currentTime = LocalTime.now();
        this.totalMagic = 0;
    }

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

    @Override
    public void performActivities() throws VillageException {
        updateTime();
    }

    public LocalTime getCurrentTime() {
        return currentTime;
    }

    public void setCurrentTime(LocalTime currentTime) {
        if (currentTime != null) {
            this.currentTime = currentTime;
        }
    }

    public void updateTime() {
        this.currentTime = LocalTime.now();
    }

    public String giveTime() {
        return currentTime.format(TIME_FORMATTER);
    }

    public int getTotalMagic() {
        return totalMagic;
    }

    public int computeTotalMagic(Collection<? extends Building> buildings) {
        if (buildings == null) {
            this.totalMagic = 0;
            return 0;
        }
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

    public int computeTotalMagicFromCharacters(Collection<? extends Character> characters) {
        if (characters == null) {
            this.totalMagic = 0;
            return 0;
        }
        Set<Character> uniqueCharacters = Collections.newSetFromMap(new IdentityHashMap<>());
        int sum = 0;
        for (Character c : characters) {
            if (c != null && c.isAlive() && uniqueCharacters.add(c)) {
                sum += c.getChristmasMagic();
            }
        }
        this.totalMagic = sum;
        return this.totalMagic;
    }

    @Override
    public String displayDetails() {
        return super.displayDetails() + String.format(" [time=%s, totalMagic=%d]", giveTime(), totalMagic);
    }
}
