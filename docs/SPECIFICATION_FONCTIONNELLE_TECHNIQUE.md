# Spécification Fonctionnelle et Technique — Village du Père Noël

**Dépôt Git en ligne** : https://github.com/RUIZ-Enrique-25002136/Village-de-Noel  
**Équipe projet** : Enrique Ruiz (`RUIZ-Enrique-25002136`), Hugo Banti (`hugo-banti` / `BANTI-Hugo`), `CoIib` (`Colib`)  
**Technologie** : Java 27 (JEP 512) · Apache Maven · JUnit Jupiter 6.0.3 · Format Eclipse & IntelliJ IDEA

---

## 1. Introduction et objectifs du projet

L'application **Village du Père Noël** est une simulation interactive orientée objet en Java modélisant la gestion d'un village hivernal peuplé d'humanoïdes (lutins, fées, enfants visiteurs), de créatures fantastiques (rennes, bonshommes de neige vivants, esprits du Nord) et d'une colonie complète de lycanthropes (loups-garous organisés en meutes hiérarchisées).

Le joueur incarne le **Père Noël** (instance privée encapsulée dans `SantaVillage`) et dispose d'un quota de **3 actions par tour** (plus des actions gratuites d'inspection et une blague gratuite par tour) pour maintenir les bâtiments propres, approvisionner la réserve alimentaire, apaiser la colonie de lycanthropes et stimuler la magie de Noël.

L'objectif ludique de la simulation est **équilibré** :
- **Victoire (`VICTORY`)** : lorsque la magie de Noël totale du village (calculée par la Tour de l'Horloge `ClockTower`) atteint ou dépasse le seuil de victoire (`780` par défaut), la tournée du Père Noël décolle (`isSleighLaunched() == true`).
- **Défaite (`DEFEAT`)** : lorsque la magie totale chute à ou sous le seuil critique (`220` par défaut) ou que tous les habitants disparaissent, la magie s'éteint.

---

## 2. Spécification fonctionnelle

### 2.1 Acteurs et entités métier

#### A. Le joueur : le Père Noël (`SantaClausSingleton`)
- Instance unique privée au sein de `SantaVillage` (`private final SantaClausSingleton santa`).
- Quota de **3 actions par tour**, réinitialisé à chaque `simulateTick()` et à la construction d'un nouveau `SantaVillage`.
- Actions consommables (1 action chacune, bloquées si `isGameOver()` est vrai) :
  - `santaMaintainBuilding(Building)` : nettoie un bâtiment (`CleanlinessLevel.GOOD`). Si le bâtiment est ouvert et occupé, ses occupants sont temporairement évacués puis réadmis dans un bloc `finally`.
  - `santaFeedReserve(Reserve, Food, int)` : ajoute des rations alimentaires dans une `Reserve`.
  - `santaBoostMagic(Character, int)` : augmente la magie de Noël d'un personnage vivant et réévalue l'état de la partie.
  - `santaTransferCharacter(Character, Building)` : déplace un personnage vers un bâtiment compatible.
  - `santaSootheLycanthropes()` : offre des sablés à la colonie de lycanthropes (+8 magie au chef, +6 aux autres, -20 faim), réintègre les loups errants dans leur enclos et empêche toute infiltration durant ce tour.
- Actions gratuites :
  - `santaInspect(Building)` : affiche les détails complets d'un bâtiment (`0` action).
  - `santaTellChristmasJoke()` : raconte une blague de Noël aléatoire (1 fois par tour, +5 magie à un habitant vivant aléatoire, déclenche `evaluateGameState()` et `notifyObservers()`).

#### B. Les Humanoïdes (`Humanoid` héritant de `Character`)
| Classe | Rôle | Capacités | Bâtiment de prédilection |
| :--- | :--- | :--- | :--- |
| `ChristmasElf` | Fabrique les jouets | `Worker`, `FantasticBeing` | `Workshop` |
| `PranksterElfDecorator` | Lutin décoré réalisant des farces | Décorateur de `ChristmasElf` | `Workshop` |
| `PostalElf` | Trie et distribue le courrier | `Worker` | `PostOffice` |
| `ChristmasFairy` | Exauce les vœux des enfants | `Worker`, `FantasticBeing` | `School`, `Workshop` |
| `ChildVisitor` | Profite des attractions du village | `Entertainable` | `Shop`, `Playground` |

#### C. Les Créatures (`Creature` héritant de `Character`)
| Classe | Rôle | Particularités |
| :--- | :--- | :--- |
| `Reindeer` | Tire le traîneau du Père Noël | Hébergé dans `Enclosure<Reindeer>` |
| `LivingSnowman` | Bonhomme de neige animé | `FantasticBeing` ; fond de +10 % par tour à l'intérieur (`melt()`), meurt à 100 % ; récupère à l'extérieur |
| `NorthernSpirit` | Esprit hivernal | `FantasticBeing` (`School`, `Playground`) |
| `Lycanthrope` | Loup-garou membre d'une meute ou solitaire | `FantasticBeing` ; possède force, catégorie d'âge, facteur/rang de domination, impétuosité, hurlements et transformation en humain |

---

### 2.2 Bâtiments et règles d'admission (`Building`)

| Bâtiment | Ouvert par défaut | Règle d'admission | Activité par tour (`performActivities`) |
| :--- | :---: | :--- | :--- |
| `Workshop` | Paramétrable | `ChristmasElf`, `ChristmasFairy` vivants | Fait travailler les occupants (+10 magie, +10 fatigue, salissure +1) |
| `PostOffice` | Paramétrable | `PostalElf` vivants | Fait travailler les postiers (+10 magie, +10 fatigue, salissure +1) |
| `Confectionery` | Paramétrable | Tout `Character` vivant | Sert l'aliment par défaut (depuis `Reserve` si associée), réduit la faim, salissure +1 |
| `Reserve` | Toujours fermé | Aucun occupant | Stocke les `Food` (`COOKIE`, `HOT_CHOCOLATE`, `MARSHMALLOW`, `OATMEAL`, `CANDY_CANE`, `CANDY`) |
| `Cottage` | Paramétrable | `Humanoid` (genre fixe ou adaptatif) | Met au repos, -20 fatigue, salissure +1 |
| `Playground` | Paramétrable | `Entertainable`, `FantasticBeing`, `Humanoid` | Divertit (+10 magie), salissure `+dirtRate` |
| `Shop` | Fermé par défaut | `Entertainable` ou `Humanoid` (interdit aux `Creature`) | Divertit (+10 magie), salissure +1 |
| `School` | Paramétrable | `FantasticBeing` vivants | Enseignement fantastique (+10 magie), salissure +1 |
| `Enclosure<T>` | Paramétrable | `Creature` homogène d'espèce `T` | Repos des créatures, -20 fatigue, salissure +1 |
| `SantaHouse` | Toujours fermé | Aucun occupant | Sanctuaire privé du Père Noël |
| `ClockTower` | Toujours fermé | Aucun occupant | Maintient l'heure du village et agrège `totalMagic` |

> **Règle de propreté (`CleanlinessLevel`)** : `GOOD` → `FAIR` → `POOR`. Lorsqu'un bâtiment atteint `POOR`, `performActivities()` lève une `MaintenanceException` et l'activité est suspendue jusqu'au nettoyage par le Père Noël.

---

### 2.3 Cycle de vie et simulation d'un tour (`simulateTick()`)

À chaque tour, `SantaVillage` avance l'horloge de `ClockTower` de **15 minutes** (à partir de `18:00:00`), réinitialise les actions du Père Noël, puis orchestre les phases suivantes via `VillageTickCoordinator` :
1. **Besoins autonomes** : les habitants affamés (`hunger >= 65`, hors lycanthropes) se dirigent vers une `Confectionery`, les humanoïdes épuisés (`fatigue >= 70`) vers un `Cottage`, et les travailleurs reposés (`fatigue <= 15`) retournent au `Workshop` / `PostOffice`.
2. **Activités des bâtiments** : exécution de `performActivities()` sur chaque bâtiment (hors `ClockTower`).
3. **Fonte des bonshommes de neige** : appel de `melt()` pour tout `LivingSnowman` à l'intérieur.
4. **Farces des lutins** : les `PranksterElfDecorator` ont 40 % de chance de déclencher `performPrank()`.
5. **Simulation de la colonie de lycanthropes** :
   - Réintégration des loups errants dans un enclos disponible (`returnLooseWolvesToEnclosures`).
   - Exécution de `Colony.simulateStep()` : formation de nouvelles meutes à partir des solitaires adultes (ex. `Pack-1` dès le tour 1 recevant la *Clairière des Solitaires*), reproduction saisonnière du couple α tous les 4 tours (louveteaux initialisés à 10 de magie pour préserver l'équilibre), vieillissement (`YOUNG -> ADULT -> OLD`), hurlements (`Howl`), transformation définitive éventuelle en humain (`transformToHuman`).
   - Défi hiérarchique aléatoire (`attemptDomination`) au sein d'une meute.
   - Si la colonie n'a pas été apaisée ce tour : risque d'errance et d'infiltration (`canInfiltrateHumanoids`), faisant baisser la magie des témoins ou déclenchant `funeralMeet` en cas de faim critique (`>= 70`).
6. **Événement aléatoire de Noël** : 1 événement humoristique parmi 6 (grève du chocolat chaud, bataille de boules de neige, panne de GPS du traîneau, courrier VIP, courant d'air du Grinch, Pleine Lune musicale).
7. **Froid polaire & écoulement du temps** : `-3` de magie naturelle par personnage vivant et appel de `passTime()` (faim/fatigue ; mort à `100`).
8. **Évaluation & notification** : calcul du nouveau total via `ClockTower`, passage éventuel à `VICTORY` ou `DEFEAT`, puis `notifyObservers()`.

---

## 3. Spécification technique et architecture

### 3.1 Environnement et outils
- **Langage** : Java 27 (`--release 27`, compatible JEP 512 pour `Main.main()`).
- **Build & Dépendances** : Maven (`pom.xml`), `junit-jupiter` `6.0.3` (scope `test`), `maven-surefire-plugin` `3.5.4`.
- **IDE supportés** : Eclipse (`.project`, `.classpath`, `.settings/*`) et IntelliJ IDEA.

### 3.2 Cartographie des packages
- `Village` : `Main`, `SantaVillage`, `VillageTickCoordinator`, `SimulationEngine`, `SimulationState`, `ConsoleView`, `JavaFXView`, `VillageObserver`, `VillageView`, `ChristmasHumor`, `SortingStrategy`, `MergeSort`, `Quicksort`.
- `Village.Building` & `Village.Building.Type` : `Building`, `CleanlinessLevel`, `ClockTower`, `Confectionery`, `Cottage`, `Enclosure`, `Playground`, `PostOffice`, `Reserve`, `SantaHouse`, `School`, `Shop`, `Workshop`.
- `Village.Character`, `Attributes`, `Capacities`, `Exceptions`, `Types` : `Character`, `Humanoid`, `Creature`, `CharacterFactory`, `Food`, `Gender`, `PrankType`, `SantaClausSingleton`, `Entertainable`, `FantasticBeing`, `Worker`, `ChristmasElf`, `PranksterElfDecorator`, `PostalElf`, `ChristmasFairy`, `ChildVisitor`, `LivingSnowman`, `NorthernSpirit`, `Reindeer`, `Lycanthrope`.
- `Village.Lycanthrope` : `Colony`, `Pack`, `AlphaCouple`, `AgeCategory`, `DominationRank`, `Howl`, `HowlType`.
- `Village.exceptions` : `VillageException`, `BuildingFullException`, `InsufficientFoodException`, `MaintenanceException`, `UnauthorizedException`, `NotAliveException`.

### 3.3 Patrons de conception (Design Patterns)

| Pattern | Implémentation | Justification |
| :--- | :--- | :--- |
| **Singleton** | `SantaClausSingleton` (enum), `ClockTower` (DCL), `SantaHouse` (DCL) | Unicité du Père Noël, de l'horloge du village et de sa maison |
| **Factory** | `CharacterFactory` | Création centralisée d'`Humanoid` et de `Creature` par type textuel |
| **Decorator** | `PranksterElfDecorator` | Ajoute dynamiquement les farces à un `ChristmasElf` en déléguant l'état |
| **Observer** | `VillageObserver`, `ConsoleView`, `JavaFXView` | Découple le modèle `SantaVillage` de ses vues |
| **Strategy** | `SortingStrategy<T>`, `MergeSort<T>`, `Quicksort<T>` | Permet de permuter les algorithmes de tri |
| **Façade / Coordinateur** | `SantaVillage` + `VillageTickCoordinator` | Encapsule `santa` et `clockTower` privés et sépare la logique de tick |

### 3.4 Diagramme d'architecture (UML)

Un diagramme SVG complet du domaine est également disponible dans [`src/mermaid-diagram.svg`](../src/mermaid-diagram.svg).

```mermaid
classDiagram
    class SantaVillage {
        -SantaClausSingleton santa
        -ClockTower clockTower
        -Colony lycanthropeColony
        -SimulationState state
        +simulateTick()
        +evaluateGameState() SimulationState
        +getTotalMagic() int
    }
    class VillageTickCoordinator {
        <<package-private>>
        +handleAutonomousNeeds()
        +runBuildingActivities()
        +simulateLycanthropeStep()
    }
    class SimulationEngine {
        +runUntilGameOver() SimulationState
        +runAutoSantaUntilGameOver() SimulationState
    }
    class ConsoleView {
        +onVillageUpdated(SantaVillage)
        +render(SantaVillage)
    }
    class ClockTower {
        +computeTotalMagicFromCharacters() int
        +giveTime() String
    }
    class Colony {
        +simulateStep()
        +checkAndCreateNewPacks() List~Pack~
    }
    SantaVillage --> VillageTickCoordinator : délègue
    SantaVillage --> ClockTower : privée
    SantaVillage --> Colony : gère
    SantaVillage --> ConsoleView : notifie
    SimulationEngine --> SantaVillage : pilote
```

### 3.5 Stratégie de tests et qualité
- **11 classes de tests JUnit 6** (`src/test/java/Village/`), soit **85 tests unitaires et d'intégration** :
  - `BuildingTest`, `CharacterTest`, `CharacterTypesAndFactoryTest`, `ExceptionsAndVillageCoreTest`, `SantaVillageTest`, `SimulationTest`, `ColonyTest`, `LycanthropeModuleTest`, `LycanthropeDomainTest`, `LycanthropeTest`, `PackTest`.
- **Validation de l'équilibre** : vérification sur 20 parties consécutives que le mode Père Noël actif remporte `20/20` victoires et qu'un village négligé subit `20/20` défaites.
