package ComparaisonTri.modele.generateur.intervalles.generateurDecroissant;

import ComparaisonTri.modele.generateur.FormeDesordre;
import ComparaisonTri.modele.generateur.GenerateurImpl;
import ComparaisonTri.modele.generateur.intervalles.GenerateurDesordreIntervalles;

/**
 * Plusieurs intervalles de desordre regulierement espaces ; les elements de chaque intervalle sont ranges en ordre decroissant.
 *
 * @see GenerateurDesordreIntervalles
 * @author Christopher Bird, Quentin Rondeau, Matisse Senechal, Universite de Caen Normandie, France
 */
public class GenerateurDesordreIntervallesDec extends GenerateurDesordreIntervalles {

    /**
     * Construit un generateur avec {@value GenerateurImpl#NOMBRE_ZONES_DEFAUT} intervalles et une graine aleatoire.
     * Comme il y a plusieurs intervalles, la repartition n'est pas utilisee.
     *
     * @param tailleTab   La taille du tableau a generer.
     * @param desordre    Le pourcentage de desordre.
     * @param repartition Ignoree (conservee pour compatibilite).
     */
    public GenerateurDesordreIntervallesDec(int tailleTab, int desordre, String repartition) {
        this(tailleTab, desordre, System.nanoTime(), GenerateurImpl.NOMBRE_ZONES_DEFAUT);
    }

    /**
     * @param tailleTab   La taille du tableau a generer.
     * @param desordre    Le pourcentage de desordre.
     * @param graine      La graine du generateur pseudo-aleatoire.
     * @param nombreZones Le nombre d'intervalles de desordre.
     */
    public GenerateurDesordreIntervallesDec(int tailleTab, int desordre, long graine, int nombreZones) {
        super(tailleTab, desordre, FormeDesordre.DECROISSANT, graine, nombreZones);
    }

    @Override
    public String getNomGen() {
        return "DesordreIntervallesDec";
    }
}
