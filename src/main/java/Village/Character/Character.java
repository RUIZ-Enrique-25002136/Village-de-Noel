package Village.Character;
import Village.Building.Building;
import Village.Character.Attributes.Food;
import Village.Character.Attributes.Gender;
import Village.Character.Exceptions.CharacterRestingException;
import Village.exceptions.VillageException;

import javax.management.BadAttributeValueExpException;

public abstract class Character {
    private String name;
    private Gender gender;
    private Building occupes;
    private int age,hunger,fatigue,christmasMagic;
    private boolean alive = true;
    private boolean resting = false;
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
    public abstract void makeSound();

    public void activate(){

        this.resting = false;
    }


    public void increaseMagic(int delta) {
        christmasMagic = Math.clamp(christmasMagic + delta,0,100);

    }
    public void decreaseMagic(int delta){
        christmasMagic = Math.clamp(christmasMagic - delta,0,100);

    }
    public boolean compareTo(Character other){
        if(other ==null){
            return false;
        }
        if(this == other){
            return true;
        }
        else
            return this.hunger == other.hunger
                    && this.name.equals(other.name)
                    && gender == other.gender
                    && fatigue == other.fatigue
                    &&  resting == other.resting
                    && christmasMagic == other.christmasMagic
                    && alive == other.alive;
    }
    public String getName() {
        return name;
    }

    public Gender getGender() {
        return gender;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = Math.max(0, age);
    }

    public int getChristmasMagic(){
        return this.christmasMagic;
    }

    public void setChristmasMagic(int christmasMagic) {
        this.christmasMagic = Math.clamp(christmasMagic, 0, 100);
    }

    public void decreaseFatigue(int delta) {
        if (delta > 0) {
            this.fatigue = Math.max(0, this.fatigue - delta);
        }
    }

    public void increaseFatigue(int delta) {
        if (delta > 0) {
            this.fatigue = Math.min(100, this.fatigue + delta);
        }
    }
    public boolean isResting(){
        return resting;
    }

    public void setAlive(boolean alive) {
        this.alive = alive;
    }
    public boolean isAlive(){
        return alive;
    }

    public Building getOccupes() {
        return occupes;
    }

    public void setOccupes(Building building) {
        this.occupes = building;
    }

    public int getHunger() {
        return hunger;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }


    public int getFatigue() {
        return fatigue;
    }

    public String toString(){
        return "Hello i am " + getName() + "the" + this.getClass().getName();
    }
    public void increaseHunger(int delta) {
        if (delta > 0) {
            this.hunger = Math.min(100, this.hunger + delta);
        }
    }

    public void decreaseHunger(int delta) {
        if (delta > 0) {
            this.hunger = Math.max(0, this.hunger - delta);
        }
    }

    // setHunger borné
    public void setHunger(int hunger) {
        this.hunger = Math.clamp(hunger, 0, 100);
    }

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

    public boolean work() {
        if (!alive || resting) return false;
        increaseFatigue(15);
        increaseHunger(10);
        return true;
    }

    public boolean isStarving() {
        return hunger >= 80;
    }

    public boolean isExhausted() {
        return fatigue >= 80;
    }

    public boolean die() {
        if (hunger >= 100 || fatigue >= 100) {
            this.alive = false;
        }
        return !alive;
    }

    public void rest() {
        if (alive) this.resting = true;
    }

    public void eatFood(Food food) {
        if (!alive) return;
        if (food == null) {
            System.out.println("La nourriture n'existe pas");
            return;
        }
        decreaseHunger(food.getFoodValue());
        increaseFatigue(1);
    }

    public void moveToBuiliding(Building building) throws VillageException {
        if (building != null && building.canAdmit(this)) {
            if (this.occupes != null) {
                this.occupes.remove(this);
            }
            this.occupes = building;
            building.admit(this);
        }
    }

}
