package Village.Character;

import Village.Character.Attributes.Gender;
import Village.Character.Types.*;
import Village.Lycanthrope.AgeCategory;

import java.util.Locale;

public class CharacterFactory {
    public static Humanoid createHumanoid(String type, String name, Gender gender, int age, int strength, AgeCategory ageCategory, double impetuosityFactor){
        Humanoid k = null;
        switch(type.toUpperCase()){
            case "ELF" -> k = new ChristmasElf(name,gender,age,0,0,0);
            case "POSTALELF" -> k = new PostalElf(name,gender,age,0,0,0);
            case "FAIRY" -> k = new ChristmasFairy(name,gender,age,0,0,0);
            case "SNOWMAN" ->  new LivingSnowman(name,gender,age,0,0,0);
            case "WEREWOLF" -> new Lycanthrope(name,gender,age,0,0,0,ageCategory,strength,impetuosityFactor);
            case "NORTHERNSPIRIT" -> new NorthernSpirit(name,gender,age,0,0,0);
            case "CHILD" -> k = new ChildVisitor(name,gender,age,0,0,0);
            case "REINDEER" -> new Reindeer(name,gender,age,0,0,0);
            case "PRANKSTERELF" -> k =  new  PranksterElfDecorator(new ChristmasElf(name,gender,age,0,0,0));
            default -> throw new IllegalArgumentException("Type de personnage inconnu.");
        }
        return k;

    }
    public static Creature createCreature(String type, String name, Gender gender, int age, int strength, AgeCategory ageCategory, double impetuosityFactor){
        Creature k = null;
        switch(type.toUpperCase()){
            case "SNOWMAN" ->k=  new LivingSnowman(name,gender,age,0,0,0);
            case "WEREWOLF" ->k= new Lycanthrope(name,gender,age,0,0,0,ageCategory,strength,impetuosityFactor);
            case "NORTHERNSPIRIT" -> k=new NorthernSpirit(name,gender,age,0,0,0);
            case "REINDEER" ->k= new Reindeer(name,gender,age,0,0,0);
            default -> throw new IllegalArgumentException("Type de personnage inconnu.");
        }
        return k;
    }
}
