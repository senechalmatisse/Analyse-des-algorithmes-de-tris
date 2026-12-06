package ComparaisonTri.modele.algosTris;

import ComparaisonTri.modele.instrumentation.TableauInstrumente;

/**
 * Smoothsort (E. W. Dijkstra, 1981).
 * <i>Variante du tri par tas qui utilise une "foret" de tas de Leonardo (tailles L(k) = 1, 1, 3,
 * 5, 9, 15, 25, ... avec L(k) = L(k-1) + L(k-2) + 1) au lieu d'un unique tas binaire. Sur un
 * tableau deja trie, les racines sont deja dans le bon ordre et le tri devient lineaire, tout en
 * gardant un pire cas en O(n log n) et une memoire O(1).</i>
 * <p>
 * Remarque : la version precedente du projet ne construisait pas de tas de Leonardo ; elle
 * finissait par un tri par insertion qui faisait tout le travail (O(n^2)). Cette version suit
 * l'implementation classique ou la concatenation des tas est codee par un mot binaire (p, pshift).
 * </p>
 *
 * @see TriImplementation
 */
public class SmoothSort extends TriImplementation {

    /** Nombres de Leonardo representables sur 31 bits. */
    private static final int[] LEONARDO = {
        1, 1, 3, 5, 9, 15, 25, 41, 67, 109, 177, 287, 465, 753, 1219, 1973, 3193, 5167, 8361,
        13529, 21891, 35421, 57313, 92735, 150049, 242785, 392835, 635621, 1028457, 1664079,
        2692537, 4356617, 7049155, 11405773, 18454929, 29860703, 48315633, 78176337, 126491971,
        204668309, 331160281, 535828591, 866988873
    };

    public SmoothSort() {
        super(FicheAlgorithme.de("Smoothsort", Famille.SELECTION)
                .stable(false).adaptatif(true)
                .complexites("O(n)", "O(n log n)", "O(n log n)")
                .description("Tri par tas invent\u00e9 par Dijkstra, qui utilise une for\u00eat de tas de Leonardo. Il est aussi rapide que le tri par tas dans le pire cas, et devient presque lin\u00e9aire quand le tableau est d\u00e9j\u00e0 tri\u00e9."));
    }

    @Override
    protected void executer(TableauInstrumente t) {
        trier(t, 0, t.taille() - 1);
    }

    /**
     * Trie la tranche [lo, hi] (bornes incluses).
     */
    private static void trier(TableauInstrumente m, int lo, int hi) {
        int tete = lo;
        // p (decale de pshift) code les tailles des tas de la foret : bit k = tas de taille L(k)
        int p = 1;
        int pshift = 1;

        // Phase 1 : construction de la foret de tas de Leonardo de gauche a droite
        while (tete < hi) {
            if ((p & 3) == 3) {
                // Les deux derniers tas ont des ordres consecutifs : on les fusionne avec l'element
                tamiser(m, pshift, tete);
                p >>>= 2;
                pshift += 2;
            } else {
                // Nouvel arbre de taille 1
                if (LEONARDO[pshift - 1] >= hi - tete) {
                    // Ce tas a sa taille definitive : il faut ordonner les racines
                    ruisseler(m, p, pshift, tete, false);
                } else {
                    // Ce tas sera fusionne plus tard : il suffit qu'il soit un tas
                    tamiser(m, pshift, tete);
                }

                if (pshift == 1) {
                    p <<= 1;
                    pshift--;
                } else {
                    p <<= (pshift - 1);
                    pshift = 1;
                }
            }
            p |= 1;
            tete++;
        }

        ruisseler(m, p, pshift, tete, false);

        // Phase 2 : on retire les racines (maximums) de droite a gauche
        while (pshift != 1 || p != 1) {
            if (pshift <= 1) {
                // Tas de taille 1 : rien a faire
                int zeros = Integer.numberOfTrailingZeros(p & ~1);
                p >>>= zeros;
                pshift += zeros;
            } else {
                // Le tas se separe en deux sous-tas dont il faut reordonner les racines
                p <<= 2;
                p ^= 7;
                pshift -= 2;

                ruisseler(m, p >>> 1, pshift + 1, tete - LEONARDO[pshift] - 1, true);
                ruisseler(m, p, pshift, tete - 1, true);
            }
            tete--;
        }
    }

    /**
     * Tamisage classique dans un tas de Leonardo d'ordre pshift dont la racine est en tete.
     */
    private static void tamiser(TableauInstrumente m, int pshift, int tete) {
        int depart = tete;
        int valeur = m.lire(tete);

        while (pshift > 1) {
            int droit = tete - 1;
            int gauche = tete - 1 - LEONARDO[pshift - 2];
            int valeurGauche = m.lire(gauche);
            int valeurDroite = m.lire(droit);

            if (m.comparerValeurs(valeur, valeurGauche) >= 0 && m.comparerValeurs(valeur, valeurDroite) >= 0) {
                break;
            }

            if (m.comparerValeurs(valeurGauche, valeurDroite) >= 0) {
                m.ecrire(tete, valeurGauche);
                tete = gauche;
                pshift -= 1;
            } else {
                m.ecrire(tete, valeurDroite);
                tete = droit;
                pshift -= 2;
            }
        }

        if (tete != depart) {
            m.ecrire(tete, valeur);
        }
    }

    /**
     * Fait passer la racine du tas courant vers la gauche, de racine en racine ("trinkle"),
     * jusqu'a ce que les racines de la foret soient croissantes, puis la tamise.
     */
    private static void ruisseler(TableauInstrumente m, int p, int pshift, int tete, boolean fiable) {
        int depart = tete;
        int valeur = m.lire(tete);

        while (p != 1) {
            int beauFils = tete - LEONARDO[pshift];
            int valeurBeauFils = m.lire(beauFils);

            if (m.comparerValeurs(valeurBeauFils, valeur) <= 0) {
                break;
            }

            if (!fiable && pshift > 1) {
                int droit = tete - 1;
                int gauche = tete - 1 - LEONARDO[pshift - 2];
                if (m.comparerValeurs(m.lire(droit), valeurBeauFils) >= 0
                        || m.comparerValeurs(m.lire(gauche), valeurBeauFils) >= 0) {
                    break;
                }
            }

            m.ecrire(tete, valeurBeauFils);
            tete = beauFils;

            int zeros = Integer.numberOfTrailingZeros(p & ~1);
            p >>>= zeros;
            pshift += zeros;
            fiable = false;
        }

        if (!fiable) {
            if (tete != depart) {
                m.ecrire(tete, valeur);
            }
            tamiser(m, pshift, tete);
        }
    }
}
