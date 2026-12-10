# 🎄 Village du Père Noël (`Village-de-Noel`)

Simulation orientée objet en **Java 27** d'un village de Noël vivant, équilibré et humoristique, incluant :
- une **instance privée du Père Noël** (`SantaClausSingleton`) incarnant le joueur (3 actions/tour + actions gratuites) ;
- une **instance privée de la Tour de l'Horloge** (`ClockTower`) suivant l'heure du village et calculant la magie totale ;
- une **simulation équilibrée** : victoire et décollage de la tournée du Père Noël lorsque la magie atteint le seuil (`780`), défaite si la magie chute sous le seuil critique (`220`) ;
- une **colonie complète de lycanthropes** (`Colony`, `Pack`, `AlphaCouple`, hiérarchie α/β/γ/δ/ω, hurlements, saison des amours, défis de domination, infiltration et transformation en humain) ;
- une **interface graphique JavaFX 26** (*Nuit Polaire Enchantée* dans `Village.JavaFx`) ainsi qu'une **interface console** (`Village.View.ConsoleView`) ;
- des **stratégies de tri interchangeables** (`Village.Sorting.SortingStrategy` avec `MergeSort` et `QuickSort`) sur `CharacterSortCriteria` et `BuildingSortCriteria`.

**Dépôt Git en ligne** : https://github.com/RUIZ-Enrique-25002136/Village-de-Noel

---

## 📦 Structure de livraison (format Eclipse & Maven)

| Élément | Emplacement |
| :--- | :--- |
| **Descripteur de projet Eclipse** | [`.project`](.project), [`.classpath`](.classpath), [`.settings/`](.settings/) |
| **Configuration Maven (Java 27 / JavaFX 26 / JUnit 6)** | [`pom.xml`](pom.xml) |
| **Code source Java** | [`src/main/java/Village/`](src/main/java/Village/) |
| **Ressources JavaFX (thème CSS)** | [`src/main/resources/village/village-theme.css`](src/main/resources/village/village-theme.css) |
| **Suite de tests unitaires JUnit 6** | [`src/test/java/Village/`](src/test/java/Village/) |
| **Documentation Javadoc HTML complète** | [`docs/javadoc/index.html`](docs/javadoc/index.html) |
| **Choix de conception & Synthèse IA** | [`ChoiceOfConception.md`](ChoiceOfConception.md), [`AI.md`](AI.md) |
| **Diagramme UML SVG** | [`src/mermaid-diagram.svg`](src/mermaid-diagram.svg) |

---

## 🚀 Démarrage rapide

### Prérequis
- **JDK 27** (OpenJDK 27 / Temurin 27)
- **Maven 3.9+** ou **Eclipse IDE** (avec support Java 27 & M2E)

### Importer et exécuter sous Eclipse IDE
1. Ouvrir Eclipse : `File > Import... > Maven > Existing Maven Projects` ou `General > Existing Projects into Workspace`.
2. Sélectionner la racine `Village-de-Noel` et valider.
3. Lancer l'application :
   - **Interface JavaFX** : clic droit sur `src/main/java/Village/JavaFx/VillageFXApp.java` → `Run As > Java Application` (ou via `Main` avec l'argument VM `-Dvillage.gui=true`).
   - **Mode console interactif** : clic droit sur `src/main/java/Village/Main.java` → `Run As > Java Application`.
   - **Mode automatique** : ajouter l'argument VM `-Dvillage.auto=true` sur `Village.Main`.
4. Lancer les tests : clic droit sur `src/test/java` → `Run As > JUnit Test`.

### Lancer avec Maven
```bash
# Exécuter la suite de tests unitaires (92 tests JUnit 6)
mvn test

# Lancer l'interface graphique JavaFX
mvn javafx:run
```

### Consulter ou régénérer la Javadoc
Ouvrir [`docs/javadoc/index.html`](docs/javadoc/index.html) dans un navigateur web.

```bash
javadoc --release 27 -encoding UTF-8 -charset UTF-8 -docencoding UTF-8 -locale fr_FR \
  -author -version -Xdoclint:all \
  -cp "<chemin_javafx_jars>" \
  -d docs/javadoc $(find src/main/java -name "*.java" | sort)
```
