package Village.Character;
import Village.Building.Building;
import Village.Character.Attributes.Food;
import Village.Character.Attributes.Gender;
import Village.Character.Exceptions.CharacterRestingException;

import javax.management.BadAttributeValueExpException;

public abstract class Character {
    private String name;
    private Gender gender;
    private Building occupes;
    private int age,hunger,fatigue,christmasMagic;
    private boolean alive = true;
    private boolean resting = false;
    public Character(String name, Gender gender, int age,int hunger,int fatigue,int christmasMagic){
        if(age > -1 && hunger > -1 && hunger < 101 && fatigue > -1 && fatigue < 101 && christmasMagic < 101 && christmasMagic > -1){
        this.name = name;
        this.gender = gender;
        this.age = age;
        this.fatigue = fatigue;
        this.christmasMagic = christmasMagic;
        this.hunger = hunger;
        }
        else throw new IllegalArgumentException("l'age et la faim et la magie de noel sont compris entre 0 et 100");
    }
    public abstract void makeSound();
    public void eatFood(Food food){
        if(food!= null){
        if(this.hunger - food.getFoodValue()< 0) this.hunger = 0;
        else this.hunger -= food.getFoodValue();}
        else throw new NullPointerException("La nourriture n'existe pas");
    }
    public void rest(){
        this.resting= true;
    }
    public void activate(){
        this.resting = false;
    }
    public void moveToBuiliding(Building building) throws CharacterRestingException {
        checkNotResting();
        this.occupes = building;
    }
    public void increaseMagics(int delta) {
        if(delta < 0) throw new IllegalArgumentException("Valeur nulle ou négative");
        if(this.christmasMagic + delta> 100) this.christmasMagic = 100;
        else this.christmasMagic += delta;
    }
    public void decreaseMagic(int delta){
        if(delta < 0) throw new IllegalArgumentException("Valeur nulle ou négative");
        if(this.christmasMagic - delta< 0) this.christmasMagic = 0;
        else this.christmasMagic -= delta;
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
        if(christmasMagic < 101 && christmasMagic > -1)this.christmasMagic = christmasMagic;
        else if (christmasMagic < 0) this.christmasMagic = 0;
        else christmasMagic = 100;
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

    public int getHunger() {
        return hunger;
    }

    public int getFatigue() {
        return fatigue;
    }

    public void checkNotResting() throws CharacterRestingException{
        if(resting) throw new CharacterRestingException("L'action n'est pas réalisable le Character se repose");
    }
}