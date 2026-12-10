package Village;

import Village.Building.Building;
import Village.Building.CleanlinessLevel;
import Village.Building.Type.*;
import Village.Character.Attributes.PrankType;
import Village.Character.Capacities.Worker;
import Village.Character.Character;
import Village.Character.Creature;
import Village.Character.Humanoid;
import Village.Character.Types.*;
import Village.Lycanthrope.Colony;
import Village.Lycanthrope.Pack;
import Village.exceptions.InsufficientFoodException;
import Village.exceptions.MaintenanceException;
import Village.exceptions.VillageException;

import java.util.*;
import java.util.function.Consumer;

/**
 * Coordinateur interne des phases d'un tour (tick) de simulation du {@link SantaVillage}.
 * <p>
 * Centralise la gestion autonome des besoins, les activités des bâtiments, la fonte des
 * bonshommes de neige, les farces des lutins, le cycle complet de la colonie de lycanthropes
 * (y compris la réintégration des loups errants et l'attribution d'enclos aux nouvelles meutes)
 * ainsi que les événements aléatoires de Noël.
 * </p>
 */
final class VillageTickCoordinator {

    private VillageTickCoordinator() {
    }

    static void handleAutonomousNeeds(List<Building> buildings, List<Character> characters) {
        Confectionery openConfectionery = findAvailableBuilding(buildings, Confectionery.class);
        Cottage openCottage = findAvailableBuilding(buildings, Cottage.class);

        for (Character c : new ArrayList<>(characters)) {
            if (!c.isAlive()) {
                continue;
            }
            if (c.getHunger() >= 65 && !(c instanceof Lycanthrope)) {
                if (openConfectionery != null && c.getOccupes() != openConfectionery
                        && openConfectionery.canAdmit(c)
                        && openConfectionery.getOccupantsCount() < openConfectionery.getCapacity()) {
                    try {
                        openConfectionery.admit(c);
                    } catch (VillageException ignored) {
                    }
                }
            } else if (c instanceof Humanoid h && h.getFatigue() >= 70) {
                if (openCottage != null && h.getOccupes() != openCottage
                        && openCottage.canAdmit(h)
                        && openCottage.getOccupantsCount() < openCottage.getCapacity()) {
                    try {
                        openCottage.admit(h);
                    } catch (VillageException ignored) {
                    }
                }
            } else if (c instanceof Worker && c.getFatigue() <= 15) {
                Building current = c.getOccupes();
                if (current == null || current instanceof Cottage || current instanceof Confectionery) {
                    Building workplace = findWorkplaceFor(buildings, c);
                    if (workplace != null && workplace != current) {
                        try {
                            workplace.admit(c);
                        } catch (VillageException ignored) {
                        }
                    }
                }
            }
        }
    }

    private static <T extends Building> T findAvailableBuilding(List<Building> buildings, Class<T> type) {
        for (Building b : buildings) {
            if (type.isInstance(b) && b.isOpen() && b.getCleanliness() != CleanlinessLevel.POOR
                    && b.getOccupantsCount() < b.getCapacity()) {
                return type.cast(b);
            }
        }
        return null;
    }

    private static Building findWorkplaceFor(List<Building> buildings, Character c) {
        for (Building b : buildings) {
            if ((b instanceof Workshop || b instanceof PostOffice)
                    && b.isOpen()
                    && b.getCleanliness() != CleanlinessLevel.POOR
                    && b.getOccupantsCount() < b.getCapacity()
                    && b.canAdmit(c)) {
                return b;
            }
        }
        return null;
    }

    static void runBuildingActivities(List<Building> buildings, Consumer<String> eventSink) {
        for (Building b : new ArrayList<>(buildings)) {
            if (b instanceof ClockTower) {
                continue;
            }
            try {
                b.performActivities();
            } catch (MaintenanceException e) {
                eventSink.accept("🚨 " + b.getName()
                        + " est trop sale ! Activité suspendue en attendant le balai du Père Noël.");
            } catch (InsufficientFoodException e) {
                eventSink.accept("🍪 Plus assez de provisions dans la réserve pour " + b.getName() + " !");
            } catch (VillageException e) {
                eventSink.accept("⚠️ Incident dans " + b.getName() + " : " + e.getMessage());
            }
        }
    }

    static void runSnowmanMelting(List<Character> characters,
                                  Consumer<Character> removeIfDead,
                                  Consumer<String> eventSink) {
        for (Character c : new ArrayList<>(characters)) {
            if (c instanceof LivingSnowman snowman && snowman.isAlive() && snowman.getOccupes() != null) {
                snowman.melt();
                if (snowman.isAlive()) {
                    eventSink.accept("💧 " + snowman.getName() + " transpire à grosses gouttes dans "
                            + snowman.getOccupes().getName() + " !");
                } else {
                    eventSink.accept("🫠 " + snowman.getName() + " a fondu en flaque festive dans "
                            + snowman.getOccupes().getName() + " !");
                    removeIfDead.accept(snowman);
                }
            }
        }
    }

    static void runPranksterElves(List<Character> characters, Random r, Consumer<String> eventSink) {
        List<Humanoid> humanoids = characters.stream()
                .filter(Humanoid.class::isInstance)
                .map(Humanoid.class::cast)
                .filter(Character::isAlive)
                .toList();
        List<Creature> creatures = characters.stream()
                .filter(Creature.class::isInstance)
                .map(Creature.class::cast)
                .filter(Character::isAlive)
                .toList();

        PrankType[] pranks = PrankType.values();
        for (Character c : new ArrayList<>(characters)) {
            if (c instanceof PranksterElfDecorator prankster && prankster.isAlive() && r.nextInt(100) < 40) {
                PrankType prank = pranks[r.nextInt(pranks.length)];
                prankster.performPrank(prank, humanoids, creatures);
                eventSink.accept("🎭 " + prankster.getName() + " a lancé la farce « " + prank.getPrankName() + " » !");
            }
        }
    }

    static void simulateLycanthropeStep(Colony colony,
                                       List<Building> buildings,
                                       List<Character> characters,
                                       boolean soothedThisTurn,
                                       Random r,
                                       Consumer<Character> addCharacter,
                                       Consumer<Character> removeIfDead,
                                       Consumer<Building> funeralMeet,
                                       Consumer<String> eventSink) throws VillageException {
        if (colony.getAllLycanthropes().isEmpty()) {
            return;
        }

        // Réintègre les loups sortis lors d'un tour précédent dans un enclos disponible
        returnLooseWolvesToEnclosures(colony, buildings, false);

        Set<String> knownPacks = new HashSet<>();
        for (Pack p : colony.getPacks()) {
            knownPacks.add(p.getName());
        }
        Set<Lycanthrope> knownWolves = Collections.newSetFromMap(new IdentityHashMap<>());
        knownWolves.addAll(colony.getAllLycanthropes());

        colony.simulateStep();

        for (Pack p : colony.getPacks()) {
            if (!knownPacks.contains(p.getName())) {
                eventSink.accept("🐺💕 Nouvelle meute fondée : " + p.getName() + " !");
                assignAvailableEnclosure(p, colony, buildings);
            }
        }

        for (Lycanthrope wolf : colony.getAllLycanthropes()) {
            if (!knownWolves.contains(wolf)) {
                wolf.setChristmasMagic(10);
                addCharacter.accept(wolf);
                admitWolfToEnclosure(wolf, buildings, true);
                eventSink.accept("🐾 Naissance d'un louveteau : " + wolf.getName() + " rejoint la colonie !");
            }
        }

        if (colony.isMatingSeason()) {
            eventSink.accept("🌕💘 Saison des amours chez les lycanthropes ! Les hurlements résonnent dans la nuit.");
        }

        List<Pack> packs = colony.getPacks();
        if (!packs.isEmpty()) {
            Pack chosen = packs.get(r.nextInt(packs.size()));
            List<Lycanthrope> awakeMembers = chosen.getMembers().stream()
                    .filter(m -> m.isAlive() && !m.isResting())
                    .toList();
            if (awakeMembers.size() >= 2) {
                Lycanthrope challenger = awakeMembers.get(r.nextInt(awakeMembers.size()));
                Lycanthrope target = awakeMembers.get(r.nextInt(awakeMembers.size()));
                if (challenger != target && challenger.attemptDomination(target)) {
                    eventSink.accept("🐺👑 " + challenger.getName() + " domine " + target.getName()
                            + " dans la meute " + chosen.getName() + " !");
                }
            }
        }

        handleLycanthropeInfiltration(colony, characters, soothedThisTurn, r, funeralMeet, eventSink);

        for (Character c : new ArrayList<>(characters)) {
            if (c instanceof Lycanthrope l && !l.isAlive()) {
                eventSink.accept("🧑✨ " + l.getName()
                        + " s'est transformé en humain et a pris le premier traîneau pour la ville !");
                removeIfDead.accept(l);
            }
        }
    }

    static void returnLooseWolvesToEnclosures(Colony colony,
                                              List<Building> buildings,
                                              boolean allowPoorEnclosures) {
        for (Lycanthrope wolf : colony.getAllLycanthropes()) {
            if (wolf.isAlive() && wolf.getOccupes() == null) {
                admitWolfToEnclosure(wolf, buildings, allowPoorEnclosures);
            }
        }
    }

    @SuppressWarnings("unchecked")
    static void assignAvailableEnclosure(Pack pack, Colony colony, List<Building> buildings) {
        if (pack == null || pack.getEnclosure() != null) {
            return;
        }
        for (Building b : buildings) {
            if (!(b instanceof Enclosure<?> enc)) {
                continue;
            }
            if (enc.getCreatureType() != null && enc.getCreatureType() != Lycanthrope.class) {
                continue;
            }
            Enclosure<Lycanthrope> wolfEnc = (Enclosure<Lycanthrope>) enc;
            boolean assignedToOtherPack = colony.getPacks().stream()
                    .anyMatch(other -> other != pack && other.getEnclosure() == wolfEnc);
            if (assignedToOtherPack) {
                continue;
            }
            boolean onlyPackOrSolitary = wolfEnc.getCreatures().stream()
                    .allMatch(l -> l.getPack() == null || l.getPack() == pack);
            if (!onlyPackOrSolitary) {
                continue;
            }
            // Pack.setEnclosure exige que tous les occupants actuels aient pack == null :
            // on évacue temporairement les membres déjà présents puis on les réadmet.
            List<Lycanthrope> packOccupants = new ArrayList<>();
            for (Lycanthrope resident : wolfEnc.getCreatures()) {
                if (resident.getPack() == pack) {
                    packOccupants.add(resident);
                }
            }
            for (Lycanthrope resident : packOccupants) {
                wolfEnc.remove(resident);
            }
            pack.setEnclosure(wolfEnc);
            for (Lycanthrope resident : packOccupants) {
                if (resident.isAlive()) {
                    try {
                        wolfEnc.admit(resident);
                    } catch (VillageException ignored) {
                    }
                }
            }
            if (pack.getEnclosure() == wolfEnc) {
                return;
            }
        }
    }

    @SuppressWarnings("unchecked")
    static void admitWolfToEnclosure(Lycanthrope wolf,
                                     List<Building> buildings,
                                     boolean allowPoorEnclosures) {
        if (wolf == null || !wolf.isAlive()) {
            return;
        }
        if (wolf.getPack() != null && wolf.getPack().getEnclosure() != null) {
            Enclosure<Lycanthrope> packEnc = wolf.getPack().getEnclosure();
            if (packEnc.isOpen()
                    && (allowPoorEnclosures || packEnc.getCleanliness() != CleanlinessLevel.POOR)
                    && packEnc.getOccupantsCount() < packEnc.getCapacity()) {
                try {
                    packEnc.admit(wolf);
                    return;
                } catch (VillageException ignored) {
                }
            }
        }
        for (Building b : buildings) {
            if (b instanceof Enclosure<?> enc
                    && (enc.getCreatureType() == null || enc.getCreatureType() == Lycanthrope.class)) {
                Enclosure<Lycanthrope> wolfEnc = (Enclosure<Lycanthrope>) enc;
                if (wolfEnc.isOpen()
                        && (allowPoorEnclosures || wolfEnc.getCleanliness() != CleanlinessLevel.POOR)
                        && wolfEnc.getOccupantsCount() < wolfEnc.getCapacity()
                        && wolfEnc.canAdmit(wolf)) {
                    try {
                        wolfEnc.admit(wolf);
                        return;
                    } catch (VillageException ignored) {
                    }
                }
            }
        }
    }

    private static void handleLycanthropeInfiltration(Colony colony,
                                                      List<Character> characters,
                                                      boolean soothedThisTurn,
                                                      Random r,
                                                      Consumer<Building> funeralMeet,
                                                      Consumer<String> eventSink) {
        if (soothedThisTurn) {
            eventSink.accept("🐺🍪 Apaisés par les sablés du Père Noël, les lycanthropes restent sages dans leur tanière.");
            return;
        }
        List<Lycanthrope> restless = colony.getAllLycanthropes().stream()
                .filter(l -> l.isAlive() && !l.isResting())
                .filter(l -> l.getHunger() >= 45
                        || (l.getOccupes() != null && l.getOccupes().getCleanliness() == CleanlinessLevel.POOR)
                        || r.nextInt(100) < 25)
                .toList();
        if (restless.isEmpty()) {
            return;
        }
        Lycanthrope prowler = restless.get(r.nextInt(restless.size()));
        if (prowler.getOccupes() != null) {
            prowler.getOccupes().remove(prowler);
        }
        if (prowler.canInfiltrateHumanoids()) {
            if (prowler.getHunger() >= 70) {
                eventSink.accept("🐺⚠️ " + prowler.getName() + " rôde affamé parmi les humanoïdes !");
                funeralMeet.accept(null);
            } else {
                List<Humanoid> outside = characters.stream()
                        .filter(Humanoid.class::isInstance)
                        .map(Humanoid.class::cast)
                        .filter(h -> h.isAlive() && h.getOccupes() == null)
                        .toList();
                if (!outside.isEmpty()) {
                    outside.forEach(h -> h.decreaseMagic(12));
                    eventSink.accept("🐺😱 " + prowler.getName()
                            + " surprend les passants dehors avec un grand « AOUUUU ! » (-12 magie).");
                } else {
                    List<Humanoid> anyHumanoids = characters.stream()
                            .filter(Humanoid.class::isInstance)
                            .map(Humanoid.class::cast)
                            .filter(Character::isAlive)
                            .toList();
                    if (!anyHumanoids.isEmpty()) {
                        Humanoid scared = anyHumanoids.get(r.nextInt(anyHumanoids.size()));
                        scared.decreaseMagic(10);
                        eventSink.accept("🐺👀 " + prowler.getName()
                                + " gratte à la fenêtre de " + scared.getName() + " (-10 magie).");
                    }
                }
            }
        }
    }

    static void triggerRandomChristmasEvent(List<Character> characters,
                                            Colony colony,
                                            Random r,
                                            Consumer<String> eventSink) {
        switch (r.nextInt(6)) {
            case 0 -> {
                characters.stream().filter(c -> c instanceof ChristmasElf && c.isAlive())
                        .forEach(c -> c.decreaseMagic(4));
                eventSink.accept("☕ Grève éclair du chocolat chaud : les lutins boudent (-4 magie).");
            }
            case 1 -> {
                characters.stream().filter(Character::isAlive).limit(3)
                        .forEach(c -> c.increaseMagic(5));
                eventSink.accept("⛄ Bataille de boules de neige géante devant la Tour de l'Horloge (+5 magie à 3 habitants) !");
            }
            case 2 -> {
                characters.stream().filter(c -> c instanceof Reindeer && c.isAlive())
                        .forEach(c -> c.increaseFatigue(5));
                eventSink.accept("🧭 Panne de GPS du traîneau : Rudolphe tourne en rond au-dessus de l'écurie (+5 fatigue rennes).");
            }
            case 3 -> {
                characters.stream().filter(c -> c instanceof PostalElf && c.isAlive())
                        .forEach(c -> c.increaseMagic(8));
                eventSink.accept("💌 Arrivée d'un sac de lettres VIP rempli de dessins trop mignons (+8 magie aux lutins postiers) !");
            }
            case 4 -> {
                characters.stream().filter(Character::isAlive)
                        .forEach(c -> c.decreaseMagic(3));
                eventSink.accept("😈 Un courant d'air glacial envoyé par le cousin du Grinch traverse le village (-3 magie à tous).");
            }
            case 5 -> {
                colony.getAllLycanthropes().stream().filter(Character::isAlive)
                        .forEach(l -> l.increaseMagic(4));
                eventSink.accept("🌕🎶 Pleine Lune musicale : les loups-garous chantent « Petit Papa Noël » en polyphonie (+4 magie meute) !");
            }
            default -> {
            }
        }
    }
}
