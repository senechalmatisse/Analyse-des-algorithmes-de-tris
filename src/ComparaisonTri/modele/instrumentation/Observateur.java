package ComparaisonTri.modele.instrumentation;

/**
 * Recoit les operations elementaires effectuees sur un {@link TableauInstrumente}.
 * <p>
 * Utilise par la visualisation : l'algorithme s'execute une seule fois, chaque operation est
 * enregistree (voir {@link TraceOperations}) puis rejouee pas a pas, en avant comme en arriere.
 * </p>
 *
 * @author Christopher Bird, Quentin Rondeau, Matisse Senechal, Universite de Caen Normandie, France
 */
public interface Observateur {

    /** Comparaison de deux elements : a et b sont les indices concernes (-1 si valeur deja lue). */
    int COMPARAISON = 0;

    /** Lecture d'une case du tableau a trier : a = indice. */
    int LECTURE = 1;

    /** Ecriture dans le tableau a trier : a = indice, b = ancienne valeur, c = nouvelle valeur. */
    int ECRITURE = 2;

    /** Echange de deux cases (2 lectures + 2 ecritures) : a et b = indices. */
    int ECHANGE = 3;

    /** Lecture dans la memoire auxiliaire : a = indice dans le tableau auxiliaire. */
    int LECTURE_AUX = 4;

    /** Ecriture dans la memoire auxiliaire : a = indice dans le tableau auxiliaire. */
    int ECRITURE_AUX = 5;

    /**
     * Notifie une operation elementaire.
     *
     * @param type le type d'operation (une des constantes de cette interface).
     * @param a    premier parametre (voir la constante).
     * @param b    deuxieme parametre (voir la constante).
     * @param c    troisieme parametre (voir la constante).
     */
    void evenement(int type, int a, int b, int c);
}
