package ComparaisonTri.modele.algosTris;

import ComparaisonTri.modele.instrumentation.TableauInstrumente;

/**
 * Tri par base (radix sort LSD), base 256.
 * <i>On trie de facon stable selon l'octet de poids faible, puis selon le suivant, etc. Apres le
 * dernier passage, le tableau est trie. Chaque passage est un tri par denombrement sur 256 valeurs.</i>
 * <p>
 * Aucune comparaison entre elements : le cout O(d(n + 256)) ne depend que du nombre d'octets
 * utiles d, jamais du desordre. Les passages ou tous les elements ont le meme octet sont sautes
 * (ici 2 passages suffisent pour des valeurs inferieures a 65 536). Les entiers negatifs sont
 * geres en inversant le bit de signe.
 * </p>
 *
 * @see TriImplementation
 */
public class TriRadixLSD extends TriImplementation {

    private static final int BASE = 256;

    public TriRadixLSD() {
        super(FicheAlgorithme.de("Tri par base (LSD)", Famille.DISTRIBUTION)
                .stable(true).enPlace(false).adaptatif(false).comparatif(false)
                .complexites("O(d (n + b))", "O(d (n + b))", "O(d (n + b))")
                .memoire("O(n + b)")
                .description("Trie les nombres octet par octet, du poids faible au poids fort, par d\u00e9nombrement (256 cases). Il ne compare jamais deux \u00e9l\u00e9ments : son co\u00fbt ne d\u00e9pend pas du d\u00e9sordre."));
    }

    @Override
    protected void executer(TableauInstrumente t) {
        int n = t.taille();
        TableauInstrumente tampon = t.creerAuxiliaire(n);
        TableauInstrumente compteurs = t.creerAuxiliaire(BASE);

        for (int decalage = 0; decalage < 32; decalage += 8) {
            // 1. Denombrement des octets
            for (int c = 0; c < BASE; c++) {
                compteurs.ecrire(c, 0);
            }
            int premierChiffre = -1;
            for (int i = 0; i < n; i++) {
                int chiffre = chiffre(t.cle(t.lire(i)), decalage);
                if (i == 0) {
                    premierChiffre = chiffre;
                }
                compteurs.ecrire(chiffre, compteurs.lire(chiffre) + 1);
            }

            // Passage inutile : tous les elements ont le meme octet
            if (compteurs.lire(premierChiffre) == n) {
                continue;
            }

            // 2. Sommes prefixes : position de depart de chaque octet
            int somme = 0;
            for (int c = 0; c < BASE; c++) {
                int nombre = compteurs.lire(c);
                compteurs.ecrire(c, somme);
                somme += nombre;
            }

            // 3. Distribution stable dans le tampon puis recopie
            for (int i = 0; i < n; i++) {
                int v = t.lire(i);
                int chiffre = chiffre(t.cle(v), decalage);
                int position = compteurs.lire(chiffre);
                tampon.ecrire(position, v);
                compteurs.ecrire(chiffre, position + 1);
            }
            TableauInstrumente.copier(tampon, 0, t, 0, n);
        }
    }

    /** Octet de la cle (bit de signe inverse pour ordonner correctement les negatifs). */
    private static int chiffre(int cle, int decalage) {
        return ((cle ^ 0x80000000) >>> decalage) & 0xFF;
    }
}
