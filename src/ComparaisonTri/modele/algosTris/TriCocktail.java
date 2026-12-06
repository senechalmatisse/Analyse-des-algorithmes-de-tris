package ComparaisonTri.modele.algosTris;

import ComparaisonTri.modele.instrumentation.TableauInstrumente;

/**
 * Tri cocktail (shaker sort).
 * <i>Variante du tri a bulles qui alterne les passages de gauche a droite (le maximum remonte)
 * et de droite a gauche (le minimum descend). Cela regle le probleme des "tortues" : un petit
 * element situe en fin de tableau ne recule que d'une case par passe dans le tri a bulles.</i>
 * <p>Les bornes sont ramenees a la position du dernier echange de chaque passage.</p>
 *
 * @see TriImplementation
 */
public class TriCocktail extends TriImplementation {

    public TriCocktail() {
        super(FicheAlgorithme.de("Tri cocktail", Famille.ECHANGES)
                .stable(true).adaptatif(true).quadratique(true)
                .complexites("O(n)", "O(n^2)", "O(n^2)")
                .description("Variante du tri \u00e0 bulles qui alterne un passage de gauche \u00e0 droite et un passage de droite \u00e0 gauche. Les petits \u00e9l\u00e9ments situ\u00e9s \u00e0 la fin remontent ainsi beaucoup plus vite qu'avec le tri \u00e0 bulles."));
    }

    @Override
    protected void executer(TableauInstrumente t) {
        int debut = 0;
        int fin = t.taille() - 1;

        while (debut < fin) {
            // Passage de gauche a droite : le maximum de [debut, fin] arrive en fin
            int nouvelleFin = debut;
            for (int j = debut; j < fin; j++) {
                if (t.comparer(j, j + 1) > 0) {
                    t.echanger(j, j + 1);
                    nouvelleFin = j;
                }
            }
            fin = nouvelleFin;

            if (debut >= fin) {
                break;
            }

            // Passage de droite a gauche : le minimum de [debut, fin] arrive au debut
            int nouveauDebut = fin;
            for (int j = fin; j > debut; j--) {
                if (t.comparer(j - 1, j) > 0) {
                    t.echanger(j - 1, j);
                    nouveauDebut = j;
                }
            }
            debut = nouveauDebut;
        }
    }
}
