package outils;

/*
 * Classe Texte : méthodes statiques pour comparer des chaînes de caractères,
 * écrites à la main avec length() et charAt() (les méthodes de String vues en cours).
 */
public class Texte {

    /*
     * Compare deux caractères sans tenir compte des majuscules.
     * Dans le codage des caractères, une minuscule vaut la majuscule + ('a' - 'A'),
     * par exemple 'a' - 'A' = 32.
     * Paramètre c1 : le premier caractère
     * Paramètre c2 : le deuxième caractère
     * Retourne : true si c1 et c2 sont la même lettre (majuscule ou minuscule)
     */
    public static boolean memeLettre(char c1, char c2) {
        if (c1 == c2) {
            return true;
        }
        if (c1 >= 'A' && c1 <= 'Z' && c2 == c1 + ('a' - 'A')) {
            return true;
        }
        if (c2 >= 'A' && c2 <= 'Z' && c1 == c2 + ('a' - 'A')) {
            return true;
        }
        return false;
    }

    /*
     * Compare deux chaînes caractère par caractère, sans tenir compte des majuscules
     * (par exemple "Algorithmique" et "algorithmique" sont égales).
     * Paramètre ch1 : la première chaîne
     * Paramètre ch2 : la deuxième chaîne
     * Retourne : true si les deux chaînes sont égales
     */
    public static boolean sontEgales(String ch1, String ch2) {
        if (ch1.length() != ch2.length()) {
            return false;
        }
        for (int i = 0; i < ch1.length(); i++) {
            if (!memeLettre(ch1.charAt(i), ch2.charAt(i))) {
                return false;
            }
        }
        return true;
    }
}
