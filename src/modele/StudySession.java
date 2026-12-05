package modele;

import outils.DateSimple;
import outils.Heure;

/*
 * Classe StudySession : représente une séance de révision planifiée.
 * Une séance correspond à une partie (ou à la totalité) d'une tâche,
 * placée un jour donné, à une heure de début donnée, pour une durée donnée.
 */
public class StudySession {

    private Task tache;
    private DateSimple date;
    private Heure heureDebut;
    private int dureeMinutes;

    /* Constructeur non paramétré : séance vide. */
    public StudySession() {
        this(null, new DateSimple(), new Heure(), 0);
    }

    /*
     * Constructeur paramétré.
     * Paramètre tache : la tâche travaillée pendant la séance
     * Paramètre date : le jour de la séance
     * Paramètre heureDebut : l'heure de début
     * Paramètre dureeMinutes : la durée en minutes
     */
    public StudySession(Task tache, DateSimple date, Heure heureDebut, int dureeMinutes) {
        this.tache = tache;
        this.date = new DateSimple(date);
        this.heureDebut = new Heure(heureDebut);
        this.dureeMinutes = dureeMinutes;
    }

    /*
     * Constructeur par copie.
     * Paramètre s : la séance à copier
     */
    public StudySession(StudySession s) {
        this(s.tache, s.date, s.heureDebut, s.dureeMinutes);
    }

    // ---------------- Accesseurs ----------------

    public Task getTache() {
        return tache;
    }

    public DateSimple getDate() {
        return date;
    }

    public Heure getHeureDebut() {
        return heureDebut;
    }

    public int getDureeMinutes() {
        return dureeMinutes;
    }

    public void setTache(Task tache) {
        this.tache = tache;
    }

    public void setDate(DateSimple date) {
        this.date = new DateSimple(date);
    }

    public void setHeureDebut(Heure heureDebut) {
        this.heureDebut = new Heure(heureDebut);
    }

    public void setDureeMinutes(int dureeMinutes) {
        this.dureeMinutes = dureeMinutes;
    }

    // ---------------- Méthodes ----------------

    /*
     * Calcule l'heure de fin de la séance.
     * Retourne : l'heure de début + la durée
     */
    public Heure heureFin() {
        return heureDebut.ajouterMinutes(dureeMinutes);
    }

    /*
     * Teste si deux séances se chevauchent (même jour et intervalles qui se croisent).
     * Deux intervalles [d1, f1[ et [d2, f2[ se croisent si d1 < f2 et d2 < f1.
     * Paramètre s : l'autre séance
     * Retourne : true si les deux séances se chevauchent
     */
    public boolean chevauche(StudySession s) {
        if (!date.estEgale(s.date)) {
            return false;
        }
        int debut1 = heureDebut.enMinutes();
        int fin1 = debut1 + dureeMinutes;
        int debut2 = s.heureDebut.enMinutes();
        int fin2 = debut2 + s.dureeMinutes;
        return debut1 < fin2 && debut2 < fin1;
    }

    /* Affiche la séance sur une ligne. */
    public void afficher() {
        String texte = "    " + heureDebut.enTexte() + " - " + heureFin().enTexte()
                + " (" + Heure.dureeEnTexte(dureeMinutes) + ") : ";
        if (tache != null) {
            texte = texte + tache.getTitre();
            if (tache.getMatiere() != null) {
                texte = texte + " [" + tache.getMatiere().getNom() + "]";
            }
        }
        System.out.println(texte);
    }
}
