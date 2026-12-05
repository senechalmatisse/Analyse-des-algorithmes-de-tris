package ComparaisonTri.modele.instrumentation;

import java.util.Arrays;

/**
 * Tableau d'entiers dont chaque acces est compte.
 * <p>
 * C'est le seul moyen pour un algorithme de tri de lire, d'ecrire ou de comparer des elements :
 * les mesures (comparaisons, lectures, ecritures) sont donc identiques d'un algorithme a l'autre
 * et ne dependent plus de la discipline du programmeur.
 * </p>
 * <p>
 * Les comparaisons portent sur la <i>cle</i> des valeurs : {@code cle(v) = v >> decalageCle}.
 * Par defaut le decalage vaut 0 (la cle est la valeur). Les tests de stabilite utilisent un
 * decalage non nul pour coder l'indice d'origine dans les bits de poids faible.
 * </p>
 * <p>
 * Un tableau auxiliaire (memoire de travail) partage les compteurs du tableau principal, mais ses
 * acces sont comptes separement ({@link Compteurs#getLecturesAuxiliaires()}...).
 * </p>
 *
 * @author Christopher Bird, Quentin Rondeau, Matisse Senechal, Universite de Caen Normandie, France
 */
public final class TableauInstrumente {

    private final int[] donnees;
    private final Compteurs compteurs;
    private final boolean auxiliaire;
    private final int decalageCle;
    private Observateur observateur;

    /**
     * Cree un tableau instrumente a partir d'une copie des valeurs.
     *
     * @param valeurs les valeurs initiales (le tableau passe n'est pas modifie).
     */
    public TableauInstrumente(int[] valeurs) {
        this(valeurs, 0);
    }

    /**
     * Cree un tableau instrumente dont les comparaisons portent sur {@code v >> decalageCle}.
     *
     * @param valeurs     les valeurs initiales (copiees).
     * @param decalageCle decalage a droite applique aux valeurs avant comparaison (0 a 30).
     */
    public TableauInstrumente(int[] valeurs, int decalageCle) {
        if (decalageCle < 0 || decalageCle > 30) {
            throw new IllegalArgumentException("Decalage de cle invalide : " + decalageCle);
        }
        this.donnees = Arrays.copyOf(valeurs, valeurs.length);
        this.compteurs = new Compteurs();
        this.auxiliaire = false;
        this.decalageCle = decalageCle;
        this.observateur = null;
    }

    private TableauInstrumente(int taille, Compteurs compteurs, int decalageCle, Observateur observateur) {
        this.donnees = new int[taille];
        this.compteurs = compteurs;
        this.auxiliaire = true;
        this.decalageCle = decalageCle;
        this.observateur = observateur;
    }

    /** @return le nombre d'elements. */
    public int taille() {
        return donnees.length;
    }

    /** @return vrai s'il s'agit d'une memoire auxiliaire. */
    public boolean estAuxiliaire() {
        return auxiliaire;
    }

    /** @return les compteurs (partages avec les tableaux auxiliaires). */
    public Compteurs getCompteurs() {
        return compteurs;
    }

    /**
     * Branche un observateur (visualisation). Les tableaux auxiliaires crees ensuite en heritent.
     *
     * @param observateur l'observateur, ou {@code null} pour aucun.
     */
    public void setObservateur(Observateur observateur) {
        this.observateur = observateur;
    }

    /**
     * Cle de comparaison d'une valeur (calcul non compte).
     *
     * @param valeur la valeur.
     * @return sa cle.
     */
    public int cle(int valeur) {
        return valeur >> decalageCle;
    }

    // ------------------------------------------------------------------ acces comptes

    /**
     * Lit une case (1 lecture).
     *
     * @param i l'indice.
     * @return la valeur.
     */
    public int lire(int i) {
        int v = donnees[i];
        if (auxiliaire) {
            compteurs.lecturesAux++;
            if (observateur != null) {
                observateur.evenement(Observateur.LECTURE_AUX, i, 0, 0);
            }
        } else {
            compteurs.lectures++;
            if (observateur != null) {
                observateur.evenement(Observateur.LECTURE, i, 0, 0);
            }
        }
        return v;
    }

    /**
     * Ecrit une valeur (1 ecriture).
     *
     * @param i      l'indice.
     * @param valeur la valeur a ecrire.
     */
    public void ecrire(int i, int valeur) {
        if (auxiliaire) {
            donnees[i] = valeur;
            compteurs.ecrituresAux++;
            if (observateur != null) {
                observateur.evenement(Observateur.ECRITURE_AUX, i, 0, 0);
            }
        } else {
            int ancienne = donnees[i];
            donnees[i] = valeur;
            compteurs.ecritures++;
            if (observateur != null) {
                observateur.evenement(Observateur.ECRITURE, i, ancienne, valeur);
            }
        }
    }

    /**
     * Echange deux cases (2 lectures + 2 ecritures).
     *
     * @param i premier indice.
     * @param j second indice.
     */
    public void echanger(int i, int j) {
        int temp = donnees[i];
        donnees[i] = donnees[j];
        donnees[j] = temp;
        if (auxiliaire) {
            compteurs.lecturesAux += 2;
            compteurs.ecrituresAux += 2;
            if (observateur != null) {
                observateur.evenement(Observateur.LECTURE_AUX, i, 0, 0);
                observateur.evenement(Observateur.LECTURE_AUX, j, 0, 0);
                observateur.evenement(Observateur.ECRITURE_AUX, i, 0, 0);
                observateur.evenement(Observateur.ECRITURE_AUX, j, 0, 0);
            }
        } else {
            compteurs.lectures += 2;
            compteurs.ecritures += 2;
            if (observateur != null) {
                observateur.evenement(Observateur.ECHANGE, i, j, 0);
            }
        }
    }

    /**
     * Compare les elements d'indices i et j (1 comparaison + 2 lectures).
     *
     * @param i premier indice.
     * @param j second indice.
     * @return un entier negatif, nul ou positif selon que t[i] &lt; t[j], t[i] = t[j] ou t[i] &gt; t[j].
     */
    public int comparer(int i, int j) {
        int a = lire(i);
        int b = lire(j);
        compteurs.comparaisons++;
        if (observateur != null) {
            observateur.evenement(Observateur.COMPARAISON, auxiliaire ? -1 : i, auxiliaire ? -1 : j, 0);
        }
        return Integer.compare(a >> decalageCle, b >> decalageCle);
    }

    /**
     * Compare l'element d'indice i a une valeur deja lue (1 comparaison + 1 lecture).
     *
     * @param i      l'indice.
     * @param valeur la valeur de comparaison.
     * @return le signe de t[i] - valeur (sur les cles).
     */
    public int comparerAvec(int i, int valeur) {
        int a = lire(i);
        compteurs.comparaisons++;
        if (observateur != null) {
            observateur.evenement(Observateur.COMPARAISON, auxiliaire ? -1 : i, -1, 0);
        }
        return Integer.compare(a >> decalageCle, valeur >> decalageCle);
    }

    /**
     * Compare deux valeurs deja lues (1 comparaison, aucune lecture).
     *
     * @param x premiere valeur.
     * @param y seconde valeur.
     * @return le signe de x - y (sur les cles).
     */
    public int comparerValeurs(int x, int y) {
        compteurs.comparaisons++;
        if (observateur != null) {
            observateur.evenement(Observateur.COMPARAISON, -1, -1, 0);
        }
        return Integer.compare(x >> decalageCle, y >> decalageCle);
    }

    /**
     * Cree une memoire de travail qui partage les compteurs (et l'observateur) de ce tableau.
     *
     * @param taille la taille de la memoire de travail.
     * @return le tableau auxiliaire.
     */
    public TableauInstrumente creerAuxiliaire(int taille) {
        return new TableauInstrumente(taille, compteurs, decalageCle, observateur);
    }

    /**
     * Copie {@code longueur} elements (1 lecture + 1 ecriture par element). Gere le recouvrement
     * lorsque source et destination sont le meme tableau (comme {@code System.arraycopy}).
     *
     * @param source       tableau source.
     * @param debutSource  premier indice lu.
     * @param destination  tableau destination.
     * @param debutDest    premier indice ecrit.
     * @param longueur     nombre d'elements copies.
     */
    public static void copier(TableauInstrumente source, int debutSource,
                              TableauInstrumente destination, int debutDest, int longueur) {
        if (source == destination && debutSource < debutDest) {
            for (int k = longueur - 1; k >= 0; k--) {
                destination.ecrire(debutDest + k, source.lire(debutSource + k));
            }
        } else {
            for (int k = 0; k < longueur; k++) {
                destination.ecrire(debutDest + k, source.lire(debutSource + k));
            }
        }
    }

    /**
     * Renverse la tranche [debut, fin[ par echanges successifs.
     *
     * @param debut premier indice (inclus).
     * @param fin   dernier indice (exclu).
     */
    public void inverser(int debut, int fin) {
        int i = debut;
        int j = fin - 1;
        while (i < j) {
            echanger(i++, j--);
        }
    }

    // ------------------------------------------------------------------ acces non comptes

    /**
     * Valeur d'une case sans comptage (affichage, tests).
     *
     * @param i l'indice.
     * @return la valeur.
     */
    public int valeurNonComptee(int i) {
        return donnees[i];
    }

    /** @return une copie des valeurs (non comptee). */
    public int[] versTableau() {
        return Arrays.copyOf(donnees, donnees.length);
    }

    /** @return vrai si le tableau est trie par cles croissantes (verification non comptee). */
    public boolean estTrie() {
        for (int i = 1; i < donnees.length; i++) {
            if ((donnees[i - 1] >> decalageCle) > (donnees[i] >> decalageCle)) {
                return false;
            }
        }
        return true;
    }
}
