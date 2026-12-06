package Village.Lycanthrope;

import Village.Character.Attributes.Gender;
import Village.Character.Types.Lycanthrope;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;


public class Pack {
    private final String name;
    private final String territory;
    private AlphaCouple alphaCouple;
    private final List<Lycanthrope> members;

    public Pack(String name, String territory) {
        this.name = name;
        this.territory = territory;
        this.members = new ArrayList<>();
    }

    public Pack(String name, String territory, List<Lycanthrope> initialMembers) {
        this(name, territory);
        createHierarchy(initialMembers);
    }

    public String getName() {
        return name;
    }

    public String getTerritory() {
        return territory;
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
        System.out.println("=== Pack : " + name + " (Territory : " + territory + ", Members : " + members.size() + ") ===");
        if (alphaCouple != null) {
            alphaCouple.displayCharacteristics();
        }
        displayLycanthropes();
    }

    public void displayLycanthropes() {
        displayCharacteristics();
        for (Lycanthrope member : members) {
            member.displayCharacteristics();
        }
    }

    public void createHierarchy(List<Lycanthrope> candidates) {
        for (Lycanthrope existing : new ArrayList<>(members)) {
            existing.setPack(null);
            existing.setRank(null);
        }
        members.clear();
        alphaCouple = null;

        if (candidates == null || candidates.isEmpty()) {
            return;
        }

        for (Lycanthrope candidate : candidates) {
            if (candidate != null && candidate.isAlive()) {
                if (candidate.getPack() != null && candidate.getPack() != this) {
                    candidate.leavePack();
                }
                candidate.setPack(this);
                candidate.setTerritory(this.territory);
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
                || newAlphaMale.getGender() != Gender.MALE
                || newAlphaMale.getAgeCategory() != AgeCategory.ADULT
                || !members.contains(newAlphaMale)) {
            return;
        }

        DominationRank challengerOldRank = newAlphaMale.getRank();
        Lycanthrope oldMale = alphaCouple.getMale();
        Lycanthrope oldFemale = alphaCouple.getFemale();

        Lycanthrope newAlphaFemale = findHighestLevelFemale();

        if (oldMale != null && oldMale != newAlphaMale) {
            DominationRank demotedRank = (challengerOldRank != null && challengerOldRank != DominationRank.ALPHA)
                    ? challengerOldRank
                    : DominationRank.BETA;
            oldMale.setRank(demotedRank);
        }

        if (oldFemale != null && oldFemale != newAlphaFemale) {
            DominationRank spouseRank = (oldMale != null && oldMale != newAlphaMale && oldMale.getRank() != null)
                    ? oldMale.getRank()
                    : DominationRank.BETA;
            oldFemale.setRank(spouseRank);
        }

        newAlphaMale.setRank(DominationRank.ALPHA);
        if (newAlphaFemale != null) {
            newAlphaFemale.setRank(DominationRank.ALPHA);
            this.alphaCouple = new AlphaCouple(newAlphaMale, newAlphaFemale);
        } else {
            this.alphaCouple = null;
        }
    }

    public List<Lycanthrope> reproduce() {
        if (alphaCouple == null
                || !members.contains(alphaCouple.getMale())
                || !members.contains(alphaCouple.getFemale())
                || !alphaCouple.getMale().isAlive()
                || !alphaCouple.getFemale().isAlive()) {
            return Collections.emptyList();
        }

        boolean hasBeta = false;
        for (Lycanthrope member : members) {
            if (member.getRank() == DominationRank.BETA) {
                hasBeta = true;
                break;
            }
        }

        List<Lycanthrope> pups = alphaCouple.reproduce(hasBeta);
        for (Lycanthrope pup : pups) {
            pup.setPack(this);
            pup.setTerritory(this.territory);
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
        lycanthrope.setTerritory(this.territory);
        lycanthrope.setFailedAlphaChallenge(false);
        if (lycanthrope.getRank() == null) {
            boolean hasBeta = members.stream().anyMatch(m -> m.getRank() == DominationRank.BETA);
            lycanthrope.setRank(hasBeta ? DominationRank.GAMMA : DominationRank.BETA);
        }
        members.add(lycanthrope);

        if (alphaCouple == null) {
            Lycanthrope male = findStrongestMale();
            if (male != null && findHighestLevelFemale() != null) {
                constituteAlphaCouple(male);
            }
        }
    }

    public void removeLycanthrope(Lycanthrope lycanthrope) {
        if (lycanthrope == null || !members.remove(lycanthrope)) {
            return;
        }
        if (lycanthrope.getPack() == this) {
            lycanthrope.setPack(null);
            lycanthrope.setRank(null);
        }

        if (alphaCouple != null && (alphaCouple.getMale() == lycanthrope || alphaCouple.getFemale() == lycanthrope)) {
            if (alphaCouple.getMale() == lycanthrope) {
                Lycanthrope newAlphaMale = findStrongestMale();
                if (newAlphaMale != null) {
                    constituteAlphaCouple(newAlphaMale);
                } else {
                    Lycanthrope formerFemale = alphaCouple.getFemale();
                    alphaCouple = null;
                    if (members.contains(formerFemale)) {
                        formerFemale.setRank(DominationRank.BETA);
                    }
                }
            } else {
                Lycanthrope existingMale = alphaCouple.getMale();
                Lycanthrope newAlphaFemale = findHighestLevelFemale();
                if (newAlphaFemale != null && members.contains(existingMale)) {
                    newAlphaFemale.setRank(DominationRank.ALPHA);
                    alphaCouple = new AlphaCouple(existingMale, newAlphaFemale);
                } else {
                    alphaCouple = null;
                    if (members.contains(existingMale)) {
                        existingMale.setRank(DominationRank.BETA);
                    }
                }
            }
        }
    }

    public void ensureAlphaCouple() {
        if (alphaCouple != null) {
            return;
        }
        Lycanthrope male = findStrongestMale();
        if (male != null && findHighestLevelFemale() != null) {
            constituteAlphaCouple(male);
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
