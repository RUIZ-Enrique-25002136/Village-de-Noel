## Structure du projet

Pour la structure du projet en général nous avons choisi de rester sur la base du tp pour les histoirees de personnages qui peuvent être en fait des créatures ou des humanoïdes etc pour le reste des choses.

Par la suite on va voir les patrons de conception qu'on a pu utiliser et pourquoi.


## Singleton

On a choisi d'implémenter en tant que singleton :
    le pere noel, la tour de l'horloge et la maison du pere noel car se sont des objet qui ne peuvent exister qu'en un seul exemplaire et qui doivent être thread safe, pour éviter un objet à deux états différents.

## enums

on a choisi de mettre les classe comme AgeCategory DominationRank et HowlType pour lycanthrope ou Food Gender pour les character en general car se sont des variable qui ne peuvent être égale qu'a des valeurs prédefinie et qui on un traitement different pour chaque etat de la valeur (éviter le switch à nombre pour la lisibilité du code, nombre d'état/objet fini.).

## factory

on a crée un character factory pour centraliser et simplifier la création de personnages par l'utilisateur au lieu de devoir traduire des strings en Enum.

## decorator
    On a pu utiliser le pattern design decorator pour le pranksterElf ou elf farceur en anglais. Ici l'idée et que vu que l'elf ne devient farceur uniquement si il effectue un prank, il ne l'est pas éternellement, doù l'utilité de ce design.

##  observer
    On l'a utilisé pour donner des notifications de changement d'état entre les classes, par exemple si un personnage meurt dans un batiment, le village se fera notifié et le tuera dans la lsite des personnages ou le supprimera par exemple.

Synthese:

Lors de ce projet, nous avons pu apprendre des nouveaux design pattern, des nouvelles possibiilités d'implémentation de méthodes et on a pu réfléchir à de 
nouvelles solutions à des problèmes déjà posé.
Ce qui en est du travail de groupe, nous avons bien réparti notre travail dès le début simplifiant le travail d'équipe.
On a eu des problèmes de concentration de temps, on a passé beaucoup de temps sur le code du tp, mais pas assez sur la simulation en elle-même, qui a été pour le coup aidé par IA pour aller plus vite(on parle de faire la base et d'après compléter du code réberbatif).

Au final, on pourra  dire que la gestion du temps a été un gros problème, même si au final nous avons pu apprende et s'améliorer tout du long de ce projet.