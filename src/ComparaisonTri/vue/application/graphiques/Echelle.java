package ComparaisonTri.vue.application.graphiques;

import java.util.ArrayList;
import java.util.List;

/**
 * Echelle d'un axe (lineaire ou logarithmique) et choix de graduations lisibles.
 */
final class Echelle {

    private final double min;
    private final double max;
    private final boolean log;
    private final double[] graduations;

    private Echelle(double min, double max, boolean log, double[] graduations) {
        this.min = min;
        this.max = max;
        this.log = log;
        this.graduations = graduations;
    }

    /**
     * Echelle lineaire partant de zero (ou du minimum des donnees s'il est negatif).
     *
     * @param minDonnees plus petite valeur.
     * @param maxDonnees plus grande valeur.
     * @param nombreVise nombre de graduations souhaite.
     * @return l'echelle.
     */
    static Echelle lineaire(double minDonnees, double maxDonnees, int nombreVise) {
        double bas = Math.min(0, minDonnees);
        double haut = maxDonnees > bas ? maxDonnees : bas + 1;
        double pasBrut = (haut - bas) / nombreVise;
        double puissance = Math.pow(10, Math.floor(Math.log10(pasBrut)));
        double f = pasBrut / puissance;
        double pas = (f < 1.5 ? 1 : f < 3 ? 2 : f < 7 ? 5 : 10) * puissance;
        double debut = Math.floor(bas / pas) * pas;
        double fin = Math.ceil(haut / pas - 1e-9) * pas;
        List<Double> g = new ArrayList<>();
        for (double v = debut; v <= fin + pas / 2; v += pas) {
            g.add(Math.abs(v) < pas / 1e6 ? 0 : v);
        }
        return new Echelle(debut, fin, false, versTableau(g));
    }

    /**
     * Echelle lineaire ajustee aux donnees (abscisses), sans forcer le zero.
     *
     * @param minDonnees plus petite valeur.
     * @param maxDonnees plus grande valeur.
     * @return l'echelle.
     */
    static Echelle lineaireBornee(double minDonnees, double maxDonnees) {
        if (minDonnees >= 0 && minDonnees <= (maxDonnees - minDonnees) * 0.25) {
            return lineaire(0, maxDonnees, 6);
        }
        Echelle e = lineaire(0, maxDonnees - minDonnees, 6);
        double[] g = e.graduations();
        double pas = g.length > 1 ? g[1] - g[0] : 1;
        double debut = Math.floor(minDonnees / pas) * pas;
        double fin = Math.ceil(maxDonnees / pas) * pas;
        java.util.List<Double> liste = new ArrayList<>();
        for (double v = debut; v <= fin + pas / 2; v += pas) {
            liste.add(v);
        }
        return new Echelle(debut, fin > debut ? fin : debut + 1, false, versTableau(liste));
    }

    /**
     * Echelle logarithmique (puissances de 10).
     *
     * @param minPositif plus petite valeur strictement positive.
     * @param maxDonnees plus grande valeur.
     * @return l'echelle.
     */
    static Echelle logarithmique(double minPositif, double maxDonnees) {
        double bas = Math.floor(Math.log10(Math.max(minPositif, 1e-9)));
        double haut = Math.ceil(Math.log10(Math.max(maxDonnees, minPositif * 10)));
        if (haut <= bas) {
            haut = bas + 1;
        }
        List<Double> g = new ArrayList<>();
        int saut = (int) Math.max(1, Math.ceil((haut - bas) / 7));
        for (double e = bas; e <= haut; e += saut) {
            g.add(Math.pow(10, e));
        }
        return new Echelle(Math.pow(10, bas), Math.pow(10, haut), true, versTableau(g));
    }

    private static double[] versTableau(List<Double> liste) {
        double[] t = new double[liste.size()];
        for (int i = 0; i < t.length; i++) {
            t[i] = liste.get(i);
        }
        return t;
    }

    /**
     * Position relative d'une valeur sur l'axe.
     *
     * @param v la valeur.
     * @return 0 pour le minimum, 1 pour le maximum (NaN si la valeur ne peut pas etre placee).
     */
    double position(double v) {
        if (log) {
            if (v <= 0) {
                return Double.NaN;
            }
            return (Math.log10(v) - Math.log10(min)) / (Math.log10(max) - Math.log10(min));
        }
        return (v - min) / (max - min);
    }

    /** @return les graduations. */
    double[] graduations() {
        return graduations.clone();
    }

    /** @return vrai pour une echelle logarithmique. */
    boolean estLog() {
        return log;
    }

    /** @return le minimum de l'axe. */
    double min() {
        return min;
    }
}
