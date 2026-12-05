package planification;

import gestion.GestionTaches;
import outils.DateSimple;

/*
 * Classe ProgressTracker : calcule les statistiques de progression
 * (tâches terminées, restantes, en retard, taux global de réalisation).
 */
public class ProgressTracker {

    private GestionTaches gestionTaches;   // les tâches à analyser
    private DateSimple aujourdhui;         // la date du jour (pour les retards)

    /*
     * Constructeur paramétré.
     * Paramètre gestionTaches : la liste des tâches
     * Paramètre aujourdhui : la date du jour
     */
    public ProgressTracker(GestionTaches gestionTaches, DateSimple aujourdhui) {
        this.gestionTaches = gestionTaches;
        this.aujourdhui = new DateSimple(aujourdhui);
    }

    /* Retourne : le nombre de tâches terminées */
    public int nbTerminees() {
        int nb = 0;
        for (int i = 0; i < gestionTaches.taille(); i++) {
            if (gestionTaches.getTache(i).estTerminee()) {
                nb++;
            }
        }
        return nb;
    }

    /* Retourne : le nombre de tâches qui ne sont pas terminées */
    public int nbRestantes() {
        return gestionTaches.taille() - nbTerminees();
    }

    /* Retourne : le nombre de tâches en retard (non terminées, date limite dépassée) */
    public int nbEnRetard() {
        int nb = 0;
        for (int i = 0; i < gestionTaches.taille(); i++) {
            if (gestionTaches.getTache(i).estEnRetard(aujourdhui)) {
                nb++;
            }
        }
        return nb;
    }

    /*
     * Calcule le taux global de réalisation.
     * Division entière : par exemple 2 tâches terminées sur 3 donnent 66 %.
     * Retourne : le pourcentage de tâches terminées (0 s'il n'y a aucune tâche)
     */
    public int tauxRealisation() {
        if (gestionTaches.taille() == 0) {
            return 0;
        }
        return nbTerminees() * 100 / gestionTaches.taille();
    }

    /* Affiche les statistiques et la liste des tâches en retard. */
    public void afficher() {
        System.out.println("  Tâches terminées : " + nbTerminees());
        System.out.println("  Tâches restantes : " + nbRestantes());
        System.out.println("  Tâches en retard : " + nbEnRetard());
        System.out.println("  Taux de réalisation : " + tauxRealisation() + " %");
        if (nbEnRetard() > 0) {
            System.out.println("  Liste des tâches en retard :");
            for (int i = 0; i < gestionTaches.taille(); i++) {
                if (gestionTaches.getTache(i).estEnRetard(aujourdhui)) {
                    gestionTaches.getTache(i).afficher();
                }
            }
        }
    }
}
