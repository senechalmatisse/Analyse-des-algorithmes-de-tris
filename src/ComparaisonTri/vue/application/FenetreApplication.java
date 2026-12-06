package ComparaisonTri.vue.application;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.WindowConstants;

import ComparaisonTri.routeur.Route;
import ComparaisonTri.routeur.Routeur;

/**
 * Fenetre principale : barre de navigation a gauche, ecran courant au centre, barre d'etat en bas.
 */
public final class FenetreApplication extends JFrame implements Routeur.Afficheur {

    private static final long serialVersionUID = 1L;

    private final BarreLaterale barreLaterale;
    private final CardLayout cartes = new CardLayout();
    private final JPanel zoneEcrans = new JPanel(cartes);
    private final Set<Route> ajoutes = new HashSet<>();
    private final JLabel statut = Theme.legende(" ");
    private final JMenuBar menus = new JMenuBar();

    /** @param navigation appele quand l'utilisateur choisit un ecran dans la barre de navigation. */
    public FenetreApplication(Consumer<Route> navigation) {
        super("Analyse des algorithmes de tri");
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        setIconImages(icones());
        barreLaterale = new BarreLaterale(navigation);
        zoneEcrans.setBackground(Theme.FOND);

        JPanel barreEtat = new JPanel(new BorderLayout());
        barreEtat.setBackground(Theme.SURFACE);
        barreEtat.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDURE),
                Theme.marges(4, 12, 4, 12)));
        JLabel versionJava = Theme.legende("Java " + System.getProperty("java.version"));
        barreEtat.add(statut, BorderLayout.CENTER);
        barreEtat.add(versionJava, BorderLayout.EAST);

        JPanel contenu = new JPanel(new BorderLayout());
        contenu.add(barreLaterale, BorderLayout.WEST);
        contenu.add(zoneEcrans, BorderLayout.CENTER);
        contenu.add(barreEtat, BorderLayout.SOUTH);
        setContentPane(contenu);
        setJMenuBar(menus);

        // taille adaptee a l'ecran (petits portables compris)
        java.awt.Rectangle ecran = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setMinimumSize(new Dimension(Math.min(1000, ecran.width), Math.min(640, ecran.height)));
        setSize(new Dimension(Math.min(1320, ecran.width - 20), Math.min(860, ecran.height - 20)));
        setLocationRelativeTo(null);
        if (ecran.width < 1150 || ecran.height < 720) {
            setExtendedState(MAXIMIZED_BOTH);
        }
    }

    /** @return la barre de navigation. */
    public BarreLaterale getBarreLaterale() {
        return barreLaterale;
    }

    @Override
    public void afficher(Route route, JComponent vue) {
        if (ajoutes.add(route)) {
            zoneEcrans.add(vue, route.name());
        }
        cartes.show(zoneEcrans, route.name());
        barreLaterale.selectionner(route);
        setTitle(route.getLibelle() + " \u2014 Analyse des algorithmes de tri");
    }

    /** @param texte message affiche dans la barre d'etat. */
    public void setStatut(String texte) {
        statut.setText(texte == null || texte.isEmpty() ? " " : texte);
    }

    /**
     * Ajoute une entree de menu.
     *
     * @param menu      nom du menu (cree s'il n'existe pas).
     * @param libelle   texte de l'entree.
     * @param raccourci raccourci clavier (ou null).
     * @param action    action declenchee.
     */
    public void ajouterMenu(String menu, String libelle, KeyStroke raccourci, ActionListener action) {
        JMenu m = null;
        for (int i = 0; i < menus.getMenuCount(); i++) {
            if (menus.getMenu(i).getText().equals(menu)) {
                m = menus.getMenu(i);
            }
        }
        if (m == null) {
            m = new JMenu(menu);
            menus.add(m);
        }
        if (libelle == null) {
            m.addSeparator();
            return;
        }
        JMenuItem item = new JMenuItem(libelle);
        if (raccourci != null) {
            item.setAccelerator(raccourci);
        }
        item.addActionListener(action);
        m.add(item);
    }

    /** Icone de l'application (dessinee) : trois barres de hauteurs croissantes. */
    private static List<BufferedImage> icones() {
        List<BufferedImage> liste = new ArrayList<>();
        for (int taille : new int[]{16, 32, 64, 128}) {
            BufferedImage image = new BufferedImage(taille, taille, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = image.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(Theme.ACCENT);
            g.fillRoundRect(0, 0, taille, taille, taille / 4, taille / 4);
            g.setColor(Color.WHITE);
            double u = taille / 16.0;
            for (int k = 0; k < 4; k++) {
                int h = (int) Math.round((3 + 2.5 * k) * u);
                g.fillRect((int) Math.round((2.5 + 3 * k) * u), (int) Math.round(13 * u) - h,
                        (int) Math.max(1, Math.round(2 * u)), h);
            }
            g.dispose();
            liste.add(image);
        }
        return liste;
    }
}
