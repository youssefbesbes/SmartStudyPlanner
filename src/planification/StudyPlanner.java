package planification;

import java.util.ArrayList;
import gestion.GestionTaches;
import modele.Availability;
import modele.StudySession;
import modele.Task;
import outils.DateSimple;
import outils.Heure;

/*
 * Classe StudyPlanner : génère le planning de révision.
 * Elle calcule un score de priorité pour chaque tâche, trie les tâches,
 * puis place des séances (StudySession) dans les créneaux libres, jour après jour,
 * sans dépasser les disponibilités. Elle signale les tâches impossibles à planifier.
 */
public class StudyPlanner {

    private DateSimple aujourdhui;                // date de départ du planning
    private Availability disponibilites;          // disponibilités de l'étudiant
    private ArrayList<StudySession> seances;      // séances planifiées
    private ArrayList<Task> ordre;                // tâches à planifier, triées par score
    private ArrayList<Task> nonPlanifiees;        // tâches qui n'ont pas pu être planifiées en entier

    /*
     * Constructeur paramétré.
     * Paramètre aujourdhui : la date du jour
     * Paramètre disponibilites : les disponibilités de l'étudiant
     */
    public StudyPlanner(DateSimple aujourdhui, Availability disponibilites) {
        this.aujourdhui = new DateSimple(aujourdhui);
        this.disponibilites = disponibilites;
        seances = new ArrayList<StudySession>();
        ordre = new ArrayList<Task>();
        nonPlanifiees = new ArrayList<Task>();
    }

    /* Constructeur non paramétré : départ au 01/01/2000, sans disponibilité. */
    public StudyPlanner() {
        this(new DateSimple(), new Availability());
    }

    // ---------------- Accesseurs ----------------

    public DateSimple getAujourdhui() {
        return aujourdhui;
    }

    public void setAujourdhui(DateSimple d) {
        aujourdhui = new DateSimple(d);
    }

    public Availability getDisponibilites() {
        return disponibilites;
    }

    public void setDisponibilites(Availability a) {
        disponibilites = a;
    }

    /* Retourne : le nombre de séances planifiées */
    public int nbSeances() {
        return seances.size();
    }

    /*
     * Paramètre i : la position
     * Retourne : la séance à la position i
     */
    public StudySession getSeance(int i) {
        return seances.get(i);
    }

    /* Retourne : le nombre de tâches non planifiées (en entier) */
    public int nbNonPlanifiees() {
        return nonPlanifiees.size();
    }

    /*
     * Paramètre i : la position
     * Retourne : la tâche non planifiée à la position i
     */
    public Task getNonPlanifiee(int i) {
        return nonPlanifiees.get(i);
    }

    // ---------------- Score de priorité ----------------

    /*
     * Calcule le score de priorité d'une tâche (plus le score est grand, plus la tâche est urgente).
     *
     *   score = 10 * priorite + 5 * difficulte + 4 * coefficient + 30 / (joursRestants + 1)
     *
     * - 10 * priorite    : la priorité choisie par l'étudiant compte le plus (10 à 30 points) ;
     * - 5 * difficulte   : une matière difficile demande plus de travail (5 à 15 points) ;
     * - 4 * coefficient  : une matière à fort coefficient pèse plus dans la moyenne ;
     * - 30 / (jours + 1) : proximité de l'échéance : 30 points si c'est aujourd'hui,
     *                      15 si c'est demain, 10 dans 2 jours... (division entière).
     *                      Le « + 1 » évite une division par zéro.
     * Si la date limite est déjà passée, on prend joursRestants = 0 (urgence maximale).
     *
     * Paramètre t : la tâche
     * Retourne : le score (entier)
     */
    public int calculerScore(Task t) {
        int joursRestants = aujourdhui.joursJusqua(t.getDateLimite());
        if (joursRestants < 0) {
            joursRestants = 0;
        }
        int score = 10 * t.getPriorite()
                + 5 * t.getMatiere().getDifficulte()
                + 4 * t.getMatiere().getCoefficient()
                + 30 / (joursRestants + 1);
        return score;
    }

    /*
     * Trie une liste de tâches par score décroissant (tri par sélection écrit à la main).
     * Paramètre liste : la liste à trier (elle est modifiée)
     */
    public void trierParScore(ArrayList<Task> liste) {
        for (int i = 0; i < liste.size() - 1; i++) {
            int posMax = i;
            for (int j = i + 1; j < liste.size(); j++) {
                if (calculerScore(liste.get(j)) > calculerScore(liste.get(posMax))) {
                    posMax = j;
                }
            }
            if (posMax != i) {
                Task temp = liste.get(i);
                liste.set(i, liste.get(posMax));
                liste.set(posMax, temp);
            }
        }
    }

    // ---------------- Outils de calcul sur les séances ----------------

    /*
     * Calcule le temps déjà planifié un jour donné.
     * Paramètre jour : la date
     * Retourne : le total des minutes des séances de ce jour
     */
    public int minutesPlanifieesLeJour(DateSimple jour) {
        int total = 0;
        for (int i = 0; i < seances.size(); i++) {
            if (seances.get(i).getDate().estEgale(jour)) {
                total = total + seances.get(i).getDureeMinutes();
            }
        }
        return total;
    }

    /*
     * Calcule le temps planifié pour une tâche (sur toutes ses séances).
     * Paramètre t : la tâche
     * Retourne : le total des minutes planifiées pour t
     */
    public int minutesPlanifieesPour(Task t) {
        int total = 0;
        for (int i = 0; i < seances.size(); i++) {
            if (seances.get(i).getTache().estEgal(t)) {
                total = total + seances.get(i).getDureeMinutes();
            }
        }
        return total;
    }

    // ---------------- Algorithme de planification ----------------

    /*
     * Génère le planning de révision à partir des tâches (algorithme en 6 étapes).
     * Paramètre gestionTaches : la liste des tâches de l'étudiant
     */
    public void genererPlanning(GestionTaches gestionTaches) {
        seances.clear();
        ordre.clear();
        nonPlanifiees.clear();

        // Étape 1 : identifier les tâches à planifier (celles qui ne sont pas terminées)
        for (int i = 0; i < gestionTaches.taille(); i++) {
            Task t = gestionTaches.getTache(i);
            if (!t.estTerminee()) {
                ordre.add(t);
            }
        }

        // Étapes 2 et 3 : calculer le score de chaque tâche et trier par score décroissant
        trierParScore(ordre);

        // Étape 4 : affecter chaque tâche aux créneaux libres,
        // du jour courant jusqu'à sa date limite (incluse)
        for (int k = 0; k < ordre.size(); k++) {
            Task t = ordre.get(k);
            int reste = t.getDureeMinutes();          // minutes encore à placer
            DateSimple jour = new DateSimple(aujourdhui);

            while (reste > 0 && !t.getDateLimite().estAvant(jour)) {
                int numJour = jour.jourDeLaSemaine();     // 0 = lundi ... 6 = dimanche
                if (disponibilites.estDisponible(numJour)) {
                    // Étape 5 : on ne dépasse jamais la disponibilité du jour.
                    // minutesDisponibles = le plus petit entre la plage horaire et le maximum
                    // quotidien ; on retire le temps déjà occupé par d'autres séances ce jour-là.
                    int deja = minutesPlanifieesLeJour(jour);
                    int libre = disponibilites.minutesDisponibles(numJour) - deja;
                    if (libre > 0) {
                        int duree = reste;
                        if (libre < duree) {
                            duree = libre;   // la tâche est découpée : le reste ira un autre jour
                        }
                        // La séance commence juste après les séances déjà placées ce jour-là :
                        // les séances d'un même jour se suivent, donc elles ne se chevauchent pas.
                        Heure debut = disponibilites.getDebut(numJour).ajouterMinutes(deja);
                        seances.add(new StudySession(t, jour, debut, duree));
                        reste = reste - duree;
                    }
                }
                jour = jour.lendemain();
            }

            // Étape 6 : il reste du temps à placer => la tâche ne tient pas avant son échéance
            if (reste > 0) {
                nonPlanifiees.add(t);
            }
        }
    }

    /*
     * Vérifie que le planning respecte toutes les contraintes (utilisé par les tests) :
     * - chaque séance est dans la plage horaire de son jour ;
     * - aucun jour ne dépasse le maximum quotidien ;
     * - deux séances ne se chevauchent jamais ;
     * - aucune séance n'est placée après la date limite de sa tâche.
     * Retourne : true si toutes les contraintes sont respectées
     */
    public boolean verifierPlanning() {
        for (int i = 0; i < seances.size(); i++) {
            StudySession s = seances.get(i);
            int numJour = s.getDate().jourDeLaSemaine();

            // jour disponible et séance dans la plage horaire
            if (!disponibilites.estDisponible(numJour)) {
                return false;
            }
            if (s.getHeureDebut().estAvant(disponibilites.getDebut(numJour))) {
                return false;
            }
            if (disponibilites.getFin(numJour).estAvant(s.heureFin())) {
                return false;
            }
            // maximum quotidien
            if (minutesPlanifieesLeJour(s.getDate()) > disponibilites.getMaxMinutesParJour()) {
                return false;
            }
            // pas de séance après la date limite
            if (s.getTache().getDateLimite().estAvant(s.getDate())) {
                return false;
            }
            // pas de chevauchement avec les séances suivantes
            for (int j = i + 1; j < seances.size(); j++) {
                if (s.chevauche(seances.get(j))) {
                    return false;
                }
            }
        }
        return true;
    }

    // ---------------- Affichage ----------------

    /* Affiche les tâches dans l'ordre de planification, avec leur score. */
    public void afficherClassement() {
        if (ordre.isEmpty()) {
            System.out.println("  Aucune tâche à planifier.");
            return;
        }
        for (int i = 0; i < ordre.size(); i++) {
            Task t = ordre.get(i);
            System.out.println("  " + (i + 1) + ". " + t.getTitre() + " [" + t.getMatiere().getNom()
                    + "] => score " + calculerScore(t));
        }
    }

    /*
     * Affiche les séances d'un jour donné.
     * Paramètre jour : la date du jour à afficher
     */
    public void afficherPlanningJour(DateSimple jour) {
        int total = minutesPlanifieesLeJour(jour);
        System.out.println(DateSimple.nomJour(jour.jourDeLaSemaine()) + " " + jour.enTexte()
                + " (total : " + Heure.dureeEnTexte(total) + ")");
        if (total == 0) {
            System.out.println("    pas de séance");
            return;
        }
        for (int i = 0; i < seances.size(); i++) {
            if (seances.get(i).getDate().estEgale(jour)) {
                seances.get(i).afficher();
            }
        }
    }

    /*
     * Affiche le planning de 7 jours consécutifs à partir d'une date.
     * Paramètre debut : le premier jour de la semaine affichée
     */
    public void afficherPlanningSemaine(DateSimple debut) {
        DateSimple jour = new DateSimple(debut);
        for (int i = 0; i < 7; i++) {
            afficherPlanningJour(jour);
            jour = jour.lendemain();
        }
    }

    /* Affiche toutes les séances, jour par jour, du premier au dernier jour planifié. */
    public void afficherPlanningComplet() {
        if (seances.isEmpty()) {
            System.out.println("  Aucune séance planifiée.");
            return;
        }
        // On cherche la dernière date utilisée par une séance
        DateSimple derniere = seances.get(0).getDate();
        for (int i = 1; i < seances.size(); i++) {
            if (derniere.estAvant(seances.get(i).getDate())) {
                derniere = seances.get(i).getDate();
            }
        }
        DateSimple jour = new DateSimple(aujourdhui);
        while (!derniere.estAvant(jour)) {
            if (minutesPlanifieesLeJour(jour) > 0) {
                afficherPlanningJour(jour);
            }
            jour = jour.lendemain();
        }
    }

    /* Affiche les tâches impossibles à planifier en entier avant leur échéance. */
    public void afficherNonPlanifiees() {
        if (nonPlanifiees.isEmpty()) {
            System.out.println("  Toutes les tâches ont pu être planifiées avant leur échéance.");
            return;
        }
        System.out.println("  ATTENTION : tâches impossibles à planifier en entier avant leur échéance :");
        for (int i = 0; i < nonPlanifiees.size(); i++) {
            Task t = nonPlanifiees.get(i);
            int planifie = minutesPlanifieesPour(t);
            int manquant = t.getDureeMinutes() - planifie;
            System.out.println("  - " + t.getTitre() + " [" + t.getMatiere().getNom() + "], limite "
                    + t.getDateLimite().enTexte() + " : planifié " + Heure.dureeEnTexte(planifie)
                    + " sur " + Heure.dureeEnTexte(t.getDureeMinutes())
                    + ", manquant " + Heure.dureeEnTexte(manquant));
        }
    }
}
