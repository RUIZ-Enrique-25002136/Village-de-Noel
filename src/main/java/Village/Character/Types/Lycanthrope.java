package Village.Character.Types;

import Village.Character.Attributes.Gender;
import Village.Character.Capacities.FantasticBeing;
import Village.Character.Creature;

import Village.Lycanthrope.AgeCategory;
import Village.Lycanthrope.DominationRank;
import Village.Lycanthrope.Howl;
import Village.Lycanthrope.HowlType;
import Village.Lycanthrope.Pack;

import java.util.Collection;
import java.util.Random;

public class Lycanthrope extends Creature implements FantasticBeing {
    private static final Random RANDOM = new Random();

    private AgeCategory ageCategory;
    private int strength;
    private int dominationFactor;
    private DominationRank rank;
    private double impetuosityFactor;
    private Pack pack;
    private boolean failedAlphaChallenge;

    public Lycanthrope(String name, Gender gender, int age, int hunger, int fatigue, int christmasMagic,
                       AgeCategory ageCategory, int strength, double impetuosityFactor) {
        super(name, gender, age, hunger, fatigue, christmasMagic);
        this.ageCategory = ageCategory != null ? ageCategory : AgeCategory.fromAge(age);
        this.strength = Math.max(1, strength);
        this.impetuosityFactor = Math.max(0.1, impetuosityFactor);
        this.dominationFactor = 0;
        this.rank = null;
        this.pack = null;
        this.failedAlphaChallenge = false;
        activate();
    }

    public AgeCategory getAgeCategory() {
        return ageCategory;
    }

    public void setAgeCategory(AgeCategory ageCategory) {
        if (ageCategory != null) {
            this.ageCategory = ageCategory;
            if (this.pack != null) {
                this.pack.ensureAlphaCouple();
            }
        }
    }

    public int getStrength() {
        return strength;
    }

    public void setStrength(int strength) {
        this.strength = Math.max(1, strength);
    }

    public int getDominationFactor() {
        return dominationFactor;
    }

    public void setDominationFactor(int dominationFactor) {
        this.dominationFactor = dominationFactor;
    }

    public DominationRank getRank() {
        return rank;
    }

    public void setRank(DominationRank rank) {
        this.rank = rank;
    }

    public double getImpetuosityFactor() {
        return impetuosityFactor;
    }

    public void setImpetuosityFactor(double impetuosityFactor) {
        this.impetuosityFactor = Math.max(0.1, impetuosityFactor);
    }

    public Pack getPack() {
        return pack;
    }

    public void setPack(Pack pack) {
        this.pack = pack;
    }

    public boolean isSolitary() {
        return pack == null;
    }

    public boolean hasFailedAlphaChallenge() {
        return failedAlphaChallenge;
    }

    public void setFailedAlphaChallenge(boolean failedAlphaChallenge) {
        this.failedAlphaChallenge = failedAlphaChallenge;
    }

    public int getLevel() {
        int levelBonus = rank != null ? rank.getLevelScore() * 2 : 0;
        return strength + (dominationFactor * 2) + levelBonus;
    }

    public void displayCharacteristics() {
        System.out.println(this);
    }

    @Override
    public void makeSound() {
        System.out.println("AOUUUUUUUUUUUUUUUU");
    }

    @Override
    public void actFantastically() {
        System.out.println("Transforming...");
        setChristmasMagic(getChristmasMagic() + 10);
    }

    public boolean canInfiltrateHumanoids() {
        int p = RANDOM.nextInt(100) + 1;
        return p > 50;
    }

    public boolean canHear() {
        return isAlive() && !isResting();
    }

    private Howl howl(HowlType type) {
        if (type != null) {
            Howl howl = new Howl(this, type, false);
            howl.displayCharacteristics();
            return howl;
        } else {
            Howl howl = new Howl(this, HowlType.PACK_BELONGING, false);
            howl.displayCharacteristics();
            return howl;
        }
    }

    public Howl howl(HowlType type, Collection<Lycanthrope> listeners) {
        if (!isAlive() || isResting()) {
            return null;
        }
        Howl howl;
        if (type != null) {
            howl = howl(type);
        } else {
            howl = howl(HowlType.PACK_BELONGING);
        }
        if (listeners != null) {
            for (Lycanthrope listener : listeners) {
                if (listener != null && listener != this) {
                    listener.hearHowl(howl);
                }
            }
        }
        return howl;
    }

    public Howl hearHowl(Howl howl) {
        if (howl == null || howl.getEmitter() == this || !canHear()) {
            return null;
        }
        if (howl.getType() == HowlType.PACK_BELONGING && !howl.isResponse() && this.pack != null && howl.getPack() != null) {
            if (this.pack == howl.getPack()) {
                Howl response = new Howl(this, HowlType.PACK_BELONGING, true);
                response.displayCharacteristics();
                return response;
            }
            if (RANDOM.nextBoolean()) {
                Howl foreignResponse = new Howl(this, HowlType.PACK_BELONGING, true);
                foreignResponse.displayCharacteristics();
                return foreignResponse;
            }
        }
        return null;
    }

    public boolean considersInferiorOrEqual(Lycanthrope target) {
        return target != null && target.getStrength() <= this.strength * this.impetuosityFactor;
    }

    public boolean attemptDomination(Lycanthrope target) {
        if (!isAlive() || isResting() || target == null || !target.isAlive() || target == this) {
            return false;
        }
        if (this.pack == null || this.pack != target.getPack()) {
            return false;
        }
        if (this.pack.isAlphaFemale(target)) {
            return false;
        }
        if (this.pack.isAlphaMale(target)
                && (getGender() != Gender.MALE || this.ageCategory != AgeCategory.ADULT || this.failedAlphaChallenge)) {
            return false;
        }
        if (!considersInferiorOrEqual(target)) {
            return false;
        }

        howl(HowlType.DOMINATION);

        boolean success = this.getLevel() > target.getLevel() || target.getRank() == DominationRank.OMEGA;
        if (success) {
            if (target.canHear()) {
                target.howl(HowlType.SUBMISSION);
            }
            this.dominationFactor += 1;
            target.dominationFactor -= 1;

            if (this.pack.isAlphaMale(target)) {
                this.pack.constituteAlphaCouple(this);
            } else if (this.rank != null && target.rank != null && this.rank.ordinal() > target.rank.ordinal()) {
                DominationRank previousRank = this.rank;
                this.rank = target.rank;
                target.rank = previousRank;
            }
            this.failedAlphaChallenge = false;
            return true;
        }

        if (target.canHear()) {
            target.howl(HowlType.AGGRESSION);
        }
        this.dominationFactor -= 1;
        if (this.pack.isAlphaMale(target)) {
            this.failedAlphaChallenge = true;
        }
        return false;
    }

    public void leavePack() {
        if (this.pack != null) {
            Pack currentPack = this.pack;
            this.pack = null;
            this.rank = null;
            currentPack.removeLycanthrope(this);
        } else {
            this.rank = null;
        }
    }

    @Override
    public void setAlive(boolean alive) {
        super.setAlive(alive);
        if (!alive && this.pack != null && this.pack.isAlpha(this)) {
            this.pack.ensureAlphaCouple();
        }
    }

    public void ageUp() {
        if (!isAlive()) {
            return;
        }
        AgeCategory previousCategory = this.ageCategory;
        setAge(getAge() + 1);
        AgeCategory computedCategory = AgeCategory.fromAge(getAge());
        if (computedCategory.ordinal() > this.ageCategory.ordinal()) {
            if (previousCategory == AgeCategory.YOUNG && computedCategory == AgeCategory.OLD) {
                this.strength = Math.max(this.strength + 8, 15 + RANDOM.nextInt(10));
                this.strength = Math.max(5, this.strength - 3);
            } else if (previousCategory == AgeCategory.YOUNG && computedCategory == AgeCategory.ADULT) {
                this.strength = Math.max(this.strength + 8, 15 + RANDOM.nextInt(10));
            } else if (previousCategory == AgeCategory.ADULT && computedCategory == AgeCategory.OLD) {
                this.strength = Math.max(5, this.strength - 3);
            }
            this.ageCategory = computedCategory;
            if (this.pack != null) {
                this.pack.ensureAlphaCouple();
            }
        }
    }

    public boolean transformToHuman() {
        if (!isAlive() || isResting()) {
            return false;
        }
        actFantastically();
        double leaveProbability = Math.clamp(getLevel() / 200.0, 0.05, 0.60);
        if (RANDOM.nextDouble() < leaveProbability) {
            String message = isSolitary()
                    ? getName() + " transformed into a human and left forever"
                    : getName() + " transformed into a human and left his pack";
            System.out.println(message);
            leavePack();
            setAlive(false);
            return true;
        }
        System.out.println(getName() + " transform into a human");
        return false;
    }

    @Override
    public String toString() {
        String packStatus = pack != null ? pack.getName() : "lone";
        String rankLabel = rank != null ? rank.getSymbol() : "none";
        return String.format(
                "Lycanthrope{name='%s', gender=%s, âge=%d (%s), strength=%d, domination=%d, rank=%s, level=%d, impétuosity=%.2f, pack=%s, alive=%s}",
                getName(),
                getGender(),
                getAge(),
                ageCategory.getLabel(),
                strength,
                dominationFactor,
                rankLabel,
                getLevel(),
                impetuosityFactor,
                packStatus,
                isAlive() ? "yes" : "no"
        );
    }
}
