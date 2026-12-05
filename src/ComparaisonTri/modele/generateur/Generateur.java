package ComparaisonTri.modele.generateur;

import java.util.List;

/**
 * L'interface definit les methodes d'un generateur de tableaux partiellement desordonnes.
 * <p>
 * Le desordre est decrit par trois parametres independants :
 * </p>
 * <ul>
 *   <li>la <b>quantite</b> ({@link #getDesordre()}) : pourcentage d'elements deplaces ;</li>
 *   <li>la <b>repartition</b> ({@link #getRepartition()}) : ou se trouvent ces elements
 *       (debut, milieu, fin, plusieurs zones, ou partout de facon uniforme) ;</li>
 *   <li>la <b>forme</b> ({@link #getForme()}) : comment ils sont permutes entre eux
 *       (melange, ordre decroissant, alternance, petits deplacements locaux, elements etrangers).</li>
 * </ul>
 * <p>Le tableau genere est toujours une permutation de 0, 1, ..., n-1 (pas de doublons).</p>
 *
 * @author Christopher Bird, Quentin Rondeau, Matisse Senechal, Universite de Caen Normandie, France
 */
public interface Generateur {

    /**
     * Recupere le tableau genere sous forme de liste (compatibilite).
     *
     * @return une copie du tableau genere.
     */
    List<Integer> getTab();

    /**
     * Recupere le tableau genere.
     *
     * @return une copie du tableau genere.
     */
    int[] getTableau();

    /**
     * Renvoie la taille du tableau.
     *
     * @return La taille du tableau.
     */
    int getTaille();

    /**
     * Renvoie la quantite de desordre : pourcentage d'elements deplaces.
     *
     * @return Le pourcentage de desordre dans le tableau.
     */
    int getDesordre();

    /**
     * Renvoie la repartition du desordre dans le tableau.
     *
     * @return le code de la repartition (debut, milieu, fin, zones, uniforme).
     */
    String getRepartition();

    /**
     * Renvoie la forme du desordre.
     *
     * @return le code de la forme (mel, dec, alt, loc, ext).
     */
    String getForme();

    /**
     * Renvoie la graine du generateur pseudo-aleatoire : meme graine = meme tableau.
     *
     * @return la graine.
     */
    long getGraine();

    /**
     * Renvoie le nom du generateur.
     *
     * @return Le nom du generateur.
     */
    String getNomGen();

    /**
     * Genere le tableau (deterministe pour une graine donnee).
     */
    void generer();

    /**
     * Renvoie les mesures de desordre du tableau genere (calculees a la demande).
     *
     * @return les mesures (inversions, sequences, Rem, Exc, Ham, Max).
     */
    MesuresDesordre getMesures();
}
