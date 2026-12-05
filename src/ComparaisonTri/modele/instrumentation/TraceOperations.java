package ComparaisonTri.modele.instrumentation;

import java.util.Arrays;

/**
 * Enregistre de facon compacte la suite des operations d'un tri (4 entiers par operation).
 * <p>
 * Contrairement a l'ancienne visualisation, qui copiait le tableau entier a chaque etape
 * (memoire en O(n x etapes)), on ne memorise que les operations : la memoire est en O(etapes)
 * et l'on peut rejouer le tri dans les deux sens (une ecriture memorise l'ancienne valeur).
 * </p>
 *
 * @author Christopher Bird, Quentin Rondeau, Matisse Senechal, Universite de Caen Normandie, France
 */
public final class TraceOperations implements Observateur {

    /** Nombre maximal d'operations enregistrees par defaut (environ 64 Mo). */
    public static final int CAPACITE_MAX_DEFAUT = 4_000_000;

    private int[] donnees;
    private int nombre;
    private final int capaciteMax;
    private boolean tronquee;

    /** Cree une trace avec la capacite maximale par defaut. */
    public TraceOperations() {
        this(CAPACITE_MAX_DEFAUT);
    }

    /**
     * Cree une trace.
     *
     * @param capaciteMax nombre maximal d'operations memorisees ; au-dela la trace est tronquee.
     */
    public TraceOperations(int capaciteMax) {
        this.capaciteMax = capaciteMax;
        this.donnees = new int[4 * 1024];
        this.nombre = 0;
        this.tronquee = false;
    }

    @Override
    public void evenement(int type, int a, int b, int c) {
        if (nombre >= capaciteMax) {
            tronquee = true;
            return;
        }
        int position = 4 * nombre;
        if (position + 4 > donnees.length) {
            int nouvelleTaille = (int) Math.min((long) donnees.length * 2, 4L * capaciteMax);
            donnees = Arrays.copyOf(donnees, Math.max(nouvelleTaille, position + 4));
        }
        donnees[position] = type;
        donnees[position + 1] = a;
        donnees[position + 2] = b;
        donnees[position + 3] = c;
        nombre++;
    }

    /** @return le nombre d'operations enregistrees. */
    public int taille() {
        return nombre;
    }

    /** @return vrai si des operations n'ont pas pu etre enregistrees (capacite atteinte). */
    public boolean estTronquee() {
        return tronquee;
    }

    /** @param k numero de l'operation. @return son type. */
    public int type(int k) {
        return donnees[4 * k];
    }

    /** @param k numero de l'operation. @return son premier parametre. */
    public int a(int k) {
        return donnees[4 * k + 1];
    }

    /** @param k numero de l'operation. @return son deuxieme parametre. */
    public int b(int k) {
        return donnees[4 * k + 2];
    }

    /** @param k numero de l'operation. @return son troisieme parametre. */
    public int c(int k) {
        return donnees[4 * k + 3];
    }
}
