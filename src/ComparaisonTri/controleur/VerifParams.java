package ComparaisonTri.controleur;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Locale;
import java.util.Scanner;

import ComparaisonTri.modele.generateur.FormeDesordre;
import ComparaisonTri.modele.generateur.Generateur;
import ComparaisonTri.modele.generateur.GenerateurDesordre;
import ComparaisonTri.modele.generateur.GenerateurImpl;
import ComparaisonTri.modele.generateur.RepartitionDesordre;
import ComparaisonTri.modele.generateur.intervalle.generateurAlterne.GenerateurDesordreIntervalleAlt;
import ComparaisonTri.modele.generateur.intervalle.generateurDecroissant.GenerateurDesordreIntervalleDec;
import ComparaisonTri.modele.generateur.intervalle.generateurMelange.GenerateurDesordreIntervalleMel;
import ComparaisonTri.modele.generateur.intervalles.generateurAlterne.GenerateurDesordreIntervallesAlt;
import ComparaisonTri.modele.generateur.intervalles.generateurDecroissant.GenerateurDesordreIntervallesDec;
import ComparaisonTri.modele.generateur.intervalles.generateurMelange.GenerateurDesordreIntervallesMel;

/**
 * Verification des parametres et creation des generateurs.
 * <p>Parametres attendus : {@code generateur taille desordre repartition [graine] [nombreZones]}</p>
 * <ul>
 *   <li>generateur : une forme ({@code mel}, {@code dec}, {@code alt}, {@code loc}) ou l'un des six
 *       noms historiques ({@code desordreintervalledec}, {@code desordreintervallesmel}...) ;</li>
 *   <li>taille : entier strictement positif ;</li>
 *   <li>desordre : pourcentage d'elements deplaces, entre 0 et 100 ;</li>
 *   <li>repartition : {@code debut}, {@code milieu}, {@code fin}, {@code zones} ou {@code uniforme} ;</li>
 *   <li>graine (facultatif) : entier, pour reproduire exactement un tableau ;</li>
 *   <li>nombreZones (facultatif) : nombre d'intervalles pour la repartition {@code zones}.</li>
 * </ul>
 *
 * @author Christopher Bird, Quentin Rondeau, Matisse Senechal, Universite de Caen Normandie, France
 */
public class VerifParams {

    /** Taille maximale acceptee (au-dela, la memoire de la JVM risque d'etre insuffisante). */
    public static final int TAILLE_MAX = 50_000_000;

    /**
     * Verifie si le nombre de parametres est valide.
     *
     * @param args Les arguments de la ligne de commande.
     * @return true si le nombre de parametres est valide (4 a 6), sinon false.
     */
    public static boolean parametresValides(String[] args) {
        return args != null && args.length >= 4 && args.length <= 6;
    }

    /**
     * Cree et genere un generateur en fonction des parametres donnes.
     *
     * @param args generateur, taille, desordre, repartition, [graine], [nombreZones].
     * @return Le generateur, dont le tableau est deja genere.
     * @throws IllegalArgumentException Si un parametre est invalide (message explicite).
     */
    public static Generateur creerGenerateur(String[] args) throws IllegalArgumentException {
        if (!parametresValides(args)) {
            throw new IllegalArgumentException("Parametres attendus : generateur taille desordre repartition [graine] [nombreZones]");
        }
        String typeGenerateur = args[0].trim().toLowerCase(Locale.ROOT);
        int tailleTableau = lireEntier(args[1], "taille");
        int desordre = lireEntier(args[2], "desordre");
        String repartition = args[3].trim();
        long graine = args.length > 4 ? lireLong(args[4], "graine") : System.nanoTime();
        int nombreZones = args.length > 5 ? lireEntier(args[5], "nombre de zones") : GenerateurImpl.NOMBRE_ZONES_DEFAUT;

        if (tailleTableau < 1 || tailleTableau > TAILLE_MAX) {
            throw new IllegalArgumentException("La taille doit etre comprise entre 1 et " + TAILLE_MAX + " : " + tailleTableau);
        }
        if (desordre < 0 || desordre > 100) {
            throw new IllegalArgumentException("Le desordre doit etre un pourcentage entre 0 et 100 : " + desordre);
        }

        Generateur generateur;
        switch (typeGenerateur) {
            case "desordreintervalledec":
                generateur = new GenerateurDesordreIntervalleDec(tailleTableau, desordre, repartition, graine);
                break;
            case "desordreintervallesdec":
                generateur = new GenerateurDesordreIntervallesDec(tailleTableau, desordre, graine, nombreZones);
                break;
            case "desordreintervallemel":
                generateur = new GenerateurDesordreIntervalleMel(tailleTableau, desordre, repartition, graine);
                break;
            case "desordreintervallesmel":
                generateur = new GenerateurDesordreIntervallesMel(tailleTableau, desordre, graine, nombreZones);
                break;
            case "desordreintervallealt":
                generateur = new GenerateurDesordreIntervalleAlt(tailleTableau, desordre, repartition, graine);
                break;
            case "desordreintervallesalt":
                generateur = new GenerateurDesordreIntervallesAlt(tailleTableau, desordre, graine, nombreZones);
                break;
            default:
                // Nouveau generateur parametrable : le nom est la forme du desordre (mel, dec, alt, loc)
                String forme = typeGenerateur.startsWith("desordre") ? typeGenerateur.substring("desordre".length()) : typeGenerateur;
                generateur = new GenerateurDesordre(tailleTableau, desordre, RepartitionDesordre.depuis(repartition),
                        FormeDesordre.depuis(forme), graine, nombreZones);
                break;
        }

        generateur.generer();

        return generateur;
    }

    private static int lireEntier(String texte, String nom) {
        try {
            return Integer.parseInt(texte.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Le parametre " + nom + " doit etre un entier : " + texte);
        }
    }

    private static long lireLong(String texte, String nom) {
        try {
            return Long.parseLong(texte.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Le parametre " + nom + " doit etre un entier : " + texte);
        }
    }

    /**
     * Lit les parametres a partir d'un fichier (une valeur par ligne).
     *
     * @param cheminFichier Le chemin du fichier contenant les parametres.
     * @return les parametres lus (lignes non vides), ou null si le fichier est absent.
     */
    public static String[] lireParametres(String cheminFichier) {
        try (Scanner scanner = new Scanner(new File(cheminFichier), "UTF-8")) {
            java.util.List<String> params = new java.util.ArrayList<>();
            while (scanner.hasNextLine() && params.size() < 6) {
                String ligne = scanner.nextLine().trim();
                if (!ligne.isEmpty()) {
                    params.add(ligne);
                }
            }
            return params.toArray(new String[0]);
        } catch (FileNotFoundException e) {
            return null;
        }
    }
}
