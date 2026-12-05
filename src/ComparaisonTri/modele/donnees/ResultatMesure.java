package ComparaisonTri.modele.donnees;

import java.util.Locale;

import org.json.simple.JSONObject;

import ComparaisonTri.modele.instrumentation.Compteurs;

/**
 * Resultat de la mesure d'un tri sur un tableau : compteurs d'operations et temps d'execution.
 *
 * @author Christopher Bird, Quentin Rondeau, Matisse Senechal, Universite de Caen Normandie, France
 */
public class ResultatMesure {

    private final String nomAlgo;
    private final long comparaisons;
    private final long lectures;
    private final long ecritures;
    private final long lecturesAux;
    private final long ecrituresAux;
    private final long tempsNanosecondes;
    private final boolean trie;

    /**
     * @param nomAlgo            l'identifiant de l'algorithme.
     * @param compteurs          les compteurs d'operations du tri.
     * @param tempsNanosecondes  le temps d'execution (mediane des repetitions), en nanosecondes.
     * @param trie               vrai si le resultat a ete verifie comme trie.
     */
    public ResultatMesure(String nomAlgo, Compteurs compteurs, long tempsNanosecondes, boolean trie) {
        this.nomAlgo = nomAlgo;
        this.comparaisons = compteurs.getComparaisons();
        this.lectures = compteurs.getLectures();
        this.ecritures = compteurs.getEcritures();
        this.lecturesAux = compteurs.getLecturesAuxiliaires();
        this.ecrituresAux = compteurs.getEcrituresAuxiliaires();
        this.tempsNanosecondes = tempsNanosecondes;
        this.trie = trie;
    }

    /** @return l'identifiant de l'algorithme. */
    public String getNomAlgo() {
        return nomAlgo;
    }

    /** @return le temps d'execution en secondes. */
    public double getTempsExecution() {
        return tempsNanosecondes / 1e9;
    }

    /** @return le temps d'execution en nanosecondes. */
    public long getTempsNanosecondes() {
        return tempsNanosecondes;
    }

    /** @return le nombre de comparaisons. */
    public long getNombreComparaisons() {
        return comparaisons;
    }

    /** @return le nombre d'assignations (ecritures dans le tableau), nom historique. */
    public long getNombreAssignations() {
        return ecritures;
    }

    /** @return le nombre de lectures dans le tableau. */
    public long getLectures() {
        return lectures;
    }

    /** @return le nombre d'ecritures dans le tableau. */
    public long getEcritures() {
        return ecritures;
    }

    /** @return le nombre de lectures en memoire auxiliaire. */
    public long getLecturesAuxiliaires() {
        return lecturesAux;
    }

    /** @return le nombre d'ecritures en memoire auxiliaire. */
    public long getEcrituresAuxiliaires() {
        return ecrituresAux;
    }

    /** @return le nombre total d'acces aux donnees (tableau + memoire auxiliaire). */
    public long getAcces() {
        return lectures + ecritures + lecturesAux + ecrituresAux;
    }

    /** @return vrai si le tableau obtenu est bien trie. */
    public boolean estTrie() {
        return trie;
    }

    /**
     * Convertit le resultat en objet JSON (format lu par les vues Python).
     *
     * @return l'objet JSON.
     */
    @SuppressWarnings("unchecked")
    public JSONObject versJSON() {
        JSONObject objet = new JSONObject();
        objet.put("tempsExecution", getTempsExecution());
        objet.put("comparaisons", comparaisons);
        objet.put("assignations", ecritures);
        objet.put("lectures", lectures);
        objet.put("ecritures", ecritures);
        objet.put("accesAuxiliaires", lecturesAux + ecrituresAux);
        objet.put("acces", getAcces());
        return objet;
    }

    /**
     * En-tete des colonnes produites par {@link #versCSV()}.
     *
     * @return l'en-tete CSV.
     */
    public static String enteteCSV() {
        return "comparaisons,lectures,ecritures,lecturesAux,ecrituresAux,acces,tempsNs,trie";
    }

    /**
     * Convertit le resultat en ligne CSV (sans le nom de l'algorithme).
     *
     * @return les valeurs separees par des virgules.
     */
    public String versCSV() {
        return String.format(Locale.ROOT, "%d,%d,%d,%d,%d,%d,%d,%s", comparaisons, lectures, ecritures,
                lecturesAux, ecrituresAux, getAcces(), tempsNanosecondes, trie ? "1" : "0");
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT, "%-24s comparaisons=%,d lectures=%,d ecritures=%,d aux=%,d temps=%.3f ms",
                nomAlgo, comparaisons, lectures, ecritures, lecturesAux + ecrituresAux, tempsNanosecondes / 1e6);
    }
}
