package Village.Lycanthrope;

import Village.Character.Attributes.Gender;
import Village.Character.Types.Lycanthrope;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class Colony {
    private static final Random RANDOM = new Random();
    private final String name;
    private final List<Pack> packs;
    private final List<Lycanthrope> solitaryLycanthropes;
    private int stepCount;
    private final int matingSeasonInterval;
    private int nextPackNumber;

    public Colony(String name, int matingSeasonInterval) {
        this.name = name;
        this.packs = new ArrayList<>();
        this.solitaryLycanthropes = new ArrayList<>();
        this.stepCount = 0;
        this.matingSeasonInterval = Math.max(1, matingSeasonInterval);
        this.nextPackNumber = 1;
    }

    public Colony(String name, int matingSeasonInterval, Pack pack) {
        this(name, matingSeasonInterval);
        addPack(pack);
    }

    public Colony(String name, int matingSeasonInterval, Pack... packs) {
        this(name, matingSeasonInterval);
        if (packs != null) {
            for (Pack pack : packs) {
                addPack(pack);
            }
        }
    }

    public String getName() {
        return name;
    }

    public List<Pack> getPacks() {
        return packs;
    }

    public int getPackCount() {
        return packs.size();
    }

    public Pack getPack(String packName) {
        if (packName == null) {
            return null;
        }
        for (Pack pack : packs) {
            if (pack != null && packName.equals(pack.getName())) {
                return pack;
            }
        }
        return null;
    }

    public boolean addPack(Pack pack) {
        if (pack == null || packs.contains(pack)) {
            return false;
        }
        packs.add(pack);
        pruneSolitaryLycanthropes();
        return true;
    }

    public int addPacks(Collection<Pack> packsToAdd) {
        if (packsToAdd == null) {
            return 0;
        }
        int added = 0;
        for (Pack pack : packsToAdd) {
            if (addPack(pack)) {
                added++;
            }
        }
        return added;
    }

    public boolean removePack(Pack pack) {
        if (pack == null) {
            return false;
        }
        return packs.remove(pack);
    }

    public boolean dissolvePack(Pack pack) {
        if (pack == null || !packs.remove(pack)) {
            return false;
        }
        for (Lycanthrope member : new ArrayList<>(pack.getMembers())) {
            if (member == null) {
                continue;
            }
            if (member.isAlive()) {
                addSolitaryLycanthrope(member);
            } else {
                member.leavePack();
            }
        }
        return true;
    }

    public boolean addLycanthropeToPack(Lycanthrope lycanthrope, Pack pack) {
        if (lycanthrope == null || !lycanthrope.isAlive() || pack == null || !packs.contains(pack)) {
            return false;
        }
        pack.addLycanthrope(lycanthrope);
        pruneSolitaryLycanthropes();
        return lycanthrope.getPack() == pack;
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

    public List<Lycanthrope> getAllLycanthropes() {
        pruneSolitaryLycanthropes();
        List<Lycanthrope> all = new ArrayList<>();
        for (Pack pack : packs) {
            if (pack == null) {
                continue;
            }
            for (Lycanthrope member : pack.getMembers()) {
                if (member != null && member.isAlive() && !all.contains(member)) {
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

    public void displayPacks() {
        System.out.println("=== Colonie : " + name + " (" + packs.size() + " meute(s)) ===");
        for (Pack pack : packs) {
            if (pack != null) {
                pack.displayCharacteristics();
            }
        }
    }

    public void displayAllLycanthropes() {
        System.out.println("==================================================");
        System.out.println("Colonie : " + name + " (Étape " + stepCount + ", Meutes : " + packs.size() + ")");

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

    public List<Pack> checkAndCreateNewPacks() {
        pruneSolitaryLycanthropes();
        List<Lycanthrope> adultMales = new ArrayList<>();
        List<Lycanthrope> adultFemales = new ArrayList<>();

        for (Lycanthrope solitary : solitaryLycanthropes) {
            if (solitary == null || !solitary.isAlive() || !solitary.isSolitary()
                    || solitary.getAgeCategory() != AgeCategory.ADULT) {
                continue;
            }
            if (solitary.getGender() == Gender.MALE) {
                adultMales.add(solitary);
            } else if (solitary.getGender() == Gender.FEMALE) {
                adultFemales.add(solitary);
            }
        }

        Comparator<Lycanthrope> byStrengthDesc = Comparator.comparingInt(Lycanthrope::getStrength).reversed();
        adultMales.sort(byStrengthDesc);
        adultFemales.sort(byStrengthDesc);

        List<Pack> createdPacks = new ArrayList<>();
        while (!adultMales.isEmpty() && !adultFemales.isEmpty()) {
            Lycanthrope male = adultMales.removeFirst();
            Lycanthrope female = adultFemales.removeFirst();

            String packName = generateUniquePackName();
            Pack newPack = new Pack(packName, List.of(male, female));
            packs.add(newPack);
            createdPacks.add(newPack);
            System.out.println("New pack formed in colony " + name + " : " + packName
                    + " (" + male.getName() + " & " + female.getName() + ")");
        }

        pruneSolitaryLycanthropes();
        return Collections.unmodifiableList(createdPacks);
    }

    private String generateUniquePackName() {
        String candidate = "Pack-" + (nextPackNumber++);
        while (getPack(candidate) != null) {
            candidate = "Pack-" + (nextPackNumber++);
        }
        return candidate;
    }


    public void simulateStep() {
        stepCount++;
        pruneSolitaryLycanthropes();
        System.out.println("\n>>> Simulation - step " + stepCount + " <<<");
        checkAndCreateNewPacks();
        if (isMatingSeason() && !packs.isEmpty()) {
            System.out.println("mating season has arrived !");
            for (Pack pack : new ArrayList<>(packs)) {
                if (pack != null) {
                    pack.reproduce();
                }
            }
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
