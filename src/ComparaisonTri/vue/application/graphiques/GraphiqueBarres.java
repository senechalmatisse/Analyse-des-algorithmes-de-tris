package ComparaisonTri.vue.application.graphiques;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.JComponent;

import ComparaisonTri.vue.application.Formats;
import ComparaisonTri.vue.application.Theme;

/**
 * Classement horizontal : une barre par algorithme, la plus courte (la meilleure) en haut.
 * <p>Survoler une barre affiche le detail ; cliquer la selectionne.</p>
 */
public final class GraphiqueBarres extends JComponent {

    private static final long serialVersionUID = 1L;
    private static final int HAUTEUR_LIGNE = 24;
    private static final int EPAISSEUR = 14;
    private static final int MARGE_HAUT = 30;
    private static final int MARGE_BAS = 10;

    /** Une barre du classement. */
    public static final class Barre {
        private final String identifiant;
        private final String libelle;
        private final double valeur;
        private final String texteValeur;

        /**
         * @param identifiant identifiant (renvoye lors d'un clic).
         * @param libelle     texte affiche a gauche.
         * @param valeur      longueur de la barre.
         * @param texteValeur valeur affichee au bout de la barre.
         */
        public Barre(String identifiant, String libelle, double valeur, String texteValeur) {
            this.identifiant = identifiant;
            this.libelle = libelle;
            this.valeur = valeur;
            this.texteValeur = texteValeur;
        }
    }

    private List<Barre> barres = new ArrayList<>();
    private boolean log;
    private String selection;
    private int survol = -1;
    private Consumer<String> ecouteurSelection;
    private String messageVide = "";

    /** Cree un graphique vide. */
    public GraphiqueBarres() {
        setOpaque(true);
        setBackground(Theme.SURFACE);
        setToolTipText("");
        MouseAdapter souris = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int i = ligneSous(e.getY());
                if (i != survol) {
                    survol = i;
                    setCursor(Cursor.getPredefinedCursor(i >= 0 ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                survol = -1;
                repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                int i = ligneSous(e.getY());
                if (i >= 0 && ecouteurSelection != null) {
                    ecouteurSelection.accept(barres.get(i).identifiant);
                }
            }
        };
        addMouseListener(souris);
        addMouseMotionListener(souris);
    }

    /**
     * @param nouvelles les barres, dans l'ordre d'affichage.
     * @param echelleLog vrai pour une echelle logarithmique.
     */
    public void setBarres(List<Barre> nouvelles, boolean echelleLog) {
        this.barres = new ArrayList<>(nouvelles);
        this.log = echelleLog;
        this.survol = -1;
        revalidate();
        repaint();
    }

    /** @param message texte affiche quand il n'y a aucune barre. */
    public void setMessageVide(String message) {
        this.messageVide = message;
        repaint();
    }

    /** @param identifiant barre mise en evidence (ou null). */
    public void setSelection(String identifiant) {
        this.selection = identifiant;
        repaint();
    }

    /** @param ecouteur appele avec l'identifiant de la barre cliquee. */
    public void setEcouteurSelection(Consumer<String> ecouteur) {
        this.ecouteurSelection = ecouteur;
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(560, MARGE_HAUT + MARGE_BAS + Math.max(4, barres.size()) * HAUTEUR_LIGNE);
    }

    private int ligneSous(int y) {
        int i = (y - MARGE_HAUT) / HAUTEUR_LIGNE;
        return y >= MARGE_HAUT && i < barres.size() ? i : -1;
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        int i = ligneSous(e.getY());
        if (i < 0) {
            return null;
        }
        Barre b = barres.get(i);
        double meilleur = Double.MAX_VALUE;
        for (Barre autre : barres) {
            if (autre.valeur > 0) {
                meilleur = Math.min(meilleur, autre.valeur);
            }
        }
        String rapport = b.valeur > 0 && meilleur < Double.MAX_VALUE && b.valeur > meilleur
                ? "<br>" + Formats.significatif(b.valeur / meilleur) + " fois plus que le meilleur" : "";
        return "<html><b>" + (i + 1) + ". " + b.libelle + "</b><br>" + b.texteValeur + rapport
                + "<br><i>Cliquer pour s\u00e9lectionner</i></html>";
    }

    @Override
    protected void paintComponent(Graphics graphique) {
        Graphics2D g = (Graphics2D) graphique.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(getBackground());
        g.fillRect(0, 0, getWidth(), getHeight());
        if (barres.isEmpty()) {
            g.setColor(Theme.ENCRE_SECONDAIRE);
            g.setFont(Theme.police(Font.PLAIN, 13));
            FontMetrics fm = g.getFontMetrics();
            g.drawString(messageVide, (getWidth() - fm.stringWidth(messageVide)) / 2, getHeight() / 2);
            g.dispose();
            return;
        }

        Font police = Theme.police(Font.PLAIN, 12);
        g.setFont(police);
        FontMetrics fm = g.getFontMetrics();
        int largeurLibelles = 0;
        int largeurValeurs = 0;
        double max = 0;
        double minPositif = Double.MAX_VALUE;
        for (Barre b : barres) {
            largeurLibelles = Math.max(largeurLibelles, fm.stringWidth(b.libelle));
            largeurValeurs = Math.max(largeurValeurs, fm.stringWidth(b.texteValeur));
            max = Math.max(max, b.valeur);
            if (b.valeur > 0) {
                minPositif = Math.min(minPositif, b.valeur);
            }
        }
        largeurLibelles = Math.min(largeurLibelles, 210);
        int x0 = 12 + largeurLibelles + 10;
        int x1 = getWidth() - largeurValeurs - 18;
        if (x1 - x0 < 60) {
            x1 = x0 + 60;
        }
        Echelle echelle = log && minPositif < Double.MAX_VALUE ? Echelle.logarithmique(minPositif, max)
                : Echelle.lineaire(0, max, 5);
        int y0 = MARGE_HAUT;
        int y1 = MARGE_HAUT + barres.size() * HAUTEUR_LIGNE;

        // grille et graduations (en haut)
        for (double v : echelle.graduations()) {
            int x = x0 + (int) Math.round(echelle.position(v) * (x1 - x0));
            g.setColor(Theme.GRILLE);
            g.drawLine(x, y0 - 4, x, y1);
            g.setColor(Theme.ENCRE_SECONDAIRE);
            String t = Formats.graduation(v);
            g.drawString(t, x - fm.stringWidth(t) / 2, y0 - 10);
        }
        g.setColor(Theme.AXE);
        g.drawLine(x0, y0 - 4, x0, y1);

        for (int i = 0; i < barres.size(); i++) {
            Barre b = barres.get(i);
            int yLigne = y0 + i * HAUTEUR_LIGNE;
            boolean choisi = b.identifiant.equals(selection);
            if (i == survol || choisi) {
                g.setColor(choisi ? Theme.ACCENT_PALE : new Color(0xF4F6F9));
                g.fillRect(0, yLigne, getWidth(), HAUTEUR_LIGNE);
            }
            int yTexte = yLigne + (HAUTEUR_LIGNE - fm.getHeight()) / 2 + fm.getAscent();
            g.setColor(Theme.ENCRE);
            g.setFont(choisi ? police.deriveFont(Font.BOLD) : police);
            String libelle = tronquer(b.libelle, g.getFontMetrics(), largeurLibelles);
            g.drawString(libelle, x0 - 10 - g.getFontMetrics().stringWidth(libelle), yTexte);
            g.setFont(police);

            double p = echelle.position(b.valeur);
            int longueur = Double.isNaN(p) ? 0 : (int) Math.round(Math.max(0, p) * (x1 - x0));
            if (longueur > 0) {
                g.setColor(choisi ? Theme.ACCENT_FONCE : Theme.ACCENT);
                g.fill(barreArrondie(x0 + 1, yLigne + (HAUTEUR_LIGNE - EPAISSEUR) / 2.0, Math.max(2, longueur - 1),
                        EPAISSEUR));
            }
            g.setColor(Theme.ENCRE_SECONDAIRE);
            g.drawString(b.texteValeur, x0 + longueur + 6, yTexte);
        }
        g.dispose();
    }

    /** Barre ancree a gauche, arrondie (4 px) au bout seulement. */
    private static Path2D barreArrondie(double x, double y, double l, double h) {
        double r = Math.min(4, l / 2);
        Path2D p = new Path2D.Double();
        p.moveTo(x, y);
        p.lineTo(x + l - r, y);
        p.quadTo(x + l, y, x + l, y + r);
        p.lineTo(x + l, y + h - r);
        p.quadTo(x + l, y + h, x + l - r, y + h);
        p.lineTo(x, y + h);
        p.closePath();
        return p;
    }

    static String tronquer(String texte, FontMetrics fm, int largeur) {
        if (fm.stringWidth(texte) <= largeur) {
            return texte;
        }
        String t = texte;
        while (t.length() > 1 && fm.stringWidth(t + "\u2026") > largeur) {
            t = t.substring(0, t.length() - 1);
        }
        return t + "\u2026";
    }

    /** Trait fin utilise par les graphiques. */
    static final BasicStroke TRAIT_FIN = new BasicStroke(1f);
}
