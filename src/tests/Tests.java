package tests;

import java.util.ArrayList;
import gestion.GestionExamens;
import gestion.GestionMatieres;
import gestion.GestionTaches;
import modele.Availability;
import modele.Exam;
import modele.StudySession;
import modele.Subject;
import modele.Task;
import outils.DateSimple;
import outils.Heure;
import outils.Texte;
import planification.ProgressTracker;
import planification.StudyPlanner;

/*
 * Classe Tests : programme principal qui exécute des scénarios de test
 * et affiche OK ou ÉCHEC pour chacun (pas de JUnit, qui n'est pas au programme).
 */
public class Tests {

    private static int nbOk = 0;
    private static int nbEchecs = 0;

    /*
     * Affiche le résultat d'un test et le compte.
     * Paramètre nom : la description du test
     * Paramètre condition : true si le résultat obtenu est celui attendu
     */
    public static void verifier(String nom, boolean condition) {
        if (condition) {
            System.out.println("OK     - " + nom);
            nbOk++;
        } else {
            System.out.println("ÉCHEC  - " + nom);
            nbEchecs++;
        }
    }

    /*
     * Lance tous les tests.
     * Paramètre args : non utilisé
     */
    public static void main(String[] args) {
        System.out.println("========== TESTS DU SMART STUDY PLANNER ==========");
        testsDates();
        testsHeures();
        testsMatieres();
        testsExamens();
        testsTaches();
        testScenarioEnonce();
        testTacheImpossible();
        testProgression();
        System.out.println("==================================================");
        System.out.println("Résultat : " + nbOk + " OK, " + nbEchecs + " ÉCHEC(S)");
    }

    // ---------------------------------------------------------------- Dates

    /* Tests de la classe DateSimple. */
    public static void testsDates() {
        System.out.println("--- Dates ---");
        verifier("29/02/2028 est valide (année bissextile)", new DateSimple(29, 2, 2028).estValide());
        verifier("29/02/2027 est invalide", !new DateSimple(29, 2, 2027).estValide());
        verifier("31/04/2027 est invalide", !new DateSimple(31, 4, 2027).estValide());
        verifier("30/02/2028 est invalide", !new DateSimple(30, 2, 2028).estValide());
        verifier("29/02/1900 est invalide (1900 non bissextile)", !new DateSimple(29, 2, 1900).estValide());
        verifier("29/02/2000 est valide (2000 bissextile)", new DateSimple(29, 2, 2000).estValide());
        verifier("13/13/2027 est invalide", !new DateSimple(13, 13, 2027).estValide());
        verifier("31/12/2027 est valide", new DateSimple(31, 12, 2027).estValide());

        DateSimple d1 = new DateSimple(5, 6, 2027);
        verifier("Jours du 05/06/2027 au 10/06/2027 = 5", d1.joursJusqua(new DateSimple(10, 6, 2027)) == 5);
        verifier("Jours du 28/05/2027 au 03/06/2027 = 6 (changement de mois)",
                new DateSimple(28, 5, 2027).joursJusqua(new DateSimple(3, 6, 2027)) == 6);
        verifier("Jours du 28/12/2026 au 05/01/2027 = 8 (changement d'année)",
                new DateSimple(28, 12, 2026).joursJusqua(new DateSimple(5, 1, 2027)) == 8);
        verifier("Jours du 28/02/2028 au 01/03/2028 = 2 (février bissextile)",
                new DateSimple(28, 2, 2028).joursJusqua(new DateSimple(1, 3, 2028)) == 2);
        verifier("Jours du 10/06/2027 au 05/06/2027 = -5 (date passée)",
                new DateSimple(10, 6, 2027).joursJusqua(d1) == -5);

        verifier("Lendemain du 31/12/2026 = 01/01/2027",
                new DateSimple(31, 12, 2026).lendemain().estEgale(new DateSimple(1, 1, 2027)));
        verifier("Lendemain du 28/02/2027 = 01/03/2027",
                new DateSimple(28, 2, 2027).lendemain().estEgale(new DateSimple(1, 3, 2027)));
        verifier("Lendemain du 28/02/2028 = 29/02/2028",
                new DateSimple(28, 2, 2028).lendemain().estEgale(new DateSimple(29, 2, 2028)));

        verifier("01/01/1900 est un lundi", new DateSimple(1, 1, 1900).jourDeLaSemaine() == 0);
        verifier("18/11/2026 est un mercredi", new DateSimple(18, 11, 2026).jourDeLaSemaine() == 2);
        verifier("05/06/2027 est un samedi", new DateSimple(5, 6, 2027).jourDeLaSemaine() == 5);

        verifier("05/06/2027 est avant 10/06/2027", d1.estAvant(new DateSimple(10, 6, 2027)));
        verifier("10/06/2027 n'est pas avant 05/06/2027", !new DateSimple(10, 6, 2027).estAvant(d1));
        DateSimple copie = new DateSimple(d1);
        verifier("Constructeur par copie : dates égales", copie.estEgale(d1));
        verifier("Format jj/mm/aaaa", Texte.sontEgales(d1.enTexte(), "05/06/2027"));
    }

    // ---------------------------------------------------------------- Heures

    /* Tests de la classe Heure. */
    public static void testsHeures() {
        System.out.println("--- Heures ---");
        verifier("18:30 est valide", new Heure(18, 30).estValide());
        verifier("24:00 est invalide", !new Heure(24, 0).estValide());
        verifier("10:60 est invalide", !new Heure(10, 60).estValide());
        verifier("18:30 = 1110 minutes", new Heure(18, 30).enMinutes() == 1110);
        verifier("18:00 + 90 minutes = 19:30", new Heure(18, 0).ajouterMinutes(90).estEgale(new Heure(19, 30)));
        verifier("Format hh:mm", Texte.sontEgales(new Heure(9, 5).enTexte(), "09:05"));
    }

    // ---------------------------------------------------------------- Matières

    /* Tests de la gestion des matières. */
    public static void testsMatieres() {
        System.out.println("--- Matières ---");
        GestionMatieres gm = new GestionMatieres();
        Subject java = new Subject("Programmation Java", 3, Subject.ELEVEE);
        Subject bd = new Subject("Bases de données", 2, Subject.MOYENNE);
        verifier("Ajout d'une matière valide", gm.ajouterMatiere(java));
        verifier("Ajout d'une deuxième matière", gm.ajouterMatiere(bd));
        verifier("Identifiants uniques", java.getId() != bd.getId());
        verifier("Ajout refusé : nom en double",
                !gm.ajouterMatiere(new Subject("programmation java", 2, Subject.FAIBLE)));
        verifier("Ajout refusé : coefficient négatif",
                !gm.ajouterMatiere(new Subject("Anglais", -2, Subject.FAIBLE)));
        verifier("Ajout refusé : difficulté hors bornes",
                !gm.ajouterMatiere(new Subject("Anglais", 1, 5)));
        verifier("Recherche par nom", gm.rechercherParNom("bases de données") == bd);
        verifier("Recherche d'un nom inconnu renvoie null", gm.rechercherParNom("Chimie") == null);
        verifier("Modification refusée : nom déjà pris",
                !gm.modifierMatiere(bd.getId(), "Programmation Java", 2, 2));
        verifier("Modification acceptée", gm.modifierMatiere(bd.getId(), "BD", 2, 2) && Texte.sontEgales(bd.getNom(), "BD"));
        verifier("Suppression", gm.supprimerMatiere(bd.getId()) && gm.taille() == 1);
    }

    // ---------------------------------------------------------------- Examens

    /* Tests de la gestion des examens. */
    public static void testsExamens() {
        System.out.println("--- Examens ---");
        DateSimple aujourdhui = new DateSimple(5, 6, 2027);
        Subject java = new Subject("Programmation Java", 3, Subject.ELEVEE);
        Subject bd = new Subject("Bases de données", 2, Subject.MOYENNE);
        Subject algo = new Subject("Algorithmique", 3, Subject.ELEVEE);
        GestionExamens ge = new GestionExamens();

        // Ajout dans le désordre, pour tester le tri
        Exam eAlgo = new Exam(new DateSimple(15, 6, 2027), new Heure(9, 0), algo);
        Exam eJava = new Exam(new DateSimple(10, 6, 2027), new Heure(9, 0), java);
        Exam eBd = new Exam(new DateSimple(13, 6, 2027), new Heure(9, 0), bd);
        Exam eJava2 = new Exam(new DateSimple(10, 6, 2027), new Heure(8, 0), java);
        verifier("Ajout de 4 examens", ge.ajouterExamen(eAlgo, aujourdhui) && ge.ajouterExamen(eJava, aujourdhui)
                && ge.ajouterExamen(eBd, aujourdhui) && ge.ajouterExamen(eJava2, aujourdhui));
        verifier("Ajout refusé : examen dans le passé",
                !ge.ajouterExamen(new Exam(new DateSimple(1, 6, 2027), new Heure(9, 0), java), aujourdhui));
        verifier("Ajout refusé : date impossible (31/04)",
                !ge.ajouterExamen(new Exam(new DateSimple(31, 4, 2028), new Heure(9, 0), java), aujourdhui));
        verifier("Ajout refusé : heure invalide (25:00)",
                !ge.ajouterExamen(new Exam(new DateSimple(20, 6, 2027), new Heure(25, 0), java), aujourdhui));

        ge.trierParDate();
        verifier("Tri par date : ordre Java 08:00, Java 09:00, BD, Algo",
                ge.getExamen(0) == eJava2 && ge.getExamen(1) == eJava
                        && ge.getExamen(2) == eBd && ge.getExamen(3) == eAlgo);
        verifier("Jours restants avant l'examen de Java = 5", eJava.joursRestants(aujourdhui) == 5);
        verifier("Jours restants avant l'examen d'algo = 10", eAlgo.joursRestants(aujourdhui) == 10);
        verifier("La matière Java est utilisée par un examen", ge.utiliseMatiere(java));
        verifier("Modification refusée : nouvelle date dans le passé",
                !ge.modifierExamen(eBd.getId(), new DateSimple(2, 6, 2027), new Heure(9, 0), bd, aujourdhui));
        verifier("Suppression d'un examen", ge.supprimerExamen(eJava2.getId()) && ge.taille() == 3);
    }

    // ---------------------------------------------------------------- Tâches

    /* Tests de la gestion des tâches et des filtres. */
    public static void testsTaches() {
        System.out.println("--- Tâches ---");
        DateSimple aujourdhui = new DateSimple(5, 6, 2027);
        Subject java = new Subject("Programmation Java", 3, Subject.ELEVEE);
        Subject bd = new Subject("Bases de données", 2, Subject.MOYENNE);
        GestionTaches gt = new GestionTaches();

        Task t1 = new Task("Chapitre constructeurs", "", Task.REVISER_CHAPITRE, java, new DateSimple(8, 6, 2027), 90, Task.HAUTE);
        Task t2 = new Task("TP ArrayList", "", Task.REALISER_EXERCICE, java, new DateSimple(12, 6, 2027), 60, Task.MOYENNE);
        Task t3 = new Task("Requêtes SQL", "", Task.REALISER_EXERCICE, bd, new DateSimple(7, 6, 2027), 45, Task.BASSE);
        Task t4 = new Task("Devoir BD", "", Task.TERMINER_DEVOIR, bd, new DateSimple(11, 6, 2027), 120, Task.HAUTE);
        verifier("Ajout de 4 tâches", gt.ajouterTache(t1, aujourdhui) && gt.ajouterTache(t2, aujourdhui)
                && gt.ajouterTache(t3, aujourdhui) && gt.ajouterTache(t4, aujourdhui));
        verifier("Ajout refusé : durée négative", !gt.ajouterTache(new Task("X", "", Task.REVISER_CHAPITRE, java,
                new DateSimple(9, 6, 2027), -30, Task.HAUTE), aujourdhui));
        verifier("Ajout refusé : date limite dans le passé", !gt.ajouterTache(new Task("Y", "", Task.REVISER_CHAPITRE,
                java, new DateSimple(1, 6, 2027), 30, Task.HAUTE), aujourdhui));
        verifier("Ajout refusé : priorité hors bornes", !gt.ajouterTache(new Task("Z", "", Task.REVISER_CHAPITRE,
                java, new DateSimple(9, 6, 2027), 30, 7), aujourdhui));

        gt.changerEtat(t2.getId(), Task.TERMINEE);
        gt.changerEtat(t3.getId(), Task.EN_COURS);

        ArrayList<Task> parMatiere = gt.filtrerParMatiere(bd);
        verifier("Filtre par matière (BD) : 2 tâches",
                parMatiere.size() == 2 && parMatiere.contains(t3) && parMatiere.contains(t4));
        ArrayList<Task> parPriorite = gt.filtrerParPriorite(Task.HAUTE);
        verifier("Filtre par priorité (haute) : t1 et t4",
                parPriorite.size() == 2 && parPriorite.contains(t1) && parPriorite.contains(t4));
        ArrayList<Task> parEtat = gt.filtrerParEtat(Task.A_FAIRE);
        verifier("Filtre par état (à faire) : t1 et t4",
                parEtat.size() == 2 && parEtat.contains(t1) && parEtat.contains(t4));
        verifier("Filtre par état (terminée) : t2", gt.filtrerParEtat(Task.TERMINEE).size() == 1
                && gt.filtrerParEtat(Task.TERMINEE).contains(t2));
        ArrayList<Task> avant = gt.filtrerAvantDate(new DateSimple(8, 6, 2027));
        verifier("Filtre par date limite (au plus tard le 08/06) : t1 et t3",
                avant.size() == 2 && avant.contains(t1) && avant.contains(t3));
        verifier("Recherche par titre", gt.rechercherParTitre("devoir bd").size() == 1);
        verifier("Recherche par identifiant", gt.rechercherParId(t4.getId()) == t4);
        verifier("Modification refusée : durée nulle", !gt.modifierTache(t4.getId(), "Devoir BD", "",
                Task.TERMINER_DEVOIR, bd, new DateSimple(11, 6, 2027), 0, Task.HAUTE, aujourdhui));
        verifier("Modification acceptée", gt.modifierTache(t4.getId(), "Devoir BD", "",
                Task.TERMINER_DEVOIR, bd, new DateSimple(11, 6, 2027), 150, Task.HAUTE, aujourdhui)
                && t4.getDureeMinutes() == 150);
        verifier("Libellé de l'état", Texte.sontEgales(t3.libelleEtat(), "en cours"));
        verifier("Suppression d'une tâche", gt.supprimerTache(t3.getId()) && gt.taille() == 3);
    }

    // ---------------------------------------------------------------- Scénario de l'énoncé

    /*
     * Scénario de l'énoncé : Java le 10/06, BD le 13/06, Algorithmique le 15/06,
     * 2 heures de révision par jour. Date du jour : 05/06/2027.
     */
    public static void testScenarioEnonce() {
        System.out.println("--- Scénario de l'énoncé ---");
        DateSimple aujourdhui = new DateSimple(5, 6, 2027);
        Subject java = new Subject("Programmation Java", 3, Subject.ELEVEE);
        Subject bd = new Subject("Bases de données", 2, Subject.MOYENNE);
        Subject algo = new Subject("Algorithmique", 3, Subject.ELEVEE);

        GestionTaches gt = new GestionTaches();
        Task tJava = new Task("Préparer l'examen de Java", "", Task.PREPARER_EXAMEN, java,
                new DateSimple(9, 6, 2027), 360, Task.HAUTE);
        Task tBd = new Task("Préparer l'examen de BD", "", Task.PREPARER_EXAMEN, bd,
                new DateSimple(12, 6, 2027), 240, Task.HAUTE);
        Task tAlgo = new Task("Préparer l'examen d'algo", "", Task.PREPARER_EXAMEN, algo,
                new DateSimple(14, 6, 2027), 360, Task.HAUTE);
        gt.ajouterTache(tBd, aujourdhui);
        gt.ajouterTache(tAlgo, aujourdhui);
        gt.ajouterTache(tJava, aujourdhui);

        // Tous les jours de 18:00 à 21:00, mais au plus 2 heures (120 minutes) par jour
        Availability dispo = new Availability(new Heure(18, 0), new Heure(21, 0), 120);
        StudyPlanner planner = new StudyPlanner(aujourdhui, dispo);

        // Scores calculés à la main dans le rapport : Java 63, Algo 60, BD 51
        verifier("Score Java = 63", planner.calculerScore(tJava) == 63);
        verifier("Score Algo = 60", planner.calculerScore(tAlgo) == 60);
        verifier("Score BD = 51", planner.calculerScore(tBd) == 51);

        planner.genererPlanning(gt);

        // Aucun jour ne dépasse 120 minutes
        boolean maxRespecte = true;
        DateSimple jour = new DateSimple(aujourdhui);
        for (int i = 0; i < 15; i++) {
            if (planner.minutesPlanifieesLeJour(jour) > 120) {
                maxRespecte = false;
            }
            jour = jour.lendemain();
        }
        verifier("Aucun jour ne dépasse 120 minutes", maxRespecte);

        // Aucune séance après la date limite de sa tâche
        boolean dansLesDelais = true;
        for (int i = 0; i < planner.nbSeances(); i++) {
            StudySession s = planner.getSeance(i);
            if (s.getTache().getDateLimite().estAvant(s.getDate())) {
                dansLesDelais = false;
            }
        }
        verifier("Aucune séance après la date limite de sa tâche", dansLesDelais);
        verifier("Aucun chevauchement et plages respectées (verifierPlanning)", planner.verifierPlanning());
        verifier("Toutes les tâches sont planifiées", planner.nbNonPlanifiees() == 0);
        verifier("Java entièrement planifié (6h)", planner.minutesPlanifieesPour(tJava) == 360);
        verifier("BD entièrement planifiée (4h)", planner.minutesPlanifieesPour(tBd) == 240);
        verifier("Algo entièrement planifié (6h)", planner.minutesPlanifieesPour(tAlgo) == 360);
        verifier("Le 05/06, la première séance est pour Java à 18:00",
                planner.getSeance(0).getTache() == tJava
                        && planner.getSeance(0).getHeureDebut().estEgale(new Heure(18, 0)));

        System.out.println("Ordre de planification :");
        planner.afficherClassement();
        System.out.println("Planning obtenu :");
        planner.afficherPlanningComplet();
        planner.afficherNonPlanifiees();
    }

    // ---------------------------------------------------------------- Tâche impossible

    /* Une tâche plus longue que le temps disponible avant son échéance doit être signalée. */
    public static void testTacheImpossible() {
        System.out.println("--- Tâche impossible ---");
        DateSimple aujourdhui = new DateSimple(5, 6, 2027);
        Subject java = new Subject("Programmation Java", 3, Subject.ELEVEE);
        GestionTaches gt = new GestionTaches();
        // 10 heures de travail, mais seulement 3 jours (05, 06, 07) x 2 heures = 6 heures disponibles
        Task t = new Task("Projet Java", "", Task.TERMINER_DEVOIR, java,
                new DateSimple(7, 6, 2027), 600, Task.HAUTE);
        gt.ajouterTache(t, aujourdhui);

        Availability dispo = new Availability(new Heure(18, 0), new Heure(21, 0), 120);
        StudyPlanner planner = new StudyPlanner(aujourdhui, dispo);
        planner.genererPlanning(gt);

        verifier("La tâche est signalée comme impossible",
                planner.nbNonPlanifiees() == 1 && planner.getNonPlanifiee(0) == t);
        verifier("Temps planifié = 6h (360 minutes)", planner.minutesPlanifieesPour(t) == 360);
        verifier("Temps manquant = 4h (240 minutes)", t.getDureeMinutes() - planner.minutesPlanifieesPour(t) == 240);
        verifier("Le planning respecte les contraintes", planner.verifierPlanning());
        planner.afficherNonPlanifiees();

        // Jours non disponibles : le dimanche (6) est retiré, la tâche n'a plus que 2 jours
        Availability dispo2 = new Availability(new Heure(18, 0), new Heure(21, 0), 120);
        dispo2.retirerJour(6);   // le 06/06/2027 est un dimanche
        StudyPlanner planner2 = new StudyPlanner(aujourdhui, dispo2);
        planner2.genererPlanning(gt);
        verifier("Sans le dimanche : 4h planifiées seulement", planner2.minutesPlanifieesPour(t) == 240);
        verifier("Aucune séance le dimanche 06/06", planner2.minutesPlanifieesLeJour(new DateSimple(6, 6, 2027)) == 0);
    }

    // ---------------------------------------------------------------- Progression

    /* Tests du suivi de progression (extension). */
    public static void testProgression() {
        System.out.println("--- Suivi de la progression ---");
        DateSimple creation = new DateSimple(1, 6, 2027);
        Subject java = new Subject("Programmation Java", 3, Subject.ELEVEE);
        GestionTaches gt = new GestionTaches();
        Task a = new Task("A", "", Task.REVISER_CHAPITRE, java, new DateSimple(3, 6, 2027), 60, Task.HAUTE);
        Task b = new Task("B", "", Task.REVISER_CHAPITRE, java, new DateSimple(4, 6, 2027), 60, Task.HAUTE);
        Task c = new Task("C", "", Task.REVISER_CHAPITRE, java, new DateSimple(20, 6, 2027), 60, Task.HAUTE);
        gt.ajouterTache(a, creation);
        gt.ajouterTache(b, creation);
        gt.ajouterTache(c, creation);
        gt.changerEtat(a.getId(), Task.TERMINEE);

        // Le 05/06, la tâche B (limite 04/06, non terminée) est en retard
        ProgressTracker suivi = new ProgressTracker(gt, new DateSimple(5, 6, 2027));
        verifier("1 tâche terminée", suivi.nbTerminees() == 1);
        verifier("2 tâches restantes", suivi.nbRestantes() == 2);
        verifier("1 tâche en retard", suivi.nbEnRetard() == 1);
        verifier("Taux de réalisation = 33 %", suivi.tauxRealisation() == 33);
    }
}
