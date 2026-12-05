package ComparaisonTri.modele.instrumentation;

/**
 * Compteurs des operations elementaires effectuees par un algorithme de tri.
 * <p>
 * Toutes les operations passent par un {@link TableauInstrumente} : il n'y a donc plus
 * de comptage "a la main" dans les algorithmes (source d'erreurs dans la version precedente,
 * ou certaines comparaisons n'etaient comptees que lorsqu'elles etaient vraies).
 * </p>
 * <ul>
 *   <li><b>comparaisons</b> : nombre de comparaisons entre deux elements (cles) ;</li>
 *   <li><b>lectures / ecritures</b> : acces au tableau a trier ;</li>
 *   <li><b>lectures / ecritures auxiliaires</b> : acces a la memoire de travail
 *       (tampon du tri fusion, casiers, compteurs du tri par base...).</li>
 * </ul>
 * Un echange compte pour 2 lectures et 2 ecritures.
 *
 * @author Christopher Bird, Quentin Rondeau, Matisse Senechal, Universite de Caen Normandie, France
 */
public final class Compteurs {

    long comparaisons;
    long lectures;
    long ecritures;
    long lecturesAux;
    long ecrituresAux;

    /** Cree des compteurs a zero. */
    public Compteurs() {
    }

    private Compteurs(long comparaisons, long lectures, long ecritures, long lecturesAux, long ecrituresAux) {
        this.comparaisons = comparaisons;
        this.lectures = lectures;
        this.ecritures = ecritures;
        this.lecturesAux = lecturesAux;
        this.ecrituresAux = ecrituresAux;
    }

    /** @return le nombre de comparaisons entre elements. */
    public long getComparaisons() {
        return comparaisons;
    }

    /** @return le nombre de lectures dans le tableau a trier. */
    public long getLectures() {
        return lectures;
    }

    /** @return le nombre d'ecritures (assignations) dans le tableau a trier. */
    public long getEcritures() {
        return ecritures;
    }

    /** @return le nombre de lectures dans la memoire auxiliaire. */
    public long getLecturesAuxiliaires() {
        return lecturesAux;
    }

    /** @return le nombre d'ecritures dans la memoire auxiliaire. */
    public long getEcrituresAuxiliaires() {
        return ecrituresAux;
    }

    /** @return le nombre d'acces (lectures + ecritures) au tableau a trier. */
    public long getAccesPrincipal() {
        return lectures + ecritures;
    }

    /** @return le nombre d'acces a la memoire auxiliaire. */
    public long getAccesAuxiliaires() {
        return lecturesAux + ecrituresAux;
    }

    /** @return le nombre total d'acces aux donnees (tableau + memoire auxiliaire). */
    public long getAccesTotal() {
        return lectures + ecritures + lecturesAux + ecrituresAux;
    }

    /** Remet tous les compteurs a zero. */
    public void reinitialiser() {
        comparaisons = 0;
        lectures = 0;
        ecritures = 0;
        lecturesAux = 0;
        ecrituresAux = 0;
    }

    /** @return une copie independante de ces compteurs. */
    public Compteurs copie() {
        return new Compteurs(comparaisons, lectures, ecritures, lecturesAux, ecrituresAux);
    }

    /**
     * Calcule la difference entre ces compteurs et un etat anterieur.
     *
     * @param avant l'etat des compteurs avant l'operation mesuree.
     * @return les compteurs de l'operation mesuree.
     */
    public Compteurs difference(Compteurs avant) {
        return new Compteurs(comparaisons - avant.comparaisons, lectures - avant.lectures,
                ecritures - avant.ecritures, lecturesAux - avant.lecturesAux,
                ecrituresAux - avant.ecrituresAux);
    }

    @Override
    public String toString() {
        return "comparaisons=" + comparaisons + ", lectures=" + lectures + ", ecritures=" + ecritures
                + ", lecturesAux=" + lecturesAux + ", ecrituresAux=" + ecrituresAux;
    }
}
