package application;

import java.util.ArrayList;
import gestion.GestionExamens;
import gestion.GestionMatieres;
import gestion.GestionTaches;
import modele.Availability;
import modele.Exam;
import modele.Subject;
import modele.Task;
import outils.Clavier;
import outils.DateSimple;
import outils.Heure;
import planification.ProgressTracker;
import planification.StudyPlanner;

/*
 * Classe Main : programme principal du Smart Study Planner.
 * Elle ne contient que les menus (boucle do ... while + switch) et des appels de méthodes.
 */
public class Main {

    // Données de l'application (attributs statiques, partagés par les méthodes de menu)
    private static DateSimple aujourdhui;
    private static GestionMatieres gestionMatieres = new GestionMatieres();
    private static GestionExamens gestionExamens = new GestionExamens();
    private static GestionTaches gestionTaches = new GestionTaches();
    private static Availability disponibilites = new Availability();
    private static StudyPlanner planner;

    /*
     * Point d'entrée : saisie de la date du jour, puis menu principal.
     * Paramètre args : non utilisé
     */
    public static void main(String[] args) {
        System.out.println("===== SMART STUDY PLANNER =====");
        aujourdhui = Clavier.lireDate("Date du jour :");
        planner = new StudyPlanner(aujourdhui, disponibilites);

        int choix;
        do {
            System.out.println();
            System.out.println("===== MENU PRINCIPAL (" + aujourdhui.enTexte() + ") =====");
            System.out.println("1. Gestion des matières");
            System.out.println("2. Gestion des examens");
            System.out.println("3. Gestion des tâches");
            System.out.println("4. Disponibilités");
            System.out.println("5. Planning de révision");
            System.out.println("6. Suivi de la progression");
            System.out.println("7. Tableau de bord");
            System.out.println("8. Charger l'exemple de l'énoncé");
            System.out.println("0. Quitter");
            choix = Clavier.lireEntier("Votre choix : ");
            switch (choix) {
                case 1: menuMatieres(); break;
                case 2: menuExamens(); break;
                case 3: menuTaches(); break;
                case 4: menuDisponibilites(); break;
                case 5: menuPlanning(); break;
                case 6: afficherProgression(); break;
                case 7: TableauDeBord.afficher(gestionMatieres, gestionExamens, gestionTaches, planner, aujourdhui); break;
                case 8: chargerExemple(); break;
                case 0: System.out.println("Au revoir !"); break;
                default: System.out.println("Choix invalide.");
            }
        } while (choix != 0);
    }

    // ======================================================================
    //                               MATIÈRES
    // ======================================================================

    /* Sous-menu de gestion des matières. */
    public static void menuMatieres() {
        int choix;
        do {
            System.out.println();
            System.out.println("--- MATIÈRES ---");
            System.out.println("1. Ajouter une matière");
            System.out.println("2. Modifier une matière");
            System.out.println("3. Supprimer une matière");
            System.out.println("4. Afficher les matières");
            System.out.println("5. Rechercher une matière par son nom");
            System.out.println("0. Retour");
            choix = Clavier.lireEntier("Votre choix : ");
            switch (choix) {
                case 1: ajouterMatiere(); break;
                case 2: modifierMatiere(); break;
                case 3: supprimerMatiere(); break;
                case 4: gestionMatieres.afficher(); break;
                case 5: rechercherMatiere(); break;
                case 0: break;
                default: System.out.println("Choix invalide.");
            }
        } while (choix != 0);
    }

    /* Saisit une nouvelle matière et l'ajoute. */
    public static void ajouterMatiere() {
        Subject s = new Subject();
        s.saisir();
        if (gestionMatieres.ajouterMatiere(s)) {
            System.out.println("Matière ajoutée (identifiant " + s.getId() + ").");
        } else {
            System.out.println("Ajout refusé : une matière porte déjà ce nom, ou les valeurs sont invalides.");
        }
    }

    /* Modifie une matière choisie par son identifiant. */
    public static void modifierMatiere() {
        gestionMatieres.afficher();
        int id = Clavier.lireEntier("Identifiant de la matière à modifier : ");
        if (gestionMatieres.rechercherParId(id) == null) {
            System.out.println("Matière introuvable.");
            return;
        }
        String nom = Clavier.lireChaineNonVide("  Nouveau nom : ");
        int coef = Clavier.lireEntierEntre("  Nouveau coefficient (1 à 10) : ", 1, 10);
        int diff = Clavier.lireEntierEntre("  Nouvelle difficulté (1 = faible, 2 = moyenne, 3 = élevée) : ", 1, 3);
        if (gestionMatieres.modifierMatiere(id, nom, coef, diff)) {
            System.out.println("Matière modifiée.");
        } else {
            System.out.println("Modification refusée : ce nom est déjà utilisé par une autre matière.");
        }
    }

    /* Supprime une matière, si aucun examen ni aucune tâche ne l'utilise. */
    public static void supprimerMatiere() {
        gestionMatieres.afficher();
        int id = Clavier.lireEntier("Identifiant de la matière à supprimer : ");
        Subject s = gestionMatieres.rechercherParId(id);
        if (s == null) {
            System.out.println("Matière introuvable.");
            return;
        }
        if (gestionExamens.utiliseMatiere(s) || gestionTaches.utiliseMatiere(s)) {
            System.out.println("Suppression refusée : des examens ou des tâches utilisent cette matière.");
            return;
        }
        gestionMatieres.supprimerMatiere(id);
        System.out.println("Matière supprimée.");
    }

    /* Recherche une matière par son nom et l'affiche. */
    public static void rechercherMatiere() {
        String nom = Clavier.lireChaineNonVide("Nom de la matière : ");
        Subject s = gestionMatieres.rechercherParNom(nom);
        if (s == null) {
            System.out.println("Aucune matière ne porte ce nom.");
        } else {
            s.afficher();
        }
    }

    /*
     * Fait choisir une matière à l'utilisateur, par son nom.
     * Retourne : la matière choisie, ou null si elle n'existe pas
     */
    public static Subject choisirMatiere() {
        if (gestionMatieres.taille() == 0) {
            System.out.println("Aucune matière : ajoutez d'abord une matière.");
            return null;
        }
        gestionMatieres.afficher();
        String nom = Clavier.lireChaineNonVide("Nom de la matière : ");
        Subject s = gestionMatieres.rechercherParNom(nom);
        if (s == null) {
            System.out.println("Matière introuvable.");
        }
        return s;
    }

    // ======================================================================
    //                               EXAMENS
    // ======================================================================

    /* Sous-menu de gestion des examens. */
    public static void menuExamens() {
        int choix;
        do {
            System.out.println();
            System.out.println("--- EXAMENS ---");
            System.out.println("1. Ajouter un examen");
            System.out.println("2. Modifier un examen");
            System.out.println("3. Supprimer un examen");
            System.out.println("4. Afficher tous les examens (triés par date)");
            System.out.println("5. Afficher les examens à venir (avec les jours restants)");
            System.out.println("0. Retour");
            choix = Clavier.lireEntier("Votre choix : ");
            switch (choix) {
                case 1: ajouterExamen(); break;
                case 2: modifierExamen(); break;
                case 3: supprimerExamen(); break;
                case 4:
                    gestionExamens.trierParDate();
                    gestionExamens.afficher();
                    break;
                case 5: gestionExamens.afficherAVenir(aujourdhui); break;
                case 0: break;
                default: System.out.println("Choix invalide.");
            }
        } while (choix != 0);
    }

    /* Saisit un nouvel examen et l'ajoute. */
    public static void ajouterExamen() {
        Subject s = choisirMatiere();
        if (s == null) {
            return;
        }
        DateSimple d = Clavier.lireDate("Date de l'examen :");
        Heure h = Clavier.lireHeure("Heure de l'examen :");
        Exam e = new Exam(d, h, s);
        if (gestionExamens.ajouterExamen(e, aujourdhui)) {
            System.out.println("Examen ajouté (identifiant " + e.getId() + ").");
        } else {
            System.out.println("Ajout refusé : la date de l'examen est dans le passé.");
        }
    }

    /* Modifie un examen choisi par son identifiant. */
    public static void modifierExamen() {
        gestionExamens.afficher();
        int id = Clavier.lireEntier("Identifiant de l'examen à modifier : ");
        if (gestionExamens.rechercherParId(id) == null) {
            System.out.println("Examen introuvable.");
            return;
        }
        Subject s = choisirMatiere();
        if (s == null) {
            return;
        }
        DateSimple d = Clavier.lireDate("Nouvelle date :");
        Heure h = Clavier.lireHeure("Nouvelle heure :");
        if (gestionExamens.modifierExamen(id, d, h, s, aujourdhui)) {
            System.out.println("Examen modifié.");
        } else {
            System.out.println("Modification refusée : la date est dans le passé.");
        }
    }

    /* Supprime un examen choisi par son identifiant. */
    public static void supprimerExamen() {
        gestionExamens.afficher();
        int id = Clavier.lireEntier("Identifiant de l'examen à supprimer : ");
        if (gestionExamens.supprimerExamen(id)) {
            System.out.println("Examen supprimé.");
        } else {
            System.out.println("Examen introuvable.");
        }
    }

    // ======================================================================
    //                               TÂCHES
    // ======================================================================

    /* Sous-menu de gestion des tâches. */
    public static void menuTaches() {
        int choix;
        do {
            System.out.println();
            System.out.println("--- TÂCHES ---");
            System.out.println("1. Ajouter une tâche");
            System.out.println("2. Modifier une tâche");
            System.out.println("3. Changer l'état d'une tâche");
            System.out.println("4. Supprimer une tâche");
            System.out.println("5. Afficher toutes les tâches");
            System.out.println("6. Rechercher une tâche (par identifiant)");
            System.out.println("7. Rechercher une tâche (par titre)");
            System.out.println("8. Filtrer par matière");
            System.out.println("9. Filtrer par priorité");
            System.out.println("10. Filtrer par état");
            System.out.println("11. Filtrer par date limite (avant le ...)");
            System.out.println("0. Retour");
            choix = Clavier.lireEntier("Votre choix : ");
            switch (choix) {
                case 1: ajouterTache(); break;
                case 2: modifierTache(); break;
                case 3: changerEtatTache(); break;
                case 4: supprimerTache(); break;
                case 5: gestionTaches.afficher(); break;
                case 6: rechercherTacheParId(); break;
                case 7: rechercherTacheParTitre(); break;
                case 8: filtrerParMatiere(); break;
                case 9: filtrerParPriorite(); break;
                case 10: filtrerParEtat(); break;
                case 11: filtrerAvantDate(); break;
                case 0: break;
                default: System.out.println("Choix invalide.");
            }
        } while (choix != 0);
    }

    /* Saisit une nouvelle tâche et l'ajoute. */
    public static void ajouterTache() {
        Subject s = choisirMatiere();
        if (s == null) {
            return;
        }
        Task t = new Task();
        t.saisir();
        t.setMatiere(s);
        if (gestionTaches.ajouterTache(t, aujourdhui)) {
            System.out.println("Tâche ajoutée (identifiant " + t.getId() + ").");
        } else {
            System.out.println("Ajout refusé : la date limite est dans le passé.");
        }
    }

    /* Modifie une tâche choisie par son identifiant. */
    public static void modifierTache() {
        gestionTaches.afficher();
        int id = Clavier.lireEntier("Identifiant de la tâche à modifier : ");
        if (gestionTaches.rechercherParId(id) == null) {
            System.out.println("Tâche introuvable.");
            return;
        }
        Subject s = choisirMatiere();
        if (s == null) {
            return;
        }
        String titre = Clavier.lireChaineNonVide("  Nouveau titre : ");
        String description = Clavier.lireChaine("  Nouvelle description : ");
        System.out.println("  Types : 1 = réviser un chapitre, 2 = réaliser un exercice,");
        System.out.println("          3 = préparer un exposé, 4 = terminer un devoir, 5 = préparer un examen");
        int type = Clavier.lireEntierEntre("  Nouveau type : ", 1, 5);
        DateSimple limite = Clavier.lireDate("  Nouvelle date limite :");
        int duree = Clavier.lireEntierEntre("  Nouvelle durée (en minutes) : ", 1, 100000);
        int priorite = Clavier.lireEntierEntre("  Nouvelle priorité (1 = basse, 2 = moyenne, 3 = haute) : ", 1, 3);
        if (gestionTaches.modifierTache(id, titre, description, type, s, limite, duree, priorite, aujourdhui)) {
            System.out.println("Tâche modifiée.");
        } else {
            System.out.println("Modification refusée : la date limite est dans le passé.");
        }
    }

    /* Change l'état d'avancement d'une tâche. */
    public static void changerEtatTache() {
        gestionTaches.afficher();
        int id = Clavier.lireEntier("Identifiant de la tâche : ");
        int etat = Clavier.lireEntierEntre("Nouvel état (1 = à faire, 2 = en cours, 3 = terminée) : ", 1, 3);
        if (gestionTaches.changerEtat(id, etat)) {
            System.out.println("État modifié.");
        } else {
            System.out.println("Tâche introuvable.");
        }
    }

    /* Supprime une tâche choisie par son identifiant. */
    public static void supprimerTache() {
        gestionTaches.afficher();
        int id = Clavier.lireEntier("Identifiant de la tâche à supprimer : ");
        if (gestionTaches.supprimerTache(id)) {
            System.out.println("Tâche supprimée.");
        } else {
            System.out.println("Tâche introuvable.");
        }
    }

    /* Recherche une tâche par son identifiant. */
    public static void rechercherTacheParId() {
        int id = Clavier.lireEntier("Identifiant de la tâche : ");
        Task t = gestionTaches.rechercherParId(id);
        if (t == null) {
            System.out.println("Tâche introuvable.");
        } else {
            t.afficher();
        }
    }

    /* Recherche les tâches qui portent un titre donné. */
    public static void rechercherTacheParTitre() {
        String titre = Clavier.lireChaineNonVide("Titre de la tâche : ");
        GestionTaches.afficherListe(gestionTaches.rechercherParTitre(titre));
    }

    /* Affiche les tâches d'une matière. */
    public static void filtrerParMatiere() {
        Subject s = choisirMatiere();
        if (s != null) {
            GestionTaches.afficherListe(gestionTaches.filtrerParMatiere(s));
        }
    }

    /* Affiche les tâches d'une priorité. */
    public static void filtrerParPriorite() {
        int p = Clavier.lireEntierEntre("Priorité (1 = basse, 2 = moyenne, 3 = haute) : ", 1, 3);
        GestionTaches.afficherListe(gestionTaches.filtrerParPriorite(p));
    }

    /* Affiche les tâches d'un état. */
    public static void filtrerParEtat() {
        int e = Clavier.lireEntierEntre("État (1 = à faire, 2 = en cours, 3 = terminée) : ", 1, 3);
        GestionTaches.afficherListe(gestionTaches.filtrerParEtat(e));
    }

    /* Affiche les tâches dont la date limite est au plus tard une date donnée. */
    public static void filtrerAvantDate() {
        DateSimple d = Clavier.lireDate("Afficher les tâches à rendre au plus tard le :");
        ArrayList<Task> liste = gestionTaches.filtrerAvantDate(d);
        GestionTaches.afficherListe(liste);
    }

    // ======================================================================
    //                            DISPONIBILITÉS
    // ======================================================================

    /* Sous-menu des disponibilités. */
    public static void menuDisponibilites() {
        int choix;
        do {
            System.out.println();
            System.out.println("--- DISPONIBILITÉS ---");
            System.out.println("1. Saisir les disponibilités de toute la semaine");
            System.out.println("2. Modifier la plage horaire d'un jour");
            System.out.println("3. Rendre un jour indisponible");
            System.out.println("4. Modifier le maximum de révision par jour");
            System.out.println("5. Afficher les disponibilités");
            System.out.println("0. Retour");
            choix = Clavier.lireEntier("Votre choix : ");
            switch (choix) {
                case 1: disponibilites.saisir(); break;
                case 2: modifierJour(); break;
                case 3: retirerJour(); break;
                case 4: modifierMaximum(); break;
                case 5: disponibilites.afficher(); break;
                case 0: break;
                default: System.out.println("Choix invalide.");
            }
        } while (choix != 0);
    }

    /* Rend un jour de la semaine indisponible. */
    public static void retirerJour() {
        int j = Clavier.lireEntierEntre("Jour (0 = lundi ... 6 = dimanche) : ", 0, 6);
        disponibilites.retirerJour(j);
        System.out.println("Jour retiré.");
    }

    /* Modifie le nombre maximal de minutes de révision par jour. */
    public static void modifierMaximum() {
        int max = Clavier.lireEntierEntre("Maximum de minutes par jour : ", 1, 24 * 60);
        disponibilites.setMaxMinutesParJour(max);
        System.out.println("Maximum modifié.");
    }

    /* Modifie la plage horaire d'un jour de la semaine. */
    public static void modifierJour() {
        int j = Clavier.lireEntierEntre("Jour (0 = lundi ... 6 = dimanche) : ", 0, 6);
        Heure h1 = Clavier.lireHeure("Heure de début :");
        Heure h2 = Clavier.lireHeure("Heure de fin :");
        if (disponibilites.definirJour(j, h1, h2)) {
            System.out.println("Plage modifiée.");
        } else {
            System.out.println("Plage refusée : l'heure de fin doit être après l'heure de début.");
        }
    }

    // ======================================================================
    //                               PLANNING
    // ======================================================================

    /* Sous-menu du planning de révision. */
    public static void menuPlanning() {
        int choix;
        do {
            System.out.println();
            System.out.println("--- PLANNING DE RÉVISION ---");
            System.out.println("1. Générer le planning");
            System.out.println("2. Afficher le planning d'un jour");
            System.out.println("3. Afficher le planning d'une semaine");
            System.out.println("4. Afficher tout le planning");
            System.out.println("5. Afficher les tâches impossibles à planifier");
            System.out.println("0. Retour");
            choix = Clavier.lireEntier("Votre choix : ");
            switch (choix) {
                case 1: genererPlanning(); break;
                case 2: afficherPlanningJour(); break;
                case 3: afficherPlanningSemaine(); break;
                case 4: planner.afficherPlanningComplet(); break;
                case 5: planner.afficherNonPlanifiees(); break;
                case 0: break;
                default: System.out.println("Choix invalide.");
            }
        } while (choix != 0);
    }

    /* Génère le planning puis affiche l'ordre des tâches et les tâches impossibles. */
    public static void genererPlanning() {
        planner.genererPlanning(gestionTaches);
        System.out.println("Planning généré. Ordre des tâches (score décroissant) :");
        planner.afficherClassement();
        planner.afficherNonPlanifiees();
    }

    /* Affiche le planning d'un jour choisi par l'utilisateur. */
    public static void afficherPlanningJour() {
        DateSimple jour = Clavier.lireDate("Jour à afficher :");
        planner.afficherPlanningJour(jour);
    }

    /* Affiche le planning de 7 jours à partir d'un jour choisi par l'utilisateur. */
    public static void afficherPlanningSemaine() {
        DateSimple debut = Clavier.lireDate("Premier jour de la semaine à afficher :");
        planner.afficherPlanningSemaine(debut);
    }

    // ======================================================================
    //                              PROGRESSION
    // ======================================================================

    /* Affiche les statistiques de progression. */
    public static void afficherProgression() {
        ProgressTracker suivi = new ProgressTracker(gestionTaches, aujourdhui);
        suivi.afficher();
    }

    // ======================================================================
    //                         EXEMPLE DE L'ÉNONCÉ
    // ======================================================================

    /*
     * Charge l'exemple de l'énoncé : Java (examen le 10 juin), Bases de données (13 juin),
     * Algorithmique (15 juin), 2 heures de révision par jour (de 18:00 à 21:00).
     * L'année choisie est celle du prochain mois de juin.
     */
    public static void chargerExemple() {
        int annee = aujourdhui.getAnnee();
        if (new DateSimple(10, 6, annee).estAvant(aujourdhui)) {
            annee = annee + 1;
        }
        Subject java = new Subject("Programmation Java", 3, Subject.ELEVEE);
        Subject bd = new Subject("Bases de données", 2, Subject.MOYENNE);
        Subject algo = new Subject("Algorithmique", 3, Subject.ELEVEE);
        if (!gestionMatieres.ajouterMatiere(java) || !gestionMatieres.ajouterMatiere(bd)
                || !gestionMatieres.ajouterMatiere(algo)) {
            System.out.println("Exemple non chargé : une de ses matières existe déjà.");
            return;
        }
        gestionExamens.ajouterExamen(new Exam(new DateSimple(10, 6, annee), new Heure(9, 0), java), aujourdhui);
        gestionExamens.ajouterExamen(new Exam(new DateSimple(13, 6, annee), new Heure(9, 0), bd), aujourdhui);
        gestionExamens.ajouterExamen(new Exam(new DateSimple(15, 6, annee), new Heure(9, 0), algo), aujourdhui);

        // Une tâche « préparer l'examen » par matière, à finir la veille de l'examen
        gestionTaches.ajouterTache(new Task("Préparer l'examen de Java", "Cours + TP", Task.PREPARER_EXAMEN,
                java, new DateSimple(9, 6, annee), 360, Task.HAUTE), aujourdhui);
        gestionTaches.ajouterTache(new Task("Préparer l'examen de BD", "SQL + modèle relationnel", Task.PREPARER_EXAMEN,
                bd, new DateSimple(12, 6, annee), 240, Task.HAUTE), aujourdhui);
        gestionTaches.ajouterTache(new Task("Préparer l'examen d'algo", "Tris + récursivité", Task.PREPARER_EXAMEN,
                algo, new DateSimple(14, 6, annee), 360, Task.HAUTE), aujourdhui);

        // Tous les jours de 18:00 à 21:00, avec au plus 2 heures de révision par jour
        for (int i = 0; i < Availability.NB_JOURS; i++) {
            disponibilites.definirJour(i, new Heure(18, 0), new Heure(21, 0));
        }
        disponibilites.setMaxMinutesParJour(120);
        System.out.println("Exemple de l'énoncé chargé (examens en juin " + annee + ").");
    }
}
