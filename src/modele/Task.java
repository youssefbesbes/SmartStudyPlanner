package modele;

import outils.Clavier;
import outils.DateSimple;
import outils.Heure;

/*
 * Classe Task : représente une tâche académique (réviser un chapitre, faire un devoir...).
 * Une tâche contient une référence vers sa matière (Subject) et une date limite (DateSimple).
 * Le type, la priorité et l'état sont codés par des constantes entières.
 */
public class Task {

    // États d'avancement
    public static final int A_FAIRE = 1;
    public static final int EN_COURS = 2;
    public static final int TERMINEE = 3;

    // Niveaux de priorité
    public static final int BASSE = 1;
    public static final int MOYENNE = 2;
    public static final int HAUTE = 3;

    // Types de tâches
    public static final int REVISER_CHAPITRE = 1;
    public static final int REALISER_EXERCICE = 2;
    public static final int PREPARER_EXPOSE = 3;
    public static final int TERMINER_DEVOIR = 4;
    public static final int PREPARER_EXAMEN = 5;

    // Compteur commun à toutes les tâches : sert à générer les identifiants
    private static int compteur = 0;

    private int id;
    private String titre;
    private String description;
    private int type;
    private Subject matiere;
    private DateSimple dateLimite;
    private int dureeMinutes;   // durée estimée, en minutes
    private int priorite;
    private int etat;

    /* Constructeur non paramétré : tâche vide, à compléter avec saisir(). */
    public Task() {
        this("", "", REVISER_CHAPITRE, null, new DateSimple(), 60, MOYENNE);
    }

    /*
     * Constructeur paramétré : nouvelle tâche, à l'état « à faire ».
     * Paramètre titre : le titre
     * Paramètre description : la description
     * Paramètre type : le type de tâche (1 à 5)
     * Paramètre matiere : la matière concernée
     * Paramètre dateLimite : la date limite
     * Paramètre dureeMinutes : la durée estimée en minutes
     * Paramètre priorite : la priorité (1 à 3)
     */
    public Task(String titre, String description, int type, Subject matiere,
                DateSimple dateLimite, int dureeMinutes, int priorite) {
        compteur++;
        this.id = compteur;
        this.titre = titre;
        this.description = description;
        this.type = type;
        this.matiere = matiere;
        this.dateLimite = new DateSimple(dateLimite);
        this.dureeMinutes = dureeMinutes;
        this.priorite = priorite;
        this.etat = A_FAIRE;
    }

    /*
     * Constructeur par copie.
     * Paramètre t : la tâche à copier
     */
    public Task(Task t) {
        this.id = t.id;
        this.titre = t.titre;
        this.description = t.description;
        this.type = t.type;
        this.matiere = t.matiere;
        this.dateLimite = new DateSimple(t.dateLimite);
        this.dureeMinutes = t.dureeMinutes;
        this.priorite = t.priorite;
        this.etat = t.etat;
    }

    // ---------------- Accesseurs ----------------

    public int getId() {
        return id;
    }

    public String getTitre() {
        return titre;
    }

    public String getDescription() {
        return description;
    }

    public int getType() {
        return type;
    }

    public Subject getMatiere() {
        return matiere;
    }

    public DateSimple getDateLimite() {
        return dateLimite;
    }

    public int getDureeMinutes() {
        return dureeMinutes;
    }

    public int getPriorite() {
        return priorite;
    }

    public int getEtat() {
        return etat;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setType(int type) {
        this.type = type;
    }

    public void setMatiere(Subject matiere) {
        this.matiere = matiere;
    }

    public void setDateLimite(DateSimple dateLimite) {
        this.dateLimite = new DateSimple(dateLimite);
    }

    public void setDureeMinutes(int dureeMinutes) {
        this.dureeMinutes = dureeMinutes;
    }

    public void setPriorite(int priorite) {
        this.priorite = priorite;
    }

    public void setEtat(int etat) {
        this.etat = etat;
    }

    // ---------------- Méthodes ----------------

    /*
     * Vérifie la cohérence des informations de la tâche.
     * Retourne : true si le titre n'est pas vide, la matière existe, la date est valide,
     *         la durée est positive, et type / priorité / état sont dans leurs bornes
     */
    public boolean estValide() {
        return titre.length() > 0 && matiere != null && dateLimite.estValide()
                && dureeMinutes > 0
                && type >= REVISER_CHAPITRE && type <= PREPARER_EXAMEN
                && priorite >= BASSE && priorite <= HAUTE
                && etat >= A_FAIRE && etat <= TERMINEE;
    }

    /*
     * Indique si la tâche est terminée.
     * Retourne : true si l'état vaut TERMINEE
     */
    public boolean estTerminee() {
        return etat == TERMINEE;
    }

    /*
     * Indique si la tâche est en retard : non terminée et date limite dépassée.
     * Paramètre aujourdhui : la date du jour
     * Retourne : true si la tâche est en retard
     */
    public boolean estEnRetard(DateSimple aujourdhui) {
        return !estTerminee() && dateLimite.estAvant(aujourdhui);
    }

    /*
     * Donne le libellé d'un état.
     * Paramètre e : l'état (1 à 3)
     * Retourne : "à faire", "en cours" ou "terminée"
     */
    public static String libelleEtat(int e) {
        String libelle;
        switch (e) {
            case A_FAIRE: libelle = "à faire"; break;
            case EN_COURS: libelle = "en cours"; break;
            case TERMINEE: libelle = "terminée"; break;
            default: libelle = "?";
        }
        return libelle;
    }

    /* Retourne : le libellé de l'état de cette tâche */
    public String libelleEtat() {
        return libelleEtat(etat);
    }

    /*
     * Donne le libellé d'une priorité.
     * Paramètre p : la priorité (1 à 3)
     * Retourne : "basse", "moyenne" ou "haute"
     */
    public static String libellePriorite(int p) {
        String libelle;
        switch (p) {
            case BASSE: libelle = "basse"; break;
            case MOYENNE: libelle = "moyenne"; break;
            case HAUTE: libelle = "haute"; break;
            default: libelle = "?";
        }
        return libelle;
    }

    /* Retourne : le libellé de la priorité de cette tâche */
    public String libellePriorite() {
        return libellePriorite(priorite);
    }

    /*
     * Donne le libellé d'un type de tâche.
     * Paramètre t : le type (1 à 5)
     * Retourne : le texte du type
     */
    public static String libelleType(int t) {
        String libelle;
        switch (t) {
            case REVISER_CHAPITRE: libelle = "réviser un chapitre"; break;
            case REALISER_EXERCICE: libelle = "réaliser un exercice"; break;
            case PREPARER_EXPOSE: libelle = "préparer un exposé"; break;
            case TERMINER_DEVOIR: libelle = "terminer un devoir"; break;
            case PREPARER_EXAMEN: libelle = "préparer un examen"; break;
            default: libelle = "?";
        }
        return libelle;
    }

    /* Retourne : le libellé du type de cette tâche */
    public String libelleType() {
        return libelleType(type);
    }

    /*
     * Teste si deux tâches sont la même (même identifiant).
     * Paramètre t : l'autre tâche
     * Retourne : true si les identifiants sont égaux
     */
    public boolean estEgal(Task t) {
        return id == t.id;
    }

    /*
     * Saisit au clavier toutes les informations de la tâche, sauf la matière
     * (la matière est choisie par le menu, puis donnée avec setMatiere).
     */
    public void saisir() {
        titre = Clavier.lireChaineNonVide("  Titre : ");
        description = Clavier.lireChaine("  Description : ");
        System.out.println("  Types : 1 = réviser un chapitre, 2 = réaliser un exercice,");
        System.out.println("          3 = préparer un exposé, 4 = terminer un devoir, 5 = préparer un examen");
        type = Clavier.lireEntierEntre("  Type : ", 1, 5);
        dateLimite = Clavier.lireDate("  Date limite :");
        dureeMinutes = Clavier.lireEntierEntre("  Durée estimée (en minutes) : ", 1, 100000);
        priorite = Clavier.lireEntierEntre("  Priorité (1 = basse, 2 = moyenne, 3 = haute) : ", 1, 3);
    }

    /* Affiche la tâche sur deux lignes. */
    public void afficher() {
        String nomMatiere = "(aucune)";
        if (matiere != null) {
            nomMatiere = matiere.getNom();
        }
        System.out.println("  [" + id + "] " + titre + " (" + libelleType() + ") - " + nomMatiere);
        System.out.println("      limite : " + dateLimite.enTexte()
                + " | durée : " + Heure.dureeEnTexte(dureeMinutes)
                + " | priorité : " + libellePriorite()
                + " | état : " + libelleEtat());
        if (description.length() > 0) {
            System.out.println("      " + description);
        }
    }
}
