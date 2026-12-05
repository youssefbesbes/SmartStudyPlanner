package gestion;

import java.util.ArrayList;
import modele.Exam;
import modele.Subject;
import outils.DateSimple;
import outils.Heure;

/*
 * Classe GestionExamens : gère la liste des examens (ajout, modification,
 * suppression, tri par date, affichage des examens à venir).
 */
public class GestionExamens {

    private ArrayList<Exam> examens;

    /* Constructeur non paramétré : liste vide. */
    public GestionExamens() {
        examens = new ArrayList<Exam>();
    }

    /* Retourne : le nombre d'examens enregistrés */
    public int taille() {
        return examens.size();
    }

    /*
     * Paramètre i : la position (0 à taille() - 1)
     * Retourne : l'examen à la position i
     */
    public Exam getExamen(int i) {
        return examens.get(i);
    }

    /*
     * Ajoute un examen s'il est cohérent : date et heure valides, matière connue,
     * date qui n'est pas dans le passé.
     * Paramètre e : l'examen à ajouter
     * Paramètre aujourdhui : la date du jour
     * Retourne : true si l'ajout est effectué, false sinon
     */
    public boolean ajouterExamen(Exam e, DateSimple aujourdhui) {
        if (!e.estValide(aujourdhui)) {
            return false;
        }
        examens.add(e);
        return true;
    }

    /*
     * Recherche un examen par son identifiant.
     * Paramètre id : l'identifiant
     * Retourne : l'examen trouvé, ou null
     */
    public Exam rechercherParId(int id) {
        for (int i = 0; i < examens.size(); i++) {
            if (examens.get(i).getId() == id) {
                return examens.get(i);
            }
        }
        return null;
    }

    /*
     * Modifie un examen existant (avec les mêmes vérifications que pour l'ajout).
     * Paramètre id : l'identifiant de l'examen
     * Paramètre date : la nouvelle date
     * Paramètre heure : la nouvelle heure
     * Paramètre matiere : la nouvelle matière
     * Paramètre aujourdhui : la date du jour
     * Retourne : true si la modification est effectuée, false sinon
     */
    public boolean modifierExamen(int id, DateSimple date, Heure heure, Subject matiere,
                                  DateSimple aujourdhui) {
        Exam e = rechercherParId(id);
        if (e == null) {
            return false;
        }
        // On teste les nouvelles valeurs sur une copie avant de modifier le vrai examen
        Exam essai = new Exam(e);
        essai.setDate(date);
        essai.setHeure(heure);
        essai.setMatiere(matiere);
        if (!essai.estValide(aujourdhui)) {
            return false;
        }
        e.setDate(date);
        e.setHeure(heure);
        e.setMatiere(matiere);
        return true;
    }

    /*
     * Supprime un examen.
     * Paramètre id : l'identifiant de l'examen
     * Retourne : true si la suppression est effectuée
     */
    public boolean supprimerExamen(int id) {
        for (int i = 0; i < examens.size(); i++) {
            if (examens.get(i).getId() == id) {
                examens.remove(i);
                return true;
            }
        }
        return false;
    }

    /*
     * Indique si au moins un examen concerne la matière s.
     * Paramètre s : la matière
     * Retourne : true si la matière est utilisée par un examen
     */
    public boolean utiliseMatiere(Subject s) {
        for (int i = 0; i < examens.size(); i++) {
            if (examens.get(i).getMatiere().estEgal(s)) {
                return true;
            }
        }
        return false;
    }

    /*
     * Trie les examens par date croissante (puis par heure), avec un tri par sélection :
     * pour chaque position i, on cherche le plus petit examen entre i et la fin,
     * puis on l'échange avec l'examen de la position i.
     */
    public void trierParDate() {
        for (int i = 0; i < examens.size() - 1; i++) {
            int posMin = i;
            for (int j = i + 1; j < examens.size(); j++) {
                if (examens.get(j).estAvant(examens.get(posMin))) {
                    posMin = j;
                }
            }
            if (posMin != i) {
                Exam temp = examens.get(i);
                examens.set(i, examens.get(posMin));
                examens.set(posMin, temp);
            }
        }
    }

    /* Affiche tous les examens. */
    public void afficher() {
        if (examens.isEmpty()) {
            System.out.println("  Aucun examen enregistré.");
            return;
        }
        for (int i = 0; i < examens.size(); i++) {
            examens.get(i).afficher();
        }
    }

    /*
     * Trie les examens puis affiche ceux qui sont à venir, avec les jours restants.
     * Paramètre aujourdhui : la date du jour
     */
    public void afficherAVenir(DateSimple aujourdhui) {
        trierParDate();
        int nb = 0;
        for (int i = 0; i < examens.size(); i++) {
            if (examens.get(i).estAVenir(aujourdhui)) {
                examens.get(i).afficher(aujourdhui);
                nb++;
            }
        }
        if (nb == 0) {
            System.out.println("  Aucun examen à venir.");
        }
    }

    /*
     * Affiche les n prochains examens (pour le tableau de bord).
     * Paramètre n : le nombre maximal d'examens à afficher
     * Paramètre aujourdhui : la date du jour
     */
    public void afficherProchains(int n, DateSimple aujourdhui) {
        trierParDate();
        int nb = 0;
        for (int i = 0; i < examens.size() && nb < n; i++) {
            if (examens.get(i).estAVenir(aujourdhui)) {
                examens.get(i).afficher(aujourdhui);
                nb++;
            }
        }
        if (nb == 0) {
            System.out.println("  Aucun examen à venir.");
        }
    }
}
