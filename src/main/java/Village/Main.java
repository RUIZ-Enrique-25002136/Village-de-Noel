package Village;

import Village.Building.Building;
import Village.Building.Type.Reserve;
import Village.Character.Attributes.Food;
import Village.Character.Character;
import Village.LycanthropeRessources.Colony;
import Village.Simulation.SimulationEngine;
import Village.View.ConsoleView;
import Village.JavaFx.JavaFXView;
import Village.Exceptions.VillageException;

import java.util.List;
import java.util.Scanner;

/**
 * Point d'entrée principal de l'application du Village de Noël.
 * <p>
 * Lance la simulation du village avec le joueur incarnant le Père Noël
 * (3 actions par tour) ou en mode automatique ({@code -Dvillage.auto=true}).
 * </p>
 */
public final class Main {

    private Main() {
    }

    /**
     * Point d'entrée principal de l'application (compatible JEP 512 sur JDK 27).
     * <p>
     * Lance le jeu interactif où le joueur incarne le Père Noël (3 actions par tour).
     * Si la propriété système {@code -Dvillage.gui=true} est définie, ouvre l'interface JavaFX ;
     * si {@code -Dvillage.auto=true} est définie, exécute la simulation automatique jusqu'à la fin.
     * </p>
     *
     * @throws VillageException en cas d'erreur métier durant la simulation
     */
    public static void main() throws VillageException {
        if (Boolean.getBoolean("village.gui")) {
            JavaFXView.launchApp();
            return;
        }
        if (Boolean.getBoolean("village.auto")) {
            runAutoDemo();
            return;
        }
        runInteractiveGame();
    }

    private static void runAutoDemo() throws VillageException {
        SantaVillage village = SantaVillage.createDefaultVillage();
        ConsoleView view = new ConsoleView();
        village.addObserver(view);
        IO.println("🎄✨ Bienvenue au Village du Père Noël ! Objectif : atteindre "
                + village.getVictoryMagicThreshold() + " de magie pour lancer la tournée !");
        view.render(village);
        SimulationEngine engine = new SimulationEngine(village, 0, 25);
        engine.runAutoSantaUntilGameOver();
    }

    private static void runInteractiveGame() {
        SantaVillage village = SantaVillage.createDefaultVillage();
        ConsoleView view = new ConsoleView();
        village.addObserver(view);

        IO.println("🎄✨ Bienvenue au Village du Père Noël !");
        IO.println("🎅 Vous incarnez le Père Noël : atteignez " + village.getVictoryMagicThreshold()
                + " de magie pour lancer la tournée (défaite à <= " + village.getDefeatMagicThreshold() + ").");
        view.render(village);

        Scanner scanner = new Scanner(System.in);
        while (!village.isGameOver()) {
            IO.println("\n🎅 Menu du Père Noël (" + village.getSantaActionsLeft() + "/3 actions restantes) :");
            IO.println(" 1. 🔍 Inspecter un bâtiment (gratuit)");
            IO.println(" 2. 🐺 Inspecter la colonie de lycanthropes (gratuit)");
            IO.println(" 3. 👥 Voir l'état des habitants (gratuit)");
            IO.println(" 4. 🧹 Nettoyer un bâtiment (1 action)");
            IO.println(" 5. 🍪 Approvisionner la réserve (1 action)");
            IO.println(" 6. ✨ Booster la magie d'un habitant +25 (1 action)");
            IO.println(" 7. 🛷 Transférer un habitant vers un bâtiment (1 action)");
            IO.println(" 8. 🐺🍪 Apaiser la meute de lycanthropes avec des sablés (1 action)");
            IO.println(" 9. 🎤 Raconter une blague de Noël (gratuit, 1x/tour, +5 magie)");
            IO.println("10. ⏭️  Passer au tour suivant");
            IO.println("11. 🤖 Laisser le Père Noël IA terminer la partie");
            IO.println(" 0. 👋 Quitter");
            IO.print("Votre choix > ");

            if (!scanner.hasNextLine()) {
                IO.println("\n👋 Fin du flux d'entrée, fermeture du village.");
                return;
            }
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> {
                        Building b = pickBuilding(scanner, village.getBuildings());
                        IO.println("🔍 " + village.santaInspect(b));
                    }
                    case "2" -> {
                        Colony colony = village.getLycanthropeColony();
                        colony.displayPacks();
                        colony.displayAllLycanthropes();
                    }
                    case "3" -> displayCharacters(village.getCharacters());
                    case "4" -> {
                        Building b = pickBuilding(scanner, village.getBuildings());
                        boolean ok = village.santaMaintainBuilding(b);
                        IO.println(ok ? "🧹 Coup de balai réussi !" : "❌ Impossible de nettoyer maintenant.");
                    }
                    case "5" -> {
                        Reserve res = village.getBuildings().stream()
                                .filter(Reserve.class::isInstance)
                                .map(Reserve.class::cast)
                                .findFirst()
                                .orElse(null);
                        Food food = pickFood(scanner);
                        boolean ok = village.santaFeedReserve(res, food, 10);
                        IO.println(ok ? "🍪 10x " + food.name() + " livrés !" : "❌ Livraison impossible.");
                    }
                    case "6" -> {
                        Character c = pickCharacter(scanner, village.getCharacters());
                        boolean ok = village.santaBoostMagic(c, 25);
                        IO.println(ok ? "✨ +25 magie pour " + c.getName() + " !" : "❌ Boost impossible.");
                    }
                    case "7" -> {
                        Character c = pickCharacter(scanner, village.getCharacters());
                        Building dest = pickBuilding(scanner, village.getBuildings());
                        boolean ok = village.santaTransferCharacter(c, dest);
                        IO.println(ok ? "🛷 Transfert effectué !" : "❌ Transfert impossible.");
                    }
                    case "8" -> {
                        boolean ok = village.santaSootheLycanthropes();
                        IO.println(ok ? "🐺🍪 Les lycanthropes sont apaisés !" : "❌ Impossible d'apaiser la meute.");
                    }
                    case "9" -> IO.println("😂 " + village.santaTellChristmasJoke());
                    case "10" -> village.simulateTick();
                    case "11" -> {
                        new SimulationEngine(village, 0, 50).runAutoSantaUntilGameOver();
                        return;
                    }
                    case "0" -> {
                        IO.println("👋 À bientôt au Pôle Nord !");
                        return;
                    }
                    default -> view.displayError();
                }
            } catch (VillageException e) {
                view.displayErrorMessage(e.getMessage());
            }
        }
    }

    private static void displayCharacters(List<Character> characters) {
        IO.println("👥 Habitants vivants (" + characters.size() + ") :");
        for (int i = 0; i < characters.size(); i++) {
            Character c = characters.get(i);
            String loc = c.getOccupes() != null ? c.getOccupes().getName() : "Dehors";
            IO.println(String.format("  [%d] %-20s | Magie=%3d | Faim=%3d | Fatigue=%3d | Lieu=%s",
                    i, c.getName(), c.getChristmasMagic(), c.getHunger(), c.getFatigue(), loc));
        }
    }

    private static Building pickBuilding(Scanner scanner, List<Building> buildings) {
        if (buildings.isEmpty()) {
            return null;
        }
        for (int i = 0; i < buildings.size(); i++) {
            Building b = buildings.get(i);
            IO.println("  [" + i + "] " + b.getName() + " (" + b.getCleanliness().getLabel() + ")");
        }
        IO.print("Numéro du bâtiment > ");
        if (!scanner.hasNextLine()) {
            return null;
        }
        try {
            int idx = Integer.parseInt(scanner.nextLine().trim());
            return (idx >= 0 && idx < buildings.size()) ? buildings.get(idx) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Character pickCharacter(Scanner scanner, List<Character> characters) {
        if (characters.isEmpty()) {
            return null;
        }
        displayCharacters(characters);
        IO.print("Numéro du personnage > ");
        if (!scanner.hasNextLine()) {
            return null;
        }
        try {
            int idx = Integer.parseInt(scanner.nextLine().trim());
            return (idx >= 0 && idx < characters.size()) ? characters.get(idx) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Food pickFood(Scanner scanner) {
        Food[] foods = Food.values();
        for (int i = 0; i < foods.length; i++) {
            IO.println("  [" + i + "] " + foods[i].name() + " (valeur=" + foods[i].getFoodValue() + ")");
        }
        IO.print("Numéro de l'aliment > ");
        if (!scanner.hasNextLine()) {
            return Food.COOKIE;
        }
        try {
            int idx = Integer.parseInt(scanner.nextLine().trim());
            return (idx >= 0 && idx < foods.length) ? foods[idx] : Food.COOKIE;
        } catch (NumberFormatException e) {
            return Food.COOKIE;
        }
    }
}
