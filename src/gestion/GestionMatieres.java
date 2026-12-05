package gestion;

import java.util.ArrayList;
import modele.Subject;
import outils.Texte;

/*
 * Classe GestionMatieres : gère la liste des matières (ajout, modification,
 * suppression, recherche, affichage), à l'aide d'un tableau dynamique ArrayList.
 */
public class GestionMatieres {

    private ArrayList<Subject> matieres;

    /* Constructeur non paramétré : liste vide. */
    public GestionMatieres() {
        matieres = new ArrayList<Subject>();
    }

    /* Retourne : le nombre de matières enregistrées */
    public int taille() {
        return matieres.size();
    }

    /*
     * Paramètre i : la position (0 à taille() - 1)
     * Retourne : la matière à la position i
     */
    public Subject getMatiere(int i) {
        return matieres.get(i);
    }

    /*
     * Ajoute une matière si elle est valide et si son nom n'existe pas déjà.
     * Paramètre s : la matière à ajouter
     * Retourne : true si l'ajout est effectué, false sinon
     */
    public boolean ajouterMatiere(Subject s) {
        if (!s.estValide()) {
            return false;
        }
        if (rechercherParNom(s.getNom()) != null) {
            return false;   // nom en double
        }
        matieres.add(s);
        return true;
    }

    /*
     * Recherche une matière par son nom (sans tenir compte des majuscules).
     * Paramètre nom : le nom cherché
     * Retourne : la matière trouvée, ou null si elle n'existe pas
     */
    public Subject rechercherParNom(String nom) {
        for (int i = 0; i < matieres.size(); i++) {
            if (Texte.sontEgales(matieres.get(i).getNom(), nom)) {
                return matieres.get(i);
            }
        }
        return null;
    }

    /*
     * Recherche une matière par son identifiant.
     * Paramètre id : l'identifiant cherché
     * Retourne : la matière trouvée, ou null si elle n'existe pas
     */
    public Subject rechercherParId(int id) {
        for (int i = 0; i < matieres.size(); i++) {
            if (matieres.get(i).getId() == id) {
                return matieres.get(i);
            }
        }
        return null;
    }

    /*
     * Modifie une matière existante.
     * Paramètre id : l'identifiant de la matière à modifier
     * Paramètre nom : le nouveau nom
     * Paramètre coefficient : le nouveau coefficient
     * Paramètre difficulte : la nouvelle difficulté
     * Retourne : true si la modification est effectuée, false si la matière n'existe pas,
     *         si les valeurs sont invalides ou si le nom est déjà pris par une autre matière
     */
    public boolean modifierMatiere(int id, String nom, int coefficient, int difficulte) {
        Subject s = rechercherParId(id);
        if (s == null) {
            return false;
        }
        Subject autre = rechercherParNom(nom);
        if (autre != null && autre.getId() != id) {
            return false;   // le nouveau nom appartient déjà à une autre matière
        }
        // On vérifie les nouvelles valeurs sur une copie, avant de modifier la vraie matière
        Subject essai = new Subject(s);
        essai.setNom(nom);
        essai.setCoefficient(coefficient);
        essai.setDifficulte(difficulte);
        if (!essai.estValide()) {
            return false;
        }
        s.setNom(nom);
        s.setCoefficient(coefficient);
        s.setDifficulte(difficulte);
        return true;
    }

    /*
     * Supprime une matière.
     * (Le menu vérifie avant qu'aucun examen ni aucune tâche n'utilise cette matière.)
     * Paramètre id : l'identifiant de la matière
     * Retourne : true si la suppression est effectuée, false si la matière n'existe pas
     */
    public boolean supprimerMatiere(int id) {
        for (int i = 0; i < matieres.size(); i++) {
            if (matieres.get(i).getId() == id) {
                matieres.remove(i);
                return true;
            }
        }
        return false;
    }

    /* Affiche toutes les matières. */
    public void afficher() {
        if (matieres.isEmpty()) {
            System.out.println("  Aucune matière enregistrée.");
            return;
        }
        for (int i = 0; i < matieres.size(); i++) {
            matieres.get(i).afficher();
        }
    }
}
