package ComparaisonTri.modele.algosTris;

import java.util.Arrays;

import ComparaisonTri.modele.instrumentation.TableauInstrumente;

/**
 * Tri rapide (quicksort), version "naive" : partition de Lomuto avec le dernier element pour pivot.
 * <i>On place le pivot a sa position finale en rangeant a sa gauche les elements plus petits et a sa
 * droite les plus grands, puis on trie les deux parties.</i>
 * <p>
 * Cette version est conservee volontairement : sur un tableau deja (presque) trie, le pivot est
 * toujours le maximum, les partitions sont completement desequilibrees et le cout devient
 * quadratique. C'est l'exemple type d'algorithme dont l'efficacite se <b>degrade</b> quand le
 * desordre diminue. Voir {@link QuicksortMedianeDe3} et {@link Introsort} pour les remedes.
 * Une pile explicite evite tout debordement de la pile d'appels.
 * </p>
 *
 * @see TriImplementation
 */
public class Quicksort extends TriImplementation {

    public Quicksort() {
        super(FicheAlgorithme.de("Quicksort (pivot = dernier)", Famille.PARTITION)
                .stable(false).adaptatif(false)
                .complexites("O(n log n)", "O(n log n)", "O(n^2) (tableau tri\u00e9 !)")
                .memoire("O(log n) \u00e0 O(n)")
                .description("Choisit un pivot (ici le dernier \u00e9l\u00e9ment), place les plus petits \u00e0 gauche et les plus grands \u00e0 droite, puis recommence de chaque c\u00f4t\u00e9. Tr\u00e8s rapide en moyenne, mais catastrophique sur un tableau d\u00e9j\u00e0 tri\u00e9 avec ce choix de pivot."));
    }

    @Override
    protected void executer(TableauInstrumente t) {
        // Pile explicite des sous-tableaux [debut, fin] restant a trier
        int[] pile = new int[64];
        int sommet = 0;
        pile[sommet++] = 0;
        pile[sommet++] = t.taille() - 1;

        while (sommet > 0) {
            int fin = pile[--sommet];
            int debut = pile[--sommet];

            if (debut < fin) {
                int indicePivot = partitionner(t, debut, fin);

                if (sommet + 4 > pile.length) {
                    pile = Arrays.copyOf(pile, pile.length * 2);
                }
                if (indicePivot - 1 > debut) {
                    pile[sommet++] = debut;
                    pile[sommet++] = indicePivot - 1;
                }
                if (indicePivot + 1 < fin) {
                    pile[sommet++] = indicePivot + 1;
                    pile[sommet++] = fin;
                }
            }
        }
    }

    /**
     * Partition de Lomuto autour du dernier element.
     *
     * @return l'indice final du pivot.
     */
    private static int partitionner(TableauInstrumente t, int debut, int fin) {
        int pivot = t.lire(fin);
        int i = debut - 1;

        for (int j = debut; j < fin; j++) {
            // t[j] <= pivot ?
            if (t.comparerAvec(j, pivot) <= 0) {
                i++;
                if (i != j) {
                    t.echanger(i, j);
                }
            }
        }

        if (i + 1 != fin) {
            t.echanger(i + 1, fin);
        }
        return i + 1;
    }
}
