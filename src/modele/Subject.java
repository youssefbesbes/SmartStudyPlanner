package modele;

import outils.Clavier;

/*
 * Classe Subject : représente une matière universitaire
 * (nom, coefficient, niveau de difficulté).
 * Chaque matière reçoit un identifiant unique grâce à un compteur statique.
 */
public class Subject {

    // Niveaux de difficulté (constantes à la place d'un type énuméré)
    public static final int FAIBLE = 1;
    public static final int MOYENNE = 2;
    public static final int ELEVEE = 3;

    // Compteur commun à toutes les matières : sert à générer les identifiants
    private static int compteur = 0;

    private int id;
    private String nom;
    private int coefficient;
    private int difficulte;

    /* Constructeur non paramétré : nouvelle matière vide, avec un nouvel identifiant. */
    public Subject() {
        this("", 1, FAIBLE);
    }

    /*
     * Constructeur paramétré : crée une matière avec un nouvel identifiant.
     * Paramètre nom : le nom de la matière
     * Paramètre coefficient : le coefficient (> 0)
     * Paramètre difficulte : la difficulté (1 = faible, 2 = moyenne, 3 = élevée)
     */
    public Subject(String nom, int coefficient, int difficulte) {
        compteur++;
        this.id = compteur;
        this.nom = nom;
        this.coefficient = coefficient;
        this.difficulte = difficulte;
    }

    /*
     * Constructeur par copie : même identifiant et mêmes valeurs que s.
     * Paramètre s : la matière à copier
     */
    public Subject(Subject s) {
        this.id = s.id;
        this.nom = s.nom;
        this.coefficient = s.coefficient;
        this.difficulte = s.difficulte;
    }

    // ---------------- Accesseurs ----------------

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public int getCoefficient() {
        return coefficient;
    }

    public int getDifficulte() {
        return difficulte;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setCoefficient(int coefficient) {
        this.coefficient = coefficient;
    }

    public void setDifficulte(int difficulte) {
        this.difficulte = difficulte;
    }

    // ---------------- Méthodes ----------------

    /*
     * Vérifie que les informations de la matière sont cohérentes.
     * Retourne : true si le nom n'est pas vide, le coefficient > 0 et la difficulté entre 1 et 3
     */
    public boolean estValide() {
        return nom.length() > 0 && coefficient > 0
                && difficulte >= FAIBLE && difficulte <= ELEVEE;
    }

    /*
     * Donne le libellé d'un niveau de difficulté.
     * Paramètre d : le niveau (1, 2 ou 3)
     * Retourne : "faible", "moyenne" ou "élevée"
     */
    public static String libelleDifficulte(int d) {
        String libelle;
        switch (d) {
            case FAIBLE: libelle = "faible"; break;
            case MOYENNE: libelle = "moyenne"; break;
            case ELEVEE: libelle = "élevée"; break;
            default: libelle = "?";
        }
        return libelle;
    }

    /*
     * Donne le libellé de la difficulté de cette matière.
     * Retourne : "faible", "moyenne" ou "élevée"
     */
    public String libelleDifficulte() {
        return libelleDifficulte(difficulte);
    }

    /*
     * Teste si deux matières sont la même (même identifiant).
     * Paramètre s : l'autre matière
     * Retourne : true si les identifiants sont égaux
     */
    public boolean estEgal(Subject s) {
        return id == s.id;
    }

    /* Saisit le nom, le coefficient et la difficulté au clavier. */
    public void saisir() {
        nom = Clavier.lireChaineNonVide("  Nom de la matière : ");
        coefficient = Clavier.lireEntierEntre("  Coefficient (1 à 10) : ", 1, 10);
        difficulte = Clavier.lireEntierEntre("  Difficulté (1 = faible, 2 = moyenne, 3 = élevée) : ", 1, 3);
    }

    /* Affiche la matière sur une ligne. */
    public void afficher() {
        System.out.println("  [" + id + "] " + nom + " | coefficient : " + coefficient
                + " | difficulté : " + libelleDifficulte());
    }
}
