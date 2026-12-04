package Village.Character;

public class ChildVisitor extends Character{
    public ChildVisitor( String name, Gender gender, int age,int hunger,int fatigue,int christmasMagic){
        super(name,gender,age,hunger,fatigue,christmasMagic);
    }
    public void entertainOneSelf(){
        setChristmasMagic(getChristmasMagic() +10);
    }
    public void makeSound(){
        System.out.println("NANANANANERE");
    }
}
