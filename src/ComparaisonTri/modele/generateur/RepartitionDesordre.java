package ComparaisonTri.modele.generateur;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Repartition du desordre : positions du tableau touchees par le desordre.
 *
 * @author Christopher Bird, Quentin Rondeau, Matisse Senechal, Universite de Caen Normandie, France
 */
public enum RepartitionDesordre {

    /** Un seul intervalle contigu au debut du tableau. */
    DEBUT("debut"),

    /** Un seul intervalle contigu centre dans le tableau. */
    MILIEU("milieu"),

    /** Un seul intervalle contigu a la fin du tableau. */
    FIN("fin"),

    /** Plusieurs intervalles contigus regulierement espaces. */
    ZONES("zones"),

    /** Positions tirees uniformement au hasard dans tout le tableau. */
    UNIFORME("uniforme");

    private final String code;

    RepartitionDesordre(String code) {
        this.code = code;
    }

    /** @return le code (debut, milieu, fin, zones, uniforme). */
    public String getCode() {
        return code;
    }

    /** @return vrai si le desordre est concentre dans un seul intervalle. */
    public boolean estUnIntervalle() {
        return this == DEBUT || this == MILIEU || this == FIN;
    }

    /**
     * Retrouve une repartition a partir de son code (casse et accents ignores).
     *
     * @param texte le code (ex : "debut", "Debut", "uniforme").
     * @return la repartition correspondante.
     * @throws IllegalArgumentException si le texte ne correspond a aucune repartition.
     */
    public static RepartitionDesordre depuis(String texte) {
        String t = normaliser(texte);
        for (RepartitionDesordre repartition : values()) {
            if (repartition.code.equals(t)) {
                return repartition;
            }
        }
        if (t.equals("intervalles") || t.equals("plusieurs")) {
            return ZONES;
        }
        if (t.equals("aleatoire") || t.equals("partout")) {
            return UNIFORME;
        }
        throw new IllegalArgumentException("Repartition inconnue : " + texte
                + " (valeurs possibles : debut, milieu, fin, zones, uniforme)");
    }

    /** Minuscules, sans accents ni espaces. */
    private static String normaliser(String texte) {
        String sansAccents = Normalizer.normalize(texte, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sansAccents.trim().toLowerCase(Locale.ROOT);
    }
}
