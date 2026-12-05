package modele;

import outils.Clavier;
import outils.DateSimple;
import outils.Heure;

/*
 * Classe Availability : représente les disponibilités de l'étudiant.
 * Pour chacun des 7 jours de la semaine (0 = lundi ... 6 = dimanche), on garde
 * une plage horaire (début, fin) dans des tableaux statiques de 7 cases,
 * ainsi que le nombre maximal de minutes de révision par jour.
 */
public class Availability {

    public static final int NB_JOURS = 7;

    private Heure[] debut;           // heure de début de la plage, pour chaque jour
    private Heure[] fin;             // heure de fin de la plage, pour chaque jour
    private boolean[] disponible;    // true si l'étudiant révise ce jour-là
    private int maxMinutesParJour;   // nombre maximal de minutes de révision par jour

    /* Constructeur non paramétré : aucun jour disponible, maximum 2 h par jour. */
    public Availability() {
        debut = new Heure[NB_JOURS];
        fin = new Heure[NB_JOURS];
        disponible = new boolean[NB_JOURS];
        for (int i = 0; i < NB_JOURS; i++) {
            debut[i] = new Heure(0, 0);
            fin[i] = new Heure(0, 0);
            disponible[i] = false;
        }
        maxMinutesParJour = 120;
    }

    /*
     * Constructeur paramétré : chaque jour a la même plage horaire.
     * Paramètre debutCommun : l'heure de début pour tous les jours
     * Paramètre finCommune : l'heure de fin pour tous les jours
     * Paramètre maxMinutesParJour : le maximum de minutes de révision par jour
     */
    public Availability(Heure debutCommun, Heure finCommune, int maxMinutesParJour) {
        this();
        for (int i = 0; i < NB_JOURS; i++) {
            debut[i] = new Heure(debutCommun);
            fin[i] = new Heure(finCommune);
            disponible[i] = true;
        }
        this.maxMinutesParJour = maxMinutesParJour;
    }

    /*
     * Constructeur par copie.
     * Paramètre a : les disponibilités à copier
     */
    public Availability(Availability a) {
        this();
        for (int i = 0; i < NB_JOURS; i++) {
            debut[i] = new Heure(a.debut[i]);
            fin[i] = new Heure(a.fin[i]);
            disponible[i] = a.disponible[i];
        }
        maxMinutesParJour = a.maxMinutesParJour;
    }

    // ---------------- Accesseurs ----------------

    /*
     * Paramètre jour : numéro du jour (0 = lundi ... 6 = dimanche)
     * Retourne : l'heure de début de la plage de ce jour
     */
    public Heure getDebut(int jour) {
        return debut[jour];
    }

    /*
     * Paramètre jour : numéro du jour
     * Retourne : l'heure de fin de la plage de ce jour
     */
    public Heure getFin(int jour) {
        return fin[jour];
    }

    public int getMaxMinutesParJour() {
        return maxMinutesParJour;
    }

    /*
     * Modifie le maximum de minutes de révision par jour.
     * Paramètre max : le nouveau maximum (doit être > 0)
     * Retourne : true si la valeur est acceptée
     */
    public boolean setMaxMinutesParJour(int max) {
        if (max <= 0 || max > 24 * 60) {
            return false;
        }
        maxMinutesParJour = max;
        return true;
    }

    // ---------------- Méthodes ----------------

    /*
     * Définit la plage horaire d'un jour.
     * Paramètre jour : numéro du jour (0 à 6)
     * Paramètre h1 : heure de début
     * Paramètre h2 : heure de fin (doit être après h1)
     * Retourne : true si la plage est acceptée
     */
    public boolean definirJour(int jour, Heure h1, Heure h2) {
        if (jour < 0 || jour >= NB_JOURS) {
            return false;
        }
        if (!h1.estValide() || !h2.estValide() || !h1.estAvant(h2)) {
            return false;
        }
        debut[jour] = new Heure(h1);
        fin[jour] = new Heure(h2);
        disponible[jour] = true;
        return true;
    }

    /*
     * Rend un jour indisponible (pas de révision ce jour-là).
     * Paramètre jour : numéro du jour (0 à 6)
     */
    public void retirerJour(int jour) {
        if (jour >= 0 && jour < NB_JOURS) {
            disponible[jour] = false;
        }
    }

    /*
     * Paramètre jour : numéro du jour (0 à 6)
     * Retourne : true si l'étudiant est disponible ce jour-là
     */
    public boolean estDisponible(int jour) {
        return disponible[jour];
    }

    /*
     * Calcule le temps de révision utilisable un jour donné :
     * le plus petit entre la durée de la plage et le maximum quotidien.
     * Paramètre jour : numéro du jour (0 à 6)
     * Retourne : le nombre de minutes utilisables (0 si le jour n'est pas disponible)
     */
    public int minutesDisponibles(int jour) {
        if (!disponible[jour]) {
            return 0;
        }
        int plage = fin[jour].enMinutes() - debut[jour].enMinutes();
        if (plage < maxMinutesParJour) {
            return plage;
        }
        return maxMinutesParJour;
    }

    /* Saisit au clavier la plage horaire de chaque jour, puis le maximum quotidien. */
    public void saisir() {
        for (int i = 0; i < NB_JOURS; i++) {
            System.out.println("- " + DateSimple.nomJour(i) + " :");
            int rep = Clavier.lireEntierEntre("  Disponible ce jour ? (1 = oui, 0 = non) : ", 0, 1);
            if (rep == 1) {
                boolean ok;
                do {
                    Heure h1 = Clavier.lireHeure("  Heure de début :");
                    Heure h2 = Clavier.lireHeure("  Heure de fin :");
                    ok = definirJour(i, h1, h2);
                    if (!ok) {
                        System.out.println("  => L'heure de fin doit être après l'heure de début.");
                    }
                } while (!ok);
            } else {
                retirerJour(i);
            }
        }
        maxMinutesParJour = Clavier.lireEntierEntre("Nombre maximal de minutes de révision par jour : ", 1, 24 * 60);
    }

    /* Affiche les disponibilités de la semaine. */
    public void afficher() {
        System.out.println("Disponibilités (maximum " + Heure.dureeEnTexte(maxMinutesParJour) + " par jour) :");
        for (int i = 0; i < NB_JOURS; i++) {
            if (disponible[i]) {
                System.out.println("  " + DateSimple.nomJour(i) + " : " + debut[i].enTexte()
                        + " - " + fin[i].enTexte());
            } else {
                System.out.println("  " + DateSimple.nomJour(i) + " : pas de révision");
            }
        }
    }
}
