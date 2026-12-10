# Manuel d'Utilisation — Village du Père Noël

Bienvenue dans la simulation interactive du **Village du Père Noël** !  
Ce manuel explique comment installer, lancer et jouer au simulateur, puis détaille **5 scénarios pas à pas**.

---

## 1. Prérequis et installation

- **Java Development Kit (JDK) 27** (ou supérieur, compatible `--release 27`)
- **Apache Maven 3.9+** (recommandé pour `mvn test`, ou un IDE Java 27)
- **Git**

### Clonage du dépôt
```bash
git clone https://github.com/RUIZ-Enrique-25002136/Village-de-Noel.git
cd Village-de-Noel
```

### Import dans Eclipse (format Eclipse fourni)
1. Ouvrir **Eclipse IDE** (`File > Import...`).
2. Choisir **Existing Projects into Workspace** (ou **Maven > Existing Maven Projects**).
3. Sélectionner le dossier racine `Village-de-Noel` (les fichiers `.project`, `.classpath` et `.settings/` sont déjà configurés pour Java 27 et UTF-8).
4. Cliquer sur **Finish**.

---

## 2. Lancement de l'application

### A. Mode interactif (vous jouez le Père Noël)
Dans Eclipse ou IntelliJ : exécuter la classe `Village.Main` (`Run As > Java Application`).  
En ligne de commande :
```bash
mkdir -p target/classes
find src/main/java -name "*.java" > sources.txt
javac --release 27 -encoding UTF-8 -d target/classes @sources.txt
java -cp target/classes Village.Main
```

### B. Mode automatique (démonstration par le Père Noël IA)
```bash
java -Dvillage.auto=true -cp target/classes Village.Main
```

### C. Exécution de la suite de tests JUnit 6
```bash
mvn test
```

---

## 3. Comprendre l'interface console

À chaque tour, la vue console (`ConsoleView`) affiche un tableau de bord complet :

- **En-tête** : numéro du tour (`TOUR X`), heure de la Tour de l'Horloge (`18:00:00`, +15 min par tour), quota d'actions du Père Noël (`3/3`), et état courant (`En cours`, `Victoire`, `Défaite`).
- **Jauge de magie** : barre visuelle `[████████████░░░░░░░░] (535 / 780, défaite <= 220)`.
- **Bâtiments** : état de propreté (`🟢` Propre, `🟡` Moyen, `🔴` Sale — activité bloquée), taux d'occupation `[occ/cap]` et stock alimentaire de la réserve.
- **Colonie de lycanthropes** : nombre de meutes, solitaires, loups actifs, couple α de chaque meute et indicateur `[🌕 SAISON DES AMOURS !]`.
- **Journal du tour** : événements humoristiques, farces, naissances de louveteaux et alertes.

### Tableau des commandes du menu

| Choix | Action | Coût | Effet principal |
| :---: | :--- | :---: | :--- |
| `1` | Inspecter un bâtiment | **Gratuit** | Affiche les détails complets d'un bâtiment |
| `2` | Inspecter la colonie de lycanthropes | **Gratuit** | Affiche toutes les meutes et caractéristiques des loups |
| `3` | Voir l'état des habitants | **Gratuit** | Liste magie, faim, fatigue et bâtiment de chaque habitant |
| `4` | Nettoyer un bâtiment | **1 action** | Remet un bâtiment à `GOOD` (évacue et réadmet les occupants) |
| `5` | Approvisionner la réserve | **1 action** | Ajoute `10` unités de l'aliment choisi dans la réserve |
| `6` | Booster la magie d'un habitant | **1 action** | Ajoute `+25` de magie à l'habitant choisi |
| `7` | Transférer un habitant | **1 action** | Déplace un habitant vers un autre bâtiment compatible |
| `8` | Apaiser la meute de lycanthropes | **1 action** | Donne des sablés aux loups (+magie, -20 faim, retour en enclos) |
| `9` | Raconter une blague de Noël | **Gratuit (1x/tour)** | Fait rire un habitant au hasard (`+5` magie) |
| `10` | Passer au tour suivant | **Fin du tour** | Exécute `simulateTick()` (+15 min, activités, loups, événements) |
| `11` | Laisser le Père Noël IA terminer | **Auto** | L'IA joue les tours restants jusqu'à victoire ou défaite |
| `0` | Quitter | — | Ferme proprement la simulation |

---

## 4. Scénarios d'utilisation pas à pas

### Scénario 1 : Découvrir le village et inspecter les habitants (actions gratuites)
**Objectif** : observer l'état initial du village sans dépenser d'actions.

1. Lancez `java -cp target/classes Village.Main`. Le village démarre à `18:00:00` avec `535 / 780` de magie et `3/3` actions.
2. Tapez `1` puis `Entrée`, choisissez `0` (*Atelier des Lutins Surmenés*) : vous voyez sa capacité (`3/6`) et sa propreté (`Good`).
3. Tapez `2` puis `Entrée` : la colonie affiche `Meute du Sapin Noir` (Couple α `Fenrir-du-Traîneau & Luna-Guirlande`) et les 2 solitaires (`Griffe-Givrée` et `Étoile-de-Lune`).
4. Tapez `3` puis `Entrée` : vous consultez la magie (`35` ou `25`), la faim et la fatigue de chacun.
5. Vérifiez que votre compteur indique toujours **`3/3 actions restantes`**.

---

### Scénario 2 : Routine d'entretien, blague de Noël et passage de tour
**Objectif** : maintenir les ateliers productifs tout en gardant le moral au beau fixe.

1. Tapez `9` pour raconter une blague gratuite : un habitant rit et gagne `+5` magie.
2. Tapez `10` deux fois pour avancer aux tours `1` et `2` : les bâtiments actifs passent de `🟢` à `🟡`, puis à `🔴` (*Sale*). Au tour suivant, l'atelier affiche `🚨 Atelier des Lutins Surmenés est trop sale !`.
3. Tapez `4`, puis sélectionnez l'index de l'atelier sale : le Père Noël évacue brièvement les lutins, passe le balai et les réinstalle automatiquement (`🟢`).
4. Tapez `5`, puis choisissez `3` (`OATMEAL`) pour livrer `10x OATMEAL` dans le *Garde-Manger Secret du Père Noël*.
5. Tapez `10` pour lancer le tour suivant : l'atelier propre recommence à produire `+30` magie !

---

### Scénario 3 : Gérer la colonie de lycanthropes et la saison des amours
**Objectif** : éviter que les loups affamés n'effraient ou ne dévorent les humanoïdes.

1. Dès le **Tour 1**, observez dans le journal : `🐺💕 Nouvelle meute fondée : Pack-1 !` (issue des deux solitaires adultes) et la mise à jour de l'enclos *Clairière des Solitaires*.
2. Au **Tour 4** (et tous les 4 tours), la **Saison des Amours** (`🌕💘`) se déclenche : les couples α donnent naissance à des louveteaux (`Young-1`, `Young-2`...) automatiquement ajoutés au village et à leur enclos.
3. Si un loup rôde dehors (`🐺😱` ou `🐺⚠️`), tapez `8` pour distribuer des sablés : tous les loups errants réintègrent leur enclos et la meute reste calme pour le tour.
4. Tapez `2` pour vérifier la nouvelle hiérarchie (rangs `α`, `β`, `γ`, `δ`, `ω`) après les défis de domination.

---

### Scénario 4 : Mener le village à la victoire (lancement de la tournée)
**Objectif** : atteindre `780` points de magie pour faire décoller le traîneau.

1. À chaque tour, racontez votre blague gratuite (`9`).
2. Nettoyez prioritairement les bâtiments producteurs de magie devenus `🔴` (`4`) : *Atelier des Lutins Surmenés*, *Poste des Lettres*, *École de Magie des Flocons*, *Boutique*, *Patinoire*.
3. Utilisez vos actions restantes pour booster les habitants ayant la magie la plus faible (`6`, `+25` magie) ou apaiser les loups affamés (`8`).
4. Si un lutin est très fatigué, transférez-le (`7`) vers le *Chalet Sieste & Ronflements*.
5. Dès que la jauge atteint `780 / 780`, la simulation passe à **`Victoire — La tournée du Père Noël décolle !`** et affiche la bannière de victoire. *(Astuce : vous pouvez aussi taper `11` à tout moment pour laisser le Père Noël IA finir la partie.)*

---

### Scénario 5 : Observer l'effet d'un village négligé (défaite) et utiliser le mode automatique
**Objectif** : constater l'équilibrage entre inaction et gestion active.

1. Relancez le programme (`java -cp target/classes Village.Main`).
2. Tapez `10` à chaque tour sans jamais nettoyer, nourrir ni booster personne.
3. Après quelques tours, les ateliers passent en `🔴`, la faim/fatigue augmente, les loups s'agitent et la magie chute sous `220` : la bannière **`💔❄️ DÉFAITE ! LA MAGIE DE NOËL S'EST ÉTEINTE...`** s'affiche.
4. Comparez ensuite avec le mode automatique :
   ```bash
   java -Dvillage.auto=true -cp target/classes Village.Main
   ```
   Le Père Noël IA gère les priorités et remporte la partie automatiquement.

---

## 5. Conseils et dépannage

- **Affichage des emojis dans le terminal** : utilisez un terminal compatible UTF-8 (`LANG=fr_FR.UTF-8`).
- **Erreur de version Java** : vérifiez avec `java -version` que vous utilisez bien **Java 27** (requis par `pom.xml` et `.classpath`).
- **Le bonhomme de neige a fondu !** : `Olaf-du-Dimanche` commence à l'extérieur ; ne le transférez pas durablement dans un bâtiment chauffé (`melt()` lui fait perdre 10 % par tour en intérieur).
