package ComparaisonTri.modele.algosTris;

/**
 * Proprietes theoriques d'un algorithme de tri (utilisees par l'interface, le README
 * et l'analyse des resultats).
 * <p>Construction fluide : {@code FicheAlgorithme.de("Tri fusion", Famille.FUSION).stable(true)...}</p>
 *
 * @author Christopher Bird, Quentin Rondeau, Matisse Senechal, Universite de Caen Normandie, France
 */
public final class FicheAlgorithme {

    private final String nomAffiche;
    private final Famille famille;
    private boolean stable;
    private boolean enPlace = true;
    private boolean adaptatif;
    private boolean comparatif = true;
    private boolean quadratique;
    private String meilleurCas = "?";
    private String casMoyen = "?";
    private String pireCas = "?";
    private String memoire = "O(1)";
    private String description = "";

    private FicheAlgorithme(String nomAffiche, Famille famille) {
        this.nomAffiche = nomAffiche;
        this.famille = famille;
    }

    /**
     * Commence la description d'un algorithme.
     *
     * @param nomAffiche nom lisible (ex : "Tri fusion").
     * @param famille    famille de l'algorithme.
     * @return la fiche a completer.
     */
    public static FicheAlgorithme de(String nomAffiche, Famille famille) {
        return new FicheAlgorithme(nomAffiche, famille);
    }

    /** @param valeur vrai si le tri conserve l'ordre des elements egaux. @return this */
    public FicheAlgorithme stable(boolean valeur) {
        this.stable = valeur;
        return this;
    }

    /** @param valeur vrai si le tri n'utilise qu'une memoire auxiliaire O(1) ou O(log n). @return this */
    public FicheAlgorithme enPlace(boolean valeur) {
        this.enPlace = valeur;
        return this;
    }

    /** @param valeur vrai si le cout diminue quand l'entree est presque triee. @return this */
    public FicheAlgorithme adaptatif(boolean valeur) {
        this.adaptatif = valeur;
        return this;
    }

    /** @param valeur vrai si le tri repose sur des comparaisons entre elements. @return this */
    public FicheAlgorithme comparatif(boolean valeur) {
        this.comparatif = valeur;
        return this;
    }

    /** @param valeur vrai si le cout moyen est quadratique (utile pour limiter les tailles). @return this */
    public FicheAlgorithme quadratique(boolean valeur) {
        this.quadratique = valeur;
        return this;
    }

    /**
     * @param meilleur complexite dans le meilleur cas.
     * @param moyen    complexite en moyenne.
     * @param pire     complexite dans le pire cas.
     * @return this
     */
    public FicheAlgorithme complexites(String meilleur, String moyen, String pire) {
        this.meilleurCas = meilleur;
        this.casMoyen = moyen;
        this.pireCas = pire;
        return this;
    }

    /** @param valeur memoire auxiliaire (ex : "O(n)"). @return this */
    public FicheAlgorithme memoire(String valeur) {
        this.memoire = valeur;
        return this;
    }

    /** @param valeur courte description du principe. @return this */
    public FicheAlgorithme description(String valeur) {
        this.description = valeur;
        return this;
    }

    /** @return le nom lisible. */
    public String getNomAffiche() {
        return nomAffiche;
    }

    /** @return la famille. */
    public Famille getFamille() {
        return famille;
    }

    /** @return vrai si le tri est stable. */
    public boolean estStable() {
        return stable;
    }

    /** @return vrai si le tri est en place. */
    public boolean estEnPlace() {
        return enPlace;
    }

    /** @return vrai si le tri est adaptatif. */
    public boolean estAdaptatif() {
        return adaptatif;
    }

    /** @return vrai si le tri est comparatif. */
    public boolean estComparatif() {
        return comparatif;
    }

    /** @return vrai si le cout moyen est quadratique. */
    public boolean estQuadratique() {
        return quadratique;
    }

    /** @return la complexite dans le meilleur cas. */
    public String getMeilleurCas() {
        return meilleurCas;
    }

    /** @return la complexite en moyenne. */
    public String getCasMoyen() {
        return casMoyen;
    }

    /** @return la complexite dans le pire cas. */
    public String getPireCas() {
        return pireCas;
    }

    /** @return la memoire auxiliaire. */
    public String getMemoire() {
        return memoire;
    }

    /** @return la description du principe. */
    public String getDescription() {
        return description;
    }
}
