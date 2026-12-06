package ComparaisonTri.modele.generateur;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Forme du desordre : maniere dont les elements selectionnes sont permutes entre eux.
 */
public enum FormeDesordre {

    /** Permutation aleatoire sans point fixe (derangement) : chaque element selectionne change de place. */
    MELANGE("mel", "melange"),

    /** Les elements selectionnes sont places en ordre decroissant (bloc inverse). */
    DECROISSANT("dec", "decroissant"),

    /** Alternance moitie haute / moitie basse ("dents de scie") : beaucoup de petites sequences. */
    ALTERNE("alt", "alterne"),

    /** Derangement a l'interieur de petits groupes consecutifs : petits deplacements seulement. */
    LOCAL("loc", "local"),

    /**
     * Elements "etrangers" : les positions choisies recoivent des valeurs tirees dans tout le tableau
     * (en ordre aleatoire), le reste demeurant trie. Modelise l'ajout de nouveaux enregistrements
     * au debut, au milieu ou a la fin d'un fichier deja trie.
     */
    EXTERIEUR("ext", "exterieur");

    private final String code;
    private final String nom;

    FormeDesordre(String code, String nom) {
        this.code = code;
        this.nom = nom;
    }

    /** @return le code court (mel, dec, alt, loc, ext). */
    public String getCode() {
        return code;
    }

    /** @return le nom complet. */
    public String getNom() {
        return nom;
    }

    /** @return le libelle en francais (accentue), pour l'affichage. */
    public String getLibelle() {
        switch (this) {
            case MELANGE:
                return "m\u00e9lange";
            case DECROISSANT:
                return "ordre d\u00e9croissant";
            case ALTERNE:
                return "alternance";
            case LOCAL:
                return "perturbation locale";
            default:
                return "\u00e9l\u00e9ments ext\u00e9rieurs";
        }
    }

    /**
     * Retrouve une forme a partir de son code ou de son nom (casse ignoree).
     *
     * @param texte code ("mel"), nom ("melange") ou nom de constante ("MELANGE").
     * @return la forme correspondante.
     * @throws IllegalArgumentException si le texte ne correspond a aucune forme.
     */
    public static FormeDesordre depuis(String texte) {
        String t = normaliser(texte);
        for (FormeDesordre forme : values()) {
            if (forme.code.equals(t) || forme.nom.equals(t) || forme.name().toLowerCase(Locale.ROOT).equals(t)) {
                return forme;
            }
        }
        if (t.equals("etranger") || t.equals("etrangers") || t.equals("insertion")) {
            return EXTERIEUR;
        }
        if (t.equals("inverse") || t.equals("decroissante")) {
            return DECROISSANT;
        }
        throw new IllegalArgumentException("Forme de desordre inconnue : " + texte
                + " (valeurs possibles : mel, dec, alt, loc, ext)");
    }

    /** Minuscules, sans accents ni espaces. */
    private static String normaliser(String texte) {
        String sansAccents = Normalizer.normalize(texte, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sansAccents.trim().toLowerCase(Locale.ROOT);
    }
}
