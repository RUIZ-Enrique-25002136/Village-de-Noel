package Village.Character;
import Village.Building.Building;
import Village.Character.Attributes.Food;
import Village.Character.Attributes.Gender;
import Village.Character.Exceptions.CharacterRestingException;

public abstract class Character {
    private String name;
    private Gender gender;
    private Building occupes;
    private int age,hunger,fatigue,christmasMagic;
    private boolean alive = true;
    private boolean resting = true;
    public Character(String name, Gender gender, int age,int hunger,int fatigue,int christmasMagic){
        this.name = name;
        this.gender = gender;
        this.age = age;
        this.fatigue = fatigue;
        this.christmasMagic = christmasMagic;
        this.hunger = hunger;
    }
    public abstract void makeSound();
    public void eatFood(Food food){
        if (food == null) return;
        if(this.hunger - food.getFoodValue()< 0) this.hunger = 0;
        else this.hunger -= food.getFoodValue();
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
    public void increaseMagic(int delta){
        if(this.christmasMagic + delta> 100) this.christmasMagic = 100;
        else this.christmasMagic += delta;
    }
    public void decreaseMagic(int delta){
        if(this.christmasMagic - delta< 0) this.christmasMagic = 0;
        else this.christmasMagic -= delta;
    }
    public boolean compareto(Character other){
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

    public int getFatigue() {
        return fatigue;
    }

    public void checkNotResting() throws CharacterRestingException{
        if(resting) throw new CharacterRestingException("L'action n'est pas réalisable le Character se repose");
    }
}