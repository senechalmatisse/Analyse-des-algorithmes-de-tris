package ComparaisonTri.modele.algosTris;

import ComparaisonTri.modele.instrumentation.TableauInstrumente;

/**
 * Introsort (D. Musser, 1997), utilise par la bibliotheque standard C++ ({@code std::sort}).
 * <i>Un tri rapide (pivot mediane de 3) qui surveille sa profondeur de recursion : au-dela de
 * 2 log2(n), il bascule sur le tri par tas pour la partie concernee, ce qui garantit O(n log n)
 * dans le pire cas. Les petites partitions (au plus 16 elements) sont terminees par insertion.</i>
 * <p>
 * Corrections par rapport a la version precedente : la profondeur limite utilisait le logarithme
 * neperien au lieu du logarithme en base 2, il n'y avait pas de finition par insertion, et la
 * documentation evoquait a tort un "tri a bulles".
 * </p>
 *
 * @see TriImplementation
 */
public class Introsort extends TriImplementation {

    /** Taille en dessous de laquelle une partition est triee par insertion. */
    private static final int SEUIL_INSERTION = 16;

    public Introsort() {
        super(FicheAlgorithme.de("Introsort", Famille.PARTITION)
                .stable(false).adaptatif(false)
                .complexites("O(n log n)", "O(n log n)", "O(n log n)")
                .memoire("O(log n)")
                .description("Tri rapide (m\u00e9diane de 3) qui passe au tri par tas si la r\u00e9cursion devient trop profonde, et finit par un tri par insertion sur les petits morceaux. C'est le principe du tri de la biblioth\u00e8que standard C++."));
    }

    @Override
    protected void executer(TableauInstrumente t) {
        int n = t.taille();
        int profondeurMax = 2 * (31 - Integer.numberOfLeadingZeros(n)); // 2 * floor(log2(n))
        boucle(t, 0, n - 1, profondeurMax);
    }

    private static void boucle(TableauInstrumente t, int debut, int fin, int profondeur) {
        while (fin - debut + 1 > SEUIL_INSERTION) {
            if (profondeur == 0) {
                // Recursion trop profonde : garantie O(n log n) par le tri par tas
                TriParTas.trierPlage(t, debut, fin + 1);
                return;
            }
            profondeur--;

            int j = QuicksortMedianeDe3.partitionner(t, debut, fin);
            if (j - debut < fin - j - 1) {
                boucle(t, debut, j, profondeur);
                debut = j + 1;
            } else {
                boucle(t, j + 1, fin, profondeur);
                fin = j;
            }
        }
        TriParInsertion.trierPlage(t, debut, fin + 1);
    }
}
