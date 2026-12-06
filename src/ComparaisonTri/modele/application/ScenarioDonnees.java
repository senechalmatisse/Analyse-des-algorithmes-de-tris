package ComparaisonTri.modele.application;

import ComparaisonTri.modele.generateur.FormeDesordre;
import ComparaisonTri.modele.generateur.RepartitionDesordre;

/**
 * Scenarios de donnees predefinis, pour choisir un desordre en un clic.
 */
public enum ScenarioDonnees {

    /** Tableau completement melange. */
    ALEATOIRE("Tableau compl\u00e8tement m\u00e9lang\u00e9", 100, RepartitionDesordre.UNIFORME, FormeDesordre.MELANGE),

    /** Quelques elements deplaces au hasard. */
    PRESQUE_TRIE("Presque tri\u00e9 (1 % d'\u00e9l\u00e9ments d\u00e9plac\u00e9s)", 1, RepartitionDesordre.UNIFORME, FormeDesordre.MELANGE),

    /** Fichier trie auquel on a ajoute de nouveaux elements a la fin. */
    AJOUTS_FIN("Tri\u00e9, avec 5 % de nouveaux \u00e9l\u00e9ments \u00e0 la fin", 5, RepartitionDesordre.FIN, FormeDesordre.EXTERIEUR),

    /** Petites perturbations : chaque element est proche de sa place. */
    PERTURBATIONS_LOCALES("Petites perturbations locales (30 %)", 30, RepartitionDesordre.UNIFORME, FormeDesordre.LOCAL),

    /** Debut du tableau a l'envers. */
    BLOC_INVERSE("D\u00e9but du tableau \u00e0 l'envers (20 %)", 20, RepartitionDesordre.DEBUT, FormeDesordre.DECROISSANT),

    /** Tableau deja trie. */
    TRIE("D\u00e9j\u00e0 tri\u00e9", 0, RepartitionDesordre.UNIFORME, FormeDesordre.MELANGE),

    /** Reglage libre. */
    PERSONNALISE("Personnalis\u00e9", -1, null, null);

    private final String libelle;
    private final int quantite;
    private final RepartitionDesordre repartition;
    private final FormeDesordre forme;

    ScenarioDonnees(String libelle, int quantite, RepartitionDesordre repartition, FormeDesordre forme) {
        this.libelle = libelle;
        this.quantite = quantite;
        this.repartition = repartition;
        this.forme = forme;
    }

    /** @return la quantite de desordre du scenario (-1 pour le scenario personnalise). */
    public int getQuantite() {
        return quantite;
    }

    /** @return la repartition du scenario (null pour le scenario personnalise). */
    public RepartitionDesordre getRepartition() {
        return repartition;
    }

    /** @return la forme du scenario (null pour le scenario personnalise). */
    public FormeDesordre getForme() {
        return forme;
    }

    /** @return vrai pour le scenario de reglage libre. */
    public boolean estPersonnalise() {
        return this == PERSONNALISE;
    }

    @Override
    public String toString() {
        return libelle;
    }
}
