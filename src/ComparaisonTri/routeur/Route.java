package ComparaisonTri.routeur;

/**
 * Ecrans de l'application (routes de navigation).
 */
public enum Route {
    /** Presentation du projet et acces rapide. */
    ACCUEIL("Accueil", "Pr\u00e9sentation du projet"),
    /** Comparaison des algorithmes sur un type de tableau. */
    COMPARER("Comparer", "Comparer les algorithmes sur vos donn\u00e9es"),
    /** Visualisation animee d'un tri (ou d'un duel). */
    VISUALISER("Voir un tri", "Regarder un tri en action, seul ou en duel"),
    /** Campagnes de mesures. */
    EXPERIMENTER("Exp\u00e9rimenter", "Mesurer l'effet du d\u00e9sordre"),
    /** Graphiques et figures des campagnes. */
    RESULTATS("R\u00e9sultats", "Courbes et figures des exp\u00e9riences"),
    /** Fiches des algorithmes. */
    ALGORITHMES("Algorithmes", "Fiche de chaque algorithme"),
    /** Tests automatiques du programme. */
    VERIFIER("V\u00e9rifier", "Tests automatiques du programme");

    private final String libelle;
    private final String description;

    Route(String libelle, String description) {
        this.libelle = libelle;
        this.description = description;
    }

    /** @return le libelle du menu. */
    public String getLibelle() {
        return libelle;
    }

    /** @return une description courte. */
    public String getDescription() {
        return description;
    }
}
