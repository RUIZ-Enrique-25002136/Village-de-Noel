package Village.Character;

public class PostalElf extends Humanoid implements Worker{

    public PostalElf(String name, Gender gender, int age, int hunger, int fatigue, int christmasMagic){
        super(name,gender,age,hunger,fatigue,christmasMagic);
    }

    public void makeSound() {
        System.out.println("OHHHHHHHHHHH, il me reste encore tant de livraison...");
    }


    public void work() {
        System.out.println("Fiouuuuuuuuuuuuuuu");
    setChristmasMagic(getChristmasMagic() +10);
    }

}
