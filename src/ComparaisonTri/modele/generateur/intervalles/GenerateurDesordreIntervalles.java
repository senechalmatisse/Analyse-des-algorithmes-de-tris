package ComparaisonTri.modele.generateur.intervalles;

import ComparaisonTri.modele.generateur.FormeDesordre;
import ComparaisonTri.modele.generateur.GenerateurImpl;
import ComparaisonTri.modele.generateur.RepartitionDesordre;

/**
 * Generateurs dont le desordre est reparti dans plusieurs intervalles (zones) de meme taille,
 * regulierement espaces dans le tableau. La repartition passee en parametre est ignoree.
 *
 * @see GenerateurImpl
 * @author Christopher Bird, Quentin Rondeau, Matisse Senechal, Universite de Caen Normandie, France
 */
public abstract class GenerateurDesordreIntervalles extends GenerateurImpl {

    /**
     * @param tailleTab   la taille du tableau.
     * @param desordre    le pourcentage d'elements deplaces.
     * @param forme       la forme du desordre.
     * @param graine      la graine du generateur pseudo-aleatoire.
     * @param nombreZones le nombre d'intervalles.
     */
    public GenerateurDesordreIntervalles(int tailleTab, int desordre, FormeDesordre forme, long graine, int nombreZones) {
        super(tailleTab, desordre, RepartitionDesordre.ZONES, forme, graine, nombreZones);
    }
}
