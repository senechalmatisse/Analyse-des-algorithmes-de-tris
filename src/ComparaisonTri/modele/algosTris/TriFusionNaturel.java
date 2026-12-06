package ComparaisonTri.modele.algosTris;

import ComparaisonTri.modele.instrumentation.TableauInstrumente;

/**
 * Tri fusion naturel.
 * <i>Au lieu de couper le tableau en moities arbitraires, on repere les sequences deja croissantes
 * ("monotonies" ou "runs") puis on les fusionne deux a deux, passe apres passe.</i>
 * <p>
 * Avec r sequences, le cout est O(n log r) : lineaire sur un tableau trie (r = 1). En revanche,
 * seules les sequences <b>croissantes</b> sont reconnues : un bloc decroissant compte pour autant
 * de sequences que d'elements (contrairement a {@link TimSort}, qui le retourne).
 * </p>
 *
 * @see TriImplementation
 */
public class TriFusionNaturel extends TriImplementation {

    public TriFusionNaturel() {
        super(FicheAlgorithme.de("Tri fusion naturel", Famille.FUSION)
                .stable(true).enPlace(false).adaptatif(true)
                .complexites("O(n)", "O(n log n)", "O(n log n)")
                .memoire("O(n)")
                .description("Rep\u00e8re les s\u00e9quences d\u00e9j\u00e0 croissantes du tableau puis les fusionne deux \u00e0 deux. Moins il y a de s\u00e9quences, moins il y a de travail : il profite du d\u00e9sordre faible."));
    }

    @Override
    protected void executer(TableauInstrumente t) {
        int n = t.taille();

        // 1. Reperage des sequences croissantes : bornes[0] = 0 < bornes[1] < ... < bornes[r] = n
        int[] bornes = new int[n + 1];
        int nombreBornes = 0;
        bornes[nombreBornes++] = 0;

        int precedent = t.lire(0);
        for (int i = 1; i < n; i++) {
            int courant = t.lire(i);
            if (t.comparerValeurs(precedent, courant) > 0) {
                bornes[nombreBornes++] = i;
            }
            precedent = courant;
        }
        bornes[nombreBornes] = n;
        int nombreSequences = nombreBornes;

        if (nombreSequences == 1) {
            return; // deja trie : n - 1 comparaisons seulement
        }

        // 2. Fusions successives des sequences voisines, deux a deux
        TableauInstrumente auxiliaire = t.creerAuxiliaire(n);
        while (nombreSequences > 1) {
            int nouveau = 0;
            int r = 0;
            for (; r + 1 < nombreSequences; r += 2) {
                TriFusion.fusionner(t, auxiliaire, bornes[r], bornes[r + 1], bornes[r + 2]);
                bornes[nouveau++] = bornes[r];
            }
            if (r < nombreSequences) {
                // Nombre impair de sequences : la derniere attend la passe suivante
                bornes[nouveau++] = bornes[r];
            }
            bornes[nouveau] = n;
            nombreSequences = nouveau;
        }
    }
}
