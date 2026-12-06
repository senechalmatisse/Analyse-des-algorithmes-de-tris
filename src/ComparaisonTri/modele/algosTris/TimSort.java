package ComparaisonTri.modele.algosTris;

import ComparaisonTri.modele.instrumentation.TableauInstrumente;

/**
 * Timsort (Tim Peters, 2002), tri par defaut de Python et de Java (tableaux d'objets).
 * <i>Algorithme hybride et stable derive du tri fusion et du tri par insertion : il repere les
 * sequences deja ordonnees (croissantes, ou strictement decroissantes qu'il retourne), allonge
 * les sequences trop courtes jusqu'a minRun par insertion binaire, puis fusionne les sequences
 * en maintenant une pile equilibree. Les fusions utilisent un mode "galop" (recherche
 * exponentielle) quand une sequence gagne systematiquement.</i>
 * <p>
 * Cette implementation suit pas a pas {@code java.util.TimSort} (OpenJDK) : les tests verifient
 * qu'elle effectue exactement le meme nombre de comparaisons que {@code Arrays.sort(Integer[], Comparator)}.
 * La version precedente du projet ne detectait pas les sequences existantes (simple tri fusion
 * ascendant) et n'etait donc pas adaptative.
 * </p>
 *
 * @see TriImplementation
 */
public class TimSort extends TriImplementation {

    /** En dessous de cette taille, pas de fusion : insertion binaire sur une seule sequence. */
    private static final int MIN_MERGE = 32;

    /** Seuil initial d'entree en mode galop. */
    private static final int MIN_GALLOP = 7;

    public TimSort() {
        super(FicheAlgorithme.de("Timsort", Famille.FUSION)
                .stable(true).enPlace(false).adaptatif(true)
                .complexites("O(n)", "O(n log n)", "O(n log n)")
                .memoire("O(n)")
                .description("Tri hybride utilis\u00e9 par Java et Python : il rep\u00e8re les s\u00e9quences d\u00e9j\u00e0 rang\u00e9es (croissantes ou d\u00e9croissantes), les allonge par insertion, puis les fusionne avec un \u00ab mode galop \u00bb. Tr\u00e8s efficace sur des donn\u00e9es r\u00e9elles, souvent partiellement tri\u00e9es."));
    }

    @Override
    protected void executer(TableauInstrumente a) {
        int lo = 0;
        int hi = a.taille();
        int restants = hi - lo;

        // Petit tableau : une seule sequence etendue par insertion binaire
        if (restants < MIN_MERGE) {
            int longueurInitiale = compterSequenceEtRendreCroissante(a, lo, hi);
            TriParInsertionBinaire.trierPlage(a, lo, hi, lo + longueurInitiale);
            return;
        }

        Etat etat = new Etat(a);
        int minRun = longueurMinimaleSequence(restants);

        do {
            // Sequence naturelle suivante
            int longueur = compterSequenceEtRendreCroissante(a, lo, hi);

            // Sequence trop courte : on l'allonge a min(minRun, restants) par insertion binaire
            if (longueur < minRun) {
                int force = restants <= minRun ? restants : minRun;
                TriParInsertionBinaire.trierPlage(a, lo, lo + force, lo + longueur);
                longueur = force;
            }

            // Empilement puis fusions eventuelles pour retablir les invariants de la pile
            etat.empiler(lo, longueur);
            etat.fusionnerSiNecessaire();

            lo += longueur;
            restants -= longueur;
        } while (restants != 0);

        etat.fusionnerTout();
    }

    /**
     * Longueur de la sequence qui commence en lo ; une sequence strictement decroissante est
     * retournee (la stricte decroissance preserve la stabilite).
     */
    private static int compterSequenceEtRendreCroissante(TableauInstrumente a, int lo, int hi) {
        int finSequence = lo + 1;
        if (finSequence == hi) {
            return 1;
        }

        int precedent = a.lire(finSequence);
        if (a.comparerValeurs(precedent, a.lire(lo)) < 0) {
            // Sequence strictement decroissante
            finSequence++;
            while (finSequence < hi) {
                int courant = a.lire(finSequence);
                if (a.comparerValeurs(courant, precedent) >= 0) {
                    break;
                }
                precedent = courant;
                finSequence++;
            }
            a.inverser(lo, finSequence);
        } else {
            // Sequence croissante (au sens large)
            finSequence++;
            while (finSequence < hi) {
                int courant = a.lire(finSequence);
                if (a.comparerValeurs(courant, precedent) < 0) {
                    break;
                }
                precedent = courant;
                finSequence++;
            }
        }
        return finSequence - lo;
    }

    /** Calcule minRun dans [16, 32] de sorte que n / minRun soit proche d'une puissance de 2. */
    private static int longueurMinimaleSequence(int n) {
        int r = 0;
        while (n >= MIN_MERGE) {
            r |= (n & 1);
            n >>= 1;
        }
        return n + r;
    }

    /**
     * Position d'insertion de cle dans la tranche triee [base, base + longueur[ : avant les elements
     * egaux (recherche exponentielle a partir de "indice" puis dichotomique).
     */
    private static int galopGauche(int cle, TableauInstrumente a, int base, int longueur, int indice) {
        int dernierDecalage = 0;
        int decalage = 1;

        if (a.comparerValeurs(cle, a.lire(base + indice)) > 0) {
            // Galop vers la droite
            int decalageMax = longueur - indice;
            while (decalage < decalageMax && a.comparerValeurs(cle, a.lire(base + indice + decalage)) > 0) {
                dernierDecalage = decalage;
                decalage = (decalage << 1) + 1;
                if (decalage <= 0) {
                    decalage = decalageMax;
                }
            }
            if (decalage > decalageMax) {
                decalage = decalageMax;
            }
            dernierDecalage += indice;
            decalage += indice;
        } else {
            // Galop vers la gauche
            int decalageMax = indice + 1;
            while (decalage < decalageMax && a.comparerValeurs(cle, a.lire(base + indice - decalage)) <= 0) {
                dernierDecalage = decalage;
                decalage = (decalage << 1) + 1;
                if (decalage <= 0) {
                    decalage = decalageMax;
                }
            }
            if (decalage > decalageMax) {
                decalage = decalageMax;
            }
            int temp = dernierDecalage;
            dernierDecalage = indice - decalage;
            decalage = indice - temp;
        }

        // Recherche dichotomique dans ]dernierDecalage, decalage]
        dernierDecalage++;
        while (dernierDecalage < decalage) {
            int m = dernierDecalage + ((decalage - dernierDecalage) >>> 1);
            if (a.comparerValeurs(cle, a.lire(base + m)) > 0) {
                dernierDecalage = m + 1;
            } else {
                decalage = m;
            }
        }
        return decalage;
    }

    /**
     * Comme {@link #galopGauche}, mais renvoie la position situee apres les elements egaux.
     */
    private static int galopDroite(int cle, TableauInstrumente a, int base, int longueur, int indice) {
        int decalage = 1;
        int dernierDecalage = 0;

        if (a.comparerValeurs(cle, a.lire(base + indice)) < 0) {
            // Galop vers la gauche
            int decalageMax = indice + 1;
            while (decalage < decalageMax && a.comparerValeurs(cle, a.lire(base + indice - decalage)) < 0) {
                dernierDecalage = decalage;
                decalage = (decalage << 1) + 1;
                if (decalage <= 0) {
                    decalage = decalageMax;
                }
            }
            if (decalage > decalageMax) {
                decalage = decalageMax;
            }
            int temp = dernierDecalage;
            dernierDecalage = indice - decalage;
            decalage = indice - temp;
        } else {
            // Galop vers la droite
            int decalageMax = longueur - indice;
            while (decalage < decalageMax && a.comparerValeurs(cle, a.lire(base + indice + decalage)) >= 0) {
                dernierDecalage = decalage;
                decalage = (decalage << 1) + 1;
                if (decalage <= 0) {
                    decalage = decalageMax;
                }
            }
            if (decalage > decalageMax) {
                decalage = decalageMax;
            }
            dernierDecalage += indice;
            decalage += indice;
        }

        dernierDecalage++;
        while (dernierDecalage < decalage) {
            int m = dernierDecalage + ((decalage - dernierDecalage) >>> 1);
            if (a.comparerValeurs(cle, a.lire(base + m)) < 0) {
                decalage = m;
            } else {
                dernierDecalage = m + 1;
            }
        }
        return decalage;
    }

    /** Etat d'un tri en cours : pile des sequences en attente de fusion et memoire de travail. */
    private static final class Etat {

        private final TableauInstrumente a;
        private final TableauInstrumente tmp;
        private int minGallop = MIN_GALLOP;
        private int taillePile = 0;
        private final int[] baseSequence;
        private final int[] longueurSequence;

        Etat(TableauInstrumente a) {
            this.a = a;
            int n = a.taille();
            // Une fusion copie au plus min(len1, len2) <= n/2 elements
            this.tmp = a.creerAuxiliaire(n / 2 + 1);
            int longueurPile = (n < 120 ? 5 : n < 1542 ? 10 : n < 119151 ? 24 : 49);
            this.baseSequence = new int[longueurPile];
            this.longueurSequence = new int[longueurPile];
        }

        void empiler(int base, int longueur) {
            baseSequence[taillePile] = base;
            longueurSequence[taillePile] = longueur;
            taillePile++;
        }

        /**
         * Fusionne les sequences du sommet jusqu'a retablir les invariants :
         * L[i-3] > L[i-2] + L[i-1] et L[i-2] > L[i-1] (version corrigee en 2015).
         */
        void fusionnerSiNecessaire() {
            int[] longueurs = longueurSequence;
            while (taillePile > 1) {
                int n = taillePile - 2;
                if (n > 0 && longueurs[n - 1] <= longueurs[n] + longueurs[n + 1]
                        || n > 1 && longueurs[n - 2] <= longueurs[n] + longueurs[n - 1]) {
                    if (longueurs[n - 1] < longueurs[n + 1]) {
                        n--;
                    }
                } else if (longueurs[n] > longueurs[n + 1]) {
                    break; // Invariants etablis
                }
                fusionnerA(n);
            }
        }

        /** Fusionne toutes les sequences restantes (fin du tri). */
        void fusionnerTout() {
            while (taillePile > 1) {
                int n = taillePile - 2;
                if (n > 0 && longueurSequence[n - 1] < longueurSequence[n + 1]) {
                    n--;
                }
                fusionnerA(n);
            }
        }

        /** Fusionne les sequences i et i + 1 de la pile. */
        private void fusionnerA(int i) {
            int base1 = baseSequence[i];
            int long1 = longueurSequence[i];
            int base2 = baseSequence[i + 1];
            int long2 = longueurSequence[i + 1];

            longueurSequence[i] = long1 + long2;
            if (i == taillePile - 3) {
                baseSequence[i + 1] = baseSequence[i + 2];
                longueurSequence[i + 1] = longueurSequence[i + 2];
            }
            taillePile--;

            // Les premiers elements de la sequence 1 deja a leur place sont ignores
            int k = galopDroite(a.lire(base2), a, base1, long1, 0);
            base1 += k;
            long1 -= k;
            if (long1 == 0) {
                return;
            }

            // Les derniers elements de la sequence 2 deja a leur place sont ignores
            long2 = galopGauche(a.lire(base1 + long1 - 1), a, base2, long2, long2 - 1);
            if (long2 == 0) {
                return;
            }

            if (long1 <= long2) {
                fusionBasse(base1, long1, base2, long2);
            } else {
                fusionHaute(base1, long1, base2, long2);
            }
        }

        /** Fusion de gauche a droite ; la sequence 1 (la plus courte) est copiee dans tmp. */
        private void fusionBasse(int base1, int long1, int base2, int long2) {
            int curseur1 = 0;
            int curseur2 = base2;
            int dest = base1;
            TableauInstrumente.copier(a, base1, tmp, curseur1, long1);

            a.ecrire(dest++, a.lire(curseur2++));
            if (--long2 == 0) {
                TableauInstrumente.copier(tmp, curseur1, a, dest, long1);
                return;
            }
            if (long1 == 1) {
                TableauInstrumente.copier(a, curseur2, a, dest, long2);
                a.ecrire(dest + long2, tmp.lire(curseur1));
                return;
            }

            int seuilGalop = this.minGallop;
            externe:
            while (true) {
                int compte1 = 0; // victoires consecutives de la sequence 1
                int compte2 = 0; // victoires consecutives de la sequence 2

                // Fusion element par element
                do {
                    int valeur2 = a.lire(curseur2);
                    int valeur1 = tmp.lire(curseur1);
                    if (a.comparerValeurs(valeur2, valeur1) < 0) {
                        a.ecrire(dest++, valeur2);
                        curseur2++;
                        compte2++;
                        compte1 = 0;
                        if (--long2 == 0) {
                            break externe;
                        }
                    } else {
                        a.ecrire(dest++, valeur1);
                        curseur1++;
                        compte1++;
                        compte2 = 0;
                        if (--long1 == 1) {
                            break externe;
                        }
                    }
                } while ((compte1 | compte2) < seuilGalop);

                // Mode galop : une sequence gagne systematiquement
                do {
                    compte1 = galopDroite(a.lire(curseur2), tmp, curseur1, long1, 0);
                    if (compte1 != 0) {
                        TableauInstrumente.copier(tmp, curseur1, a, dest, compte1);
                        dest += compte1;
                        curseur1 += compte1;
                        long1 -= compte1;
                        if (long1 <= 1) {
                            break externe;
                        }
                    }
                    a.ecrire(dest++, a.lire(curseur2++));
                    if (--long2 == 0) {
                        break externe;
                    }

                    compte2 = galopGauche(tmp.lire(curseur1), a, curseur2, long2, 0);
                    if (compte2 != 0) {
                        TableauInstrumente.copier(a, curseur2, a, dest, compte2);
                        dest += compte2;
                        curseur2 += compte2;
                        long2 -= compte2;
                        if (long2 == 0) {
                            break externe;
                        }
                    }
                    a.ecrire(dest++, tmp.lire(curseur1++));
                    if (--long1 == 1) {
                        break externe;
                    }
                    seuilGalop--;
                } while (compte1 >= MIN_GALLOP | compte2 >= MIN_GALLOP);

                if (seuilGalop < 0) {
                    seuilGalop = 0;
                }
                seuilGalop += 2; // penalite pour la sortie du mode galop
            }
            this.minGallop = seuilGalop < 1 ? 1 : seuilGalop;

            if (long1 == 1) {
                TableauInstrumente.copier(a, curseur2, a, dest, long2);
                a.ecrire(dest + long2, tmp.lire(curseur1));
            } else if (long1 == 0) {
                throw new IllegalStateException("Relation d'ordre incoherente");
            } else {
                TableauInstrumente.copier(tmp, curseur1, a, dest, long1);
            }
        }

        /** Fusion de droite a gauche ; la sequence 2 (la plus courte) est copiee dans tmp. */
        private void fusionHaute(int base1, int long1, int base2, int long2) {
            TableauInstrumente.copier(a, base2, tmp, 0, long2);

            int curseur1 = base1 + long1 - 1;
            int curseur2 = long2 - 1;
            int dest = base2 + long2 - 1;

            a.ecrire(dest--, a.lire(curseur1--));
            if (--long1 == 0) {
                TableauInstrumente.copier(tmp, 0, a, dest - (long2 - 1), long2);
                return;
            }
            if (long2 == 1) {
                dest -= long1;
                curseur1 -= long1;
                TableauInstrumente.copier(a, curseur1 + 1, a, dest + 1, long1);
                a.ecrire(dest, tmp.lire(curseur2));
                return;
            }

            int seuilGalop = this.minGallop;
            externe:
            while (true) {
                int compte1 = 0;
                int compte2 = 0;

                do {
                    int valeur2 = tmp.lire(curseur2);
                    int valeur1 = a.lire(curseur1);
                    if (a.comparerValeurs(valeur2, valeur1) < 0) {
                        a.ecrire(dest--, valeur1);
                        curseur1--;
                        compte1++;
                        compte2 = 0;
                        if (--long1 == 0) {
                            break externe;
                        }
                    } else {
                        a.ecrire(dest--, valeur2);
                        curseur2--;
                        compte2++;
                        compte1 = 0;
                        if (--long2 == 1) {
                            break externe;
                        }
                    }
                } while ((compte1 | compte2) < seuilGalop);

                do {
                    compte1 = long1 - galopDroite(tmp.lire(curseur2), a, base1, long1, long1 - 1);
                    if (compte1 != 0) {
                        dest -= compte1;
                        curseur1 -= compte1;
                        long1 -= compte1;
                        TableauInstrumente.copier(a, curseur1 + 1, a, dest + 1, compte1);
                        if (long1 == 0) {
                            break externe;
                        }
                    }
                    a.ecrire(dest--, tmp.lire(curseur2--));
                    if (--long2 == 1) {
                        break externe;
                    }

                    compte2 = long2 - galopGauche(a.lire(curseur1), tmp, 0, long2, long2 - 1);
                    if (compte2 != 0) {
                        dest -= compte2;
                        curseur2 -= compte2;
                        long2 -= compte2;
                        TableauInstrumente.copier(tmp, curseur2 + 1, a, dest + 1, compte2);
                        if (long2 <= 1) {
                            break externe;
                        }
                    }
                    a.ecrire(dest--, a.lire(curseur1--));
                    if (--long1 == 0) {
                        break externe;
                    }
                    seuilGalop--;
                } while (compte1 >= MIN_GALLOP | compte2 >= MIN_GALLOP);

                if (seuilGalop < 0) {
                    seuilGalop = 0;
                }
                seuilGalop += 2;
            }
            this.minGallop = seuilGalop < 1 ? 1 : seuilGalop;

            if (long2 == 1) {
                dest -= long1;
                curseur1 -= long1;
                TableauInstrumente.copier(a, curseur1 + 1, a, dest + 1, long1);
                a.ecrire(dest, tmp.lire(curseur2));
            } else if (long2 == 0) {
                throw new IllegalStateException("Relation d'ordre incoherente");
            } else {
                TableauInstrumente.copier(tmp, 0, a, dest - (long2 - 1), long2);
            }
        }
    }
}
