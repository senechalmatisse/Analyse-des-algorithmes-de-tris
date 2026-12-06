package ComparaisonTri.modele.application;

import ComparaisonTri.modele.generateur.FormeDesordre;
import ComparaisonTri.modele.generateur.Generateur;
import ComparaisonTri.modele.generateur.GenerateurDesordre;
import ComparaisonTri.modele.generateur.GenerateurImpl;
import ComparaisonTri.modele.generateur.RepartitionDesordre;

/**
 * Description complete des tableaux a generer (objet valeur immuable).
 */
public final class ParametresTableau {

    /** Taille maximale acceptee par l'application. */
    public static final int TAILLE_MAX = 1_000_000;

    private final int taille;
    private final int quantite;
    private final RepartitionDesordre repartition;
    private final FormeDesordre forme;
    private final long graine;

    /**
     * @param taille      nombre d'elements (1 a {@value #TAILLE_MAX}).
     * @param quantite    pourcentage d'elements desordonnes (0 a 100).
     * @param repartition ou se trouve le desordre.
     * @param forme       comment les elements sont desordonnes.
     * @param graine      graine du generateur pseudo-aleatoire.
     */
    public ParametresTableau(int taille, int quantite, RepartitionDesordre repartition, FormeDesordre forme, long graine) {
        if (taille < 1 || taille > TAILLE_MAX) {
            throw new IllegalArgumentException("Le nombre d'\u00e9l\u00e9ments doit \u00eatre compris entre 1 et " + TAILLE_MAX + ".");
        }
        if (quantite < 0 || quantite > 100) {
            throw new IllegalArgumentException("La quantit\u00e9 de d\u00e9sordre doit \u00eatre comprise entre 0 et 100 %.");
        }
        if (repartition == null || forme == null) {
            throw new IllegalArgumentException("La r\u00e9partition et la forme du d\u00e9sordre sont obligatoires.");
        }
        this.taille = taille;
        this.quantite = quantite;
        this.repartition = repartition;
        this.forme = forme;
        this.graine = graine;
    }

    /** @return le nombre d'elements. */
    public int getTaille() {
        return taille;
    }

    /** @return le pourcentage d'elements desordonnes. */
    public int getQuantite() {
        return quantite;
    }

    /** @return la repartition du desordre. */
    public RepartitionDesordre getRepartition() {
        return repartition;
    }

    /** @return la forme du desordre. */
    public FormeDesordre getForme() {
        return forme;
    }

    /** @return la graine du generateur. */
    public long getGraine() {
        return graine;
    }

    /**
     * Cree et genere le tableau numero k (graine + k) : chaque numero donne un tableau different,
     * mais toujours le meme pour une graine donnee.
     *
     * @param numero numero du tableau (0, 1, 2...).
     * @return le generateur, dont le tableau est genere.
     */
    public Generateur generateur(int numero) {
        Generateur g = new GenerateurDesordre(taille, quantite, repartition, forme, graine + numero,
                GenerateurImpl.NOMBRE_ZONES_DEFAUT);
        g.generer();
        return g;
    }

    /**
     * Petit tableau d'apercu, avec le meme desordre mais une autre taille.
     *
     * @param tailleApercu nombre d'elements de l'apercu.
     * @return le tableau d'apercu.
     */
    public int[] apercu(int tailleApercu) {
        return new ParametresTableau(tailleApercu, quantite, repartition, forme, graine).generateur(0).getTableau();
    }

    /**
     * Copie avec une autre taille.
     *
     * @param nouvelleTaille la taille.
     * @return les nouveaux parametres.
     */
    public ParametresTableau avecTaille(int nouvelleTaille) {
        return new ParametresTableau(nouvelleTaille, quantite, repartition, forme, graine);
    }

    @Override
    public String toString() {
        return "n=" + taille + ", " + quantite + "%, " + repartition.getCode() + ", " + forme.getCode() + ", graine=" + graine;
    }
}
