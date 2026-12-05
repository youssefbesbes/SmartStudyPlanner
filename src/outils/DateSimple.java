package outils;

/*
 * Classe DateSimple : représente une date (jour, mois, année).
 * Elle remplace les classes de dates de Java, qui ne sont pas au programme.
 * Elle sait vérifier sa validité (années bissextiles comprises), comparer deux dates,
 * compter les jours entre deux dates et trouver le jour de la semaine.
 */
public class DateSimple {

    private int jour;
    private int mois;
    private int annee;

    // Année de départ pour numéroter les jours : le 01/01/1900 porte le numéro 0.
    // Le 01/01/1900 était un lundi : cela sert à calculer le jour de la semaine.
    public static final int ANNEE_ORIGINE = 1900;

    /* Constructeur non paramétré : date par défaut 01/01/2000. */
    public DateSimple() {
        this(1, 1, 2000);
    }

    /*
     * Constructeur paramétré.
     * Paramètre j : le jour
     * Paramètre m : le mois
     * Paramètre a : l'année
     */
    public DateSimple(int j, int m, int a) {
        jour = j;
        mois = m;
        annee = a;
    }

    /*
     * Constructeur par copie : crée une nouvelle date identique à d.
     * Paramètre d : la date à copier
     */
    public DateSimple(DateSimple d) {
        this(d.jour, d.mois, d.annee);
    }

    // ---------------- Accesseurs ----------------

    public int getJour() {
        return jour;
    }

    public int getMois() {
        return mois;
    }

    public int getAnnee() {
        return annee;
    }

    public void setJour(int j) {
        jour = j;
    }

    public void setMois(int m) {
        mois = m;
    }

    public void setAnnee(int a) {
        annee = a;
    }

    // ---------------- Méthodes ----------------

    /*
     * Indique si une année est bissextile.
     * Règle : divisible par 4 mais pas par 100, ou bien divisible par 400.
     * Paramètre a : l'année
     * Retourne : true si a est bissextile
     */
    public static boolean estBissextile(int a) {
        return (a % 4 == 0 && a % 100 != 0) || (a % 400 == 0);
    }

    /*
     * Donne le nombre de jours d'un mois.
     * Paramètre m : le mois (1 à 12)
     * Paramètre a : l'année (pour février)
     * Retourne : le nombre de jours du mois, ou 0 si le mois est invalide
     */
    public static int nbJoursDuMois(int m, int a) {
        int nb;
        if (m < 1 || m > 12) {
            nb = 0;                       // mois invalide
        } else if (m == 2) {
            if (estBissextile(a)) {
                nb = 29;
            } else {
                nb = 28;
            }
        } else if (m == 4 || m == 6 || m == 9 || m == 11) {
            nb = 30;
        } else {
            nb = 31;
        }
        return nb;
    }

    /*
     * Vérifie que la date existe (ex. : 31/04 et 29/02/2027 sont invalides).
     * Retourne : true si la date est valide
     */
    public boolean estValide() {
        if (annee < ANNEE_ORIGINE || annee > 9999) {
            return false;
        }
        if (mois < 1 || mois > 12) {
            return false;
        }
        return jour >= 1 && jour <= nbJoursDuMois(mois, annee);
    }

    /*
     * Compare deux dates.
     * Paramètre d : l'autre date
     * Retourne : true si la date courante est strictement avant d
     */
    public boolean estAvant(DateSimple d) {
        if (annee != d.annee) {
            return annee < d.annee;
        }
        if (mois != d.mois) {
            return mois < d.mois;
        }
        return jour < d.jour;
    }

    /*
     * Teste l'égalité de deux dates (même principe que comparer() de la classe Point).
     * Paramètre d : l'autre date
     * Retourne : true si les deux dates sont identiques
     */
    public boolean estEgale(DateSimple d) {
        return jour == d.jour && mois == d.mois && annee == d.annee;
    }

    /*
     * Copie la date d dans la date courante (comme copier() de la classe Point).
     * Paramètre d : la date à copier
     */
    public void copier(DateSimple d) {
        jour = d.jour;
        mois = d.mois;
        annee = d.annee;
    }

    /*
     * Convertit la date en numéro de jour : nombre de jours écoulés depuis le 01/01/1900.
     * On additionne les jours des années complètes, puis des mois complets, puis les jours.
     * Retourne : le numéro du jour (0 pour le 01/01/1900)
     */
    public int nombreDeJoursDepuisOrigine() {
        int total = 0;
        // 1) les années complètes avant l'année de la date
        for (int a = ANNEE_ORIGINE; a < annee; a++) {
            if (estBissextile(a)) {
                total = total + 366;
            } else {
                total = total + 365;
            }
        }
        // 2) les mois complets avant le mois de la date
        for (int m = 1; m < mois; m++) {
            total = total + nbJoursDuMois(m, annee);
        }
        // 3) les jours du mois (le 1er du mois ajoute 0)
        total = total + (jour - 1);
        return total;
    }

    /*
     * Calcule le nombre de jours entre la date courante et la date d.
     * Paramètre d : la date d'arrivée
     * Retourne : le nombre de jours (négatif si d est avant la date courante)
     */
    public int joursJusqua(DateSimple d) {
        return d.nombreDeJoursDepuisOrigine() - nombreDeJoursDepuisOrigine();
    }

    /*
     * Calcule la date du lendemain (gère le changement de mois et d'année).
     * Retourne : une nouvelle date : le jour suivant
     */
    public DateSimple lendemain() {
        int j = jour + 1;
        int m = mois;
        int a = annee;
        if (j > nbJoursDuMois(m, a)) {
            j = 1;
            m = m + 1;
            if (m > 12) {
                m = 1;
                a = a + 1;
            }
        }
        return new DateSimple(j, m, a);
    }

    /*
     * Donne le jour de la semaine, à partir de la date de référence 01/01/1900 (un lundi).
     * Retourne : 0 = lundi, 1 = mardi, ..., 6 = dimanche
     */
    public int jourDeLaSemaine() {
        return nombreDeJoursDepuisOrigine() % 7;
    }

    /*
     * Donne le nom d'un jour de la semaine.
     * Paramètre numero : numéro du jour (0 = lundi ... 6 = dimanche)
     * Retourne : le nom du jour
     */
    public static String nomJour(int numero) {
        String[] noms = {"lundi", "mardi", "mercredi", "jeudi", "vendredi", "samedi", "dimanche"};
        if (numero < 0 || numero >= noms.length) {
            return "?";
        }
        return noms[numero];
    }

    /*
     * Construit le texte de la date au format jj/mm/aaaa.
     * Retourne : la date sous forme de chaîne
     */
    public String enTexte() {
        String texte = "";
        if (jour < 10) {
            texte = texte + "0";
        }
        texte = texte + jour + "/";
        if (mois < 10) {
            texte = texte + "0";
        }
        texte = texte + mois + "/" + annee;
        return texte;
    }

    /*
     * Saisit la date au clavier ; redemande tant que la date n'existe pas.
     */
    public void saisir() {
        boolean valide;
        do {
            jour = Clavier.lireEntier("  Jour : ");
            mois = Clavier.lireEntier("  Mois : ");
            annee = Clavier.lireEntier("  Année : ");
            valide = estValide();
            if (!valide) {
                System.out.println("  => Date invalide (jour impossible, mois incorrect ou année hors limites). Recommencez.");
            }
        } while (!valide);
    }

    /* Affiche la date au format jj/mm/aaaa. */
    public void afficher() {
        System.out.print(enTexte());
    }
}
