package ComparaisonTri.modele.generateur;

/**
 * Generateur parametrable : toute combinaison quantite x repartition x forme.
 * <p>Exemple : 20 % d'elements, repartis uniformement, melanges :</p>
 * <pre>
 *   Generateur g = new GenerateurDesordre(10000, 20, RepartitionDesordre.UNIFORME, FormeDesordre.MELANGE, 42L);
 *   g.generer();
 *   int[] tableau = g.getTableau();
 * </pre>
 *
 * @see GenerateurImpl
 * @author Christopher Bird, Quentin Rondeau, Matisse Senechal, Universite de Caen Normandie, France
 */
public class GenerateurDesordre extends GenerateurImpl {

    /**
     * @param tailleTab   la taille du tableau.
     * @param desordre    le pourcentage d'elements deplaces (0 a 100).
     * @param repartition la repartition du desordre.
     * @param forme       la forme du desordre.
     * @param graine      la graine du generateur pseudo-aleatoire.
     * @param nombreZones le nombre de zones (repartition "zones").
     */
    public GenerateurDesordre(int tailleTab, int desordre, RepartitionDesordre repartition, FormeDesordre forme,
                              long graine, int nombreZones) {
        super(tailleTab, desordre, repartition, forme, graine, nombreZones);
    }

    /**
     * Comme le constructeur complet, avec {@value GenerateurImpl#NOMBRE_ZONES_DEFAUT} zones.
     *
     * @param tailleTab   la taille du tableau.
     * @param desordre    le pourcentage d'elements deplaces (0 a 100).
     * @param repartition la repartition du desordre.
     * @param forme       la forme du desordre.
     * @param graine      la graine du generateur pseudo-aleatoire.
     */
    public GenerateurDesordre(int tailleTab, int desordre, RepartitionDesordre repartition, FormeDesordre forme,
                              long graine) {
        this(tailleTab, desordre, repartition, forme, graine, NOMBRE_ZONES_DEFAUT);
    }

    @Override
    public String getNomGen() {
        String code = FORME.getCode();
        return "Desordre" + Character.toUpperCase(code.charAt(0)) + code.substring(1);
    }
}
