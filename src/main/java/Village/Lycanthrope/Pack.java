package Village.Lycanthrope;

import Village.Character.Attributes.Gender;
import Village.Character.Types.Lycanthrope;
import Village.Building.Type.Enclosure;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;


public class Pack {
    private final String name;
    private AlphaCouple alphaCouple;
    private Enclosure<Lycanthrope> enclosure;
    private final List<Lycanthrope> members;

    public Pack(String name) {
        this.name = name;
        this.members = new ArrayList<>();
    }

    public Pack(String name, List<Lycanthrope> initialMembers) {
        this(name);
        createHierarchy(initialMembers);
    }

    public Pack(String name, List<Lycanthrope> initialMembers, Enclosure<Lycanthrope> enclosure) {
        this(name, initialMembers);
        if (isEnclosureAvaible(enclosure)) {
            this.enclosure = enclosure;
        }
    }

    public Enclosure<Lycanthrope> getEnclosure() { return enclosure; }

    public boolean isEnclosureAvaible(Enclosure<Lycanthrope> enclosure) {
        return enclosure.getCreatures().stream().allMatch(l -> l.getPack() == null);
    }

    public void setEnclosure(Enclosure<Lycanthrope> enclosure) {
        if (isEnclosureAvaible(enclosure)) {
            this.enclosure = enclosure;
        }
    }

    public String getName() {
        return name;
    }

    public AlphaCouple getAlphaCouple() {
        return alphaCouple;
    }

    public List<Lycanthrope> getMembers() {
        return Collections.unmodifiableList(members);
    }

    public boolean isAlphaMale(Lycanthrope lycanthrope) {
        return alphaCouple != null && alphaCouple.getMale() == lycanthrope;
    }

    public boolean isAlphaFemale(Lycanthrope lycanthrope) {
        return alphaCouple != null && alphaCouple.getFemale() == lycanthrope;
    }

    public boolean isAlpha(Lycanthrope lycanthrope) {
        return isAlphaMale(lycanthrope) || isAlphaFemale(lycanthrope);
    }


    public void displayCharacteristics() {
        System.out.println("=== Pack : " + name + " Members : " + members.size() + ") ===");
        if (alphaCouple != null) {
            alphaCouple.displayCharacteristics();
        }
        displayLycanthropes();
    }

    public void displayLycanthropes() {
        for (Lycanthrope member : members) {
            member.displayCharacteristics();
        }
    }

    public void createHierarchy(List<Lycanthrope> candidates) {
        List<Lycanthrope> snapshot = candidates != null ? new ArrayList<>(candidates) : Collections.emptyList();

        for (Lycanthrope existing : new ArrayList<>(members)) {
            existing.setPack(null);
            existing.setRank(null);
        }
        members.clear();
        alphaCouple = null;

        if (snapshot.isEmpty()) {
            return;
        }

        for (Lycanthrope candidate : snapshot) {
            if (candidate != null && candidate.isAlive() && !members.contains(candidate)) {
                if (candidate.getPack() != null && candidate.getPack() != this) {
                    candidate.leavePack();
                }
                candidate.setPack(this);
                candidate.setFailedAlphaChallenge(false);
                members.add(candidate);
            }
        }

        Lycanthrope alphaMale = findStrongestMale();
        Lycanthrope alphaFemale = findStrongestFemale();
        if (alphaMale != null && alphaFemale != null) {
            alphaMale.setRank(DominationRank.ALPHA);
            alphaFemale.setRank(DominationRank.ALPHA);
            alphaCouple = new AlphaCouple(alphaMale, alphaFemale);
        }

        List<Lycanthrope> subordinates = new ArrayList<>();
        for (Lycanthrope member : members) {
            if (!isAlpha(member)) {
                subordinates.add(member);
            }
        }
        subordinates.sort(Comparator.comparingInt(Lycanthrope::getStrength).reversed());

        DominationRank[] ranks = DominationRank.values();
        int maxNonOmegaIndex = ranks.length - 2;
        for (int i = 0; i < subordinates.size(); i++) {
            int rankIndex = Math.min(1 + (i / 2), maxNonOmegaIndex);
            subordinates.get(i).setRank(ranks[rankIndex]);
        }

        declareOmegaLycanthropes();
    }

    public void constituteAlphaCouple(Lycanthrope newAlphaMale) {
        if (newAlphaMale == null
                || !newAlphaMale.isAlive()
                || newAlphaMale.getGender() != Gender.MALE
                || newAlphaMale.getAgeCategory() != AgeCategory.ADULT
                || !members.contains(newAlphaMale)) {
            return;
        }

        if (findHighestLevelFemale() == null) {
            return;
        }

        DominationRank challengerOldRank = newAlphaMale.getRank();
        Lycanthrope oldMale = alphaCouple != null ? alphaCouple.getMale() : null;
        Lycanthrope oldFemale = alphaCouple != null ? alphaCouple.getFemale() : null;

        DominationRank demotedRank = (challengerOldRank != null && challengerOldRank != DominationRank.ALPHA)
                ? challengerOldRank
                : DominationRank.BETA;

        if (oldMale != null && oldMale != newAlphaMale && members.contains(oldMale)) {
            oldMale.setRank(demotedRank);
        }

        if (oldFemale != null && members.contains(oldFemale)) {
            DominationRank spouseRank = (oldMale != null && oldMale != newAlphaMale
                    && oldMale.getRank() != null && oldMale.getRank() != DominationRank.ALPHA)
                    ? oldMale.getRank()
                    : DominationRank.BETA;
            oldFemale.setRank(spouseRank);
        }

        Lycanthrope newAlphaFemale = findHighestLevelFemale();
        newAlphaMale.setRank(DominationRank.ALPHA);
        newAlphaFemale.setRank(DominationRank.ALPHA);
        this.alphaCouple = new AlphaCouple(newAlphaMale, newAlphaFemale);
    }

    public List<Lycanthrope> reproduce() {
        if (alphaCouple == null
                || !isValidAlpha(alphaCouple.getMale())
                || !isValidAlpha(alphaCouple.getFemale())) {
            return Collections.emptyList();
        }

        List<Lycanthrope> pups = alphaCouple.reproduce();
        for (Lycanthrope pup : pups) {
            pup.setPack(this);
            members.add(pup);
        }
        System.out.println("Pack " + name + " : birth of " + pups.size() + " Young lycanthropes.");
        return pups;
    }


    public void declareOmegaLycanthropes() {
        double totalStrength = 0;
        int aliveCount = 0;
        for (Lycanthrope member : members) {
            if (member.isAlive()) {
                totalStrength += member.getStrength();
                aliveCount++;
            }
        }
        if (aliveCount == 0) {
            return;
        }

        double averageStrength = totalStrength / aliveCount;
        for (Lycanthrope member : members) {
            if (member.isAlive()
                    && member.getAgeCategory() == AgeCategory.ADULT
                    && !isAlpha(member)
                    && member.getStrength() < averageStrength * 0.75) {
                member.setRank(DominationRank.OMEGA);
            }
        }
    }

    public void addLycanthrope(Lycanthrope lycanthrope) {
        if (lycanthrope == null || !lycanthrope.isAlive() || members.contains(lycanthrope)) {
            return;
        }
        if (lycanthrope.getPack() != null && lycanthrope.getPack() != this) {
            lycanthrope.leavePack();
        }
        lycanthrope.setPack(this);
        lycanthrope.setFailedAlphaChallenge(false);
        if (lycanthrope.getRank() == null) {
            if (lycanthrope.getAgeCategory() == AgeCategory.YOUNG) {
                lycanthrope.setRank(DominationRank.DELTA);
            } else {
                boolean hasBeta = members.stream().anyMatch(m -> m.getRank() == DominationRank.BETA);
                lycanthrope.setRank(hasBeta ? DominationRank.GAMMA : DominationRank.BETA);
            }
        }
        members.add(lycanthrope);

        ensureAlphaCouple();
    }

    public void removeLycanthrope(Lycanthrope lycanthrope) {
        if (lycanthrope == null || !members.remove(lycanthrope)) {
            return;
        }
        if (lycanthrope.getPack() == this) {
            lycanthrope.setPack(null);
            lycanthrope.setRank(null);
        }
        ensureAlphaCouple();
    }

    public void ensureAlphaCouple() {
        if (alphaCouple != null) {
            Lycanthrope currentMale = alphaCouple.getMale();
            Lycanthrope currentFemale = alphaCouple.getFemale();
            boolean maleValid = isValidAlpha(currentMale);
            boolean femaleValid = isValidAlpha(currentFemale);

            if (maleValid && femaleValid) {
                return;
            }

            if (!maleValid && femaleValid) {
                Lycanthrope newAlphaMale = findStrongestMale();
                if (newAlphaMale != null && findHighestLevelFemale() != null) {
                    constituteAlphaCouple(newAlphaMale);
                    return;
                }
                alphaCouple = null;
                demoteIfAlpha(currentMale);
                demoteIfAlpha(currentFemale);
                return;
            }

            if (maleValid) {
                demoteIfAlpha(currentFemale);
                Lycanthrope newAlphaFemale = findHighestLevelFemale();
                if (newAlphaFemale != null) {
                    newAlphaFemale.setRank(DominationRank.ALPHA);
                    alphaCouple = new AlphaCouple(currentMale, newAlphaFemale);
                } else {
                    alphaCouple = null;
                    demoteIfAlpha(currentMale);
                }
                return;
            }

            alphaCouple = null;
            demoteIfAlpha(currentMale);
            demoteIfAlpha(currentFemale);
        }

        Lycanthrope male = findStrongestMale();
        if (male != null && findHighestLevelFemale() != null) {
            constituteAlphaCouple(male);
        }
    }

    private boolean isValidAlpha(Lycanthrope lycanthrope) {
        return lycanthrope != null
                && members.contains(lycanthrope)
                && lycanthrope.isAlive()
                && lycanthrope.getAgeCategory() == AgeCategory.ADULT;
    }

    private void demoteIfAlpha(Lycanthrope member) {
        if (member != null && members.contains(member) && member.getRank() == DominationRank.ALPHA) {
            member.setRank(DominationRank.BETA);
        }
    }

    private Lycanthrope findStrongestMale() {
        return members.stream()
                .filter(m -> m.isAlive() && m.getGender() == Gender.MALE && m.getAgeCategory() == AgeCategory.ADULT)
                .max(Comparator.comparingInt(Lycanthrope::getStrength))
                .orElse(null);
    }

    private Lycanthrope findStrongestFemale() {
        return members.stream()
                .filter(m -> m.isAlive() && m.getGender() == Gender.FEMALE && m.getAgeCategory() == AgeCategory.ADULT)
                .max(Comparator.comparingInt(Lycanthrope::getStrength))
                .orElse(null);
    }

    private Lycanthrope findHighestLevelFemale() {
        return members.stream()
                .filter(m -> m.isAlive() && m.getGender() == Gender.FEMALE && m.getAgeCategory() == AgeCategory.ADULT)
                .max(Comparator.comparingInt(Lycanthrope::getLevel))
                .orElse(null);
    }
}
