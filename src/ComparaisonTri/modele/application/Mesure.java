package ComparaisonTri.modele.application;

import ComparaisonTri.modele.donnees.ResultatMesure;

/**
 * Mesures d'efficacite disponibles pour comparer les algorithmes.
 */
public enum Mesure {

    /** Temps d'execution, en millisecondes. */
    TEMPS("Temps d'ex\u00e9cution", "ms", "tempsNs"),

    /** Nombre de comparaisons entre elements. */
    COMPARAISONS("Comparaisons", "", "comparaisons"),

    /** Lectures et ecritures, memoire auxiliaire comprise. */
    ACCES("Acc\u00e8s aux donn\u00e9es", "", "acces"),

    /** Ecritures dans le tableau (assignations). */
    ECRITURES("\u00c9critures (assignations)", "", "ecritures"),

    /** Lectures dans le tableau. */
    LECTURES("Lectures", "", "lectures");

    private final String libelle;
    private final String unite;
    private final String colonneCSV;

    Mesure(String libelle, String unite, String colonneCSV) {
        this.libelle = libelle;
        this.unite = unite;
        this.colonneCSV = colonneCSV;
    }

    /**
     * Valeur de la mesure pour un resultat (temps en millisecondes).
     *
     * @param resultat le resultat d'un tri.
     * @return la valeur.
     */
    public double de(ResultatMesure resultat) {
        switch (this) {
            case TEMPS:
                return resultat.getTempsNanosecondes() / 1e6;
            case COMPARAISONS:
                return resultat.getNombreComparaisons();
            case ACCES:
                return resultat.getAcces();
            case ECRITURES:
                return resultat.getEcritures();
            default:
                return resultat.getLectures();
        }
    }

    /** @return le libelle de la mesure. */
    public String getLibelle() {
        return libelle;
    }

    /** @return l'unite (vide pour un nombre d'operations). */
    public String getUnite() {
        return unite;
    }

    /**
     * Facteur de conversion de la colonne CSV vers l'unite affichee (le temps est stocke en
     * nanosecondes dans les fichiers de campagne et affiche en millisecondes).
     *
     * @return le facteur multiplicatif.
     */
    public double getFacteurCSV() {
        return this == TEMPS ? 1e-6 : 1.0;
    }

    /** @return le nom de la colonne correspondante dans le fichier CSV d'une campagne. */
    public String getColonneCSV() {
        return colonneCSV;
    }

    @Override
    public String toString() {
        return libelle;
    }
}
