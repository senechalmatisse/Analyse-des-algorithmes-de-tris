package ComparaisonTri.modele.instrumentation;

import java.util.Arrays;

import ComparaisonTri.modele.algosTris.Tri;
import ComparaisonTri.modele.generateur.Generateur;

/**
 * Rejoue pas a pas la trace d'un tri, en avant comme en arriere.
 * <p>
 * L'etat courant du tableau et les compteurs (comparaisons, lectures, ecritures) sont mis a jour
 * operation par operation : les compteurs affiches a l'ecran sont donc exactement ceux du banc
 * d'essai, a l'instant considere.
 * </p>
 */
public class LecteurTrace {

    private final int[] initial;
    private final int[] etat;
    private final TraceOperations trace;
    private final int valeurMax;
    private int position;
    private long comparaisons;
    private long lectures;
    private long ecritures;
    private long lecturesAux;
    private long ecrituresAux;

    /**
     * @param initial le tableau avant le tri.
     * @param trace   la trace des operations du tri.
     */
    public LecteurTrace(int[] initial, TraceOperations trace) {
        this.initial = Arrays.copyOf(initial, initial.length);
        this.etat = Arrays.copyOf(initial, initial.length);
        this.trace = trace;
        int max = 1;
        for (int v : initial) {
            max = Math.max(max, v);
        }
        this.valeurMax = max;
        this.position = 0;
    }

    /**
     * Execute un tri sur le tableau du generateur en enregistrant chaque operation.
     *
     * @param generateur le generateur (tableau deja genere).
     * @param tri        l'algorithme.
     * @return un lecteur pret a rejouer le tri.
     */
    public static LecteurTrace enregistrer(Generateur generateur, Tri tri) {
        int[] initial = generateur.getTableau();
        TableauInstrumente tableau = new TableauInstrumente(initial);
        TraceOperations trace = new TraceOperations();
        tableau.setObservateur(trace);
        tri.trier(tableau);
        return new LecteurTrace(initial, trace);
    }

    /** @return le nombre d'elements du tableau. */
    public int taille() {
        return etat.length;
    }

    /** @param i indice. @return la valeur courante de la case i. */
    public int valeur(int i) {
        return etat[i];
    }

    /** @return la plus grande valeur du tableau (pour l'echelle des barres). */
    public int getValeurMax() {
        return valeurMax;
    }

    /** @return le nombre total d'operations de la trace. */
    public int nombreEtapes() {
        return trace.taille();
    }

    /** @return le nombre d'operations deja rejouees. */
    public int getPosition() {
        return position;
    }

    /** @return vrai si la trace a ete tronquee faute de memoire. */
    public boolean estTronquee() {
        return trace.estTronquee();
    }

    /** @return vrai si toutes les operations ont ete rejouees. */
    public boolean estTermine() {
        return position >= trace.taille();
    }

    /** @return vrai si aucune operation n'a ete rejouee. */
    public boolean estAuDebut() {
        return position == 0;
    }

    /** @param k numero d'operation. @return son type (voir {@link Observateur}). */
    public int type(int k) {
        return trace.type(k);
    }

    /** @param k numero d'operation. @return son premier parametre. */
    public int a(int k) {
        return trace.a(k);
    }

    /** @param k numero d'operation. @return son deuxieme parametre. */
    public int b(int k) {
        return trace.b(k);
    }

    /** Rejoue l'operation suivante. @return faux si la fin est atteinte. */
    public boolean avancer() {
        if (estTermine()) {
            return false;
        }
        int k = position;
        switch (trace.type(k)) {
            case Observateur.COMPARAISON:
                comparaisons++;
                break;
            case Observateur.LECTURE:
                lectures++;
                break;
            case Observateur.ECRITURE:
                etat[trace.a(k)] = trace.c(k);
                ecritures++;
                break;
            case Observateur.ECHANGE:
                echanger(trace.a(k), trace.b(k));
                lectures += 2;
                ecritures += 2;
                break;
            case Observateur.LECTURE_AUX:
                lecturesAux++;
                break;
            case Observateur.ECRITURE_AUX:
                ecrituresAux++;
                break;
            default:
                break;
        }
        position++;
        return true;
    }

    /** Annule l'operation precedente. @return faux si le debut est atteint. */
    public boolean reculer() {
        if (position == 0) {
            return false;
        }
        int k = position - 1;
        switch (trace.type(k)) {
            case Observateur.COMPARAISON:
                comparaisons--;
                break;
            case Observateur.LECTURE:
                lectures--;
                break;
            case Observateur.ECRITURE:
                etat[trace.a(k)] = trace.b(k); // ancienne valeur
                ecritures--;
                break;
            case Observateur.ECHANGE:
                echanger(trace.a(k), trace.b(k));
                lectures -= 2;
                ecritures -= 2;
                break;
            case Observateur.LECTURE_AUX:
                lecturesAux--;
                break;
            case Observateur.ECRITURE_AUX:
                ecrituresAux--;
                break;
            default:
                break;
        }
        position--;
        return true;
    }

    /** Revient a l'etat initial. */
    public void allerAuDebut() {
        System.arraycopy(initial, 0, etat, 0, initial.length);
        position = 0;
        comparaisons = 0;
        lectures = 0;
        ecritures = 0;
        lecturesAux = 0;
        ecrituresAux = 0;
    }

    /** Rejoue toutes les operations restantes. */
    public void allerALaFin() {
        while (avancer()) {
            // rien
        }
    }

    /**
     * Se place apres l'operation numero cible (0 = etat initial).
     *
     * @param cible numero d'operation.
     */
    public void allerA(int cible) {
        int c = Math.max(0, Math.min(cible, trace.taille()));
        if (c < position / 2) {
            allerAuDebut();
        }
        while (position < c) {
            avancer();
        }
        while (position > c) {
            reculer();
        }
    }

    private void echanger(int i, int j) {
        int temp = etat[i];
        etat[i] = etat[j];
        etat[j] = temp;
    }

    /** @return les comparaisons effectuees jusqu'ici. */
    public long getComparaisons() {
        return comparaisons;
    }

    /** @return les lectures effectuees jusqu'ici. */
    public long getLectures() {
        return lectures;
    }

    /** @return les ecritures effectuees jusqu'ici. */
    public long getEcritures() {
        return ecritures;
    }

    /** @return les acces a la memoire auxiliaire effectues jusqu'ici. */
    public long getAccesAuxiliaires() {
        return lecturesAux + ecrituresAux;
    }
}
