package ComparaisonTri.vue.application;

import java.util.HashMap;
import java.util.Map;

import ComparaisonTri.modele.algosTris.CatalogueTris;
import ComparaisonTri.modele.algosTris.Tri;
import ComparaisonTri.modele.generateur.FormeDesordre;
import ComparaisonTri.modele.generateur.RepartitionDesordre;

/**
 * Textes presentes a l'utilisateur pour les valeurs du modele (codes, identifiants...).
 */
public final class Libelles {

    private static final Map<String, String> ALGORITHMES = new HashMap<>();

    static {
        for (Tri t : CatalogueTris.tous()) {
            ALGORITHMES.put(t.getNomAlgo(), t.getFiche().getNomAffiche());
        }
    }

    private Libelles() {
    }

    /**
     * @param identifiant identifiant d'un algorithme (nom de sa classe).
     * @return son nom usuel.
     */
    public static String algorithme(String identifiant) {
        String nom = ALGORITHMES.get(identifiant);
        return nom == null ? identifiant : nom;
    }

    /**
     * @param forme une forme de desordre.
     * @return son libelle court.
     */
    public static String forme(FormeDesordre forme) {
        switch (forme) {
            case MELANGE:
                return "M\u00e9lang\u00e9s au hasard";
            case DECROISSANT:
                return "Rang\u00e9s \u00e0 l'envers";
            case ALTERNE:
                return "En dents de scie";
            case LOCAL:
                return "L\u00e9g\u00e8rement d\u00e9plac\u00e9s";
            default:
                return "Nouveaux \u00e9l\u00e9ments ins\u00e9r\u00e9s";
        }
    }

    /**
     * @param forme une forme de desordre.
     * @return son explication.
     */
    public static String explicationForme(FormeDesordre forme) {
        switch (forme) {
            case MELANGE:
                return "Les \u00e9l\u00e9ments choisis sont m\u00e9lang\u00e9s : chacun change de place.";
            case DECROISSANT:
                return "Les \u00e9l\u00e9ments choisis sont rang\u00e9s en ordre d\u00e9croissant.";
            case ALTERNE:
                return "Grands et petits \u00e9l\u00e9ments alternent, ce qui cr\u00e9e beaucoup de petites s\u00e9quences.";
            case LOCAL:
                return "Chaque \u00e9l\u00e9ment choisi reste pr\u00e8s de sa place (petits groupes voisins m\u00e9lang\u00e9s).";
            default:
                return "Les \u00e9l\u00e9ments choisis sont remplac\u00e9s par des valeurs venues de n'importe o\u00f9, "
                        + "comme de nouveaux enregistrements ajout\u00e9s \u00e0 un fichier d\u00e9j\u00e0 tri\u00e9.";
        }
    }

    /**
     * @param repartition une repartition du desordre.
     * @return son libelle.
     */
    public static String repartition(RepartitionDesordre repartition) {
        switch (repartition) {
            case DEBUT:
                return "Au d\u00e9but du tableau";
            case MILIEU:
                return "Au milieu du tableau";
            case FIN:
                return "\u00c0 la fin du tableau";
            case ZONES:
                return "Par zones";
            default:
                return "Partout dans le tableau";
        }
    }

    /**
     * @param dimension une dimension d'une campagne (taille, forme, repartition, desordre).
     * @return son libelle.
     */
    public static String dimension(String dimension) {
        switch (dimension) {
            case "taille":
                return "Nombre d'\u00e9l\u00e9ments";
            case "forme":
                return "Forme du d\u00e9sordre";
            case "repartition":
                return "R\u00e9partition du d\u00e9sordre";
            case "desordre":
                return "Quantit\u00e9 de d\u00e9sordre";
            default:
                return dimension;
        }
    }

    /**
     * @param dimension une dimension.
     * @param valeur    une valeur (code) de cette dimension.
     * @return le libelle de la valeur.
     */
    public static String valeur(String dimension, String valeur) {
        try {
            switch (dimension) {
                case "forme":
                    return forme(FormeDesordre.depuis(valeur));
                case "repartition":
                    return repartition(RepartitionDesordre.depuis(valeur));
                case "desordre":
                    return valeur + " %";
                case "taille":
                    return Formats.entier(Double.parseDouble(valeur)) + " \u00e9l\u00e9ments";
                default:
                    return valeur;
            }
        } catch (RuntimeException e) {
            return valeur;
        }
    }

    /**
     * @param code le code d'une experience (colonne {@code experience} d'un fichier de mesures).
     * @return son libelle.
     */
    public static String experience(String code) {
        switch (code) {
            case "quantite":
                return "Effet de la quantit\u00e9 de d\u00e9sordre";
            case "repartition":
                return "Effet de la r\u00e9partition du d\u00e9sordre";
            case "taille":
                return "Effet de la taille du tableau";
            case "rapide":
                return "Exp\u00e9rience rapide";
            case "personnalisee":
                return "Ma courbe (d\u00e9sordre de 0 \u00e0 100 %)";
            case "comparaison":
                return "Comparaison";
            default:
                return code;
        }
    }
}
