package Village.Character.Attributes;

import Village.Building.Building;
import Village.Building.Type.Reserve;
import Village.Character.Character;
import Village.exceptions.MaintenanceException;
import Village.exceptions.VillageException;

public enum SantaClausSingleton {
    SANTA_CLAUS;

    private static final int MAX_ACTIONS_PER_TICK = 3;
    private int actionsLeft = MAX_ACTIONS_PER_TICK;

    public static SantaClausSingleton getInstance() {
        return SANTA_CLAUS;
    }

    public synchronized boolean canAct() {
        return actionsLeft > 0;
    }

    public synchronized int getActionsLeft() {
        return actionsLeft;
    }

    public synchronized void resetActions() {
        actionsLeft = MAX_ACTIONS_PER_TICK;
    }

    public synchronized void endTurn() {
        actionsLeft = 0;
    }

    private synchronized void consumeAction() {
        if (actionsLeft > 0) actionsLeft--;
    }

    public String inspect(Building b) {
        return b == null ? "Bâtiment inconnu" : b.toString(); // gratuit
    }

    public boolean maintainBuilding(Building b) throws MaintenanceException {
        if (b == null || !canAct()) return false;
        b.maintain();
        consumeAction();
        return true;
    }

    public boolean feedReserve(Reserve reserve, Food food, int quantity) throws VillageException {
        if (reserve == null || food == null || quantity <= 0 || !canAct()) return false;
        reserve.addFood(food, quantity);
        consumeAction();
        return true;
    }

    public boolean boostMagic(Character c, int delta) {
        if (c == null || !c.isAlive() || delta <= 0 || !canAct()) return false;
        c.increaseMagic(delta);
        consumeAction();
        return true;
    }

    public boolean transferCharacter(Character c, Building dest) throws VillageException {
        if (c == null || c.getOccupes() == null || dest == null || !canAct() || c.getOccupes() == dest) return false;
        if (!dest.canAdmit(c) ) return false;
        dest.admit(c);
        c.getOccupes().remove(c);
        c.setOccupes(dest);
        consumeAction();
        return true;
    }
}