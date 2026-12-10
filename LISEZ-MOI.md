# LISEZ-MOI — Village du Père Noël

Bienvenue dans l'archive de livraison du projet **Village du Père Noël** (`Village-de-Noel`).  
Ce document récapitule l'ensemble des livrables fournis et la marche à suivre pour compiler, exécuter, tester et consulter la documentation sous **Eclipse**, **Maven** ou en **ligne de commande**.

---

## 1. Informations générales

- **Dépôt Git en ligne** : https://github.com/RUIZ-Enrique-25002136/Village-de-Noel
- **Branche de référence** : `main`
- **Langage & JDK requis** : Java 27 (`--release 27`, encodage `UTF-8`)
- **Framework de tests** : JUnit Jupiter `6.0.3` (via Maven Surefire `3.5.4`)

---

## 2. Inventaire des livrables

| Exigence du cahier des charges | Fichier / Dossier dans le dépôt |
| :--- | :--- |
| URL vers le projet Git en ligne | https://github.com/RUIZ-Enrique-25002136/Village-de-Noel |
| Spécification fonctionnelle et technique | [`docs/SPECIFICATION_FONCTIONNELLE_TECHNIQUE.md`](docs/SPECIFICATION_FONCTIONNELLE_TECHNIQUE.md) |
| Code source de l'application | [`src/main/java/Village/`](src/main/java/Village/) |
| Tests unitaires et d'intégration | [`src/test/java/Village/`](src/test/java/Village/) |
| Projet au format Eclipse | [`.project`](.project), [`.classpath`](.classpath), [`.settings/`](.settings/) |
| Fichier « lisez-moi » | [`LISEZ-MOI.md`](LISEZ-MOI.md) & [`README.md`](README.md) |
| Manuel d'utilisation (scénarios pas à pas) | [`docs/MANUEL_UTILISATION.md`](docs/MANUEL_UTILISATION.md) |
| Documentation Javadoc complète (HTML) | [`docs/javadoc/index.html`](docs/javadoc/index.html) |
| Sources et historique intégral des prompts IA | [`docs/SOURCES_ET_HISTORIQUE_PROMPTS.md`](docs/SOURCES_ET_HISTORIQUE_PROMPTS.md) |

---

## 3. Arborescence du projet

```text
Village-de-Noel/
├── .project                        # Descripteur projet Eclipse
├── .classpath                      # Classpath Java 27 / Maven Eclipse
├── .settings/                      # Préférences JDT, encodage UTF-8, M2E
├── pom.xml                         # Configuration Maven & JUnit 6
├── LISEZ-MOI.md                    # Ce fichier
├── README.md                       # Présentation générale
├── docs/
│   ├── SPECIFICATION_FONCTIONNELLE_TECHNIQUE.md
│   ├── MANUEL_UTILISATION.md
│   ├── SOURCES_ET_HISTORIQUE_PROMPTS.md
│   └── javadoc/                    # Documentation HTML générée par javadoc 27
│       └── index.html
└── src/
    ├── mermaid-diagram.svg         # Diagramme UML du domaine
    ├── main/java/Village/          # Code source principal
    └── test/java/Village/          # Suite de tests JUnit 6
```

---

## 4. Compilation, exécution et tests

### Option A — Sous Eclipse IDE
1. Ouvrir Eclipse (`File > Import... > Existing Projects into Workspace`).
2. Sélectionner le répertoire `Village-de-Noel` et valider.
3. Clic droit sur `src/main/java/Village/Main.java` → `Run As > Java Application` pour jouer en mode interactif.
4. Clic droit sur `src/test/java` → `Run As > JUnit Test` pour lancer les tests.

### Option B — Avec Maven
```bash
mvn test
mvn compile exec:java -Dexec.mainClass="Village.Main"
```

### Option C — En ligne de commande (JDK 27 seul)
```bash
mkdir -p target/classes
find src/main/java -name "*.java" > sources.txt
javac --release 27 -encoding UTF-8 -d target/classes @sources.txt

# Mode interactif
java -cp target/classes Village.Main

# Mode automatique
java -Dvillage.auto=true -cp target/classes Village.Main
```

---

## 5. Consulter la Javadoc

Ouvrir [`docs/javadoc/index.html`](docs/javadoc/index.html) dans n'importe quel navigateur web.  
Pour la régénérer depuis les sources :
```bash
find src/main/java -name "*.java" > /tmp/jd_sources.txt
javadoc --release 27 -encoding UTF-8 -charset UTF-8 -docencoding UTF-8 -locale fr_FR \
  -author -version -Xdoclint:all,-missing -d docs/javadoc @/tmp/jd_sources.txt
```
