package ComparaisonTri.modele.application;

import ComparaisonTri.modele.generateur.FormeDesordre;
import ComparaisonTri.modele.generateur.RepartitionDesordre;

/**
 * Une configuration d'experience : un type de tableau a mesurer avec tous les algorithmes.
 */
public final class ConfigurationExperience {

    private final String experience;
    private final int taille;
    private final FormeDesordre forme;
    private final RepartitionDesordre repartition;
    private final int desordre;
    private final long graineBase;

    /**
     * @param experience  le nom de l'experience (colonne {@code experience} du CSV).
     * @param taille      le nombre d'elements.
     * @param forme       la forme du desordre.
     * @param repartition la repartition du desordre.
     * @param desordre    la quantite de desordre, en pourcentage.
     * @param graineBase  graine du premier tableau (les suivants utilisent graineBase + 1, + 2...).
     */
    public ConfigurationExperience(String experience, int taille, FormeDesordre forme, RepartitionDesordre repartition,
                                   int desordre, long graineBase) {
        this.experience = experience;
        this.taille = taille;
        this.forme = forme;
        this.repartition = repartition;
        this.desordre = desordre;
        this.graineBase = graineBase;
    }

    /** @return le nom de l'experience. */
    public String getExperience() {
        return experience;
    }

    /** @return le nombre d'elements. */
    public int getTaille() {
        return taille;
    }

    /** @return la forme du desordre. */
    public FormeDesordre getForme() {
        return forme;
    }

    /** @return la repartition du desordre. */
    public RepartitionDesordre getRepartition() {
        return repartition;
    }

    /** @return la quantite de desordre en pourcentage. */
    public int getDesordre() {
        return desordre;
    }

    /** @return la graine du premier tableau. */
    public long getGraineBase() {
        return graineBase;
    }
}
