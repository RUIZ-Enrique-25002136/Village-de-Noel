package Village.Lycanthrope;

import Village.Character.Types.Lycanthrope;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Colony {
    private static final Random RANDOM = new Random();
    private final String name;
    private final Pack pack;
    private final List<Lycanthrope> solitaryLycanthropes;
    private int stepCount;
    private final int matingSeasonInterval;

    public Colony(String name, int matingSeasonInterval, Pack pack) {
        this.name = name;
        this.pack = pack;
        this.solitaryLycanthropes = new ArrayList<>();
        this.stepCount = 0;
        this.matingSeasonInterval = Math.max(1, matingSeasonInterval);
    }

    public String getName() {
        return name;
    }

    public List<Lycanthrope> getSolitaryLycanthropes() {
        pruneSolitaryLycanthropes();
        return Collections.unmodifiableList(solitaryLycanthropes);
    }

    public int getStepCount() {
        return stepCount;
    }

    private void pruneSolitaryLycanthropes() {
        solitaryLycanthropes.removeIf(l -> l == null || !l.isAlive() || !l.isSolitary());
    }

    public void addSolitaryLycanthrope(Lycanthrope lycanthrope) {
        pruneSolitaryLycanthropes();
        if (lycanthrope != null && lycanthrope.isAlive()) {
            if (lycanthrope.getPack() != null) {
                lycanthrope.leavePack();
            }
            if (!solitaryLycanthropes.contains(lycanthrope)) {
                solitaryLycanthropes.add(lycanthrope);
            }
        }
    }

    public void moveSolitaryLycanthrope(Lycanthrope lycanthrope, String newTerritory) {
        if (lycanthrope != null && lycanthrope.isSolitary() && lycanthrope.isAlive()) {
            lycanthrope.setTerritory(newTerritory);
        }
    }

    public List<Lycanthrope> getAllLycanthropes() {
        pruneSolitaryLycanthropes();
        List<Lycanthrope> all = new ArrayList<>();
        if (pack != null) {
            for (Lycanthrope member : pack.getMembers()) {
                if (member.isAlive() && !all.contains(member)) {
                    all.add(member);
                }
            }
        }
        for (Lycanthrope solitary : solitaryLycanthropes) {
            if (solitary.isAlive() && solitary.isSolitary() && !all.contains(solitary)) {
                all.add(solitary);
            }
        }
        return all;
    }

    public void displayAllLycanthropes() {
        System.out.println("==================================================");
        System.out.println("Colonie : " + name + " (Étape " + stepCount + ")");

        List<Lycanthrope> lycanthropes = getAllLycanthropes();
        lycanthropes.forEach(System.out::println);
        System.out.println("==================================================");
    }


    public void broadcastHowl(Lycanthrope emitter, HowlType type) {
        if (emitter == null || !emitter.isAlive()) {
            return;
        }
        emitter.howl(type, getAllLycanthropes());
    }

    public boolean isMatingSeason() {
        return stepCount > 0 && stepCount % matingSeasonInterval == 0;
    }


    public void simulateStep() {
        stepCount++;
        pruneSolitaryLycanthropes();
        System.out.println("\n>>> Simulation - step " + stepCount + " <<<");
        //checkAndCreateNewPacks();
        if (isMatingSeason() && pack != null) {
            System.out.println("mating season has arrived !");
            pack.reproduce();
        }
        ageSomeLycanthropes();
        generateRandomHowls();
        transformSomeToHumans();
    }

    private void ageSomeLycanthropes() {
        for (Lycanthrope lycanthrope : getAllLycanthropes()) {
            if (RANDOM.nextBoolean()) {
                lycanthrope.ageUp();
            }
        }
    }

    private void generateRandomHowls() {
        List<Lycanthrope> all = getAllLycanthropes();
        if (all.isEmpty()) {
            return;
        }
        int howlCount = Math.min(2, all.size());
        HowlType[] types = HowlType.values();
        for (int i = 0; i < howlCount; i++) {
            Lycanthrope emitter = all.get(RANDOM.nextInt(all.size()));
            HowlType type = RANDOM.nextBoolean() ? HowlType.PACK_BELONGING : types[RANDOM.nextInt(types.length)];
            broadcastHowl(emitter, type);
        }
    }

    private void transformSomeToHumans() {
        List<Lycanthrope> all = getAllLycanthropes();
        for (Lycanthrope lycanthrope : all) {
            if (RANDOM.nextInt(100) < 10) {
                boolean leftForever = lycanthrope.transformToHuman();
                if (leftForever) {
                    solitaryLycanthropes.remove(lycanthrope);
                }
            }
        }
        pruneSolitaryLycanthropes();
    }

}
