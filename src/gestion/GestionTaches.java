package gestion;

import java.util.ArrayList;
import modele.Subject;
import modele.Task;
import outils.DateSimple;
import outils.Texte;

/*
 * Classe GestionTaches : gère la liste des tâches académiques (ajout, modification,
 * suppression, recherche, affichage) et les filtres (matière, priorité, état, date limite).
 */
public class GestionTaches {

    private ArrayList<Task> taches;

    /* Constructeur non paramétré : liste vide. */
    public GestionTaches() {
        taches = new ArrayList<Task>();
    }

    /* Retourne : le nombre de tâches enregistrées */
    public int taille() {
        return taches.size();
    }

    /*
     * Paramètre i : la position (0 à taille() - 1)
     * Retourne : la tâche à la position i
     */
    public Task getTache(int i) {
        return taches.get(i);
    }

    /*
     * Ajoute une tâche si elle est valide et si sa date limite n'est pas déjà passée.
     * Paramètre t : la tâche à ajouter
     * Paramètre aujourdhui : la date du jour
     * Retourne : true si l'ajout est effectué, false sinon
     */
    public boolean ajouterTache(Task t, DateSimple aujourdhui) {
        if (!t.estValide()) {
            return false;
        }
        if (t.getDateLimite().estAvant(aujourdhui)) {
            return false;   // date limite dans le passé
        }
        taches.add(t);
        return true;
    }

    /*
     * Recherche une tâche par son identifiant.
     * Paramètre id : l'identifiant
     * Retourne : la tâche trouvée, ou null
     */
    public Task rechercherParId(int id) {
        for (int i = 0; i < taches.size(); i++) {
            if (taches.get(i).getId() == id) {
                return taches.get(i);
            }
        }
        return null;
    }

    /*
     * Recherche les tâches qui ont exactement ce titre (sans tenir compte des majuscules).
     * Paramètre titre : le titre cherché
     * Retourne : la liste des tâches trouvées (éventuellement vide)
     */
    public ArrayList<Task> rechercherParTitre(String titre) {
        ArrayList<Task> resultat = new ArrayList<Task>();
        for (int i = 0; i < taches.size(); i++) {
            if (Texte.sontEgales(taches.get(i).getTitre(), titre)) {
                resultat.add(taches.get(i));
            }
        }
        return resultat;
    }

    /*
     * Modifie une tâche existante (l'état ne change pas ici : voir changerEtat).
     * Paramètre id : l'identifiant de la tâche
     * Paramètre titre : le nouveau titre
     * Paramètre description : la nouvelle description
     * Paramètre type : le nouveau type
     * Paramètre matiere : la nouvelle matière
     * Paramètre dateLimite : la nouvelle date limite
     * Paramètre dureeMinutes : la nouvelle durée en minutes
     * Paramètre priorite : la nouvelle priorité
     * Paramètre aujourdhui : la date du jour
     * Retourne : true si la modification est effectuée, false si la tâche n'existe pas
     *         ou si les nouvelles valeurs sont invalides
     */
    public boolean modifierTache(int id, String titre, String description, int type,
                                 Subject matiere, DateSimple dateLimite, int dureeMinutes,
                                 int priorite, DateSimple aujourdhui) {
        Task t = rechercherParId(id);
        if (t == null) {
            return false;
        }
        // On teste les nouvelles valeurs sur une copie avant de modifier la vraie tâche
        Task essai = new Task(t);
        essai.setTitre(titre);
        essai.setDescription(description);
        essai.setType(type);
        essai.setMatiere(matiere);
        essai.setDateLimite(dateLimite);
        essai.setDureeMinutes(dureeMinutes);
        essai.setPriorite(priorite);
        if (!essai.estValide() || dateLimite.estAvant(aujourdhui)) {
            return false;
        }
        t.setTitre(titre);
        t.setDescription(description);
        t.setType(type);
        t.setMatiere(matiere);
        t.setDateLimite(dateLimite);
        t.setDureeMinutes(dureeMinutes);
        t.setPriorite(priorite);
        return true;
    }

    /*
     * Change l'état d'avancement d'une tâche.
     * Paramètre id : l'identifiant de la tâche
     * Paramètre etat : le nouvel état (Task.A_FAIRE, Task.EN_COURS ou Task.TERMINEE)
     * Retourne : true si le changement est effectué
     */
    public boolean changerEtat(int id, int etat) {
        Task t = rechercherParId(id);
        if (t == null || etat < Task.A_FAIRE || etat > Task.TERMINEE) {
            return false;
        }
        t.setEtat(etat);
        return true;
    }

    /*
     * Supprime une tâche.
     * Paramètre id : l'identifiant de la tâche
     * Retourne : true si la suppression est effectuée
     */
    public boolean supprimerTache(int id) {
        for (int i = 0; i < taches.size(); i++) {
            if (taches.get(i).getId() == id) {
                taches.remove(i);
                return true;
            }
        }
        return false;
    }

    /*
     * Indique si au moins une tâche concerne la matière s.
     * Paramètre s : la matière
     * Retourne : true si la matière est utilisée par une tâche
     */
    public boolean utiliseMatiere(Subject s) {
        for (int i = 0; i < taches.size(); i++) {
            if (taches.get(i).getMatiere().estEgal(s)) {
                return true;
            }
        }
        return false;
    }

    // ---------------- Filtres ----------------

    /*
     * Filtre les tâches d'une matière.
     * Paramètre s : la matière
     * Retourne : les tâches de cette matière
     */
    public ArrayList<Task> filtrerParMatiere(Subject s) {
        ArrayList<Task> resultat = new ArrayList<Task>();
        for (int i = 0; i < taches.size(); i++) {
            if (taches.get(i).getMatiere().estEgal(s)) {
                resultat.add(taches.get(i));
            }
        }
        return resultat;
    }

    /*
     * Filtre les tâches d'une priorité donnée.
     * Paramètre priorite : la priorité (1 à 3)
     * Retourne : les tâches de cette priorité
     */
    public ArrayList<Task> filtrerParPriorite(int priorite) {
        ArrayList<Task> resultat = new ArrayList<Task>();
        for (int i = 0; i < taches.size(); i++) {
            if (taches.get(i).getPriorite() == priorite) {
                resultat.add(taches.get(i));
            }
        }
        return resultat;
    }

    /*
     * Filtre les tâches d'un état donné.
     * Paramètre etat : l'état (1 à 3)
     * Retourne : les tâches dans cet état
     */
    public ArrayList<Task> filtrerParEtat(int etat) {
        ArrayList<Task> resultat = new ArrayList<Task>();
        for (int i = 0; i < taches.size(); i++) {
            if (taches.get(i).getEtat() == etat) {
                resultat.add(taches.get(i));
            }
        }
        return resultat;
    }

    /*
     * Filtre les tâches dont la date limite est avant (ou le même jour que) la date d.
     * Paramètre d : la date
     * Retourne : les tâches à rendre au plus tard le jour d
     */
    public ArrayList<Task> filtrerAvantDate(DateSimple d) {
        ArrayList<Task> resultat = new ArrayList<Task>();
        for (int i = 0; i < taches.size(); i++) {
            DateSimple limite = taches.get(i).getDateLimite();
            if (limite.estAvant(d) || limite.estEgale(d)) {
                resultat.add(taches.get(i));
            }
        }
        return resultat;
    }

    // ---------------- Affichage ----------------

    /*
     * Affiche une liste de tâches (par exemple le résultat d'un filtre).
     * Paramètre liste : la liste à afficher
     */
    public static void afficherListe(ArrayList<Task> liste) {
        if (liste.isEmpty()) {
            System.out.println("  Aucune tâche.");
            return;
        }
        for (int i = 0; i < liste.size(); i++) {
            liste.get(i).afficher();
        }
    }

    /* Affiche toutes les tâches. */
    public void afficher() {
        afficherListe(taches);
    }
}
