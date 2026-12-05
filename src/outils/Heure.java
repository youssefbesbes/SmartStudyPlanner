package outils;

/*
 * Classe Heure : représente une heure de la journée (heures, minutes).
 * Les durées, elles, sont de simples entiers en minutes.
 */
public class Heure {

    private int heures;
    private int minutes;

    /* Constructeur non paramétré : 00:00. */
    public Heure() {
        this(0, 0);
    }

    /*
     * Constructeur paramétré.
     * Paramètre h : les heures (0 à 23)
     * Paramètre m : les minutes (0 à 59)
     */
    public Heure(int h, int m) {
        heures = h;
        minutes = m;
    }

    /*
     * Constructeur par copie.
     * Paramètre h : l'heure à copier
     */
    public Heure(Heure h) {
        this(h.heures, h.minutes);
    }

    // ---------------- Accesseurs ----------------

    public int getHeures() {
        return heures;
    }

    public int getMinutes() {
        return minutes;
    }

    public void setHeures(int h) {
        heures = h;
    }

    public void setMinutes(int m) {
        minutes = m;
    }

    // ---------------- Méthodes ----------------

    /*
     * Vérifie que l'heure existe.
     * Retourne : true si 0 <= heures <= 23 et 0 <= minutes <= 59
     */
    public boolean estValide() {
        return heures >= 0 && heures <= 23 && minutes >= 0 && minutes <= 59;
    }

    /*
     * Convertit l'heure en nombre de minutes depuis minuit.
     * Retourne : le nombre de minutes (ex. : 18:30 donne 1110)
     */
    public int enMinutes() {
        return heures * 60 + minutes;
    }

    /*
     * Calcule l'heure obtenue en ajoutant m minutes (sans passer au jour suivant).
     * Paramètre m : le nombre de minutes à ajouter
     * Retourne : une nouvelle heure
     */
    public Heure ajouterMinutes(int m) {
        int total = enMinutes() + m;
        return new Heure(total / 60, total % 60);
    }

    /*
     * Compare deux heures.
     * Paramètre h : l'autre heure
     * Retourne : true si l'heure courante est strictement avant h
     */
    public boolean estAvant(Heure h) {
        return enMinutes() < h.enMinutes();
    }

    /*
     * Teste l'égalité de deux heures.
     * Paramètre h : l'autre heure
     * Retourne : true si les deux heures sont identiques
     */
    public boolean estEgale(Heure h) {
        return heures == h.heures && minutes == h.minutes;
    }

    /*
     * Copie l'heure h dans l'heure courante.
     * Paramètre h : l'heure à copier
     */
    public void copier(Heure h) {
        heures = h.heures;
        minutes = h.minutes;
    }

    /*
     * Construit le texte de l'heure au format hh:mm.
     * Retourne : l'heure sous forme de chaîne
     */
    public String enTexte() {
        String texte = "";
        if (heures < 10) {
            texte = texte + "0";
        }
        texte = texte + heures + ":";
        if (minutes < 10) {
            texte = texte + "0";
        }
        texte = texte + minutes;
        return texte;
    }

    /*
     * Transforme une durée en minutes en texte lisible (ex. : 150 donne "2h30").
     * Paramètre duree : la durée en minutes
     * Retourne : la durée sous forme de chaîne
     */
    public static String dureeEnTexte(int duree) {
        String texte = (duree / 60) + "h";
        int reste = duree % 60;
        if (reste < 10) {
            texte = texte + "0";
        }
        texte = texte + reste;
        return texte;
    }

    /* Saisit l'heure au clavier ; redemande tant qu'elle est invalide. */
    public void saisir() {
        boolean valide;
        do {
            heures = Clavier.lireEntier("  Heures (0-23) : ");
            minutes = Clavier.lireEntier("  Minutes (0-59) : ");
            valide = estValide();
            if (!valide) {
                System.out.println("  => Heure invalide. Recommencez.");
            }
        } while (!valide);
    }

    /* Affiche l'heure au format hh:mm. */
    public void afficher() {
        System.out.print(enTexte());
    }
}
