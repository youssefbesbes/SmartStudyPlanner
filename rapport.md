# Rapport — Projet Smart Study Planner

> **Brouillon à relire et à compléter.** Les passages entre [CROCHETS] sont à remplir.
> Réécrivez avec vos propres mots la justification de la formule du score (partie 4.2) :
> c'est une question classique en soutenance.

---

## 1. Page de garde

- **Université de Tunis — Institut Supérieur de Gestion de Tunis**
- Licence en Business Computing — 2e année — Module : Programmation Orientée Objet
- Année universitaire 2026-2027
- Enseignants : Mme Hadhemi Achour, M. Walid Bayounes, Mme Eya Ben Dhief
- **Étudiant** : Youssef BESBES — groupe 2LNBC6
- **Autres membres du groupe** : [À COMPLÉTER s'il y en a]
- Date de remise : [DATE]

---

## 2. Conception

### 2.1 Rôle de chaque package

| Package | Rôle |
|---|---|
| `outils` | Classes « boîte à outils » : `DateSimple` (dates), `Heure` (heures), `Clavier` (saisies validées au clavier), `Texte` (comparaison de chaînes écrite à la main avec `length()` et `charAt()`). |
| `modele` | Les objets du domaine : `Subject`, `Exam`, `Task`, `StudySession`, `Availability`. |
| `gestion` | Une classe par liste d'objets (`GestionMatieres`, `GestionExamens`, `GestionTaches`) : ajout, modification, suppression, recherche, filtres, tri. Même principe que `Bibliotheque` (TD2) ou `UneClasse`. |
| `planification` | `StudyPlanner` (score + algorithme de planification) et `ProgressTracker` (statistiques). |
| `application` | `Main` (menus clavier) et `TableauDeBord` (synthèse texte). |
| `tests` | `Tests` : un programme principal qui exécute les scénarios de test. |

### 2.2 Diagramme de classes (texte)

```
┌──────────────────────────┐        ┌──────────────────────────┐
│ DateSimple               │        │ Heure                    │
├──────────────────────────┤        ├──────────────────────────┤
│ - jour, mois, annee : int│        │ - heures, minutes : int  │
├──────────────────────────┤        ├──────────────────────────┤
│ + estValide() : boolean  │        │ + estValide() : boolean  │
│ + estBissextile(a) static│        │ + enMinutes() : int      │
│ + estAvant(d) / estEgale │        │ + ajouterMinutes(m):Heure│
│ + nombreDeJoursDepuis... │        │ + estAvant(h)/estEgale(h)│
│ + joursJusqua(d) : int   │        │ + enTexte() "hh:mm"      │
│ + lendemain() : DateSimple│       │ + saisir() / afficher()  │
│ + jourDeLaSemaine() : int│        └──────────────────────────┘
│ + saisir() / afficher()  │
└──────────────────────────┘

┌──────────────────────────┐   1   ┌──────────────────────────┐
│ Subject                  │◄──────┤ Exam                     │
├──────────────────────────┤       ├──────────────────────────┤
│ - static compteur : int  │       │ - static compteur : int  │
│ - id, coefficient : int  │       │ - id : int               │
│ - nom : String           │       │ - date : DateSimple      │
│ - difficulte : int       │       │ - heure : Heure          │
│ + FAIBLE/MOYENNE/ELEVEE  │       │ - matiere : Subject      │
├──────────────────────────┤       ├──────────────────────────┤
│ + estValide()            │       │ + joursRestants(auj)     │
│ + libelleDifficulte()    │       │ + estAVenir(auj)         │
│ + estEgal(s)             │       │ + estAvant(Exam e)       │
│ + saisir() / afficher()  │       │ + estValide(auj)         │
└──────────────────────────┘       └──────────────────────────┘
            ▲ 1
            │
┌───────────┴──────────────┐   1   ┌──────────────────────────┐
│ Task                     │◄──────┤ StudySession             │
├──────────────────────────┤       ├──────────────────────────┤
│ - static compteur : int  │       │ - tache : Task           │
│ - id, type, priorite,    │       │ - date : DateSimple      │
│   etat, dureeMinutes:int │       │ - heureDebut : Heure     │
│ - titre, description     │       │ - dureeMinutes : int     │
│ - matiere : Subject      │       ├──────────────────────────┤
│ - dateLimite : DateSimple│       │ + heureFin() : Heure     │
│ + A_FAIRE/EN_COURS/...   │       │ + chevauche(s) : boolean │
├──────────────────────────┤       └──────────────────────────┘
│ + estValide()            │
│ + estTerminee()          │       ┌──────────────────────────┐
│ + estEnRetard(auj)       │       │ Availability             │
│ + libelleEtat() ...      │       ├──────────────────────────┤
│ + saisir() / afficher()  │       │ - debut : Heure[7]       │
└──────────────────────────┘       │ - fin : Heure[7]         │
                                   │ - disponible : boolean[7]│
                                   │ - maxMinutesParJour : int│
                                   ├──────────────────────────┤
                                   │ + definirJour(i, h1, h2) │
                                   │ + minutesDisponibles(i)  │
                                   └──────────────────────────┘

GestionMatieres ──◆ ArrayList<Subject>     GestionExamens ──◆ ArrayList<Exam>
GestionTaches   ──◆ ArrayList<Task>

StudyPlanner : - aujourdhui : DateSimple, - disponibilites : Availability,
               - seances : ArrayList<StudySession>, - ordre, nonPlanifiees : ArrayList<Task>
               + calculerScore(t), trierParScore(liste), genererPlanning(gt),
               + verifierPlanning(), afficherPlanningJour(d), afficherPlanningSemaine(d)

ProgressTracker : nbTerminees(), nbRestantes(), nbEnRetard(), tauxRealisation()
```

**Relations** : uniquement de la **composition / agrégation**, comme dans le cours (un Cercle est composé d'un Point) :
- un `Exam` et une `Task` contiennent une référence vers leur `Subject` ;
- un `Exam` est composé d'une `DateSimple` et d'une `Heure` ;
- une `StudySession` contient une référence vers sa `Task` ;
- les classes de gestion contiennent une `ArrayList` d'objets.

Il n'y a **pas d'héritage** : l'énoncé dit « héritage si nécessaire », et aucune classe n'en avait besoin.

### 2.3 Principes appliqués

- **Encapsulation** : tous les attributs sont `private`, l'accès se fait par des accesseurs `get` / `set`.
- **Constructeurs** non paramétré, paramétré et par copie, avec `this(...)` pour éviter de répéter le code.
- **Surcharge** : par exemple `afficher()` et `afficher(DateSimple)` dans `Exam`, ou `libelleEtat()` et `libelleEtat(int)` dans `Task`.
- **Attributs et méthodes `static`** : compteur d'identifiants dans `Subject`, `Exam` et `Task` (comme le compteur `npi` de la classe `Point` du cours), méthodes de saisie de `Clavier`.
- **Méthodes `copier` / `estEgal`** comme `copier` et `comparer` de la classe `Point`.

---

## 3. Choix techniques et justification

| Choix | Justification |
|---|---|
| Application **console** avec menus (`do … while` + `switch`) | Les interfaces graphiques ne sont pas au programme ; même style que le menu Bibliothèque (TP2, exercice 4). |
| Classes **`DateSimple` et `Heure` écrites à la main** | Les classes de dates de Java ne sont pas au programme. Écrire nos propres classes (comme `Point` ou `Rationnel`) permet de maîtriser chaque calcul : validité, années bissextiles, jours restants, jour de la semaine. |
| Durées en **`int` (minutes)** | Simple à additionner et à comparer. |
| Date du jour **saisie au lancement** | Pas d'appel à l'horloge système ; cela permet aussi de rejouer le scénario de l'énoncé à n'importe quelle date. |
| **Constantes `public static final int`** au lieu d'un type énuméré | Les types énumérés ne sont pas au cours. Exemple : `Task.A_FAIRE = 1`, `Task.EN_COURS = 2`, `Task.TERMINEE = 3`, avec une méthode `libelleEtat()` pour l'affichage. |
| **`ArrayList<T>`** avec génériques | Taille dynamique (contrairement aux tableaux statiques) et plus de casting grâce aux génériques (chapitre 3 du cours). Méthodes utilisées : `add`, `get`, `set`, `remove`, `size`, `isEmpty`, `contains`, `clear`. |
| **Tableaux statiques** de 7 cases dans `Availability` | Une semaine a toujours 7 jours : la taille est fixe, un tableau suffit. |
| **Tris écrits à la main** (tri par sélection) | Les examens sont triés par date, les tâches par score décroissant. On cherche le minimum (ou le maximum) et on l'échange avec `set`. |
| **Validation par méthodes `boolean`** | `estValide()`, `ajouterMatiere(...)` qui renvoie `true` / `false` (comme `ajoutLivre` du TD2). Pendant la saisie, une boucle `do … while` redemande la valeur tant qu'elle est invalide. |
| Classe **`Clavier`** avec un seul `Scanner` statique | Créer plusieurs `Scanner` sur `System.in` fait perdre des lignes quand on redirige un fichier d'entrées. Les nombres sont lus comme des chaînes, puis vérifiés et convertis chiffre par chiffre avec `charAt` : une saisie comme « abc » est simplement redemandée. |
| Classe **`Texte`** pour comparer des chaînes | Le cours ne présente que `length()`, `charAt()` et `+` pour les `String`. La comparaison de deux noms (sans tenir compte des majuscules) est donc écrite à la main : on compare les longueurs, puis chaque caractère avec `charAt`. |
| `switch` au format du cours | Chaque `case` se termine par `break` ; les libellés (état, priorité…) sont rangés dans une variable puis renvoyés. Les noms des jours sont dans un tableau `String[]` initialisé. |

---

## 4. L'algorithme de planification

### 4.1 Les 6 étapes en pseudo-code

```
genererPlanning(taches) :
    vider la liste des séances et la liste des tâches non planifiées

    // Étape 1 : identifier les tâches à planifier
    ordre <- toutes les tâches dont l'état n'est pas TERMINEE

    // Étapes 2 et 3 : calculer le score et trier
    trier ordre par score décroissant (tri par sélection)

    // Étape 4 : affecter les tâches aux créneaux libres
    pour chaque tâche t de ordre :
        reste <- durée de t
        jour  <- aujourd'hui
        tant que reste > 0 et jour <= date limite de t :
            si l'étudiant est disponible ce jour-là :
                deja  <- minutes déjà planifiées ce jour-là
                libre <- min(fin - début de la plage, maximum par jour) - deja   // Étape 5
                si libre > 0 :
                    duree <- min(reste, libre)            // découpage possible de la tâche
                    debut <- début de la plage + deja     // séances placées à la suite
                    ajouter la séance (t, jour, debut, duree)
                    reste <- reste - duree
            jour <- lendemain(jour)

        // Étape 6 : signaler les tâches impossibles
        si reste > 0 : ajouter t aux tâches non planifiées
```

### 4.2 La formule du score

```
score = 10 × priorité + 5 × difficulté + 4 × coefficient + 30 / (joursRestants + 1)
```

Le calcul se fait en entiers (division entière). `joursRestants` est le nombre de jours entre aujourd'hui et la date limite de la tâche ; s'il est négatif (tâche en retard), on le remplace par 0.

| Terme | Valeurs possibles | Pourquoi |
|---|---|---|
| `10 × priorité` | 10, 20, 30 | C'est le choix de l'étudiant lui-même : on lui donne le poids le plus fort. |
| `5 × difficulté` | 5, 10, 15 | Une matière difficile demande plus de temps de travail. |
| `4 × coefficient` | 4 à 40 (coef 1 à 10) | Une matière à fort coefficient pèse plus dans la moyenne. |
| `30 / (j + 1)` | 30, 15, 10, 7, 6, 5… | Urgence : très fort quand l'échéance est proche, puis diminue vite. Le `+ 1` évite la division par zéro le jour même. |

[À RÉÉCRIRE AVEC VOS MOTS : pourquoi ces poids. Idée : la priorité ne varie que de 1 à 3, il faut donc un poids plus grand (10) pour qu'elle compte ; l'urgence peut dépasser tous les autres termes quand l'échéance est demain ou aujourd'hui, ce qui évite de rater une échéance proche.]

### 4.3 Calcul à la main sur l'exemple de l'énoncé

Hypothèses : date du jour = **05/06/2027**, une tâche « préparer l'examen » de priorité haute (3) par matière, à terminer la **veille** de l'examen, 2 heures par jour (plage 18:00–21:00, maximum 120 minutes).

| Tâche | Date limite | Jours restants | Calcul | Score |
|---|---|---|---|---|
| Java (coef 3, difficulté élevée = 3), 6 h | 09/06 | 4 | 10×3 + 5×3 + 4×3 + 30/5 = 30 + 15 + 12 + 6 | **63** |
| Algorithmique (coef 3, élevée = 3), 6 h | 14/06 | 9 | 30 + 15 + 12 + 30/10 = 30 + 15 + 12 + 3 | **60** |
| Bases de données (coef 2, moyenne = 2), 4 h | 12/06 | 7 | 30 + 10 + 8 + 30/8 = 30 + 10 + 8 + 3 | **51** |

Ordre de planification : Java, puis Algorithmique, puis Bases de données. Planning obtenu (vérifié par le programme de tests) :

| Jour | Séance |
|---|---|
| samedi 05/06 | 18:00–20:00 Java |
| dimanche 06/06 | 18:00–20:00 Java |
| lundi 07/06 | 18:00–20:00 Java |
| mardi 08/06 | 18:00–20:00 Algorithmique |
| mercredi 09/06 | 18:00–20:00 Algorithmique |
| jeudi 10/06 | 18:00–20:00 Algorithmique |
| vendredi 11/06 | 18:00–20:00 Bases de données |
| samedi 12/06 | 18:00–20:00 Bases de données |

Chaque jour reçoit exactement 2 h, et chaque matière est entièrement révisée avant son examen.

### 4.4 Gestion des conflits et des tâches impossibles

- **Pas de dépassement** : le temps libre d'un jour vaut `min(plage horaire, maximum quotidien) − minutes déjà planifiées`. On ne place jamais plus que ce temps libre.
- **Pas de chevauchement** : dans une même journée, chaque nouvelle séance commence à `début de la plage + minutes déjà planifiées`, donc juste après la précédente. La méthode `verifierPlanning()` le contrôle aussi : elle teste `chevauche(...)` pour toutes les paires de séances.
- **Respect des échéances** : la boucle s'arrête à la date limite de la tâche, aucune séance n'est donc placée après.
- **Tâches impossibles** : si une partie de la tâche n'a pas pu être placée avant son échéance, elle est signalée avec le temps planifié et le temps manquant. Exemple : un projet de 10 h à rendre dans 3 jours, avec 2 h par jour, affiche « planifié 6h00 sur 10h00, manquant 4h00 ».

---

## 5. Fonctionnalités réalisées

### 5.1 Gestion des matières
- [x] Ajouter (nom, coefficient, difficulté) ; un nom en double ou un coefficient invalide est refusé.
- [x] Modifier, supprimer (refusé si un examen ou une tâche utilise la matière).
- [x] Afficher la liste, rechercher par nom.
- [x] Identifiant unique par compteur `static`.

### 5.2 Gestion des examens
- [x] Ajouter (date, heure, matière) ; plusieurs examens par matière sont possibles.
- [x] Modifier, supprimer.
- [x] Afficher les examens à venir.
- [x] Trier par date (tri par sélection écrit à la main).
- [x] Nombre de jours restants avant chaque examen.
- [x] Validité des dates : jour impossible (31/04, 30/02), années bissextiles, examen dans le passé, heure invalide.

### 5.3 Gestion des tâches
- [x] 5 types de tâches, identifiant, titre, description, matière, date limite, durée, priorité, état.
- [x] Ajouter, modifier, changer l'état, supprimer, rechercher (par identifiant ou par titre), afficher.
- [x] Filtrer par matière, par priorité, par état, et par date limite (« au plus tard le … »).

### 5.4 Planification
- [x] Disponibilités : plage horaire de chaque jour de la semaine et maximum d'heures par jour.
- [x] Algorithme en 6 étapes, score de priorité, découpage des tâches longues en plusieurs séances.
- [x] Signalement des tâches impossibles (temps planifié et temps manquant).
- [x] Affichage du planning par jour, par semaine, ou complet.

### 5.5 Extensions
- [x] `ProgressTracker` : tâches terminées, restantes, en retard, taux de réalisation en %.
- [x] Tableau de bord : matières, 3 prochains examens, tâches prioritaires, planning du jour.
- [x] Chargement de l'exemple de l'énoncé depuis le menu (option 8), pour la démonstration.

---

## 6. Tests

Le programme `tests.Tests` exécute **86 vérifications** et affiche OK ou ÉCHEC pour chacune. Résultat obtenu : **86 OK, 0 ÉCHEC**.

| Scénario | Résultat attendu | Résultat obtenu |
|---|---|---|
| 29/02/2028 | valide (2028 bissextile) | OK |
| 29/02/2027 | invalide | OK |
| 31/04/2027, 30/02/2028, 13/13/2027 | invalides | OK |
| 29/02/1900 / 29/02/2000 | invalide / valide (règle des siècles) | OK |
| Jours du 05/06/2027 au 10/06/2027 | 5 | OK |
| Jours du 28/05 au 03/06/2027 (changement de mois) | 6 | OK |
| Jours du 28/12/2026 au 05/01/2027 (changement d'année) | 8 | OK |
| Lendemain du 31/12/2026, du 28/02/2027, du 28/02/2028 | 01/01/2027, 01/03/2027, 29/02/2028 | OK |
| Jour de la semaine du 18/11/2026 / 05/06/2027 | mercredi / samedi | OK |
| Heures : 24:00 et 10:60 invalides, 18:00 + 90 min | invalides, 19:30 | OK |
| Ajout d'une matière au nom en double | refusé | OK |
| Ajout d'une matière au coefficient négatif | refusé | OK |
| Ajout d'un examen dans le passé / le 31/04 / à 25:00 | refusé | OK |
| Tri de 4 examens ajoutés dans le désordre | Java 08:00, Java 09:00, BD, Algo | OK |
| Ajout d'une tâche à durée négative / date passée | refusé | OK |
| Filtre par matière (BD) | 2 tâches attendues | OK |
| Filtre par priorité (haute) | 2 tâches attendues | OK |
| Filtre par état (à faire, terminée) | tâches attendues | OK |
| Filtre par date limite (au plus tard le 08/06) | 2 tâches attendues | OK |
| Scénario de l'énoncé : scores | Java 63, Algo 60, BD 51 | OK |
| Scénario de l'énoncé : maximum quotidien | aucun jour > 120 min | OK |
| Scénario de l'énoncé : échéances | aucune séance après la date limite | OK |
| Scénario de l'énoncé : chevauchements et plages | `verifierPlanning()` = true | OK |
| Scénario de l'énoncé : tout est planifié | 6 h Java, 4 h BD, 6 h Algo | OK |
| Tâche impossible (10 h en 3 jours de 2 h) | signalée : 6 h planifiées, 4 h manquantes | OK |
| Même tâche sans le dimanche | 4 h planifiées, rien le dimanche | OK |
| Progression (3 tâches, 1 terminée, 1 en retard) | 1 / 2 / 1 / 33 % | OK |

Les menus ont aussi été testés avec une saisie simulée (`entrees_demo.txt`) : saisie non numérique redemandée, date impossible redemandée, matière en double refusée, suppression d'une matière utilisée refusée, examen dans le passé refusé, filtres, progression, tableau de bord.

[À COMPLÉTER : ajoutez une ou deux captures d'écran de la console pendant la démonstration.]

---

## 7. Limites et améliorations possibles

- **Stratégie gloutonne** : une tâche remplit d'abord les jours les plus proches. Une tâche moins urgente peut donc être repoussée, alors qu'une répartition alternée (par exemple 1 h Java + 1 h Algo par jour) serait parfois plus agréable pour réviser.
- **Pas de sauvegarde** : les données sont perdues à la fermeture du programme (la gestion des fichiers n'est pas encore au programme).
- **Une seule plage horaire par jour** : on ne peut pas définir par exemple 10:00–12:00 et 18:00–20:00 le même jour.
- **Pas de durée minimale de séance** : l'algorithme peut créer une séance très courte s'il ne reste que quelques minutes libres dans la journée.
- Les examens ne génèrent pas de tâches automatiquement : l'étudiant crée lui-même ses tâches « préparer l'examen ».
- Améliorations possibles : sauvegarde dans un fichier, interface graphique, répartition alternée des matières, rappels avant les échéances.
