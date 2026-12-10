package Village.LycanthropeRessources;

import Village.Character.Attributes.Gender;
import Village.Character.Types.Lycanthrope;
import Village.Building.Type.Enclosure;
import Village.Exceptions.VillageException;
import Village.LycanthropeRessources.Attributes.AgeCategory;
import Village.LycanthropeRessources.Attributes.DominationRank;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;


/**
 * Représente une meute de {@link Lycanthrope}s organisée autour d'une hiérarchie
 * de domination et d'un couple alpha ({@link AlphaCouple}).
 */
public final class Pack {
    private final String name;
    private AlphaCouple alphaCouple;
    private Enclosure<Lycanthrope> enclosure;
    private final List<Lycanthrope> members;

    /**
     * Construit une meute vide.
     *
     * @param name nom de la meute
     */
    public Pack(String name) {
        this.name = name;
        this.members = new ArrayList<>();
    }

    /**
     * Construit une meute et établit immédiatement sa hiérarchie à partir des membres initiaux.
     *
     * @param name           nom de la meute
     * @param initialMembers liste initiale de lycanthropes
     */
    public Pack(String name, List<Lycanthrope> initialMembers) {
        this(name);
        initHierarchy(initialMembers);
    }

    /**
     * Construit une meute associée à un enclos s'il est disponible.
     *
     * @param name           nom de la meute
     * @param initialMembers liste initiale de lycanthropes
     * @param enclosure      enclos potentiel de la meute
     */
    public Pack(String name, List<Lycanthrope> initialMembers, Enclosure<Lycanthrope> enclosure) {
        this(name, initialMembers);
        if (isEnclosureAvailableInternal(enclosure)) {
            this.enclosure = enclosure;
        }
    }

    /**
     * Retourne l'enclos associé à la meute.
     *
     * @return l'enclos associé à la meute, ou {@code null}
     */
    public Enclosure<Lycanthrope> getEnclosure() {
        return enclosure;
    }

    /**
     * Vérifie que l'enclos est non nul et que tous ses occupants actuels sont solitaires (sans meute).
     *
     * @param enclosure l'enclos à vérifier
     * @return {@code true} si l'enclos est disponible pour cette meute
     */
    public boolean isEnclosureAvaible(Enclosure<Lycanthrope> enclosure) {
        return isEnclosureAvailableInternal(enclosure);
    }

    private boolean isEnclosureAvailableInternal(Enclosure<Lycanthrope> enclosure) {
        return enclosure != null && enclosure.getCreatures().stream().allMatch(l -> l.getPack() == null);
    }

    /**
     * Associe un enclos à la meute s'il est disponible.
     *
     * @param enclosure l'enclos à assigner
     */
    public void setEnclosure(Enclosure<Lycanthrope> enclosure) {
        if (isEnclosureAvailableInternal(enclosure)) {
            this.enclosure = enclosure;
        }
    }

    /**
     * Retourne le nom de la meute.
     *
     * @return le nom de la meute
     */
    public String getName() {
        return name;
    }

    /**
     * Retourne le couple alpha courant de la meute.
     *
     * @return le couple alpha courant, ou {@code null} s'il n'y en a pas
     */
    public AlphaCouple getAlphaCouple() {
        return alphaCouple;
    }

    /**
     * Retourne une vue non modifiable des membres actuels de la meute.
     *
     * @return une vue non modifiable des membres actuels de la meute
     */
    public List<Lycanthrope> getMembers() {
        return Collections.unmodifiableList(members);
    }

    /**
     * Indique si le lycanthrope donné est le mâle alpha de cette meute.
     *
     * @param lycanthrope le lycanthrope testé
     * @return {@code true} si le lycanthrope donné est le mâle alpha
     */
    public boolean isAlphaMale(Lycanthrope lycanthrope) {
        return alphaCouple != null && alphaCouple.getMale() == lycanthrope;
    }

    /**
     * Indique si le lycanthrope donné est la femelle alpha de cette meute.
     *
     * @param lycanthrope le lycanthrope testé
     * @return {@code true} si le lycanthrope donné est la femelle alpha
     */
    public boolean isAlphaFemale(Lycanthrope lycanthrope) {
        return alphaCouple != null && alphaCouple.getFemale() == lycanthrope;
    }

    /**
     * Indique si le lycanthrope donné fait partie du couple alpha de cette meute.
     *
     * @param lycanthrope le lycanthrope testé
     * @return {@code true} si le lycanthrope donné fait partie du couple alpha
     */
    public boolean isAlpha(Lycanthrope lycanthrope) {
        return isAlphaMale(lycanthrope) || isAlphaFemale(lycanthrope);
    }


    /** Affiche l'en-tête de la meute, son couple alpha et tous ses membres. */
    public void displayCharacteristics() {
        System.out.println("=== Pack : " + name + " Members : " + members.size() + ") ===");
        if (alphaCouple != null) {
            alphaCouple.displayCharacteristics();
        }
        displayLycanthropes();
    }

    /** Affiche les caractéristiques détaillées de chaque membre de la meute. */
    public void displayLycanthropes() {
        for (Lycanthrope member : members) {
            member.displayCharacteristics();
        }
    }

    /**
     * Déplace l'ensemble des membres de la meute vers un enclos ouvert et suffisamment grand.
     *
     * @param enclosure l'enclos cible
     * @throws VillageException si le déplacement d'un membre échoue
     */
    public void moveToEnclosure(Enclosure<Lycanthrope> enclosure) throws VillageException {
        if (enclosure == null || !enclosure.isOpen() || !isEnclosureAvailableInternal(enclosure)) {
            return;
        }
        int freeSlots = enclosure.getCapacity() - enclosure.getOccupantsCount();
        if (freeSlots < members.size()) {
            return;
        }
        for (Lycanthrope lycanthrope : members) {
            lycanthrope.moveToBuiliding(enclosure);
        }
        this.enclosure = enclosure;
    }

    /**
     * Reconstruit entièrement la meute et sa hiérarchie à partir d'une liste de candidats :
     * sélection du couple alpha, classement des subordonnés par force décroissante
     * et désignation des omégas.
     *
     * @param candidates les lycanthropes candidats à l'intégration
     */
    public void createHierarchy(List<Lycanthrope> candidates) {
        initHierarchy(candidates);
    }

    private void initHierarchy(List<Lycanthrope> candidates) {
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

    /**
     * Constitue un nouveau couple alpha autour du mâle adulte désigné et de la femelle
     * adulte de plus haut niveau, en rétrogradant l'ancien couple s'il reste membre.
     *
     * @param newAlphaMale le nouveau mâle alpha (vivant, adulte, mâle, membre de la meute)
     */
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

    /**
     * Fait se reproduire le couple alpha si les deux partenaires sont valides,
     * puis intègre les louveteaux à la meute.
     *
     * @return la liste des nouveaux-nés (vide si aucun couple alpha valide)
     */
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


    /**
     * Attribue le rang {@link DominationRank#OMEGA} aux adultes non-alpha
     * dont la force est inférieure à 75 % de la force moyenne des membres vivants.
     */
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

    /**
     * Ajoute un lycanthrope vivant à la meute (en le retirant de son éventuelle meute
     * précédente), lui assigne un rang par défaut et réévalue le couple alpha.
     *
     * @param lycanthrope le lycanthrope à intégrer
     */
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

    /**
     * Retire un lycanthrope de la meute et réévalue le couple alpha si nécessaire.
     *
     * @param lycanthrope le membre à retirer
     */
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

    /**
     * Vérifie la validité du couple alpha courant et le reconstitue ou le dissout
     * si l'un des deux partenaires est mort, retiré ou n'est plus adulte.
     */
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
