package outils;

import java.util.Scanner;

/*
 * Classe Clavier : regroupe les méthodes statiques de saisie au clavier.
 * Un seul objet Scanner (attribut statique) est partagé par tout le programme :
 * créer plusieurs Scanner sur System.in peut faire perdre des lignes saisies.
 * Chaque méthode redemande la valeur (boucle do ... while) tant qu'elle est invalide.
 */
public class Clavier {

    // Scanner unique, commun à toute l'application (attribut de classe)
    private static Scanner sc = new Scanner(System.in);

    /*
     * Lit une ligne complète tapée au clavier.
     * Paramètre message : texte affiché avant la saisie
     * Retourne : la chaîne saisie
     */
    public static String lireChaine(String message) {
        System.out.print(message);
        return sc.nextLine();
    }

    /*
     * Lit une chaîne non vide (redemande tant que la chaîne est vide).
     * Paramètre message : texte affiché avant la saisie
     * Retourne : la chaîne saisie (non vide)
     */
    public static String lireChaineNonVide(String message) {
        String ch;
        do {
            ch = lireChaine(message);
            if (ch.length() == 0) {
                System.out.println("  => La saisie ne doit pas être vide.");
            }
        } while (ch.length() == 0);
        return ch;
    }

    /*
     * Vérifie qu'une chaîne représente un entier (chiffres, avec un signe - éventuel).
     * Paramètre ch : la chaîne à vérifier
     * Retourne : true si ch est un entier écrit correctement, false sinon
     */
    public static boolean estUnEntier(String ch) {
        if (ch.length() == 0) {
            return false;
        }
        int debut = 0;
        if (ch.charAt(0) == '-') {
            debut = 1;
        }
        if (debut == ch.length()) {   // la chaîne "-" seule n'est pas un entier
            return false;
        }
        // On limite à 9 chiffres pour rester dans les bornes d'un int
        if (ch.length() - debut > 9) {
            return false;
        }
        for (int i = debut; i < ch.length(); i++) {
            char c = ch.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }

    /*
     * Convertit une chaîne (déjà vérifiée par estUnEntier) en entier, chiffre par chiffre.
     * Paramètre ch : la chaîne à convertir
     * Retourne : la valeur entière
     */
    public static int convertirEnEntier(String ch) {
        int valeur = 0;
        int debut = 0;
        boolean negatif = false;
        if (ch.charAt(0) == '-') {
            negatif = true;
            debut = 1;
        }
        for (int i = debut; i < ch.length(); i++) {
            int chiffre = ch.charAt(i) - '0';   // '7' - '0' donne 7
            valeur = valeur * 10 + chiffre;
        }
        if (negatif) {
            valeur = -valeur;
        }
        return valeur;
    }

    /*
     * Lit un entier ; redemande tant que la saisie n'est pas un entier.
     * Paramètre message : texte affiché avant la saisie
     * Retourne : l'entier saisi
     */
    public static int lireEntier(String message) {
        String ch;
        boolean ok;
        do {
            ch = lireChaine(message);
            ok = estUnEntier(ch);
            if (!ok) {
                System.out.println("  => Veuillez taper un nombre entier.");
            }
        } while (!ok);
        return convertirEnEntier(ch);
    }

    /*
     * Lit un entier compris entre min et max (bornes incluses).
     * Paramètre message : texte affiché avant la saisie
     * Paramètre min : valeur minimale acceptée
     * Paramètre max : valeur maximale acceptée
     * Retourne : l'entier saisi, compris entre min et max
     */
    public static int lireEntierEntre(String message, int min, int max) {
        int n;
        do {
            n = lireEntier(message);
            if (n < min || n > max) {
                System.out.println("  => La valeur doit être entre " + min + " et " + max + ".");
            }
        } while (n < min || n > max);
        return n;
    }

    /*
     * Lit une date valide (jour, mois, année) ; redemande tant que la date est invalide.
     * Paramètre message : texte affiché avant la saisie
     * Retourne : la date saisie
     */
    public static DateSimple lireDate(String message) {
        System.out.println(message);
        DateSimple d = new DateSimple();
        d.saisir();
        return d;
    }

    /*
     * Lit une heure valide (heures, minutes) ; redemande tant que l'heure est invalide.
     * Paramètre message : texte affiché avant la saisie
     * Retourne : l'heure saisie
     */
    public static Heure lireHeure(String message) {
        System.out.println(message);
        Heure h = new Heure();
        h.saisir();
        return h;
    }
}
