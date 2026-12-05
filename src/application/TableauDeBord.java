package application;

import gestion.GestionExamens;
import gestion.GestionMatieres;
import gestion.GestionTaches;
import modele.Task;
import outils.DateSimple;
import planification.StudyPlanner;

/*
 * Classe TableauDeBord : affiche une synthèse en mode texte
 * (matières, 3 prochains examens, tâches prioritaires, planning du jour).
 */
public class TableauDeBord {

    /*
     * Affiche le tableau de bord.
     * Paramètre gm : la gestion des matières
     * Paramètre ge : la gestion des examens
     * Paramètre gt : la gestion des tâches
     * Paramètre planner : le planificateur (pour le planning du jour)
     * Paramètre aujourdhui : la date du jour
     */
    public static void afficher(GestionMatieres gm, GestionExamens ge, GestionTaches gt,
                                StudyPlanner planner, DateSimple aujourdhui) {
        System.out.println("=============== TABLEAU DE BORD (" + aujourdhui.enTexte() + ") ===============");

        System.out.println("--- Matières ---");
        gm.afficher();

        System.out.println("--- 3 prochains examens ---");
        ge.afficherProchains(3, aujourdhui);

        System.out.println("--- Tâches prioritaires (priorité haute, non terminées) ---");
        int nb = 0;
        for (int i = 0; i < gt.taille(); i++) {
            Task t = gt.getTache(i);
            if (t.getPriorite() == Task.HAUTE && !t.estTerminee()) {
                t.afficher();
                nb++;
            }
        }
        if (nb == 0) {
            System.out.println("  Aucune tâche prioritaire.");
        }

        System.out.println("--- Planning du jour ---");
        if (planner.nbSeances() == 0) {
            System.out.println("  Aucun planning : générez-le dans le menu « Planning de révision ».");
        } else {
            planner.afficherPlanningJour(aujourdhui);
        }
        System.out.println("=====================================================================");
    }
}
