package Village.Character;

import Village.Building.Building;
import Village.Character.Attributes.Food;
import Village.Character.Attributes.Gender;
import Village.exceptions.VillageException;

import java.util.Objects;

/**
 * Classe abstraite racine représentant tout personnage du Village de Noël
 * (humanoïde ou créature).
 * <p>
 * Encapsule l'identité, l'état vital, le niveau de faim, de fatigue,
 * de magie de Noël (bornés entre 0 et 100), le cycle de vie ({@link #passTime()})
 * ainsi que le bâtiment occupé.
 * </p>
 */
public abstract class Character {
    private String name;
    private Gender gender;
    private Building occupes;
    private int age,hunger,fatigue,christmasMagic;
    private boolean alive = true;
    private boolean resting = false;

    /**
     * Construit un personnage avec ses attributs initiaux validés.
     *
     * @param name           nom du personnage (non nul)
     * @param gender         genre du personnage (non nul)
     * @param age            âge (>= 0)
     * @param hunger         niveau de faim initial dans [0, 100]
     * @param fatigue        niveau de fatigue initial dans [0, 100]
     * @param christmasMagic niveau de magie de Noël initial dans [0, 100]
     */
    public Character(String name, Gender gender, int age,int hunger,int fatigue,int christmasMagic){
        if(age > -1 && hunger > -1 && hunger < 101 && fatigue > -1 && fatigue < 101 && christmasMagic < 101 && christmasMagic > -1 && name != null && gender != null){
        this.name = name;
        this.gender = gender;
        this.age = age;
        this.fatigue = fatigue;
        this.christmasMagic = christmasMagic;
        this.hunger = hunger;
        }
        else System.out.println("Argument invalides");
    }
    /** Émet le cri ou son caractéristique du personnage. */
    public abstract void makeSound();

    /** Sort le personnage de son état de repos. */
    public void activate(){

        this.resting = false;
    }


    /**
     * Augmente la magie de Noël sans dépasser 100 (ignore les valeurs négatives).
     *
     * @param delta quantité positive à ajouter
     */
    public void increaseMagic(int delta) {
        if(delta < 0) return;
        christmasMagic = Math.clamp(christmasMagic + delta,0,100);

    }

    /**
     * Diminue la magie de Noël sans descendre sous 0 (ignore les valeurs négatives).
     *
     * @param delta quantité positive à retirer
     */
    public void decreaseMagic(int delta){
       if(delta < 0) return;
        christmasMagic = Math.clamp(christmasMagic - delta,0,100);

    }

    /**
     * Compare l'état fonctionnel de ce personnage à un autre.
     *
     * @param other l'autre personnage à comparer
     * @return {@code true} si les attributs d'état sont identiques
     */
    public boolean compareTo(Character other) {
        if (other == null) {
            return false;
        }
        if (this == other) {
            return true;
        }
        return this.hunger == other.hunger
                && Objects.equals(this.name, other.name)
                && gender == other.gender
                && fatigue == other.fatigue
                && resting == other.resting
                && christmasMagic == other.christmasMagic
                && alive == other.alive;
    }
    /**
     * Retourne le nom du personnage.
     *
     * @return le nom du personnage
     */
    public String getName() {
        return name;
    }

    /**
     * Retourne le genre du personnage.
     *
     * @return le genre du personnage
     */
    public Gender getGender() {
        return gender;
    }

    /**
     * Retourne l'âge du personnage.
     *
     * @return l'âge du personnage
     */
    public int getAge() {
        return age;
    }

    /**
     * Modifie l'âge du personnage (borné à {@code >= 0}).
     *
     * @param age le nouvel âge
     */
    public void setAge(int age) {
        this.age = Math.max(0, age);
    }

    /**
     * Retourne le niveau de magie de Noël du personnage.
     *
     * @return le niveau de magie de Noël dans [0, 100]
     */
    public int getChristmasMagic() {
        return this.christmasMagic;
    }

    /**
     * Définit le niveau de magie de Noël en le bornant dans [0, 100].
     *
     * @param christmasMagic le nouveau niveau de magie
     */
    public void setChristmasMagic(int christmasMagic) {
        this.christmasMagic = Math.clamp(christmasMagic, 0, 100);
    }

    /**
     * Diminue la fatigue du personnage sans descendre sous 0.
     *
     * @param delta décrément strictement positif
     */
    public void decreaseFatigue(int delta) {
        if (delta > 0) {
            this.fatigue = Math.max(0, this.fatigue - delta);
        }
    }

    /**
     * Augmente la fatigue du personnage sans dépasser 100.
     *
     * @param delta incrément strictement positif
     */
    public void increaseFatigue(int delta) {
        if (delta > 0) {
            this.fatigue = Math.min(100, this.fatigue + delta);
        }
    }

    /**
     * Indique si le personnage est actuellement au repos.
     *
     * @return {@code true} si le personnage est au repos
     */
    public boolean isResting() {
        return resting;
    }

    /**
     * Modifie l'état vital du personnage.
     *
     * @param alive {@code true} si le personnage est en vie
     */
    public void setAlive(boolean alive) {
        this.alive = alive;
    }

    /**
     * Indique si le personnage est en vie.
     *
     * @return {@code true} si le personnage est vivant
     */
    public boolean isAlive() {
        return alive;
    }

    /**
     * Retourne le bâtiment actuellement occupé par le personnage.
     *
     * @return le bâtiment occupé, ou {@code null} s'il est à l'extérieur
     */
    public Building getOccupes() {
        return occupes;
    }

    /**
     * Met à jour la référence vers le bâtiment occupé par le personnage.
     *
     * @param building le bâtiment occupé (ou {@code null} s'il est dehors)
     */
    public void setOccupes(Building building) {
        this.occupes = building;
    }

    /**
     * Retourne le niveau de faim actuel du personnage.
     *
     * @return la faim dans [0, 100]
     */
    public int getHunger() {
        return hunger;
    }

    /**
     * Modifie le genre du personnage.
     *
     * @param gender le nouveau genre du personnage
     */
    public void setGender(Gender gender) {
        this.gender = gender;
    }

    /**
     * Retourne le niveau de fatigue actuel du personnage.
     *
     * @return la fatigue dans [0, 100]
     */
    public int getFatigue() {
        return fatigue;
    }

    /**
     * Retourne une représentation textuelle présentant le nom et la classe du personnage.
     *
     * @return une représentation textuelle du personnage
     */
    @Override
    public String toString() {
        return "Hello i am " + getName() + " the " + this.getClass().getSimpleName();
    }

    /**
     * Augmente la faim du personnage sans dépasser 100.
     *
     * @param delta incrément strictement positif
     */
    public void increaseHunger(int delta) {
        if (delta > 0) {
            this.hunger = Math.min(100, this.hunger + delta);
        }
    }

    /**
     * Diminue la faim du personnage sans descendre sous 0.
     *
     * @param delta décrément strictement positif
     */
    public void decreaseHunger(int delta) {
        if (delta > 0) {
            this.hunger = Math.max(0, this.hunger - delta);
        }
    }

    /**
     * Définit la faim du personnage en la bornant dans l'intervalle [0, 100].
     *
     * @param hunger nouveau niveau de faim
     */
    public void setHunger(int hunger) {
        this.hunger = Math.clamp(hunger, 0, 100);
    }

    /**
     * Fait avancer d'un pas de simulation l'état du personnage :
     * <ul>
     *   <li>Au repos : récupère 10 de fatigue et prend 2 de faim.</li>
     *   <li>Actif : prend 5 de fatigue et 5 de faim.</li>
     *   <li>Si la faim ou la fatigue dépasse 80, la magie diminue de 2.</li>
     *   <li>Si la fatigue retombe à 0 pendant le repos, le personnage se réveille ({@link #activate()}).</li>
     *   <li>Vérifie enfin si le personnage meurt via {@link #die()}.</li>
     * </ul>
     */
    public void passTime() {
        if (!alive) return;

        if (resting) {
            decreaseFatigue(10);
            increaseHunger(2);
        } else {
            increaseFatigue(5);
            increaseHunger(5);
        }

        if (hunger > 80 || fatigue > 80) {
            decreaseMagic(2);
        }
        if (resting && fatigue == 0) {
            activate();
        }

        die();
    }

    /**
     * Indique si le personnage est affamé ({@code hunger >= 80}).
     *
     * @return {@code true} si le personnage est affamé ({@code hunger >= 80})
     */
    public boolean isStarving() {
        return hunger >= 80;
    }

    /**
     * Indique si le personnage est épuisé ({@code fatigue >= 80}).
     *
     * @return {@code true} si le personnage est épuisé ({@code fatigue >= 80})
     */
    public boolean isExhausted() {
        return fatigue >= 80;
    }

    /** Tue le personnage si sa faim ou sa fatigue atteint 100. */
    public void die() {
        if (hunger >= 100 || fatigue >= 100) {
            this.alive = false;
        }
    }

    /** Met le personnage au repos s'il est encore en vie. */
    public void rest() {
        if (alive) this.resting = true;
    }

    /**
     * Fait manger un aliment au personnage vivant, réduisant sa faim
     * et augmentant légèrement sa fatigue (+1).
     *
     * @param food l'aliment consommé (ignoré si {@code null} ou si le personnage est mort)
     */
    public void eatFood(Food food) {
        if (!alive) return;
        if (food == null) {
            System.out.println("La nourriture n'existe pas");
            return;
        }
        decreaseHunger(food.getFoodValue());
        increaseFatigue(1);
    }

    /**
     * Déplace le personnage vers le bâtiment cible en déléguant à {@link Building#admit(Character)}.
     *
     * @param building le bâtiment cible (ignoré si {@code null})
     * @throws VillageException si le bâtiment refuse ou est plein
     */
    public void moveToBuiliding(Building building) throws VillageException {
            if (building != null) {
                building.admit(this);
            }

    }

}
