package ComparaisonTri.vue.application;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.Icon;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.ListSelectionModel;

import ComparaisonTri.modele.application.DonneesCampagne;
import ComparaisonTri.modele.application.EtatTache;
import ComparaisonTri.modele.application.Mesure;
import ComparaisonTri.modele.application.ModeleResultats;
import ComparaisonTri.vue.application.graphiques.GraphiqueCourbes;
import ComparaisonTri.vue.application.graphiques.VisionneuseImage;

/**
 * Ecran "Resultats" : courbes interactives d'un fichier de mesures et galerie des figures.
 */
public final class EcranResultats extends Ecran {

    private static final long serialVersionUID = 1L;
    private static final Pattern NOM_EXPERIENCE = Pattern.compile("(.+)_(\\d{4})-(\\d{2})-(\\d{2})_(\\d{2})h(\\d{2})(.*)\\.csv");

    /** Actions de l'utilisateur, traitees par le controleur. */
    public interface Actions {
        /** @param fichier le fichier de mesures a ouvrir. */
        void choisirFichier(File fichier);

        /** Choisir un fichier de mesures sur le disque. */
        void ouvrirAutreFichier();

        /** @param experience l'experience a afficher. */
        void choisirExperience(String experience);

        /** @param mesure la mesure a afficher. */
        void choisirMesure(Mesure mesure);

        /**
         * @param dimension la dimension filtree.
         * @param valeur    la valeur imposee.
         */
        void choisirFiltre(String dimension, String valeur);

        /** @param algorithme l'algorithme a afficher ou masquer. */
        void basculerAlgorithme(String algorithme);

        /** @param log vrai pour une echelle logarithmique. */
        void choisirEchelleLog(boolean log);

        /** Enregistrer le graphique en image. */
        void exporterImage();

        /** Produire les figures du fichier courant avec Python. */
        void produireFigures();

        /** Arreter la production des figures. */
        void annulerFigures();

        /** Ouvrir le dossier des figures. */
        void ouvrirDossierFigures();

        /** @param figure l'image a ouvrir dans la visionneuse du systeme. */
        void ouvrirFigure(File figure);
    }

    private final ModeleResultats modele;
    private final JComboBox<File> fichiers = new JComboBox<>();
    private final JLabel infoFichier = Theme.legende(" ");
    private final JComboBox<String> experience = new JComboBox<>();
    private final JComboBox<Mesure> mesure = new JComboBox<>(new Mesure[]{Mesure.COMPARAISONS, Mesure.ACCES,
        Mesure.ECRITURES, Mesure.LECTURES, Mesure.TEMPS});
    private final JPanel filtres = Theme.transparent(null);
    private final JCheckBox echelleLog = new JCheckBox("\u00c9chelle logarithmique");
    private final JPanel listeAlgorithmes = Theme.transparent(null);
    private final List<JCheckBox> casesAlgorithmes = new ArrayList<>();
    private final List<JLabel> pastilles = new ArrayList<>();
    private final GraphiqueCourbes graphique = new GraphiqueCourbes();
    private final JLabel lecture = Theme.legende(" ");
    private final JLabel limite = Theme.legende(" ");
    private final DefaultListModel<File> figures = new DefaultListModel<>();
    private final JList<File> listeFigures = new JList<>(figures);
    private final VisionneuseImage visionneuse = new VisionneuseImage();
    private final JLabel etatPython = Theme.legende(" ");
    private final Bouton produire = new Bouton("Produire les figures (Python)", Icones.icone(Icones.Nom.RESULTATS, 16,
            Theme.ENCRE), Bouton.Style.SECONDAIRE);
    private final BarreProgression progression = new BarreProgression(600);
    private String experienceAffichee;
    private DonneesCampagne donneesAffichees;
    private boolean miseAJour;
    private Actions actions;

    /** @param modele le modele observe. */
    public EcranResultats(ModeleResultats modele) {
        super("R\u00e9sultats des exp\u00e9riences",
                "Explorez les mesures : choisissez une exp\u00e9rience, une mesure et les algorithmes \u00e0 comparer.");
        this.modele = modele;

        JPanel contenu = Theme.transparent(new BorderLayout(0, 12));
        contenu.add(barreFichier(), BorderLayout.NORTH);
        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab("Courbes interactives", ongletCourbes());
        onglets.addTab("Figures", ongletFigures());
        contenu.add(onglets, BorderLayout.CENTER);
        setContenu(contenu);

        modele.ajouterEcouteur(e -> {
            switch (e.getPropertyName()) {
                case "fichiers":
                    afficherFichiers();
                    break;
                case "donnees":
                case "vue":
                    afficherDonnees();
                    break;
                case "python":
                case "etat":
                    afficherPython();
                    break;
                case "figures":
                    afficherFigures();
                    break;
                default:
                    break;
            }
        });
        progression.lier(modele);
        afficherFichiers();
        afficherDonnees();
        afficherPython();
    }

    private JComponent barreFichier() {
        JPanel carte = Theme.carte(new BorderLayout(10, 0));
        carte.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(
                Theme.BORDURE), Theme.marges(10, 14, 10, 14)));
        JLabel l = Theme.texte("Fichier de mesures");
        l.setLabelFor(fichiers);
        fichiers.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> liste, Object valeur, int index, boolean choisi,
                                                          boolean focus) {
                return super.getListCellRendererComponent(liste, valeur == null ? "(aucun fichier)"
                        : nomFichier((File) valeur), index, choisi, focus);
            }
        });
        fichiers.addActionListener(e -> {
            if (!miseAJour && fichiers.getSelectedItem() != null) {
                actions.choisirFichier((File) fichiers.getSelectedItem());
            }
        });
        Bouton autre = new Bouton("Ouvrir un autre fichier\u2026", Icones.icone(Icones.Nom.DOSSIER, 16, Theme.ENCRE),
                Bouton.Style.SECONDAIRE);
        autre.addActionListener(e -> actions.ouvrirAutreFichier());
        JPanel centre = Theme.transparent(new BorderLayout(10, 0));
        centre.add(fichiers, BorderLayout.CENTER);
        centre.add(infoFichier, BorderLayout.EAST);
        carte.add(l, BorderLayout.WEST);
        carte.add(centre, BorderLayout.CENTER);
        carte.add(autre, BorderLayout.EAST);
        return carte;
    }

    private JComponent ongletCourbes() {
        JPanel controles = Theme.transparent(null);
        controles.setLayout(new BoxLayout(controles, BoxLayout.Y_AXIS));
        controles.setBorder(Theme.marges(12, 12, 12, 12));
        ajouterChamp(controles, "Exp\u00e9rience", experience);
        experience.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> liste, Object valeur, int index, boolean choisi,
                                                          boolean focus) {
                return super.getListCellRendererComponent(liste, valeur == null ? "" : Libelles.experience(
                        valeur.toString()), index, choisi, focus);
            }
        });
        experience.addActionListener(e -> {
            if (!miseAJour && experience.getSelectedItem() != null) {
                actions.choisirExperience((String) experience.getSelectedItem());
            }
        });
        ajouterChamp(controles, "Mesure", mesure);
        mesure.addActionListener(e -> {
            if (!miseAJour) {
                actions.choisirMesure((Mesure) mesure.getSelectedItem());
            }
        });
        filtres.setLayout(new BoxLayout(filtres, BoxLayout.Y_AXIS));
        filtres.setAlignmentX(LEFT_ALIGNMENT);
        controles.add(filtres);
        controles.add(Box.createVerticalStrut(8));
        echelleLog.setOpaque(false);
        echelleLog.setAlignmentX(LEFT_ALIGNMENT);
        echelleLog.setToolTipText("Chaque graduation vaut 10 fois la pr\u00e9c\u00e9dente : utile quand les valeurs sont tr\u00e8s diff\u00e9rentes.");
        echelleLog.addActionListener(e -> actions.choisirEchelleLog(echelleLog.isSelected()));
        controles.add(echelleLog);
        controles.add(Box.createVerticalStrut(14));
        controles.add(Theme.texte("Algorithmes affich\u00e9s (" + ModeleResultats.SERIES_MAX + " au plus)"));
        controles.add(Box.createVerticalStrut(4));
        listeAlgorithmes.setLayout(new BoxLayout(listeAlgorithmes, BoxLayout.Y_AXIS));
        listeAlgorithmes.setAlignmentX(LEFT_ALIGNMENT);
        controles.add(listeAlgorithmes);
        controles.add(Box.createVerticalStrut(4));
        controles.add(limite);
        JPanel haut = Theme.transparent(new BorderLayout());
        haut.add(controles, BorderLayout.NORTH);
        javax.swing.JScrollPane s = defilement(haut);
        s.setPreferredSize(new Dimension(300, 100));

        JPanel droite = Theme.transparent(new BorderLayout(0, 8));
        droite.setBorder(Theme.marges(12, 4, 12, 12));
        graphique.setBorder(javax.swing.BorderFactory.createLineBorder(Theme.BORDURE));
        droite.add(graphique, BorderLayout.CENTER);
        JPanel bas = Theme.transparent(new BorderLayout(10, 0));
        bas.add(lecture, BorderLayout.CENTER);
        Bouton image = new Bouton("Enregistrer l'image\u2026", Icones.icone(Icones.Nom.EXPORTER, 16, Theme.ENCRE),
                Bouton.Style.SECONDAIRE);
        image.addActionListener(e -> actions.exporterImage());
        bas.add(image, BorderLayout.EAST);
        droite.add(bas, BorderLayout.SOUTH);

        JPanel onglet = new JPanel(new BorderLayout());
        onglet.setBackground(Theme.SURFACE);
        onglet.add(s, BorderLayout.WEST);
        onglet.add(droite, BorderLayout.CENTER);
        return onglet;
    }

    private static void ajouterChamp(JPanel panneau, String libelle, JComponent champ) {
        JLabel l = Theme.texte(libelle);
        l.setLabelFor(champ);
        panneau.add(l);
        panneau.add(Box.createVerticalStrut(3));
        champ.setAlignmentX(LEFT_ALIGNMENT);
        champ.setMaximumSize(new Dimension(Integer.MAX_VALUE, champ.getPreferredSize().height));
        panneau.add(champ);
        panneau.add(Box.createVerticalStrut(10));
    }

    private JComponent ongletFigures() {
        JPanel onglet = new JPanel(new BorderLayout(0, 8));
        onglet.setBackground(Theme.SURFACE);
        onglet.setBorder(Theme.marges(12, 12, 12, 12));

        JPanel haut = Theme.transparent(new BorderLayout(10, 6));
        JPanel boutons = Theme.transparent(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        produire.addActionListener(e -> actions.produireFigures());
        Bouton dossier = new Bouton("Ouvrir le dossier", Icones.icone(Icones.Nom.DOSSIER, 16, Theme.ENCRE),
                Bouton.Style.SECONDAIRE);
        dossier.addActionListener(e -> actions.ouvrirDossierFigures());
        boutons.add(produire);
        boutons.add(dossier);
        haut.add(etatPython, BorderLayout.CENTER);
        haut.add(boutons, BorderLayout.EAST);
        progression.surAnnulation(e -> actions.annulerFigures());
        haut.add(progression, BorderLayout.SOUTH);
        onglet.add(haut, BorderLayout.NORTH);

        listeFigures.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Theme.styliser(listeFigures);
        listeFigures.setFixedCellHeight(26);
        listeFigures.setCellRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> liste, Object valeur, int index, boolean choisi,
                                                          boolean focus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(liste, nomFigure(((File) valeur).getName()), index,
                        choisi, focus);
                l.setToolTipText(((File) valeur).getName());
                l.setBorder(Theme.marges(0, 8, 0, 8));
                return l;
            }
        });
        listeFigures.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                visionneuse.afficher(listeFigures.getSelectedValue(), "Choisissez une figure dans la liste.");
            }
        });
        listeFigures.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && listeFigures.getSelectedValue() != null) {
                    actions.ouvrirFigure(listeFigures.getSelectedValue());
                }
            }
        });
        javax.swing.JScrollPane defilementListe = Theme.defilementBorde(listeFigures);
        defilementListe.setHorizontalScrollBarPolicy(javax.swing.JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        JSplitPane separation = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, defilementListe, visionneuse);
        separation.setDividerLocation(380);
        separation.setBorder(null);
        separation.setResizeWeight(0);
        onglet.add(separation, BorderLayout.CENTER);
        onglet.add(Theme.legende("Double-cliquez sur une figure pour l'ouvrir en grand avec la visionneuse de votre ordinateur."),
                BorderLayout.SOUTH);
        return onglet;
    }

    /** @param a les actions de l'utilisateur (le controleur). */
    public void setActions(Actions a) {
        this.actions = a;
    }

    /** @return le graphique (pour l'export en image). */
    public GraphiqueCourbes getGraphique() {
        return graphique;
    }

    /**
     * @param fichier un fichier de mesures.
     * @return son nom pour l'utilisateur.
     */
    public static String nomFichier(File fichier) {
        if (fichier.getName().equals("campagne.csv")) {
            return "Mesures du rapport (campagne compl\u00e8te)";
        }
        Matcher m = NOM_EXPERIENCE.matcher(fichier.getName());
        if (m.matches()) {
            return "Mon exp\u00e9rience : " + Libelles.experience(m.group(1)).toLowerCase(Theme.LANGUE) + ", le " + m.group(4)
                    + "/" + m.group(3) + "/" + m.group(2) + " \u00e0 " + m.group(5) + " h " + m.group(6);
        }
        return fichier.getName() + " (" + new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date(fichier.lastModified()))
                + ")";
    }

    /**
     * @param nom nom d'un fichier de figure.
     * @return un titre lisible.
     */
    static String nomFigure(String nom) {
        String base = nom.replaceAll("\\.(png|gif|jpg)$", "");
        String[] mots = base.split("_");
        List<String> t = new ArrayList<>();
        for (int i = 0; i < mots.length; i++) {
            String m = mots[i];
            switch (m) {
                case "quantite": t.add("Effet de la quantit\u00e9"); break;
                case "repartition": t.add(i == 0 ? "Effet de la r\u00e9partition" : "r\u00e9partition"); break;
                case "forme": t.add("Forme \u00d7"); break;
                case "taille": t.add("Effet de la taille"); break;
                case "tableau": t.add("Tableau de valeurs"); break;
                case "correlations": t.add("Corr\u00e9lations avec les mesures de d\u00e9sordre"); break;
                case "profil": t.add("Profil"); break;
                case "aleatoire": t.add("sur donn\u00e9es al\u00e9atoires"); break;
                case "visualisation": t.add("Visualisation"); break;
                case "comparaisons": t.add("\u2014 comparaisons"); break;
                case "acces": t.add("\u2014 acc\u00e8s"); break;
                case "tempsNs": case "temps": t.add("\u2014 temps"); break;
                case "ecritures": t.add("\u2014 \u00e9critures"); break;
                case "mel": case "dec": case "alt": case "loc": case "ext":
                    t.add("(" + Libelles.valeur("forme", m).toLowerCase(Theme.LANGUE) + ")");
                    break;
                default:
                    t.add(m.matches("\\d+") ? "(" + m + " %)" : m);
                    break;
            }
        }
        String r = String.join(" ", t);
        return Character.toUpperCase(r.charAt(0)) + r.substring(1);
    }

    /** Ordre de presentation des figures : les plus parlantes d'abord. */
    private static int priorite(String nom) {
        String[] ordre = {"quantite", "forme_repartition", "taille", "profil", "tableau", "correlations", "visualisation"};
        for (int i = 0; i < ordre.length; i++) {
            if (nom.startsWith(ordre[i])) {
                return i;
            }
        }
        return ordre.length;
    }

    private void afficherFichiers() {
        miseAJour = true;
        fichiers.removeAllItems();
        for (File f : modele.getFichiers()) {
            fichiers.addItem(f);
        }
        DonneesCampagne d = modele.getDonnees();
        if (d != null) {
            fichiers.setSelectedItem(d.getFichier());
        }
        miseAJour = false;
    }

    private void afficherDonnees() {
        DonneesCampagne d = modele.getDonnees();
        if (d == null) {
            graphique.setSeries(new ArrayList<GraphiqueCourbes.Serie>(), "", "", "", "", false, false);
            graphique.setMessageVide("Aucun fichier de mesures ouvert : lancez une exp\u00e9rience ou ouvrez un fichier.");
            infoFichier.setText(" ");
            return;
        }
        miseAJour = true;
        if (d != donneesAffichees) {
            donneesAffichees = d;
            experienceAffichee = null;
            fichiers.setSelectedItem(d.getFichier());
            experience.removeAllItems();
            for (String e : d.experiences()) {
                experience.addItem(e);
            }
        }
        String exp = modele.getExperience();
        experience.setSelectedItem(exp);
        mesure.setSelectedItem(modele.getMesure());
        echelleLog.setSelected(modele.estEchelleLog());
        infoFichier.setText(Formats.entier(d.nombreMesures()) + " mesures \u00b7 " + d.nombreGraines(exp)
                + " tableau(x) par configuration");
        if (!exp.equals(experienceAffichee)) {
            experienceAffichee = exp;
            construireFiltres(d, exp);
            construireListeAlgorithmes(d.algorithmes(exp));
        }
        miseAJour = false;
        actualiserCases();
        tracer(d, exp);
    }

    private void construireFiltres(DonneesCampagne d, String exp) {
        filtres.removeAll();
        String x = d.axeX(exp);
        for (final String dimension : DonneesCampagne.DIMENSIONS) {
            if (dimension.equals(x)) {
                continue;
            }
            List<String> valeurs = d.valeurs(exp, dimension);
            if (valeurs.size() <= 1) {
                continue;
            }
            final JComboBox<String> c = new JComboBox<>(valeurs.toArray(new String[0]));
            c.setRenderer(new DefaultListCellRenderer() {
                private static final long serialVersionUID = 1L;

                @Override
                public Component getListCellRendererComponent(JList<?> liste, Object valeur, int index, boolean choisi,
                                                              boolean focus) {
                    return super.getListCellRendererComponent(liste, valeur == null ? "" : Libelles.valeur(dimension,
                            valeur.toString()), index, choisi, focus);
                }
            });
            c.setSelectedItem(modele.getFiltres().get(dimension));
            c.addActionListener(e -> {
                if (!miseAJour) {
                    actions.choisirFiltre(dimension, (String) c.getSelectedItem());
                }
            });
            ajouterChamp(filtres, Libelles.dimension(dimension), c);
        }
        filtres.revalidate();
        filtres.repaint();
    }

    private void construireListeAlgorithmes(List<String> algorithmes) {
        listeAlgorithmes.removeAll();
        casesAlgorithmes.clear();
        pastilles.clear();
        for (final String a : algorithmes) {
            final JCheckBox c = new JCheckBox(Libelles.algorithme(a));
            c.setName(a);
            c.setOpaque(false);
            c.addActionListener(e -> actions.basculerAlgorithme(a));
            JLabel pastille = new JLabel();
            pastille.setPreferredSize(new Dimension(12, 12));
            JPanel ligne = Theme.transparent(new BorderLayout(4, 0));
            ligne.add(c, BorderLayout.CENTER);
            ligne.add(pastille, BorderLayout.EAST);
            ligne.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
            casesAlgorithmes.add(c);
            pastilles.add(pastille);
            listeAlgorithmes.add(ligne);
        }
        listeAlgorithmes.revalidate();
        listeAlgorithmes.repaint();
    }

    private void actualiserCases() {
        int nombre = 0;
        for (int i = 0; i < casesAlgorithmes.size(); i++) {
            JCheckBox c = casesAlgorithmes.get(i);
            int emplacement = modele.getEmplacement(c.getName());
            c.setSelected(emplacement >= 0);
            nombre += emplacement >= 0 ? 1 : 0;
            pastilles.get(i).setIcon(emplacement >= 0 ? pastille(Theme.SERIES[emplacement]) : null);
            c.setToolTipText(emplacement >= 0 ? "Cliquer pour masquer la courbe" : "Cliquer pour afficher la courbe");
        }
        for (JCheckBox c : casesAlgorithmes) {
            c.setEnabled(c.isSelected() || nombre < ModeleResultats.SERIES_MAX);
        }
        limite.setText(nombre >= ModeleResultats.SERIES_MAX ? Theme.html("Maximum atteint : d\u00e9cochez un algorithme pour en "
                + "afficher un autre (au-del\u00e0, les couleurs ne seraient plus distinguables).", 240) : " ");
        listeAlgorithmes.repaint();
    }

    /** Pastille de la couleur de la courbe, placee a droite du nom des algorithmes affiches. */
    private static Icon pastille(final Color couleur) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                g.setColor(couleur);
                g.fillRect(x, y + 1, 12, 12);
            }

            @Override
            public int getIconWidth() {
                return 12;
            }

            @Override
            public int getIconHeight() {
                return 14;
            }
        };
    }

    private void tracer(DonneesCampagne d, String exp) {
        Map<String, SortedMap<Double, Double>> series = modele.series();
        List<GraphiqueCourbes.Serie> liste = new ArrayList<>();
        for (Map.Entry<String, SortedMap<Double, Double>> e : series.entrySet()) {
            double[] x = new double[e.getValue().size()];
            double[] y = new double[x.length];
            int i = 0;
            for (Map.Entry<Double, Double> p : e.getValue().entrySet()) {
                x[i] = p.getKey();
                y[i++] = p.getValue();
            }
            liste.add(new GraphiqueCourbes.Serie(Libelles.algorithme(e.getKey()),
                    Theme.SERIES[modele.getEmplacement(e.getKey())], x, y));
        }
        String axe = modele.getAxeX();
        Mesure m = modele.getMesure();
        List<String> fixes = new ArrayList<>();
        for (Map.Entry<String, String> f : modele.getFiltres().entrySet()) {
            fixes.add(Libelles.valeur(f.getKey(), f.getValue()).toLowerCase(Theme.LANGUE));
        }
        String titre = m.getLibelle() + " selon " + ("taille".equals(axe) ? "le nombre d'\u00e9l\u00e9ments"
                : "la quantit\u00e9 de d\u00e9sordre") + " \u2014 " + String.join(", ", fixes);
        boolean logX = "taille".equals(axe);
        graphique.setSeries(liste, titre, "taille".equals(axe) ? "Nombre d'\u00e9l\u00e9ments (\u00e9chelle logarithmique)"
                : "Quantit\u00e9 de d\u00e9sordre", "taille".equals(axe) ? "" : " %", m.getLibelle()
                + (m.getUnite().isEmpty() ? "" : " (" + m.getUnite() + ")"), logX, modele.estEchelleLog());
        graphique.setMessageVide(liste.isEmpty() ? "Cochez au moins un algorithme \u00e0 gauche." : "");
        List<String> invisibles = new ArrayList<>();
        if (modele.estEchelleLog()) {
            for (Map.Entry<String, SortedMap<Double, Double>> e : series.entrySet()) {
                for (double v : e.getValue().values()) {
                    if (v <= 0) {
                        invisibles.add(Libelles.algorithme(e.getKey()));
                        break;
                    }
                }
            }
        }
        String note = invisibles.isEmpty() ? "" : " Les valeurs nulles (" + String.join(", ", invisibles)
                + ") ne peuvent pas \u00eatre plac\u00e9es sur une \u00e9chelle logarithmique.";
        lecture.setText(Theme.html("Plus une courbe est basse, plus l'algorithme est efficace. Survolez le graphique pour "
                + "lire les valeurs." + (modele.estEchelleLog() ? " \u00c9chelle logarithmique : chaque graduation vaut 10 fois "
                + "la pr\u00e9c\u00e9dente." : "") + (m == Mesure.TEMPS ? " Les temps d\u00e9pendent de l'ordinateur ; les nombres "
                + "d'op\u00e9rations sont exacts." : "") + note, 560));
    }

    private void afficherPython() {
        String[] python = modele.getPython();
        boolean enCours = modele.getEtat().estEnCours();
        produire.setEnabled(python != null && !enCours && modele.getDonnees() != null);
        if (!modele.estPythonRecherche()) {
            etatPython.setText("Recherche de Python\u2026");
        } else if (python == null) {
            etatPython.setText(Theme.html("Python (avec matplotlib et pandas) n'est pas install\u00e9 : les figures d\u00e9j\u00e0 "
                    + "produites restent consultables, et les courbes interactives n'en ont pas besoin.", 520));
        } else {
            etatPython.setText(Theme.html("Python est disponible : vous pouvez produire les figures du fichier ouvert "
                    + "(m\u00eames graphiques que dans le rapport).", 520));
        }
        if (modele.getEtat() == EtatTache.TERMINE) {
            afficherFigures();
        }
    }

    private void afficherFigures() {
        File dossier = modele.getDossierFigures();
        figures.clear();
        File[] liste = dossier == null ? null : dossier.listFiles((dir, nom) -> nom.toLowerCase().matches(
                ".*\\.(png|gif|jpg)"));
        if (liste != null) {
            java.util.Arrays.sort(liste, (a, b) -> {
                int pa = priorite(a.getName());
                int pb = priorite(b.getName());
                return pa != pb ? Integer.compare(pa, pb) : a.getName().compareTo(b.getName());
            });
            for (File f : liste) {
                figures.addElement(f);
            }
        }
        if (figures.isEmpty()) {
            visionneuse.afficher(null, "Aucune figure pour ce fichier de mesures.");
        } else {
            listeFigures.setSelectedIndex(0);
        }
    }
}
