package ComparaisonTri.modele.generateur.intervalle.generateurDecroissant;

import ComparaisonTri.modele.generateur.FormeDesordre;
import ComparaisonTri.modele.generateur.intervalle.GenerateurDesordreIntervalle;

/**
 * Un seul intervalle de desordre (debut, milieu ou fin) ; les elements de l'intervalle sont ranges en ordre decroissant.
 *
 * @see GenerateurDesordreIntervalle
 * @author Christopher Bird, Quentin Rondeau, Matisse Senechal, Universite de Caen Normandie, France
 */
public class GenerateurDesordreIntervalleDec extends GenerateurDesordreIntervalle {

    /**
     * Construit un generateur de tableau de taille "tailleTab" avec "desordre" % d'elements deplaces
     * dans un intervalle situe selon "repartition" (graine aleatoire).
     *
     * @param tailleTab   La taille du tableau a generer.
     * @param desordre    Le pourcentage de desordre.
     * @param repartition "debut", "milieu" ou "fin".
     */
    public GenerateurDesordreIntervalleDec(int tailleTab, int desordre, String repartition) {
        this(tailleTab, desordre, repartition, System.nanoTime());
    }

    /**
     * @param tailleTab   La taille du tableau a generer.
     * @param desordre    Le pourcentage de desordre.
     * @param repartition "debut", "milieu" ou "fin".
     * @param graine      La graine du generateur pseudo-aleatoire.
     */
    public GenerateurDesordreIntervalleDec(int tailleTab, int desordre, String repartition, long graine) {
        super(tailleTab, desordre, repartition, FormeDesordre.DECROISSANT, graine);
    }

    @Override
    public String getNomGen() {
        return "DesordreIntervalleDec";
    }
}
