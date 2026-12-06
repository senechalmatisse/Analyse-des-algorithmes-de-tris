package ComparaisonTri.modele.algosTris;

import ComparaisonTri.modele.instrumentation.TableauInstrumente;

/**
 * Tri par casiers (pigeonhole sort).
 * <i>On prepare un casier par valeur possible entre le minimum et le maximum, on y range les
 * elements, puis on vide les casiers dans l'ordre.</i>
 * <p>
 * Ce n'est pas un tri par comparaisons : seules les 2(n-1) comparaisons au plus servant a trouver
 * le minimum et le maximum sont comptees. Son cout O(n + k), ou k est l'etendue des valeurs, ne
 * depend pas du desordre. Les elements (et non seulement les valeurs) sont deplaces, de facon
 * stable, via un tableau de sortie.
 * </p>
 *
 * @see TriImplementation
 */
public class PigeonholeSort extends TriImplementation {

    /** Nombre maximal de casiers (au-dela, la memoire necessaire est deraisonnable). */
    public static final int CASIERS_MAX = 1 << 24;

    public PigeonholeSort() {
        super(FicheAlgorithme.de("Tri par casiers", Famille.DISTRIBUTION)
                .stable(true).enPlace(false).adaptatif(false).comparatif(false)
                .complexites("O(n + k)", "O(n + k)", "O(n + k)")
                .memoire("O(n + k)")
                .description("Pr\u00e9pare une case par valeur possible (entre le minimum et le maximum), y d\u00e9pose chaque \u00e9l\u00e9ment, puis relit les cases dans l'ordre. Il ne compare jamais deux \u00e9l\u00e9ments, mais sa m\u00e9moire d\u00e9pend de l'\u00e9tendue k des valeurs."));
    }

    @Override
    protected void executer(TableauInstrumente t) {
        int n = t.taille();

        // 1. Recherche du minimum et du maximum
        int valeurMin = t.lire(0);
        int valeurMax = valeurMin;
        for (int i = 1; i < n; i++) {
            int v = t.lire(i);
            if (t.comparerValeurs(v, valeurMin) < 0) {
                valeurMin = v;
            } else if (t.comparerValeurs(v, valeurMax) > 0) {
                valeurMax = v;
            }
        }

        int base = t.cle(valeurMin);
        long etendue = (long) t.cle(valeurMax) - base + 1;
        if (etendue > CASIERS_MAX) {
            throw new IllegalArgumentException("Etendue des valeurs trop grande pour le tri par casiers : " + etendue);
        }
        int nombreCasiers = (int) etendue;

        // 2. Comptage du nombre d'elements par casier
        TableauInstrumente casiers = t.creerAuxiliaire(nombreCasiers);
        for (int i = 0; i < n; i++) {
            int c = t.cle(t.lire(i)) - base;
            casiers.ecrire(c, casiers.lire(c) + 1);
        }

        // 3. Position de depart de chaque casier dans le resultat (sommes prefixes)
        int somme = 0;
        for (int c = 0; c < nombreCasiers; c++) {
            int nombre = casiers.lire(c);
            casiers.ecrire(c, somme);
            somme += nombre;
        }

        // 4. Rangement des elements dans l'ordre des casiers (stable)
        TableauInstrumente sortie = t.creerAuxiliaire(n);
        for (int i = 0; i < n; i++) {
            int v = t.lire(i);
            int c = t.cle(v) - base;
            int position = casiers.lire(c);
            sortie.ecrire(position, v);
            casiers.ecrire(c, position + 1);
        }

        // 5. Recopie dans le tableau
        TableauInstrumente.copier(sortie, 0, t, 0, n);
    }
}
