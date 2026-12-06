package ComparaisonTri.vue.application;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Rectangle;

import javax.swing.JPanel;
import javax.swing.Scrollable;

/**
 * Panneau place dans un ascenseur vertical : il prend toujours la largeur visible, si bien que
 * son contenu s'adapte a la largeur au lieu d'etre coupe.
 */
final class PanneauDefilant extends JPanel implements Scrollable {

    private static final long serialVersionUID = 1L;

    /** @param contenu le contenu, place en haut du panneau. */
    PanneauDefilant(Component contenu) {
        super(new BorderLayout());
        setOpaque(false);
        add(contenu, BorderLayout.NORTH);
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) {
        return 16;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
        return Math.max(16, visible.height - 32);
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return false;
    }
}
