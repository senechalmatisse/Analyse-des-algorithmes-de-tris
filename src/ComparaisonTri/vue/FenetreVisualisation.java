package ComparaisonTri.vue;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import ComparaisonTri.controleur.VerifParams;
import ComparaisonTri.modele.algosTris.CatalogueTris;
import ComparaisonTri.modele.algosTris.Tri;
import ComparaisonTri.modele.generateur.Generateur;
import ComparaisonTri.modele.instrumentation.TableauInstrumente;
import ComparaisonTri.modele.instrumentation.TraceOperations;

/**
 * Fenetre de visualisation d'un algorithme de tri applique a un tableau genere.
 * <p>Usage :</p>
 * <pre>
 *   FenetreVisualisation generateur taille desordre repartition algorithme [graine]
 *                        [--capture image.png fraction] [--film dossier nombreImages]
 * </pre>
 * <ul>
 *   <li>sans option : ouvre la fenetre interactive ;</li>
 *   <li>{@code --capture} : enregistre une image du tri a une fraction (0 a 1) de son deroulement,
 *       sans ouvrir de fenetre (utilisable sans ecran) ;</li>
 *   <li>{@code --film} : enregistre une suite d'images (a assembler par exemple avec ffmpeg).</li>
 * </ul>
 * <p>
 * L'algorithme est execute une seule fois sur un {@link TableauInstrumente} qui enregistre chaque
 * operation ; la fenetre rejoue ensuite cette trace. Une taille de quelques centaines d'elements
 * donne la visualisation la plus lisible.
 * </p>
 *
 * @author Christopher Bird, Quentin Rondeau, Matisse Senechal, Universite de Caen Normandie, France
 */
public class FenetreVisualisation {

    /** Au-dela de cette taille, la visualisation est peu lisible (et la trace peut etre tronquee). */
    public static final int TAILLE_CONSEILLEE = 2000;

    /**
     * Methode principale pour lancer la fenetre d'interface graphique.
     *
     * @param args Les arguments de la ligne de commande.
     */
    public static void main(String[] args) {
        List<String> positionnels = new ArrayList<>();
        String fichierCapture = null;
        double fraction = 0.5;
        String dossierFilm = null;
        int nombreImages = 0;

        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("--capture") && i + 2 < args.length) {
                fichierCapture = args[++i];
                fraction = Double.parseDouble(args[++i]);
            } else if (args[i].equals("--film") && i + 2 < args.length) {
                dossierFilm = args[++i];
                nombreImages = Integer.parseInt(args[++i]);
            } else {
                positionnels.add(args[i]);
            }
        }

        if (positionnels.size() < 5) {
            System.err.println("Usage : generateur taille desordre repartition algorithme [graine] "
                    + "[--capture image.png fraction] [--film dossier nombreImages]");
            System.exit(1);
        }

        List<String> parametres = new ArrayList<>(positionnels.subList(0, 4));
        if (positionnels.size() > 5) {
            parametres.add(positionnels.get(5));
        }

        final Generateur generateur;
        final Tri tri;
        try {
            generateur = VerifParams.creerGenerateur(parametres.toArray(new String[0]));
            tri = CatalogueTris.creer(positionnels.get(4));
        } catch (IllegalArgumentException e) {
            System.err.println("Erreur : " + e.getMessage());
            System.exit(1);
            return;
        }

        if (generateur.getTaille() > TAILLE_CONSEILLEE) {
            System.err.println("Attention : au-dela de " + TAILLE_CONSEILLEE
                    + " elements, la visualisation est peu lisible et la trace peut etre tronquee.");
        }

        final LecteurTrace lecteur = enregistrer(generateur, tri);

        try {
            if (fichierCapture != null) {
                lecteur.allerA((int) Math.round(fraction * lecteur.nombreEtapes()));
                ImageIO.write(image(lecteur, titre(tri, generateur), 1280, 560), "png", new File(fichierCapture));
                System.out.println("Image enregistree : " + fichierCapture);
                return;
            }
            if (dossierFilm != null) {
                filmer(lecteur, titre(tri, generateur), new File(dossierFilm), nombreImages);
                return;
            }
        } catch (IOException e) {
            System.err.println("Erreur d'ecriture : " + e.getMessage());
            System.exit(1);
        }

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                afficherInterfaceGraphique(lecteur, tri, generateur);
            }
        });
    }

    /**
     * Execute le tri en enregistrant chaque operation.
     *
     * @param generateur le generateur du tableau.
     * @param tri        l'algorithme.
     * @return le lecteur pret a rejouer le tri.
     */
    public static LecteurTrace enregistrer(Generateur generateur, Tri tri) {
        int[] initial = generateur.getTableau();
        TableauInstrumente tableau = new TableauInstrumente(initial);
        TraceOperations trace = new TraceOperations();
        tableau.setObservateur(trace);
        tri.trier(tableau);
        return new LecteurTrace(initial, trace);
    }

    private static String titre(Tri tri, Generateur g) {
        return String.format(Locale.FRANCE, "%s  \u2013  n = %d, %d %% (%s, %s)", tri.getFiche().getNomAffiche(),
                g.getTaille(), g.getDesordre(), g.getForme(), g.getRepartition());
    }

    /** Dessine l'etat courant du lecteur dans une image (sans fenetre). */
    private static BufferedImage image(LecteurTrace lecteur, String titre, int largeur, int hauteur) {
        AffichageTableau affichage = new AffichageTableau(lecteur);
        affichage.setTitre(titre);
        affichage.setSize(largeur, hauteur);
        int position = lecteur.getPosition();
        affichage.marquerOperations(Math.max(0, position - 24), position);

        BufferedImage image = new BufferedImage(largeur, hauteur, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        affichage.paint(g);
        g.dispose();
        return image;
    }

    /** Enregistre nombreImages images regulierement espacees dans le deroulement du tri. */
    private static void filmer(LecteurTrace lecteur, String titre, File dossier, int nombreImages) throws IOException {
        if (!dossier.isDirectory() && !dossier.mkdirs()) {
            throw new IOException("Impossible de creer " + dossier);
        }
        int total = lecteur.nombreEtapes();
        for (int k = 0; k < nombreImages; k++) {
            int cible = (int) Math.round(total * (double) k / Math.max(1, nombreImages - 1));
            lecteur.allerA(cible);
            File fichier = new File(dossier, String.format("image_%04d.png", k));
            ImageIO.write(image(lecteur, titre, 960, 420), "png", fichier);
        }
        System.out.println(nombreImages + " images enregistrees dans " + dossier);
    }

    /**
     * Affiche la fenetre d'interface graphique.
     */
    private static void afficherInterfaceGraphique(LecteurTrace lecteur, Tri tri, Generateur generateur) {
        JFrame fenetre = new JFrame("Algorithme de tri : " + tri.getFiche().getNomAffiche());
        fenetre.getContentPane().add(new AffichageTri(lecteur, tri, generateur));
        fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        fenetre.pack();
        fenetre.setLocationRelativeTo(null);
        fenetre.setExtendedState(JFrame.MAXIMIZED_BOTH);
        fenetre.setVisible(true);
    }
}
