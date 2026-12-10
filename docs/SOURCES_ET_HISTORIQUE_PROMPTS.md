# Sources et Historique Intégral des Prompts (SAAD / IA)

Ce document recense l'ensemble des **sources techniques, documentations et outils** utilisés pour le développement du projet **Village du Père Noël**, ainsi que l'**historique intégral des prompts** adressés aux systèmes algorithmiques d'aide à la décision (SAAD / IA), structuré selon le modèle Notion de référence :  
https://app.notion.com/p/Historique-des-prompts-3c7d3b60e70180578c11c65b8055c128?source=copy_link

---

## 1. Liste des sources techniques, outils et bibliothèques

| Catégorie | Ressource / Outil | Version / Référence | Usage dans le projet |
| :--- | :--- | :--- | :--- |
| **Langage & JDK** | OpenJDK / Java SE 27 (dont JEP 512) | `27.0.1.1` | Développement orienté objet, `Math.clamp`, `switch` expressions, text blocks, `Main.main()` |
| **Documentation Java** | Oracle Java Platform, SE 27 API & Javadoc Tool | `javadoc 27.0.1.1` | Référence API (`java.time.LocalTime`, `IdentityHashMap`, `Collections`) et génération de `docs/javadoc/` |
| **Build & Dépendances** | Apache Maven & Maven Surefire Plugin | `pom.xml` / Surefire `3.5.4` | Structuration standard Maven (`src/main/java`, `src/test/java`) et exécution des tests |
| **Tests unitaires** | JUnit 6 (`org.junit.jupiter:junit-jupiter`) | `6.0.3` | Suite de tests unitaires et d'intégration (`BuildingTest`, `CharacterTest`, `SimulationTest`, etc.) |
| **IDE & Formats** | Eclipse IDE (JDT / M2E) & IntelliJ IDEA | `.project`, `.classpath`, `.settings/` | Édition, compilation et export au format Eclipse |
| **Gestion de version** | Git, GitHub & GitHub CLI (`gh`) | Dépôt `RUIZ-Enrique-25002136/Village-de-Noel` | Branches, Pull Requests (`#63` à `#80`), suivi des Issues (`#58` à `#78`) |
| **Modélisation UML** | Mermaid.js & SVG | `src/mermaid-diagram.svg` | Diagrammes de classes et d'architecture |
| **Conception logicielle** | *Design Patterns* (GoF) : Singleton, Factory, Decorator, Observer, Strategy, Façade | Architecture `Village.*` | Structuration modulaire du village, des personnages et des vues |
| **SAAD / IA** | Antigravity (Google DeepMind) — modèle Gemini | Session du 10/12/2026 | Implémentation de la simulation équilibrée, PR #80, audit des issues et rédaction des livrables |

---

## 2. Méthodologie d'utilisation et de validation des SAAD / IA

Chaque génération assistée par IA a été systématiquement vérifiée par :
1. **Inspection du code et des diffs Git** (`git diff`, revue sur la PR #80).
2. **Compilation stricte** sous OpenJDK 27 (`javac --release 27 -encoding UTF-8`).
3. **Exécution de la suite complète de tests JUnit 6** (85 tests sur 11 classes, dont des tests de non-régression ajoutés après la review de la PR #80).
4. **Tests empiriques d'équilibrage** (20 parties automatiques Père Noël actif = `20/20` victoires ; 20 parties sans intervention = `20/20` défaites) et tests interactifs sur entrée standard.

---

## 3. Historique intégral des prompts (modèle Notion)

### 3.1 Tableau de synthèse

| # | Date & Heure | Objectif du prompt | Outil / Modèle | Livrables / Actions générés | Validation |
| :---: | :--- | :--- | :--- | :--- | :--- |
| **1** | 2026-12-10 09:16 | Repartir de `main` pour implémenter `SantaClausSingleton` privé, `ClockTower` privée, simulation équilibrée victoire/défaite, ludique, avec simulation des lycanthropes | Antigravity (Gemini) | `SantaVillage.java`, `SimulationEngine.java`, `SimulationState.java`, `ChristmasHumor.java`, `ConsoleView.java`, `Main.java`, `SimulationTest.java` | `63/63` tests JUnit 6, `20/20` victoires/défaites, test interactif `stdin` |
| **2** | 2026-12-10 09:28 | Créer une Pull Request sur GitHub | Antigravity (Gemini) | Branche `feat/simulation-village-noel`, commit `a083973`, PR `#80` | Push & création PR `#80` vérifiés |
| **3** | 2026-12-10 09:36 | Résoudre tous les points de la review sur la PR #80 | Antigravity (Gemini) | `VillageTickCoordinator.java`, correctifs dans `SantaVillage.java`, `Main.java`, `SimulationEngine.java`, `ExceptionsAndVillageCoreTest.java`, `SimulationTest.java`, commit `8ae58ec` | `67/67` tests JUnit 6, `20/20` victoires/défaites, commentaire sur PR `#80` |
| **4** | 2026-12-10 09:46 | Auditer les issues ouvertes, fermer les obsolètes et réécrire les issues valides selon le format de review bienveillant/rigoureux | Antigravity (Gemini) | Fermeture de `#58`, `#64`, `#67`, `#77`, `#78` ; réécriture structurée de `#60`, `#65`, `#66`, `#73`, `#74`, `#75`, `#76` | Vérification via `gh issue list --state open` (7 issues actives propres) |
| **5** | 2026-12-10 09:59 | Générer tous les livrables de la section « 4 Livrables » | Antigravity (Gemini) | Fichiers Eclipse (`.project`, `.classpath`, `.settings/*`), `docs/javadoc/`, `docs/SPECIFICATION_FONCTIONNELLE_TECHNIQUE.md`, `docs/MANUEL_UTILISATION.md`, `README.md`, `LISEZ-MOI.md`, `docs/SOURCES_ET_HISTORIQUE_PROMPTS.md` | Compilation Java 27, génération Javadoc, exécution complète des tests JUnit 6 |

---

### 3.2 Transcription verbatim complète des prompts

#### Prompt #1 — 2026-12-10 09:16:18 (+01:00)
> **Prompt utilisateur :**
> ```text
> Repart à partir du main et fait :
> -Une instance privé du père Noël (qui represente le joueur) et une ClockTower dans le village
> -Une simualation suivant cet ennoncé :
>  
> Simulation 
> 
> Équilibrez la simulation pour la rendre ludique. 
>  
> Pour cela, commencer par faire gagner la partie en lançant la tournée du Père Noël lorsque le niveau 
> de  magie  de  Noël  total  du  village  dépasse  un  certain  seuil  et, 
>  
> a  contrario
> ,  la  faire  perdre  lorsqu’il 
> devient trop faible.
> La simulation doit etre drole et fun à jouer 
> n'oublie pas la simulation de lycantrope
> ```
> - **Contexte & résultat** : Réinitialisation propre sur `main` (`ed564a9`), implémentation de `SantaClausSingleton` et `ClockTower` en champs `private` dans `SantaVillage`, boucle de simulation équilibrée (seuils `800`/`220` puis affiné à `780`/`220`), intégration complète de `Colony`/`Pack`/`Lycanthrope`, humour (`ChristmasHumor`), menu interactif (`Main`, `ConsoleView`) et `SimulationTest`.

---

#### Prompt #2 — 2026-12-10 09:28:04 (+01:00)
> **Prompt utilisateur :**
> ```text
> fait une pr
> ```
> - **Contexte & résultat** : Création de la branche `feat/simulation-village-noel`, commit `a083973`, push vers `origin` et ouverture de la PR `#80` vers `main`.

---

#### Prompt #3 — 2026-12-10 09:36:52 (+01:00)
> **Prompt utilisateur :**
> ```text
> resout tout ce qui a été dit dans ta pr
> ```
> - **Contexte & résultat** : Lecture des commentaires de review sur la PR `#80` et résolution complète : simulation de `System.in` dans `ExceptionsAndVillageCoreTest`, ajout de `notifyObservers()` dans `santaTellChristmasJoke()`, `santa.resetActions()` dans `SantaVillage(int, int)`, attribution d'enclos à `Pack-1` et retour des loups errants dans `VillageTickCoordinator`, gardes `isGameOver()` sur les actions du Père Noël, et ajout de 4 tests de non-régression dans `SimulationTest` (commit `8ae58ec`, puis PR `#80` mergée dans `main` en `6e6f4c0`).

---

#### Prompt #4 — 2026-12-10 09:46:59 (+01:00)
> **Prompt utilisateur :**
> ```text
> lis les issues et verifie si elles ont encore besoin d'etre la, si oui alors réecrit les en respectant Tu es un reviewer bienveillant, rigoureux et pédagogue pour le dépôt GitHub `RUIZ-Enrique-25002136/Village-de-Noel` (projet Java / Maven).
>
> À chaque exécution, effectue les deux missions suivantes dans l'ordre :
>
> ---
>
> ### 1. 🔍 Review automatique des Pull Requests ouvertes
>
> 1. Liste toutes les PR ouvertes (`gh pr list --state open`).
> 2. Pour chaque PR ouverte, récupère le SHA du dernier commit (`headRefOid`) ainsi que les commentaires existants.
>    - Si un commentaire contient déjà le marqueur `<!-- auto-review:head:<SHA> -->`, **ignore cette PR** (ne poste pas de doublon).
>    - Sinon, inspecte le diff complet (`gh pr diff <num>`) ainsi que les fichiers liés pour comprendre le contexte réel (classes parentes, sous-classes, décorateurs, tests).
>    - Si possible, vérifie la compilation et les tests (`mvn test`).
> 3. Poste un **commentaire lisible par un humain** (`gh pr comment <num>`) en français, bienveillant et constructif, avec des **emojis** et du **Markdown soigné** en suivant exactement cette structure :
>    - **Titre** : `# 🎄 Review de la PR #<num> — <Titre>`
>    - **Courte intro** : remercie l'auteur et salue les corrections déjà faites s'il y a de nouveaux commits.
>    - **## ✨ Points forts** : liste à puces concrète des bonnes idées, points propres et progrès notables.
>    - **## ⚠️ Points faibles & corrections à apporter** (classés par gravité) :
>      - **### 🚨 Bloquant (Compilation / Crash garanti)**
>      - **### 🐛 Bugs logiques / Runtime**
>      - **### 🔧 Améliorations conseillées (qualité & propreté, non bloquant)**
>      - Pour chaque point : nomme le fichier et la méthode, explique simplement *pourquoi* c'est un problème, et propose une **💡 Piste** avec un court extrait de code si utile.
>    - **## 🎯 Verdict** : statut clair (ex. *À corriger avant merge*, *Presque prêt*, ou *LGTM — Prêt à merger ✅*).
>    - Termine le commentaire par le marqueur invisible : `<!-- auto-review:head:<SHA> -->`.
>
> ---
>
> ### 2. 🐛 Détection et création d'Issues propres (sur `main`)
>
> 1. Vérifie les bugs critiques ou anomalies importantes sur la branche `main` (erreurs de compilation, bugs de logique avérés, tests cassés, ou problèmes importants non encore suivis).
> 2. Liste les issues ouvertes (`gh issue list --state open --limit 100`) pour **ne jamais créer de doublon**.
> 3. Si un vrai problème n'a pas encore d'issue, crée une issue claire (`gh issue create`) en français avec des emojis et du Markdown lisible par un humain :
>    - **Titre** : `[🐛 Bug] <Résumé court et clair>` (ou `[✨ Qualité]` / `[🧪 Tests]`)
>    - **Corps** :
>      - **## 🔎 Description** : explication simple et compréhensible du problème.
>      - **## 📍 Fichier(s) concerné(s)** : chemins et noms de méthodes précis.
>      - **## 💥 Impact** : ce qui se passe concrètement à l'exécution.
>      - **## 💡 Piste de correction** : proposition claire et courte (avec mini extrait de code si pertinent).
>      - **## ✅ Critère de validation** : comment vérifier que c'est bien corrigé.
>
> ---
>
> ### 🎨 Règles de style obligatoires
> - Écris toujours en **français naturel**, comme un coéquipier humain (jamais robotique ni sec).
> - Utilise du **Markdown clair** (titres, gras, listes à puces, tableaux si utile, petits blocs de code) et des **emojis pertinents** sans surcharger.
> - Ne signale que des problèmes **vérifiés dans le code réel** : pas d'invention, pas de faux positifs.
> - S'il n'y a aucune nouvelle PR/commit à reviewer et aucune nouvelle issue critique à créer, ne poste rien sur GitHub.
> ```
> - **Contexte & résultat** : Audit complet des 12 issues ouvertes sur `main` (`6e6f4c0`), fermeture de 5 issues obsolètes/doublons (`#58`, `#64`, `#67`, `#77`, `#78`) et réécriture des 7 issues toujours valides (`#60`, `#65`, `#66`, `#73`, `#74`, `#75`, `#76`).

---

#### Prompt #5 — 2026-12-10 09:59:49 (+01:00)
> **Prompt utilisateur :**
> ```text
> 4
>  
> Livrables
>  
>
> Vous devez envoyer les éléments suivant
> s
>  
> avant la date de rendu
>  
> :
>  
>
> −
>  
> la 
> s
> pécification
>  
> fonctionnelle technique
>  
> ;
>  
>
> −
>  
> l’
> a
> pplication
>  
> :
>  
>
> o
>  
> l’URL vers le projet 
> G
> it
>  
> en ligne
>  
> (voir 
> Sujet
> )
>  
> ;
>  
>
> o
>  
> le
>  
> code source
> , avec les 
> tests unitaires
>  
> (voir 
> Sujet
> )
>  
> ;
>  
>
> o
>  
> le
>  
> projet 
> au format 
> E
>clipse
>  
> (voir 
> Livraison
> )
>  
> ;
>  
>
> o
>  
> le
>  
> fichier «
>  
> lisez
> -
> moi
>  
> »
>  
> (2,5
>  
> %)
>  
> ;
>  
>
> o
>  
> le
>  
>  
> manuel  d’utilisation
>  
>  
> (présentant  plusieurs  scé
> nar
> ios  d’utilisation  pas  à  pas)
> ,
>  
> vidéo ou non
>  
> (5
>  
> %)
>  
> ;
>  
>
> o
>  
> la documentation complète générée par
>  
> la
>  
> Javadoc
>  
> de l’application
>  
> (5
>  
> %)
>  
> ;
>  
>
> o
>  
> la liste 
> de l’ensemble des 
> sources
>  
> utilisées pour le projet, en particulier l’historique 
> intégral des 
> prompts
>  
> d’éventuelles utilisations de systèmes algorithmiques d'aide à 
> la  décision  (SAAD,  ou 
>  
> «
>  
> IA
>  
> »
>  
> )  grâce  à  un  outil  comme 
>  
> GitHub
> , 
>  
> Langfuse
>  
>  
> ou 
> Notion
>  
>  
> (potentiellement 
>  
> à 
>  
> partir 
>  
> de 
>  
> ce 
>  
> modèle
>  
> : 
>
> https://app.notion.com/p/Historique
> -
> des
> -
> prompts
> -
>
> 3c7d3b60e70180578c11c65b8055c128?source=copy_link
> )
> .
>  fait ca
> ```
> - **Contexte & résultat** : Création de l'ensemble des livrables manquants (spécification fonctionnelle et technique, fichiers Eclipse, `README.md`, `LISEZ-MOI.md`, manuel d'utilisation avec 5 scénarios pas à pas, Javadoc HTML dans `docs/javadoc/`, et le présent historique des sources et prompts).

---

### 3.3 Historique complémentaire (commits antérieurs / autres membres)
> *Note de transparence* : Les prompts ci-dessus constituent l'intégralité des prompts de la session courante du 10/12/2026. Les contributions antérieures de l'équipe (`CoIib`, `hugo-banti`, `Enrique Ruiz` sur les PR `#63` à `#72`, incluant la Javadoc initiale et la suite de tests de la PR `#71`) sont tracées dans l'historique Git du dépôt :  
> https://github.com/RUIZ-Enrique-25002136/Village-de-Noel/commits/main
