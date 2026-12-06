package ComparaisonTri.vue.application;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

import ComparaisonTri.modele.application.Mesure;

/**
 * Mise en forme des nombres a la francaise (espaces entre les milliers, virgule decimale).
 */
public final class Formats {

    private static final char ESPACE = '\u00a0';

    private Formats() {
    }

    private static DecimalFormat format(String motif) {
        DecimalFormatSymbols s = DecimalFormatSymbols.getInstance(Locale.FRANCE);
        s.setGroupingSeparator(ESPACE);
        s.setDecimalSeparator(',');
        return new DecimalFormat(motif, s);
    }

    /**
     * @param n un entier.
     * @return l'entier avec separateurs de milliers (12 345 678).
     */
    public static String entier(double n) {
        return format("#,##0").format(n);
    }

    /**
     * @param x       un nombre.
     * @param decimales nombre de decimales.
     * @return le nombre avec separateurs de milliers et virgule.
     */
    public static String decimal(double x, int decimales) {
        StringBuilder motif = new StringBuilder("#,##0");
        if (decimales > 0) {
            motif.append('.');
            for (int i = 0; i < decimales; i++) {
                motif.append('0');
            }
        }
        return format(motif.toString()).format(x);
    }

    /**
     * Nombre avec trois chiffres significatifs environ (0,0123 ; 1,23 ; 123 ; 12 345).
     *
     * @param x un nombre.
     * @return le texte.
     */
    public static String significatif(double x) {
        double a = Math.abs(x);
        if (a == 0) {
            return "0";
        }
        if (a >= 100) {
            return entier(x);
        }
        if (a >= 10) {
            return decimal(x, 1);
        }
        if (a >= 1) {
            return decimal(x, 2);
        }
        int decimales = Math.min(6, 2 - (int) Math.floor(Math.log10(a)));
        return decimal(x, decimales);
    }

    /**
     * Forme compacte pour les axes (1,2 k ; 3,4 M ; 1,2 Md).
     *
     * @param x un nombre.
     * @return le texte.
     */
    public static String compact(double x) {
        double a = Math.abs(x);
        if (a >= 1e9) {
            return significatif(x / 1e9) + " Md";
        }
        if (a >= 1e6) {
            return significatif(x / 1e6) + " M";
        }
        if (a >= 1e4) {
            return significatif(x / 1e3) + " k";
        }
        return significatif(x);
    }

    /**
     * Graduation d'un axe : forme compacte sans zeros inutiles ("20 %", "2,5 M").
     *
     * @param x un nombre.
     * @return le texte.
     */
    public static String graduation(double x) {
        return compact(x).replaceAll("(,\\d*?)0+(?=\\D|$)", "$1").replaceAll(",(?=\\D|$)", "");
    }

    /**
     * Valeur d'une mesure, avec son unite.
     *
     * @param mesure la mesure.
     * @param valeur la valeur.
     * @return le texte (ex. "12 345" ou "1,23 ms").
     */
    public static String mesure(Mesure mesure, double valeur) {
        if (Double.isNaN(valeur)) {
            return "\u2014";
        }
        if (mesure == Mesure.TEMPS) {
            return significatif(valeur) + " ms";
        }
        return entier(valeur);
    }

    /**
     * Duree lisible ("45 s", "3 min 20 s", "1 h 05 min").
     *
     * @param secondes la duree.
     * @return le texte.
     */
    public static String duree(double secondes) {
        long s = Math.round(secondes);
        if (s < 60) {
            return Math.max(1, s) + " s";
        }
        if (s < 3600) {
            return (s / 60) + " min" + (s % 60 == 0 ? "" : " " + String.format("%02d", s % 60) + " s");
        }
        return (s / 3600) + " h " + String.format("%02d", (s % 3600) / 60) + " min";
    }

    /**
     * Duree approximative pour une estimation ("moins d'une minute", "environ 5 min").
     *
     * @param secondes la duree estimee.
     * @return le texte.
     */
    public static String dureeApprox(double secondes) {
        if (secondes < 50) {
            return "moins d'une minute";
        }
        if (secondes < 3000) {
            return "environ " + Math.max(1, Math.round(secondes / 60)) + " min";
        }
        double h = secondes / 3600;
        return "environ " + (h < 10 ? decimal(h, 1) : entier(h)) + " h";
    }
}
