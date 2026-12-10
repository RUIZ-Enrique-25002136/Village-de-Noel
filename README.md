# 🎄 Village du Père Noël (`Village-de-Noel`)

Simulation orientée objet en **Java 27** d'un village de Noël vivant, équilibré et humoristique, incluant :
- une **instance privée du Père Noël** (`SantaClausSingleton`) incarnant le joueur (3 actions/tour + actions gratuites) ;
- une **instance privée de la Tour de l'Horloge** (`ClockTower`) suivant l'heure du village et calculant la magie totale ;
- une **simulation équilibrée** : victoire et décollage de la tournée du Père Noël lorsque la magie atteint le seuil (`780`), défaite si la magie chute sous le seuil critique (`220`) ;
- une **colonie complète de lycanthropes** (`Colony`, `Pack`, `AlphaCouple`, hiérarchie α/β/γ/δ/ω, hurlements, saison des amours, défis de domination, infiltration et transformation en humain).

**Dépôt Git en ligne** : https://github.com/RUIZ-Enrique-25002136/Village-de-Noel

---

## 📦 Sommaire des livrables

| Livrable | Emplacement |
| :--- | :--- |
| **Fichier « lisez-moi » détaillé** | [`LISEZ-MOI.md`](LISEZ-MOI.md) |
| **Spécification fonctionnelle et technique** | [`docs/SPECIFICATION_FONCTIONNELLE_TECHNIQUE.md`](docs/SPECIFICATION_FONCTIONNELLE_TECHNIQUE.md) |
| **Manuel d'utilisation (5 scénarios pas à pas)** | [`docs/MANUEL_UTILISATION.md`](docs/MANUEL_UTILISATION.md) |
| **Documentation Javadoc HTML complète** | [`docs/javadoc/index.html`](docs/javadoc/index.html) |
| **Sources & Historique intégral des prompts (SAAD / IA)** | [`docs/SOURCES_ET_HISTORIQUE_PROMPTS.md`](docs/SOURCES_ET_HISTORIQUE_PROMPTS.md) |
| **Code source Java** | [`src/main/java/Village/`](src/main/java/Village/) |
| **Suite de tests unitaires JUnit 6** | [`src/test/java/Village/`](src/test/java/Village/) |
| **Projet au format Eclipse** | [`.project`](.project), [`.classpath`](.classpath), [`.settings/`](.settings/) |
| **Configuration Maven** | [`pom.xml`](pom.xml) |
| **Diagramme UML SVG** | [`src/mermaid-diagram.svg`](src/mermaid-diagram.svg) |

---

## 🚀 Démarrage rapide

### Prérequis
- **JDK 27** (OpenJDK 27 / Temurin 27)
- **Maven 3.9+** (ou **Eclipse IDE** / **IntelliJ IDEA**)

### Lancer la simulation
```bash
# Compilation
mkdir -p target/classes
find src/main/java -name "*.java" > /tmp/sources.txt
javac --release 27 -encoding UTF-8 -d target/classes @/tmp/sources.txt

# Mode interactif (le joueur incarne le Père Noël)
java -cp target/classes Village.Main

# Mode automatique (Père Noël IA jusqu'à victoire ou défaite)
java -Dvillage.auto=true -cp target/classes Village.Main
```

### Exécuter les tests unitaires
```bash
mvn test
```

### Importer dans Eclipse
`File > Import... > General > Existing Projects into Workspace` → sélectionner la racine `Village-de-Noel`.

---

## 👥 Équipe projet
- **Enrique Ruiz** (`RUIZ-Enrique-25002136`)
- **Hugo Banti** (`hugo-banti` / `BANTI-Hugo`)
- **CoIib / Colib**
