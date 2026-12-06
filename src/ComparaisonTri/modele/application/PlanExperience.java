package ComparaisonTri.modele.application;

/**
 * Experiences proposees par l'application.
 * <p>Les plans {@code quantite}, {@code repartition}, {@code taille} et {@code complet} sont ceux de
 * la campagne presentee dans le rapport ; {@code personnalisee} fait varier la quantite de
 * desordre pour une taille, une forme et une repartition choisies par l'utilisateur.</p>
 */
public enum PlanExperience {

    /** Decouverte : petits tableaux, toutes les formes de desordre. */
    RAPIDE("rapide", "Exp\u00e9rience rapide (d\u00e9couverte)",
            "Tableaux de 500 \u00e9l\u00e9ments, les 5 formes de d\u00e9sordre, avec 0 %, 10 % et 100 % de d\u00e9sordre.", 1.0),

    /** Courbe personnalisee : quantite de desordre de 0 a 100 %. */
    PERSONNALISEE("personnalisee", "Ma courbe : de 0 \u00e0 100 % de d\u00e9sordre",
            "Vous choisissez la taille, la forme et la r\u00e9partition du d\u00e9sordre ; la quantit\u00e9 de d\u00e9sordre varie de 0 \u00e0 100 % (10 niveaux).",
            -1),

    /** Effet de la quantite de desordre (rapport). */
    QUANTITE("quantite", "Effet de la quantit\u00e9 de d\u00e9sordre",
            "Tableaux de 5 000 \u00e9l\u00e9ments, 10 niveaux de d\u00e9sordre (0 \u00e0 100 %) pour chacune des 5 formes.", 27),

    /** Effet de la repartition du desordre (rapport). */
    REPARTITION("repartition", "Effet de la r\u00e9partition du d\u00e9sordre",
            "Tableaux de 5 000 \u00e9l\u00e9ments, d\u00e9sordre au d\u00e9but, au milieu, \u00e0 la fin, par zones ou partout, pour 5, 20 et 50 % de d\u00e9sordre.",
            35),

    /** Effet de la taille des tableaux (rapport). */
    TAILLE("taille", "Effet de la taille du tableau",
            "De 500 \u00e0 200 000 \u00e9l\u00e9ments, avec 1 %, 10 % et 100 % de d\u00e9sordre (les tris lents s'arr\u00eatent \u00e0 20 000 \u00e9l\u00e9ments).", 19),

    /** Les trois experiences du rapport. */
    COMPLET("complet", "Campagne compl\u00e8te du rapport",
            "Les trois exp\u00e9riences pr\u00e9c\u00e9dentes \u00e0 la suite : ce sont les mesures pr\u00e9sent\u00e9es dans le rapport.", 81);

    private final String code;
    private final String titre;
    private final String description;
    private final double secondesParGraine;

    PlanExperience(String code, String titre, String description, double secondesParGraine) {
        this.code = code;
        this.titre = titre;
        this.description = description;
        this.secondesParGraine = secondesParGraine;
    }

    /** @return le code du plan (colonne {@code experience} du fichier CSV). */
    public String getCode() {
        return code;
    }

    /** @return le titre affiche. */
    public String getTitre() {
        return titre;
    }

    /** @return la description affichee. */
    public String getDescription() {
        return description;
    }

    /** @return vrai si le plan depend des parametres choisis par l'utilisateur. */
    public boolean estPersonnalise() {
        return this == PERSONNALISEE;
    }

    /**
     * Duree indicative (mesuree sur un ordinateur a deux coeurs ; souvent moins sur une machine recente).
     *
     * @param graines nombre de tableaux par configuration.
     * @param taille  taille choisie (plan personnalise seulement).
     * @return la duree estimee en secondes.
     */
    public double dureeEstimee(int graines, int taille) {
        double preparation = 1.5;
        if (this == PERSONNALISEE) {
            // 10 niveaux de desordre ; les tris quadratiques ne sont plus mesures au-dela de 20 000 elements
            double parNiveau = taille <= ServiceCampagne.TAILLE_MAX_QUADRATIQUE ? 1.0e-4 * taille : 1.9e-5 * taille;
            return preparation + graines * 10 * parNiveau;
        }
        return preparation + graines * secondesParGraine;
    }

    /**
     * Retrouve un plan a partir de son code.
     *
     * @param code le code.
     * @return le plan, ou null.
     */
    public static PlanExperience depuis(String code) {
        for (PlanExperience p : values()) {
            if (p.code.equalsIgnoreCase(code)) {
                return p;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return titre;
    }
}
