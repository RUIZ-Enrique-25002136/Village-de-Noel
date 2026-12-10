package Village.Character.Types;

import Village.Building.Building;
import Village.Building.Type.Reserve;
import Village.Character.Attributes.Food;
import Village.Character.Character;
import Village.Building.Exceptions.MaintenanceException;
import Village.Exceptions.VillageException;

/**
 * Singleton (implémenté via {@code enum}) représentant le Père Noël
 * et ses actions d'administration sur les bâtiments, réserves et personnages du village.
 * <p>
 * Le Père Noël dispose d'un quota limité d'actions par tour de simulation
 * ({@value #MAX_ACTIONS_PER_TICK} actions), réinitialisé via {@link #resetActions()}.
 * </p>
 */
public enum SantaClausSingleton {
    /** Instance unique du Père Noël. */
    SANTA_CLAUS;

    /** Nombre maximal d'actions autorisées par tour (tick) de simulation. */
    private static final int MAX_ACTIONS_PER_TICK = 3;
    private int actionsLeft = MAX_ACTIONS_PER_TICK;

    /**
     * Retourne l'instance unique du Père Noël.
     *
     * @return l'instance unique du Père Noël
     */
    public static SantaClausSingleton getInstance() {
        return SANTA_CLAUS;
    }

    /**
     * Indique s'il reste au moins une action disponible pour le tour courant.
     *
     * @return {@code true} s'il reste au moins une action disponible pour le tour courant
     */
    public synchronized boolean canAct() {
        return actionsLeft > 0;
    }

    /**
     * Retourne le nombre d'actions restantes pour le tour courant.
     *
     * @return le nombre d'actions restantes pour le tour courant
     */
    public synchronized int getActionsLeft() {
        return actionsLeft;
    }

    /** Réinitialise le compteur d'actions du Père Noël au début d'un nouveau tour. */
    public synchronized void resetActions() {
        actionsLeft = MAX_ACTIONS_PER_TICK;
    }

    /** Termine immédiatement le tour du Père Noël en épuisant ses actions restantes. */
    public synchronized void endTurn() {
        actionsLeft = 0;
    }

    /** Décrémente le nombre d'actions restantes lorsqu'une action est effectuée. */
    private synchronized void consumeAction() {
        if (actionsLeft > 0) actionsLeft--;
    }

    /**
     * Inspecte un bâtiment sans consommer d'action.
     *
     * @param b le bâtiment à inspecter (peut être {@code null})
     * @return la description du bâtiment ou {@code "Bâtiment inconnu"} si {@code null}
     */
    public String inspect(Building b) {
        return b == null ? "Bâtiment inconnu" : b.toString(); // gratuit
    }

    /**
     * Déclenche la maintenance d'un bâtiment si le Père Noël dispose encore d'actions.
     *
     * @param b le bâtiment à entretenir
     * @return {@code true} si la maintenance a été effectuée, {@code false} si {@code b == null} ou quota épuisé
     * @throws MaintenanceException si le bâtiment ne peut être entretenu
     */
    public synchronized boolean maintainBuilding(Building b) throws MaintenanceException {
        if (b == null || !canAct()) return false;
        b.maintain();
        consumeAction();
        return true;
    }

    /**
     * Approvisionne une réserve alimentaire en nourriture si le quota d'actions le permet.
     *
     * @param reserve  la réserve cible
     * @param food     le type d'aliment à ajouter
     * @param quantity la quantité strictement positive à ajouter
     * @return {@code true} si l'ajout a été effectué, {@code false} sinon
     * @throws VillageException si la réserve est pleine ou refuse l'ajout
     */
    public synchronized boolean feedReserve(Reserve reserve, Food food, int quantity) throws VillageException {
        if (reserve == null || food == null || quantity <= 0 || !canAct()) return false;
        reserve.addFood(food, quantity);
        consumeAction();
        return true;
    }

    /**
     * Augmente la magie de Noël d'un personnage vivant si le quota d'actions le permet.
     *
     * @param c     le personnage bénéficiaire
     * @param delta le bonus de magie strictement positif
     * @return {@code true} si la magie a été augmentée, {@code false} sinon
     */
    public synchronized boolean boostMagic(Character c, int delta) {
        if (c == null || !c.isAlive() || delta <= 0 || !canAct()) return false;
        c.increaseMagic(delta);
        consumeAction();
        return true;
    }

    /**
     * Transfère un personnage vers un bâtiment de destination lorsque celui-ci peut l'admettre.
     * <p>La méthode {@link Building#admit(Character)} gère atomiquement le retrait du bâtiment précédent.</p>
     *
     * @param c    le personnage à déplacer
     * @param dest le bâtiment de destination
     * @return {@code true} si le transfert a réussi, {@code false} si les préconditions ou le quota échouent
     * @throws VillageException si l'admission dans {@code dest} échoue
     */
    public synchronized boolean transferCharacter(Character c, Building dest) throws VillageException {
        if (c == null || dest == null || !canAct() || c.getOccupes() == dest) return false;
        if (!dest.canAdmit(c) ) return false;
        dest.admit(c);
        consumeAction();
        return true;
    }
}