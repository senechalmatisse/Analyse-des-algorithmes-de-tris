package ComparaisonTri.vue.application.graphiques;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JComponent;
import javax.swing.Timer;

import ComparaisonTri.vue.application.Theme;

/**
 * Barre d'avancement fine : remplissage proportionnel, ou segment anime quand la duree est
 * inconnue.
 */
public final class BarreAvancement extends JComponent {

    private static final long serialVersionUID = 1L;
    private static final Color PISTE = new Color(0xE3E7EC);

    private double valeur;
    private boolean indetermine;
    private int phase;
    private final Timer animation = new Timer(40, e -> {
        phase = (phase + 3) % 200;
        repaint();
    });

    /** Cree une barre vide. */
    public BarreAvancement() {
        setOpaque(false);
    }

    /** @param fraction l'avancement entre 0 et 1. */
    public void setValeur(double fraction) {
        this.valeur = Math.max(0, Math.min(1, fraction));
        setToolTipText(Math.round(valeur * 100) + " %");
        repaint();
    }

    /** @param oui vrai si la duree est inconnue (segment anime). */
    public void setIndetermine(boolean oui) {
        if (oui == indetermine) {
            return;
        }
        indetermine = oui;
        if (oui && isShowing()) {
            animation.start();
        } else {
            animation.stop();
        }
        repaint();
    }

    @Override
    public void removeNotify() {
        animation.stop();
        super.removeNotify();
    }

    @Override
    public void addNotify() {
        super.addNotify();
        if (indetermine) {
            animation.start();
        }
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(200, 10);
    }

    @Override
    protected void paintComponent(Graphics graphique) {
        Graphics2D g = (Graphics2D) graphique.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int h = 8;
        int y = (getHeight() - h) / 2;
        int l = getWidth();
        g.setColor(PISTE);
        g.fillRoundRect(0, y, l, h, h, h);
        g.setColor(Theme.ACCENT);
        if (indetermine) {
            int largeur = Math.max(30, l / 4);
            int x = (int) ((phase / 200.0) * (l + largeur)) - largeur;
            g.setClip(0, y, l, h);
            g.fillRoundRect(x, y, largeur, h, h, h);
        } else if (valeur > 0) {
            g.fillRoundRect(0, y, Math.max(h, (int) Math.round(valeur * l)), h, h, h);
        }
        g.dispose();
    }
}
