package ComparaisonTri.vue.application.graphiques;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

import javax.imageio.ImageIO;
import javax.swing.JComponent;

import ComparaisonTri.vue.application.Formats;
import ComparaisonTri.vue.application.Theme;

/**
 * Courbes : une mesure en fonction du desordre (ou de la taille), une courbe par algorithme.
 * <p>Survoler le graphique affiche, pour l'abscisse la plus proche, la valeur de chaque courbe.</p>
 */
public final class GraphiqueCourbes extends JComponent {

    private static final long serialVersionUID = 1L;

    /** Une courbe. */
    public static final class Serie {
        private final String libelle;
        private final Color couleur;
        private final double[] x;
        private final double[] y;

        /**
         * @param libelle nom affiche dans la legende.
         * @param couleur couleur de la courbe.
         * @param x       abscisses croissantes.
         * @param y       ordonnees.
         */
        public Serie(String libelle, Color couleur, double[] x, double[] y) {
            this.libelle = libelle;
            this.couleur = couleur;
            this.x = x.clone();
            this.y = y.clone();
        }
    }

    private List<Serie> series = new ArrayList<>();
    private String titre = "";
    private String titreX = "";
    private String titreY = "";
    private String suffixeX = "";
    private boolean logX;
    private boolean logY;
    private String messageVide = "Aucune donn\u00e9e \u00e0 afficher.";
    private double xSurvol = Double.NaN;

    // geometrie du dernier dessin (pour le survol)
    private int gauche;
    private int droite;
    private Echelle echelleX;

    /** Cree un graphique vide. */
    public GraphiqueCourbes() {
        setOpaque(true);
        setBackground(Theme.SURFACE);
        MouseAdapter souris = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                double x = abscisseProche(e.getX());
                if (Double.compare(x, xSurvol) != 0) {
                    xSurvol = x;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                xSurvol = Double.NaN;
                repaint();
            }
        };
        addMouseListener(souris);
        addMouseMotionListener(souris);
    }

    /**
     * Remplace le contenu du graphique.
     *
     * @param nouvelles les courbes.
     * @param titreGraphique titre affiche au-dessus du graphique.
     * @param axeX     titre de l'axe horizontal.
     * @param uniteX   unite ajoutee aux graduations horizontales (ex. "%").
     * @param axeY     titre de l'axe vertical.
     * @param echelleLogX vrai pour un axe horizontal logarithmique.
     * @param echelleLogY vrai pour un axe vertical logarithmique.
     */
    public void setSeries(List<Serie> nouvelles, String titreGraphique, String axeX, String uniteX, String axeY,
                          boolean echelleLogX, boolean echelleLogY) {
        this.series = new ArrayList<>(nouvelles);
        this.titre = titreGraphique;
        this.titreX = axeX;
        this.suffixeX = uniteX;
        this.titreY = axeY;
        this.logX = echelleLogX;
        this.logY = echelleLogY;
        this.xSurvol = Double.NaN;
        repaint();
    }

    /** @param message texte affiche quand il n'y a aucune courbe. */
    public void setMessageVide(String message) {
        this.messageVide = message;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(640, 420);
    }

    private double abscisseProche(int pixel) {
        if (echelleX == null || series.isEmpty() || pixel < gauche - 20 || pixel > droite + 20) {
            return Double.NaN;
        }
        double meilleur = Double.NaN;
        int distance = Integer.MAX_VALUE;
        for (Serie s : series) {
            for (double x : s.x) {
                int px = gauche + (int) Math.round(echelleX.position(x) * (droite - gauche));
                if (Math.abs(px - pixel) < distance) {
                    distance = Math.abs(px - pixel);
                    meilleur = x;
                }
            }
        }
        return meilleur;
    }

    /**
     * Enregistre le graphique au format PNG (resolution doublee, pour un rapport).
     *
     * @param fichier le fichier.
     * @throws IOException en cas d'erreur d'ecriture.
     */
    public void exporterPNG(File fichier) throws IOException {
        int l = Math.max(getWidth(), 900);
        int h = Math.max(getHeight(), 560);
        BufferedImage image = new BufferedImage(l * 2, h * 2, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.scale(2, 2);
        double survol = xSurvol;
        xSurvol = Double.NaN;
        dessiner(g, l, h);
        xSurvol = survol;
        g.dispose();
        ImageIO.write(image, "png", fichier);
    }

    @Override
    protected void paintComponent(Graphics graphique) {
        Graphics2D g = (Graphics2D) graphique.create();
        dessiner(g, getWidth(), getHeight());
        g.dispose();
    }

    private void dessiner(Graphics2D g, int largeur, int hauteur) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setColor(Theme.SURFACE);
        g.fillRect(0, 0, largeur, hauteur);
        Font police = Theme.police(Font.PLAIN, 12);
        g.setFont(police);
        FontMetrics fm = g.getFontMetrics();

        // titre (et sous-titre apres "-"), coupes s'ils sont trop longs
        int y = 8;
        if (!titre.isEmpty()) {
            int i = titre.indexOf(" \u2014 ");
            String principal = i < 0 ? titre : titre.substring(0, i);
            String secondaire = i < 0 ? "" : titre.substring(i + 3);
            g.setFont(Theme.police(Font.BOLD, 14));
            g.setColor(Theme.ENCRE);
            g.drawString(GraphiqueBarres.tronquer(principal, g.getFontMetrics(), largeur - 28), 14,
                    y + g.getFontMetrics().getAscent());
            y += g.getFontMetrics().getHeight() + 2;
            g.setFont(police);
            if (!secondaire.isEmpty()) {
                g.setColor(Theme.ENCRE_SECONDAIRE);
                g.drawString(GraphiqueBarres.tronquer(Character.toUpperCase(secondaire.charAt(0)) + secondaire.substring(1),
                        fm, largeur - 28), 14, y + fm.getAscent());
                y += fm.getHeight();
            }
            y += 6;
        }
        if (series.isEmpty()) {
            g.setColor(Theme.ENCRE_SECONDAIRE);
            g.drawString(messageVide, (largeur - fm.stringWidth(messageVide)) / 2, hauteur / 2);
            echelleX = null;
            return;
        }

        // legende (au moins deux courbes)
        if (series.size() >= 2) {
            int x = 14;
            for (Serie s : series) {
                int l = 26 + fm.stringWidth(s.libelle) + 16;
                if (x + l > largeur - 10) {
                    x = 14;
                    y += fm.getHeight() + 4;
                }
                int milieu = y + fm.getHeight() / 2;
                g.setColor(s.couleur);
                g.setStroke(new BasicStroke(2f));
                g.draw(new Line2D.Double(x, milieu, x + 18, milieu));
                pastille(g, x + 9, milieu, s.couleur, 7);
                g.setColor(Theme.ENCRE);
                g.drawString(s.libelle, x + 24, y + fm.getAscent());
                x += l;
            }
            y += fm.getHeight() + 8;
        }

        // echelles
        double minX = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE;
        double maxY = 0;
        double minPositifY = Double.MAX_VALUE;
        double minPositifX = Double.MAX_VALUE;
        for (Serie s : series) {
            for (int i = 0; i < s.x.length; i++) {
                minX = Math.min(minX, s.x[i]);
                maxX = Math.max(maxX, s.x[i]);
                if (s.x[i] > 0) {
                    minPositifX = Math.min(minPositifX, s.x[i]);
                }
                maxY = Math.max(maxY, s.y[i]);
                if (s.y[i] > 0) {
                    minPositifY = Math.min(minPositifY, s.y[i]);
                }
            }
        }
        Echelle ey = logY && minPositifY < Double.MAX_VALUE ? Echelle.logarithmique(minPositifY, maxY)
                : Echelle.lineaire(0, maxY, 6);
        Echelle ex = logX && minPositifX < Double.MAX_VALUE ? Echelle.logarithmique(minPositifX, maxX)
                : Echelle.lineaireBornee(minX, maxX);
        int largeurGraduationsY = 0;
        for (double v : ey.graduations()) {
            largeurGraduationsY = Math.max(largeurGraduationsY, fm.stringWidth(Formats.graduation(v)));
        }
        gauche = 14 + fm.getHeight() + 6 + largeurGraduationsY + 8;
        droite = largeur - 24;
        int haut = y + 6;
        int bas = hauteur - 14 - fm.getHeight() * 2 - 8;
        echelleX = ex;
        if (bas - haut < 60 || droite - gauche < 80) {
            return;
        }

        // grille horizontale et graduations Y
        g.setStroke(new BasicStroke(1f));
        for (double v : ey.graduations()) {
            int py = bas - (int) Math.round(ey.position(v) * (bas - haut));
            g.setColor(Theme.GRILLE);
            g.drawLine(gauche, py, droite, py);
            g.setColor(Theme.ENCRE_SECONDAIRE);
            String t = Formats.graduation(v);
            g.drawString(t, gauche - 8 - fm.stringWidth(t), py + fm.getAscent() / 2 - 1);
        }
        // graduations X
        for (double v : ex.graduations()) {
            int px = gauche + (int) Math.round(ex.position(v) * (droite - gauche));
            g.setColor(Theme.AXE);
            g.drawLine(px, bas, px, bas + 4);
            g.setColor(Theme.ENCRE_SECONDAIRE);
            String t = Formats.graduation(v) + suffixeX;
            g.drawString(t, px - fm.stringWidth(t) / 2, bas + 6 + fm.getAscent());
        }
        g.setColor(Theme.AXE);
        g.drawLine(gauche, bas, droite, bas);

        // titres des axes
        g.setColor(Theme.ENCRE_SECONDAIRE);
        g.drawString(titreX, gauche + (droite - gauche - fm.stringWidth(titreX)) / 2, hauteur - 12);
        Graphics2D gy = (Graphics2D) g.create();
        gy.rotate(-Math.PI / 2);
        gy.drawString(titreY, -(haut + (bas - haut + fm.stringWidth(titreY)) / 2), 14 + fm.getAscent());
        gy.dispose();

        // ligne de survol
        int pxSurvol = Double.isNaN(xSurvol) ? -1 : gauche + (int) Math.round(ex.position(xSurvol) * (droite - gauche));
        if (pxSurvol >= 0) {
            g.setColor(Theme.AXE);
            g.drawLine(pxSurvol, haut, pxSurvol, bas);
        }

        // courbes puis points
        for (Serie s : series) {
            Path2D trace = new Path2D.Double();
            boolean commence = false;
            for (int i = 0; i < s.x.length; i++) {
                double px = gauche + ex.position(s.x[i]) * (droite - gauche);
                double py = bas - ey.position(s.y[i]) * (bas - haut);
                if (Double.isNaN(px) || Double.isNaN(py)) {
                    commence = false;
                    continue;
                }
                if (commence) {
                    trace.lineTo(px, py);
                } else {
                    trace.moveTo(px, py);
                    commence = true;
                }
            }
            g.setColor(s.couleur);
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(trace);
        }
        for (Serie s : series) {
            for (int i = 0; i < s.x.length; i++) {
                double px = gauche + ex.position(s.x[i]) * (droite - gauche);
                double py = bas - ey.position(s.y[i]) * (bas - haut);
                if (!Double.isNaN(px) && !Double.isNaN(py)) {
                    boolean actif = Double.compare(s.x[i], xSurvol) == 0;
                    pastille(g, px, py, s.couleur, actif ? 10 : s.x.length > 25 ? 0 : 7);
                }
            }
        }
        if (pxSurvol >= 0) {
            bulle(g, fm, pxSurvol, haut, largeur);
        }
    }

    /** Point de donnee, entoure d'un anneau de la couleur du fond pour rester lisible. */
    private static void pastille(Graphics2D g, double x, double y, Color couleur, double diametre) {
        if (diametre <= 0) {
            return;
        }
        g.setColor(Theme.SURFACE);
        g.fill(new Ellipse2D.Double(x - diametre / 2 - 2, y - diametre / 2 - 2, diametre + 4, diametre + 4));
        g.setColor(couleur);
        g.fill(new Ellipse2D.Double(x - diametre / 2, y - diametre / 2, diametre, diametre));
    }

    /** Bulle d'information : valeurs de toutes les courbes pour l'abscisse survolee. */
    private void bulle(Graphics2D g, FontMetrics fm, int px, int haut, int largeur) {
        List<String> lignes = new ArrayList<>();
        List<Color> couleurs = new ArrayList<>();
        List<double[]> tri = new ArrayList<>();
        for (int k = 0; k < series.size(); k++) {
            Serie s = series.get(k);
            for (int i = 0; i < s.x.length; i++) {
                if (Double.compare(s.x[i], xSurvol) == 0) {
                    tri.add(new double[]{s.y[i], k});
                }
            }
        }
        tri.sort((a, b) -> Double.compare(b[0], a[0]));
        for (double[] t : tri) {
            Serie s = series.get((int) t[1]);
            lignes.add(s.libelle + " : " + Formats.significatif(t[0]));
            couleurs.add(s.couleur);
        }
        String entete = titreX + " : " + Formats.significatif(xSurvol) + suffixeX;
        int l = fm.stringWidth(entete);
        for (String s : lignes) {
            l = Math.max(l, fm.stringWidth(s) + 16);
        }
        l += 20;
        int h = (lignes.size() + 1) * (fm.getHeight() + 2) + 14;
        int x = px + 14;
        if (x + l > largeur - 6) {
            x = px - 14 - l;
        }
        int y = haut + 4;
        g.setColor(new Color(0x2B, 0x2F, 0x36, 238));
        g.fillRoundRect(x, y, l, h, 10, 10);
        g.setColor(Color.WHITE);
        g.setFont(fm.getFont().deriveFont(Font.BOLD));
        g.drawString(entete, x + 10, y + 8 + fm.getAscent());
        g.setFont(fm.getFont());
        for (int i = 0; i < lignes.size(); i++) {
            int yl = y + 8 + (i + 1) * (fm.getHeight() + 2);
            g.setColor(couleurs.get(i));
            g.fillRoundRect(x + 10, yl + fm.getAscent() / 2 - 3, 9, 9, 3, 3);
            g.setColor(Color.WHITE);
            g.drawString(lignes.get(i), x + 26, yl + fm.getAscent());
        }
    }

    /** @return les abscisses de toutes les courbes (pour les tests). */
    TreeSet<Double> abscisses() {
        TreeSet<Double> t = new TreeSet<>();
        for (Serie s : series) {
            for (double x : s.x) {
                t.add(x);
            }
        }
        return t;
    }
}
