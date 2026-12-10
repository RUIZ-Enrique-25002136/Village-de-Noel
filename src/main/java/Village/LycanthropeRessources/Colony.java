package Village.LycanthropeRessources;

import Village.Building.Building;
import Village.Building.Type.Enclosure;
import Village.Character.Attributes.Gender;
import Village.Character.Types.Lycanthrope;
import Village.Exceptions.VillageException;
import Village.LycanthropeRessources.Attributes.AgeCategory;
import Village.LycanthropeRessources.Attributes.HowlType;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/**
 * Représente une colonie regroupant plusieurs meutes ({@link Pack}) et des lycanthropes
 * solitaires, et orchestrant les étapes de simulation biologique et sociale.
 */
public final class Colony {
    private static final Random RANDOM = new Random();
    private final String name;
    private final List<Pack> packs;
    private final List<Lycanthrope> solitaryLycanthropes;
    private int stepCount;
    private final int matingSeasonInterval;
    private int nextPackNumber;

    /**
     * Construit une colonie sans meute initiale.
     *
     * @param name                 nom de la colonie
     * @param matingSeasonInterval intervalle en étapes entre deux saisons des amours (>= 1)
     */
    public Colony(String name, int matingSeasonInterval) {
        this.name = name;
        this.packs = new ArrayList<>();
        this.solitaryLycanthropes = new ArrayList<>();
        this.stepCount = 0;
        this.matingSeasonInterval = Math.max(1, matingSeasonInterval);
        this.nextPackNumber = 1;
    }

    /**
     * Construit une colonie avec une meute initiale.
     *
     * @param name                 nom de la colonie
     * @param matingSeasonInterval intervalle entre saisons des amours
     * @param pack                 meute initiale à ajouter
     */
    public Colony(String name, int matingSeasonInterval, Pack pack) {
        this(name, matingSeasonInterval);
        addPackInternal(pack);
    }

    /**
     * Construit une colonie avec un ensemble variable de meutes initiales.
     *
     * @param name                 nom de la colonie
     * @param matingSeasonInterval intervalle entre saisons des amours
     * @param packs                meutes initiales à ajouter
     */
    public Colony(String name, int matingSeasonInterval, Pack... packs) {
        this(name, matingSeasonInterval);
        if (packs != null) {
            for (Pack pack : packs) {
                addPackInternal(pack);
            }
        }
    }

    /**
     * Retourne le nom de la colonie.
     *
     * @return le nom de la colonie
     */
    public String getName() {
        return name;
    }

    /**
     * Retourne une vue non modifiable des meutes de la colonie.
     *
     * @return une vue non modifiable des meutes de la colonie
     */
    public List<Pack> getPacks() {
        return Collections.unmodifiableList(packs);
    }

    /**
     * Retourne le nombre de meutes actives dans la colonie.
     *
     * @return le nombre de meutes actives dans la colonie
     */
    public int getPackCount() {
        return packs.size();
    }

    /**
     * Recherche une meute par son nom exact.
     *
     * @param packName le nom de la meute recherchée
     * @return la meute correspondante, ou {@code null} si introuvable
     */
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

    /**
     * Ajoute une meute à la colonie si elle est non nulle et absente.
     *
     * @param pack la meute à ajouter
     * @return {@code true} si la meute a été ajoutée
     */
    public boolean addPack(Pack pack) {
        return addPackInternal(pack);
    }

    private boolean addPackInternal(Pack pack) {
        if (pack == null || packs.contains(pack)) {
            return false;
        }
        packs.add(pack);
        pruneSolitaryLycanthropes();
        return true;
    }

    /**
     * Ajoute plusieurs meutes à la colonie.
     *
     * @param packsToAdd collection de meutes à ajouter
     * @return le nombre de meutes effectivement ajoutées
     */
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

    /**
     * Retire une meute de la colonie sans modifier ses membres.
     *
     * @param pack la meute à retirer
     * @return {@code true} si la meute était présente et a été retirée
     */
    public boolean removePack(Pack pack) {
        if (pack == null) {
            return false;
        }
        return packs.remove(pack);
    }

    /**
     * Dissout une meute et transforme ses membres vivants en lycanthropes solitaires.
     *
     * @param pack la meute à dissoudre
     * @return {@code true} si la meute a été dissoute
     */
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

    /**
     * Exécute un cycle complet de simulation sur la colonie :
     * formation de nouvelles meutes, reproduction saisonnière, vieillissement,
     * hurlements aléatoires, transformations éventuelles en humain et déplacements d'enclos.
     *
     * @throws VillageException en cas d'erreur lors d'un déplacement vers un enclos
     */
    public void simulateStep() throws VillageException {
        increaseStepCount();
        pruneSolitaryLycanthropes();
        System.out.println("\n>>> Simulation - step " + getStepCount() + " <<<");
        checkAndCreateNewPacks();
        if (isMatingSeason() && !getPacks().isEmpty()) {
            System.out.println("mating season has arrived !");
            for (Pack pack : new ArrayList<>(getPacks())) {
                if (pack != null) {
                    pack.reproduce();
                }
            }
        }
        ageSomeLycanthropes();
        generateRandomHowls();
        transformSomeToHumans();
        if (!getPacks().isEmpty() && !getSolitaryLycanthropes().isEmpty()) {
            Pack pack = getPacks().get(RANDOM.nextInt(getPacks().size()));
            Lycanthrope solitaire = getSolitaryLycanthropes().get(RANDOM.nextInt(getSolitaryLycanthropes().size()));
            Enclosure<Lycanthrope> targetEnclosure = asLycanthropeEnclosure(solitaire.getOccupes());
            if (targetEnclosure != null) {
                pack.moveToEnclosure(targetEnclosure);
            }
        }
        if (!getPacks().isEmpty()) {
            moveSolitary(getPacks().get(RANDOM.nextInt(getPacks().size())).getEnclosure());
        }
    }

    @SuppressWarnings("unchecked")
    private static Enclosure<Lycanthrope> asLycanthropeEnclosure(Building building) {
        if (building instanceof Enclosure<?> enc
                && (enc.getCreatureType() == null || enc.getCreatureType() == Lycanthrope.class)) {
            return (Enclosure<Lycanthrope>) enc;
        }
        return null;
    }

    /**
     * Intègre un lycanthrope vivant dans une meute appartenant à la colonie.
     *
     * @param lycanthrope le lycanthrope à intégrer
     * @param pack        la meute cible
     * @return {@code true} si l'intégration a réussi
     */
    public boolean addLycanthropeToPack(Lycanthrope lycanthrope, Pack pack) {
        if (lycanthrope == null || !lycanthrope.isAlive() || pack == null || !packs.contains(pack)) {
            return false;
        }
        pack.addLycanthrope(lycanthrope);
        pruneSolitaryLycanthropes();
        return lycanthrope.getPack() == pack;
    }

    /**
     * Retourne une vue non modifiable des lycanthropes solitaires vivants.
     *
     * @return une vue non modifiable des lycanthropes solitaires vivants
     */
    public List<Lycanthrope> getSolitaryLycanthropes() {
        pruneSolitaryLycanthropes();
        return Collections.unmodifiableList(solitaryLycanthropes);
    }

    /**
     * Retourne le nombre d'étapes de simulation déjà exécutées.
     *
     * @return le nombre d'étapes de simulation déjà exécutées
     */
    public int getStepCount() {
        return stepCount;
    }

    /** Incrémente d'une unité le compteur d'étapes de la colonie. */
    public void increaseStepCount() {
        stepCount++;
    }

    /** Nettoie la liste des solitaires en retirant les individus nuls, morts ou ayant rejoint une meute. */
    public void pruneSolitaryLycanthropes() {
        solitaryLycanthropes.removeIf(l -> l == null || !l.isAlive() || !l.isSolitary());
    }

    /**
     * Enregistre un lycanthrope vivant comme solitaire (en le retirant de sa meute si besoin).
     *
     * @param lycanthrope le lycanthrope solitaire à ajouter
     */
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

    /**
     * Agrège tous les lycanthropes vivants de la colonie (membres des meutes et solitaires).
     *
     * @return la liste complète sans doublons des lycanthropes vivants
     */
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

    /** Affiche les caractéristiques de toutes les meutes de la colonie. */
    public void displayPacks() {
        System.out.println("=== Colonie : " + name + " (" + packs.size() + " meute(s)) ===");
        for (Pack pack : packs) {
            if (pack != null) {
                pack.displayCharacteristics();
            }
        }
    }

    /** Affiche l'ensemble des lycanthropes vivants de la colonie. */
    public void displayAllLycanthropes() {
        System.out.println("==================================================");
        System.out.println("Colonie : " + name + " (Étape " + stepCount + ", Meutes : " + packs.size() + ")");

        List<Lycanthrope> lycanthropes = getAllLycanthropes();
        lycanthropes.forEach(System.out::println);
        System.out.println("==================================================");
    }


    /**
     * Diffuse un hurlement émis par un lycanthrope à toute la colonie.
     *
     * @param emitter le lycanthrope émetteur
     * @param type    le type de hurlement
     */
    public void broadcastHowl(Lycanthrope emitter, HowlType type) {
        if (emitter == null || !emitter.isAlive()) {
            return;
        }
        emitter.howl(type, getAllLycanthropes());
    }

    /**
     * Indique si l'étape courante correspond à la saison des amours.
     *
     * @return {@code true} si l'étape courante correspond à la saison des amours
     */
    public boolean isMatingSeason() {
        return stepCount > 0 && stepCount % matingSeasonInterval == 0;
    }

    /**
     * Apparie les solitaires adultes (mâles et femelles triés par force décroissante)
     * pour fonder de nouvelles meutes.
     *
     * @return la liste non modifiable des nouvelles meutes créées
     */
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


    /**
     * Déplace aléatoirement certains lycanthropes solitaires vers l'enclos spécifié.
     *
     * @param enclosure l'enclos cible (ignoré si {@code null})
     * @throws VillageException si l'admission dans l'enclos échoue
     */
    public void moveSolitary(Enclosure<Lycanthrope> enclosure) throws VillageException {
        if (enclosure == null) {
            return;
        }
        for (Lycanthrope lycanthrope : new ArrayList<>(solitaryLycanthropes)) {
            if (RANDOM.nextBoolean()) {
                lycanthrope.moveToBuiliding(enclosure);
            }
        }
    }

    /** Fait vieillir aléatoirement certains lycanthropes vivants de la colonie. */
    public void ageSomeLycanthropes() {
        for (Lycanthrope lycanthrope : getAllLycanthropes()) {
            if (RANDOM.nextBoolean()) {
                lycanthrope.ageUp();
            }
        }
    }

    /** Fait émettre jusqu'à deux hurlements aléatoires au sein de la colonie. */
    public void generateRandomHowls() {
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

    /** Tente aléatoirement (10 % de chance) de transformer certains lycanthropes en humains. */
    public void transformSomeToHumans() {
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
