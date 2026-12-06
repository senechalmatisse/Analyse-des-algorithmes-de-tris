package ComparaisonTri.modele.algosTris;

import ComparaisonTri.modele.instrumentation.TableauInstrumente;

/**
 * Tri fusion (descendant, "top-down").
 * <i>On coupe le tableau en deux moities, on trie recursivement chaque moitie, puis on fusionne
 * les deux moities triees.</i>
 * <p>
 * Version "pure" : elle fusionne meme quand les deux moities sont deja dans l'ordre, elle n'est
 * donc pas adaptative (meme cout sur un tableau trie ou aleatoire, a la fusion pres). Comparer
 * avec {@link TriFusionNaturel} et {@link TimSort}, qui exploitent les sequences deja triees.
 * La memoire auxiliaire (n/2 cases) est allouee une seule fois.
 * </p>
 *
 * @see TriImplementation
 */
public class TriFusion extends TriImplementation {

    public TriFusion() {
        super(FicheAlgorithme.de("Tri fusion", Famille.FUSION)
                .stable(true).enPlace(false).adaptatif(false)
                .complexites("O(n log n)", "O(n log n)", "O(n log n)")
                .memoire("O(n)")
                .description("Coupe le tableau en deux moiti\u00e9s, trie chacune (r\u00e9cursivement), puis fusionne les deux moiti\u00e9s tri\u00e9es. Toujours en O(n log n) et stable, mais il a besoin d'un tableau auxiliaire."));
    }

    @Override
    protected void executer(TableauInstrumente t) {
        TableauInstrumente auxiliaire = t.creerAuxiliaire(t.taille() / 2 + 1);
        trierRecursif(t, auxiliaire, 0, t.taille());
    }

    private static void trierRecursif(TableauInstrumente t, TableauInstrumente aux, int debut, int fin) {
        if (fin - debut < 2) {
            return;
        }
        int milieu = (debut + fin) >>> 1;
        trierRecursif(t, aux, debut, milieu);
        trierRecursif(t, aux, milieu, fin);
        fusionner(t, aux, debut, milieu, fin);
    }

    /**
     * Fusionne les tranches triees [debut, milieu[ et [milieu, fin[ (fusion stable).
     * La tranche de gauche est copiee dans la memoire auxiliaire ; les elements de droite restants
     * a la fin sont deja a leur place.
     *
     * @param t      le tableau.
     * @param aux    memoire auxiliaire d'au moins (milieu - debut) cases.
     * @param debut  debut de la tranche de gauche.
     * @param milieu debut de la tranche de droite.
     * @param fin    fin (exclue) de la tranche de droite.
     */
    static void fusionner(TableauInstrumente t, TableauInstrumente aux, int debut, int milieu, int fin) {
        int longueurGauche = milieu - debut;
        TableauInstrumente.copier(t, debut, aux, 0, longueurGauche);

        int i = 0;
        int j = milieu;
        int k = debut;
        int valeurGauche = aux.lire(i);
        int valeurDroite = t.lire(j);

        while (true) {
            // Inegalite stricte : a egalite on prend a gauche, ce qui rend la fusion stable
            if (t.comparerValeurs(valeurDroite, valeurGauche) < 0) {
                t.ecrire(k++, valeurDroite);
                if (++j == fin) {
                    // Tranche de droite epuisee : on recopie le reste de la tranche de gauche
                    t.ecrire(k++, valeurGauche);
                    TableauInstrumente.copier(aux, i + 1, t, k, longueurGauche - i - 1);
                    return;
                }
                valeurDroite = t.lire(j);
            } else {
                t.ecrire(k++, valeurGauche);
                if (++i == longueurGauche) {
                    return;
                }
                valeurGauche = aux.lire(i);
            }
        }
    }
}
