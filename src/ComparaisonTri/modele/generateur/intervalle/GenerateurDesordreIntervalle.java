package ComparaisonTri.modele.generateur.intervalle;

import ComparaisonTri.modele.generateur.FormeDesordre;
import ComparaisonTri.modele.generateur.GenerateurImpl;
import ComparaisonTri.modele.generateur.RepartitionDesordre;

/**
 * Generateurs dont le desordre est concentre dans un seul intervalle contigu,
 * situe au debut, au milieu ou a la fin du tableau.
 *
 * @see GenerateurImpl
 * @author Christopher Bird, Quentin Rondeau, Matisse Senechal, Universite de Caen Normandie, France
 */
public abstract class GenerateurDesordreIntervalle extends GenerateurImpl {

    /**
     * @param tailleTab   la taille du tableau.
     * @param desordre    le pourcentage d'elements deplaces.
     * @param repartition "debut", "milieu" ou "fin".
     * @param forme       la forme du desordre.
     * @param graine      la graine du generateur pseudo-aleatoire.
     */
    public GenerateurDesordreIntervalle(int tailleTab, int desordre, String repartition, FormeDesordre forme, long graine) {
        super(tailleTab, desordre, verifierRepartition(repartition), forme, graine, 1);
    }

    private static RepartitionDesordre verifierRepartition(String repartition) {
        RepartitionDesordre r = RepartitionDesordre.depuis(repartition);
        if (!r.estUnIntervalle()) {
            throw new IllegalArgumentException("Repartition invalide pour un seul intervalle : " + repartition
                    + " (debut, milieu ou fin)");
        }
        return r;
    }
}
