# Smart Study Planner

Smart Study Planner transforme les tâches de révision d’un étudiant en séances datées. L’étudiant indique ses échéances, ses créneaux et son plafond quotidien. L’application construit le planning et signale le temps manquant lorsqu’une tâche ne tient pas avant sa date limite.

[Rapport du projet (PDF, 15 pages)](rapport/Rapport_POO.pdf) · [Code du planificateur](src/planification/StudyPlanner.java) · [Tests](src/tests/Tests.java)

## Démarrage rapide

Depuis la racine du dépôt, avec un JDK 17 ou plus récent (testé avec le JDK 21). Le projet utilise uniquement la bibliothèque standard de Java.

**Windows PowerShell**

```powershell
$sources = (Get-ChildItem src -Recurse -Filter *.java).FullName
javac -encoding UTF-8 -d bin $sources
java -cp bin application.Main
```

**Linux ou macOS**

```sh
javac -encoding UTF-8 -d bin src/*/*.java
java -cp bin application.Main
```

## Essayer le scénario du rapport

1. Au lancement, saisir successivement `5`, `6` et `2027` comme date de travail.
2. Choisir **8** pour charger les trois matières, leurs examens, les tâches de préparation et les disponibilités.
3. Ouvrir **5 – Planning de révision**, puis choisir **1** pour générer le planning. Consulter ensuite la semaine à partir du 5 juin.

Avec deux heures disponibles chaque jour, les seize heures de préparation se répartissent ainsi :

| Matière | Score | Séances |
| --- | ---: | --- |
| Programmation Java | 63 | Du 5 au 7 juin, de 18 h à 20 h |
| Algorithmique | 60 | Du 8 au 10 juin, de 18 h à 20 h |
| Bases de données | 51 | Les 11 et 12 juin, de 18 h à 20 h |

## Comment les séances sont attribuées

Le planificateur classe les tâches non terminées par score décroissant. Le score additionne la priorité (× 10), la difficulté (× 5), le coefficient (× 4) et un bonus d’urgence égal à la partie entière de `30 / (jours restants + 1)`. L’échéance utilisée est celle de la tâche.

Chaque tâche occupe les premiers créneaux libres jusqu’à sa date limite incluse. Une tâche peut être répartie sur plusieurs jours. Par exemple, pour dix heures de travail à réaliser en trois jours de deux heures, l’application réserve six heures et signale les quatre heures manquantes. Les données restent en mémoire pendant la session.

## Fonctionnalités et organisation

| Package | Rôle |
| --- | --- |
| [modele](src/modele) | Matières, examens, tâches, disponibilités et séances |
| [gestion](src/gestion) | Ajout, modification, recherche, suppression et filtres |
| [planification](src/planification) | Calcul des priorités, génération du planning et suivi de la progression |
| [application](src/application) | Menus de la console et tableau de bord |
| [outils](src/outils) | Dates, heures, saisies et comparaison de texte |
| [tests](src/tests) | Scénarios de vérification exécutables |

## Vérifier le projet

Après compilation, exécuter :

```sh
java -cp bin tests.Tests
```

Résultat attendu : **86 vérifications réussies**. Les scénarios couvrent notamment les dates invalides, les filtres, les chevauchements, le plafond quotidien et les tâches impossibles à terminer à temps.

## Auteurs

**Youssef BESBES et Yassine AOUADI** · 2LNBC6 · ISG Tunis  
Mini-projet de programmation orientée objet, année universitaire 2026–2027.
