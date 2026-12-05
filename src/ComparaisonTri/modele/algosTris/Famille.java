package ComparaisonTri.modele.algosTris;

/**
 * Famille (principe de fonctionnement) d'un algorithme de tri.
 *
 * @author Christopher Bird, Quentin Rondeau, Matisse Senechal, Universite de Caen Normandie, France
 */
public enum Famille {

    /** Echanges d'elements voisins (ou a distance fixe) : bulles, cocktail, pair-impair, gnome, peigne. */
    ECHANGES("Tris par \u00e9changes"),

    /** Selection repetee du minimum ou du maximum : selection, cycle, tas, smoothsort. */
    SELECTION("Tris par s\u00e9lection"),

    /** Insertion dans une partie deja triee : insertion, insertion binaire, Shell. */
    INSERTION("Tris par insertion"),

    /** Fusion de sous-suites triees : fusion, fusion naturelle, Timsort. */
    FUSION("Tris par fusion"),

    /** Partition autour d'un pivot : quicksort et variantes, introsort. */
    PARTITION("Tris par partition"),

    /** Tris sans comparaison, par distribution des valeurs : casiers, base. */
    DISTRIBUTION("Tris par distribution");

    private final String libelle;

    Famille(String libelle) {
        this.libelle = libelle;
    }

    /** @return le libelle lisible de la famille. */
    public String getLibelle() {
        return libelle;
    }
}
