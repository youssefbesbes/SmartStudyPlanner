# Smart Study Planner

Projet de Programmation Orientée Objet (Java SE) — 2e année Licence Business Computing, ISG Tunis, 2026-2027.

Réalisé par **Youssef BESBES** et **Yassine AOUADI** (classe 2LNBC6).

Application console qui gère les matières, les examens et les tâches d'un étudiant,
puis génère un planning de révision qui respecte ses disponibilités.

## Prérequis

Un JDK (Java 17 ou plus récent, par exemple Microsoft OpenJDK 21). Vérifier avec :

```bash
javac -version
```

## Compilation

Se placer dans le dossier `SmartStudyPlanner`, puis :

**Windows (cmd ou PowerShell)** : `javac` sous Windows ne comprend pas `src/*/*.java`,
on liste donc les packages un par un :

```bash
javac -d bin src/outils/*.java src/modele/*.java src/gestion/*.java src/planification/*.java src/application/*.java src/tests/*.java
```

**Linux / macOS** :

```bash
javac -d bin src/*/*.java
```

## Exécution

Programme principal (menus) :

```bash
java -cp bin application.Main
```

Programme de tests (affiche OK ou ÉCHEC pour chaque scénario) :

```bash
java -cp bin tests.Tests
```

Démonstration automatique des menus avec une saisie simulée (fichier `entrees_demo.txt`) :

```bash
java -cp bin application.Main < entrees_demo.txt
```

Dans PowerShell, la redirection `<` n'existe pas ; utiliser :

```bash
cmd /c "java -cp bin application.Main < entrees_demo.txt"
```

## Conseil pour la démonstration

Au lancement, taper `5`, `6`, `2027` comme date du jour, puis choisir `8` (charger l'exemple de l'énoncé)
et `5` puis `1` (générer le planning). On retrouve le scénario de l'énoncé :
Java le 10/06, Bases de données le 13/06, Algorithmique le 15/06, 2 heures de révision par jour.

## Si les accents s'affichent mal dans la console Windows

```bash
chcp 65001
```

## Organisation du code

```
src/
├── outils/          DateSimple, Heure, Clavier (saisie validée), Texte (comparaison de chaînes)
├── modele/          Subject, Exam, Task, StudySession, Availability
├── gestion/         GestionMatieres, GestionExamens, GestionTaches
├── planification/   StudyPlanner (score + algorithme), ProgressTracker
├── application/     Main (menus), TableauDeBord
└── tests/           Tests (scénarios de test)
```
