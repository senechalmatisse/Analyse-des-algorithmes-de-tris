package ComparaisonTri.modele.generateur;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * <p>
 * Base commune des generateurs : on part du tableau trie 0, 1, ..., n-1, on choisit
 * k = floor(n x desordre / 100) positions selon la <b>repartition</b>, puis on permute les valeurs
 * de ces positions selon la <b>forme</b> du desordre.
 * </p>
 * <ul>
 *  <li>melange : derangement aleatoire, chacun des k elements quitte sa place (Ham = k) ;</li>
 *  <li>decroissant : les k elements sont ranges en ordre decroissant ;</li>
 *  <li>alterne : moitie haute et moitie basse alternees (grand, petit, grand, petit...) ;</li>
 *  <li>local : derangement dans des blocs d'au plus {@value #TAILLE_GROUPE_LOCAL} cases voisines
 *      (chaque element ne bouge que de quelques places) ; en repartition uniforme, ce sont des blocs
 *      entiers qui sont tires au hasard ;</li>
 *  <li>exterieur : les k positions recoivent k valeurs tirees dans tout le tableau, en ordre aleatoire,
 *      les autres valeurs restant triees (ajout d'elements "etrangers" a une suite triee). C'est la seule
 *      forme pour laquelle la position du bloc (debut, milieu, fin) change le desordre intrinseque.</li>
 * </ul>
 * <p>
 * Corrections par rapport a la version precedente : le tableau est toujours une permutation
 * (l'ancien algorithme produisait des doublons), le melange ne peut plus laisser d'element a sa place,
 * et une graine rend chaque tableau reproductible.
 * </p>
 *
 * @see Generateur
 * @author Christopher Bird, Quentin Rondeau, Matisse Senechal, Universite de Caen Normandie, France
 */
public abstract class GenerateurImpl implements Generateur {

    /** Taille des groupes pour la forme "local". */
    public static final int TAILLE_GROUPE_LOCAL = 8;

    /** Nombre de zones par defaut pour la repartition "zones". */
    public static final int NOMBRE_ZONES_DEFAUT = 4;

    /** Tableau genere. */
    protected int[] tab;

    /** Taille du tableau, pourcentage de desordre et nombre d'elements a desordonner. */
    protected final int TAILLE, DESORDRE, NB_ELEMENTS_A_DESORDONNER;

    /** Repartition et forme du desordre. */
    protected final RepartitionDesordre REPARTITION;
    protected final FormeDesordre FORME;

    /** Nombre de zones (repartition "zones" uniquement). */
    protected final int NOMBRE_ZONES;

    private final long graine;
    private MesuresDesordre mesures;

    /**
     * @param tailleTab   la taille du tableau (au moins 1).
     * @param desordre    le pourcentage d'elements a deplacer (0 a 100).
     * @param repartition la repartition du desordre.
     * @param forme       la forme du desordre.
     * @param graine      la graine du generateur pseudo-aleatoire.
     * @param nombreZones le nombre de zones (repartition "zones").
     */
    protected GenerateurImpl(int tailleTab, int desordre, RepartitionDesordre repartition, FormeDesordre forme,
                             long graine, int nombreZones) {
        if (tailleTab < 1) {
            throw new IllegalArgumentException("La taille du tableau doit etre strictement positive : " + tailleTab);
        }
        if (desordre < 0 || desordre > 100) {
            throw new IllegalArgumentException("Le pourcentage de desordre doit etre compris entre 0 et 100 : " + desordre);
        }
        if (nombreZones < 1) {
            throw new IllegalArgumentException("Le nombre de zones doit etre au moins 1 : " + nombreZones);
        }
        this.TAILLE = tailleTab;
        this.DESORDRE = desordre;
        this.REPARTITION = repartition;
        this.FORME = forme;
        this.graine = graine;
        this.NOMBRE_ZONES = nombreZones;
        this.NB_ELEMENTS_A_DESORDONNER = (int) (tailleTab * (desordre / 100.0));
        this.tab = new int[0];
    }

    @Override
    public List<Integer> getTab() {
        List<Integer> liste = new ArrayList<>(tab.length);
        for (int v : tab) {
            liste.add(v);
        }
        return liste;
    }

    @Override
    public int[] getTableau() {
        return Arrays.copyOf(tab, tab.length);
    }

    @Override
    public int getTaille() {
        return TAILLE;
    }

    @Override
    public int getDesordre() {
        return DESORDRE;
    }

    @Override
    public String getRepartition() {
        return REPARTITION.getCode();
    }

    @Override
    public String getForme() {
        return FORME.getCode();
    }

    @Override
    public long getGraine() {
        return graine;
    }

    @Override
    public MesuresDesordre getMesures() {
        if (mesures == null) {
            mesures = MesuresDesordre.calculer(tab);
        }
        return mesures;
    }

    @Override
    public void generer() {
        Random aleatoire = new Random(graine);
        int[] t = new int[TAILLE];
        for (int i = 0; i < TAILLE; i++) {
            t[i] = i;
        }

        int[] positions = calculDesordre(aleatoire);
        if (FORME == FormeDesordre.EXTERIEUR) {
            insererElementsExterieurs(t, positions, aleatoire);
        } else {
            appliquerForme(t, positions, aleatoire);
        }

        this.tab = t;
        this.mesures = null;
    }

    /**
     * Calcule les positions (triees) des elements a desordonner selon la repartition.
     *
     * @param aleatoire le generateur pseudo-aleatoire.
     * @return les k positions, en ordre croissant.
     */
    protected int[] calculDesordre(Random aleatoire) {
        int k = NB_ELEMENTS_A_DESORDONNER;
        switch (REPARTITION) {
            case DEBUT:
                return intervalle(0, k);
            case MILIEU:
                return intervalle((TAILLE - k) / 2, k);
            case FIN:
                return intervalle(TAILLE - k, k);
            case ZONES:
                return zones(k);
            case UNIFORME:
            default:
                if (FORME == FormeDesordre.LOCAL) {
                    return blocsUniformes(k, aleatoire);
                }
                return positionsUniformes(k, aleatoire);
        }
    }

    /**
     * Forme locale repartie uniformement : on tire des blocs entiers de {@value #TAILLE_GROUPE_LOCAL}
     * cases voisines (sinon deux positions tirees au hasard seraient tres eloignees et le desordre
     * ne serait plus local).
     */
    private int[] blocsUniformes(int k, Random aleatoire) {
        int b = TAILLE_GROUPE_LOCAL;
        int nombreBlocs = TAILLE / b;
        int blocsNecessaires = (k + b - 1) / b;
        if (k < 2) {
            return new int[0];
        }
        if (blocsNecessaires >= nombreBlocs) {
            return intervalle(0, k);
        }

        int[] blocs = new int[nombreBlocs];
        for (int i = 0; i < nombreBlocs; i++) {
            blocs[i] = i;
        }
        for (int i = 0; i < blocsNecessaires; i++) {
            int j = i + aleatoire.nextInt(nombreBlocs - i);
            int temp = blocs[i];
            blocs[i] = blocs[j];
            blocs[j] = temp;
        }
        int[] choisis = Arrays.copyOf(blocs, blocsNecessaires);
        Arrays.sort(choisis);

        // Le dernier bloc est raccourci pour obtenir k positions (au moins 2 cases pour pouvoir le desordonner)
        int total = Math.max(k, (blocsNecessaires - 1) * b + 2);
        int[] positions = new int[total];
        int indice = 0;
        for (int numero : choisis) {
            for (int c = 0; c < b && indice < total; c++) {
                positions[indice++] = numero * b + c;
            }
        }
        return positions;
    }

    private static int[] intervalle(int debut, int longueur) {
        int[] positions = new int[longueur];
        for (int i = 0; i < longueur; i++) {
            positions[i] = debut + i;
        }
        return positions;
    }

    /** Plusieurs intervalles de tailles egales, regulierement espaces dans le tableau. */
    private int[] zones(int k) {
        // Une zone doit contenir au moins 2 elements pour qu'on puisse les desordonner
        int nombreZones = Math.max(1, Math.min(NOMBRE_ZONES, k / 2));
        int libres = TAILLE - k;
        int[] positions = new int[k];
        int indice = 0;
        int position = 0;
        int libresUtilises = 0;

        for (int z = 0; z < nombreZones; z++) {
            // Ecart ordonne avant la zone z (arrondis cumules pour un espacement regulier)
            int ecart = (int) ((long) libres * (z + 1) / (nombreZones + 1)) - libresUtilises;
            position += ecart;
            libresUtilises += ecart;

            int longueurZone = k / nombreZones + (z < k % nombreZones ? 1 : 0);
            for (int i = 0; i < longueurZone; i++) {
                positions[indice++] = position++;
            }
        }
        return positions;
    }

    /** k positions distinctes tirees uniformement (Fisher-Yates partiel), triees. */
    private int[] positionsUniformes(int k, Random aleatoire) {
        int[] indices = new int[TAILLE];
        for (int i = 0; i < TAILLE; i++) {
            indices[i] = i;
        }
        for (int i = 0; i < k; i++) {
            int j = i + aleatoire.nextInt(TAILLE - i);
            int temp = indices[i];
            indices[i] = indices[j];
            indices[j] = temp;
        }
        int[] positions = Arrays.copyOf(indices, k);
        Arrays.sort(positions);
        return positions;
    }

    /**
     * Permute les valeurs situees aux positions donnees selon la forme du desordre.
     *
     * @param t         le tableau (trie au depart).
     * @param positions les positions concernees, en ordre croissant.
     * @param aleatoire le generateur pseudo-aleatoire.
     */
    protected void appliquerForme(int[] t, int[] positions, Random aleatoire) {
        int k = positions.length;
        if (k < 2) {
            return; // un element seul ne peut pas etre mal place
        }
        int[] valeurs = new int[k];
        for (int i = 0; i < k; i++) {
            valeurs[i] = t[positions[i]];
        }

        int[] nouvelles = new int[k];
        switch (FORME) {
            case DECROISSANT:
                for (int i = 0; i < k; i++) {
                    nouvelles[i] = valeurs[k - 1 - i];
                }
                break;
            case ALTERNE: {
                // grand, petit, grand, petit... : moitie haute et moitie basse entrelacees
                int moitie = k / 2;
                int i = 0;
                for (int j = 0; j < moitie; j++) {
                    nouvelles[i++] = valeurs[moitie + j];
                    nouvelles[i++] = valeurs[j];
                }
                if (i < k) {
                    nouvelles[i] = valeurs[k - 1];
                }
                break;
            }
            case LOCAL: {
                // Derangement independant dans chaque groupe d'au plus TAILLE_GROUPE_LOCAL cases voisines :
                // les groupes ne franchissent jamais un "trou" entre deux positions non consecutives.
                int debutSuite = 0;
                while (debutSuite < k) {
                    int finSuite = debutSuite + 1;
                    while (finSuite < k && positions[finSuite] == positions[finSuite - 1] + 1) {
                        finSuite++;
                    }
                    int debut = debutSuite;
                    while (debut < finSuite) {
                        int fin = Math.min(finSuite, debut + TAILLE_GROUPE_LOCAL);
                        if (finSuite - fin == 1) {
                            fin = finSuite; // pas de groupe final d'un seul element
                        }
                        if (fin - debut >= 2) {
                            int[] permutation = derangement(fin - debut, aleatoire);
                            for (int i = debut; i < fin; i++) {
                                nouvelles[i] = valeurs[debut + permutation[i - debut]];
                            }
                        } else {
                            nouvelles[debut] = valeurs[debut]; // case isolee : impossible a deplacer seule
                        }
                        debut = fin;
                    }
                    debutSuite = finSuite;
                }
                break;
            }
            case MELANGE:
            default: {
                int[] permutation = derangement(k, aleatoire);
                for (int i = 0; i < k; i++) {
                    nouvelles[i] = valeurs[permutation[i]];
                }
                break;
            }
        }

        for (int i = 0; i < k; i++) {
            t[positions[i]] = nouvelles[i];
        }
    }

    /**
     * Forme "exterieur" : k valeurs tirees uniformement dans 0..n-1 occupent les positions choisies,
     * en ordre aleatoire ; les n - k autres valeurs remplissent les autres positions en ordre croissant.
     *
     * @param t         le tableau (rempli par la methode).
     * @param positions les positions recevant les valeurs etrangeres, en ordre croissant.
     * @param aleatoire le generateur pseudo-aleatoire.
     */
    protected void insererElementsExterieurs(int[] t, int[] positions, Random aleatoire) {
        int n = t.length;
        int k = positions.length;

        // Tirage de k valeurs distinctes (Fisher-Yates partiel) : elles sont deja en ordre aleatoire
        int[] valeurs = new int[n];
        for (int i = 0; i < n; i++) {
            valeurs[i] = i;
        }
        for (int i = 0; i < k; i++) {
            int j = i + aleatoire.nextInt(n - i);
            int temp = valeurs[i];
            valeurs[i] = valeurs[j];
            valeurs[j] = temp;
        }
        boolean[] etrangere = new boolean[n];
        for (int i = 0; i < k; i++) {
            etrangere[valeurs[i]] = true;
        }
        boolean[] positionChoisie = new boolean[n];
        for (int p : positions) {
            positionChoisie[p] = true;
        }

        // Remplissage : valeurs etrangeres aux positions choisies, les autres dans l'ordre croissant
        int prochaineEtrangere = 0;
        int prochaineOrdonnee = 0;
        for (int i = 0; i < n; i++) {
            if (positionChoisie[i]) {
                t[i] = valeurs[prochaineEtrangere++];
            } else {
                while (etrangere[prochaineOrdonnee]) {
                    prochaineOrdonnee++;
                }
                t[i] = prochaineOrdonnee++;
            }
        }
    }

    /**
     * Tire uniformement une permutation sans point fixe de {0, ..., m-1} (m &gt;= 2), par
     * melange de Fisher-Yates et rejet (en moyenne e = 2,72 essais).
     */
    static int[] derangement(int m, Random aleatoire) {
        int[] p = new int[m];
        while (true) {
            for (int i = 0; i < m; i++) {
                p[i] = i;
            }
            for (int i = m - 1; i > 0; i--) {
                int j = aleatoire.nextInt(i + 1);
                int temp = p[i];
                p[i] = p[j];
                p[j] = temp;
            }
            boolean pointFixe = false;
            for (int i = 0; i < m && !pointFixe; i++) {
                pointFixe = (p[i] == i);
            }
            if (!pointFixe) {
                return p;
            }
        }
    }

    @Override
    public String toString() {
        return getNomGen() + "[taille=" + TAILLE + ", desordre=" + DESORDRE + "%, repartition="
                + getRepartition() + ", forme=" + getForme() + ", graine=" + graine + "]";
    }
}
