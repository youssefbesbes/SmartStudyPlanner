package modele;

import outils.DateSimple;
import outils.Heure;

/*
 * Classe Exam : représente un examen (date, heure, matière concernée).
 * Un examen est composé d'une date (DateSimple), d'une heure (Heure)
 * et contient une référence vers sa matière (Subject) : c'est une composition.
 */
public class Exam {

    // Compteur commun à tous les examens : sert à générer les identifiants
    private static int compteur = 0;

    private int id;
    private DateSimple date;
    private Heure heure;
    private Subject matiere;

    /* Constructeur non paramétré : examen sans matière, au 01/01/2000 à 08:00. */
    public Exam() {
        this(new DateSimple(), new Heure(8, 0), null);
    }

    /*
     * Constructeur paramétré : crée un examen avec un nouvel identifiant.
     * Paramètre date : la date de l'examen
     * Paramètre heure : l'heure de l'examen
     * Paramètre matiere : la matière concernée
     */
    public Exam(DateSimple date, Heure heure, Subject matiere) {
        compteur++;
        this.id = compteur;
        this.date = new DateSimple(date);   // on garde une copie de la date
        this.heure = new Heure(heure);      // et de l'heure
        this.matiere = matiere;             // la matière est partagée (référence)
    }

    /*
     * Constructeur par copie.
     * Paramètre e : l'examen à copier
     */
    public Exam(Exam e) {
        this.id = e.id;
        this.date = new DateSimple(e.date);
        this.heure = new Heure(e.heure);
        this.matiere = e.matiere;
    }

    // ---------------- Accesseurs ----------------

    public int getId() {
        return id;
    }

    public DateSimple getDate() {
        return date;
    }

    public Heure getHeure() {
        return heure;
    }

    public Subject getMatiere() {
        return matiere;
    }

    public void setDate(DateSimple date) {
        this.date = new DateSimple(date);
    }

    public void setHeure(Heure heure) {
        this.heure = new Heure(heure);
    }

    public void setMatiere(Subject matiere) {
        this.matiere = matiere;
    }

    // ---------------- Méthodes ----------------

    /*
     * Calcule le nombre de jours restants avant l'examen.
     * Paramètre aujourdhui : la date du jour
     * Retourne : le nombre de jours (négatif si l'examen est passé)
     */
    public int joursRestants(DateSimple aujourdhui) {
        return aujourdhui.joursJusqua(date);
    }

    /*
     * Indique si l'examen est à venir (aujourd'hui ou plus tard).
     * Paramètre aujourdhui : la date du jour
     * Retourne : true si la date de l'examen n'est pas avant aujourd'hui
     */
    public boolean estAVenir(DateSimple aujourdhui) {
        return !date.estAvant(aujourdhui);
    }

    /*
     * Compare deux examens dans le temps (date, puis heure si même date).
     * Paramètre e : l'autre examen
     * Retourne : true si cet examen a lieu avant e
     */
    public boolean estAvant(Exam e) {
        if (date.estEgale(e.date)) {
            return heure.estAvant(e.heure);
        }
        return date.estAvant(e.date);
    }

    /*
     * Vérifie la cohérence de l'examen.
     * Paramètre aujourdhui : la date du jour
     * Retourne : true si la date et l'heure sont valides, la matière existe
     *         et l'examen n'est pas dans le passé
     */
    public boolean estValide(DateSimple aujourdhui) {
        return matiere != null && date.estValide() && heure.estValide()
                && !date.estAvant(aujourdhui);
    }

    /* Affiche l'examen sur une ligne. */
    public void afficher() {
        String nomMatiere = "(aucune)";
        if (matiere != null) {
            nomMatiere = matiere.getNom();
        }
        System.out.println("  [" + id + "] " + nomMatiere + " le " + date.enTexte()
                + " à " + heure.enTexte());
    }

    /*
     * Affiche l'examen avec le nombre de jours restants.
     * Paramètre aujourdhui : la date du jour
     */
    public void afficher(DateSimple aujourdhui) {
        String nomMatiere = "(aucune)";
        if (matiere != null) {
            nomMatiere = matiere.getNom();
        }
        System.out.println("  [" + id + "] " + nomMatiere + " le " + date.enTexte()
                + " à " + heure.enTexte() + " => dans " + joursRestants(aujourdhui) + " jour(s)");
    }
}
