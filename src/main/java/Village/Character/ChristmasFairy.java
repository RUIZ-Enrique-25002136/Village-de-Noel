package Village.Character;

    public class ChristmasFairy extends Humanoid implements Worker,FantasticBeing {

        public ChristmasFairy(String name, Gender gender, int age, int hunger, int fatigue, int christmasMagic) {
            super(name, gender, age, hunger, fatigue, christmasMagic);
        }

        public void makeSound() {
            System.out.println("Shting");
        }


        public void work() {
            System.out.println("exhause les souhaits des enfants...");
            setChristmasMagic(getChristmasMagic() + 10);
        }


        public void actFantastically() {
            System.out.println("s'envole");
            setChristmasMagic(getChristmasMagic() +10);
        }
    }
