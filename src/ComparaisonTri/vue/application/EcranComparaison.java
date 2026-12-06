package ComparaisonTri.vue.application;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.AbstractTableModel;

import ComparaisonTri.modele.application.EtatTache;
import ComparaisonTri.modele.application.Mesure;
import ComparaisonTri.modele.application.ModeleComparaison;
import ComparaisonTri.modele.application.ParametresTableau;
import ComparaisonTri.modele.application.ResultatsComparaison;
import ComparaisonTri.modele.generateur.MesuresDesordre;
import ComparaisonTri.vue.application.graphiques.GraphiqueBarres;

/**
 * Ecran "Comparer" : choix des donnees a gauche, classement des algorithmes a droite.
 */
public final class EcranComparaison extends Ecran {

    private static final long serialVersionUID = 1L;

    /** Actions de l'utilisateur, traitees par le controleur. */
    public interface Actions {
        /** Lancer la comparaison. */
        void lancer();

        /** Arreter la comparaison en cours. */
        void annuler();

        /** @param mesure la mesure a afficher. */
        void choisirMesure(Mesure mesure);

        /** Enregistrer les mesures dans un fichier. */
        void exporter();

        /** @param algorithme l'algorithme a voir en action, sur le meme type de donnees. */
        void voirEnAction(String algorithme);
    }

    private final ModeleComparaison modele;
    private final PanneauParametres parametres = new PanneauParametres(5000, ParametresTableau.TAILLE_MAX, true);
    private final JSpinner nombreTableaux = new JSpinner(new SpinnerNumberModel(3, 1, 20, 1));
    private final JCheckBox trisLents = new JCheckBox("<html>Inclure les tris lents m\u00eame<br>au-del\u00e0 de 20 000 \u00e9l\u00e9ments</html>");
    private final Bouton lancer = new Bouton("Comparer les algorithmes", Icones.icone(Icones.Nom.COMPARER, 18,
            java.awt.Color.WHITE), Bouton.Style.PRINCIPAL);
    private final BarreProgression progression = new BarreProgression(270);

    private final CardLayout cartes = new CardLayout();
    private final JPanel zoneResultats = Theme.transparent(cartes);
    private final JLabel resume = Theme.sousTitre(" ");
    private final JLabel detailDesordre = Theme.legende(" ");
    private final JLabel enseignement = Theme.texte(" ");
    private final JLabel nonMesures = Theme.legende("");
    private final Map<Mesure, Bouton.Bascule> boutonsMesure = new EnumMap<>(Mesure.class);
    private final JCheckBox echelleLog = new JCheckBox("\u00c9chelle logarithmique");
    private final GraphiqueBarres graphique = new GraphiqueBarres();
    private final ModeleLignes lignes = new ModeleLignes();
    private final TableauNombres tableau = new TableauNombres(lignes);
    private final Bouton voir = new Bouton("Voir en action", Icones.icone(Icones.Nom.VOIR, 16, Theme.ENCRE),
            Bouton.Style.SECONDAIRE);
    private final Bouton exporter = new Bouton("Exporter (CSV)\u2026", Icones.icone(Icones.Nom.EXPORTER, 16, Theme.ENCRE),
            Bouton.Style.SECONDAIRE);
    private String selection;
    private Actions actions;

    /** @param modele le modele observe. */
    public EcranComparaison(ModeleComparaison modele) {
        super("Comparer les algorithmes",
                "Choisissez un type de donn\u00e9es, puis classez les 20 algorithmes selon leur efficacit\u00e9 sur ces donn\u00e9es.");
        this.modele = modele;

        JPanel contenu = Theme.transparent(new BorderLayout(18, 0));
        contenu.add(colonneGauche(), BorderLayout.WEST);
        contenu.add(colonneDroite(), BorderLayout.CENTER);
        setContenu(contenu);

        modele.ajouterEcouteur(e -> {
            switch (e.getPropertyName()) {
                case "etat":
                    actualiserEtat();
                    break;
                case "resultats":
                    afficherResultats();
                    break;
                case "mesure":
                    afficherMesure();
                    break;
                default:
                    break;
            }
        });
        progression.lier(modele);
        actualiserEtat();
        afficherMesure();
    }

    private JPanel colonneGauche() {
        JPanel carte = Theme.carte(null);
        carte.setLayout(new BoxLayout(carte, BoxLayout.Y_AXIS));
        carte.add(Theme.sousTitre("1. Les donn\u00e9es \u00e0 trier"));
        carte.add(Box.createVerticalStrut(10));
        parametres.setAlignmentX(LEFT_ALIGNMENT);
        carte.add(parametres);
        carte.add(Box.createVerticalStrut(18));
        carte.add(Theme.sousTitre("2. La mesure"));
        carte.add(Box.createVerticalStrut(8));
        JPanel ligne = Theme.transparent(new BorderLayout(8, 0));
        JLabel l = Theme.texte("Nombre de tableaux diff\u00e9rents");
        l.setLabelFor(nombreTableaux);
        ligne.add(l, BorderLayout.CENTER);
        ligne.add(nombreTableaux, BorderLayout.EAST);
        nombreTableaux.setToolTipText("Chaque algorithme trie ce nombre de tableaux (m\u00eame d\u00e9sordre, tirages diff\u00e9rents) ; "
                + "on garde la moyenne.");
        ligne.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        carte.add(ligne);
        carte.add(Box.createVerticalStrut(6));
        trisLents.setOpaque(false);
        trisLents.setAlignmentX(LEFT_ALIGNMENT);
        trisLents.setToolTipText("Les tris quadratiques (bulles, s\u00e9lection, insertion...) peuvent prendre plusieurs minutes "
                + "sur de grands tableaux.");
        carte.add(trisLents);
        carte.add(Box.createVerticalStrut(14));
        lancer.setAlignmentX(LEFT_ALIGNMENT);
        lancer.addActionListener(e -> actions.lancer());
        carte.add(lancer);
        carte.add(Box.createVerticalStrut(12));
        progression.setAlignmentX(LEFT_ALIGNMENT);
        progression.surAnnulation(e -> actions.annuler());
        carte.add(progression);

        JPanel colonne = Theme.transparent(new BorderLayout());
        colonne.add(carte, BorderLayout.NORTH);
        javax.swing.JScrollPane s = defilement(colonne);
        s.setPreferredSize(new Dimension(350, 100));
        JPanel conteneur = Theme.transparent(new BorderLayout());
        conteneur.add(s, BorderLayout.CENTER);
        return conteneur;
    }

    private JPanel colonneDroite() {
        // etat vide
        JPanel vide = Theme.carte(new java.awt.GridBagLayout());
        JPanel message = Theme.transparent(null);
        message.setLayout(new BoxLayout(message, BoxLayout.Y_AXIS));
        JLabel icone = new JLabel(Icones.icone(Icones.Nom.COMPARER, 44, Theme.AXE));
        icone.setAlignmentX(CENTER_ALIGNMENT);
        JLabel t1 = Theme.sousTitre("Aucune comparaison pour l'instant");
        t1.setAlignmentX(CENTER_ALIGNMENT);
        JLabel t2 = Theme.paragraphe("Choisissez les donn\u00e9es \u00e0 gauche (un type de donn\u00e9es suffit), puis cliquez sur "
                + "\u00ab Comparer les algorithmes \u00bb. Le classement appara\u00eetra ici.", 360, Theme.ENCRE_SECONDAIRE);
        t2.setAlignmentX(CENTER_ALIGNMENT);
        message.add(icone);
        message.add(Box.createVerticalStrut(12));
        message.add(t1);
        message.add(Box.createVerticalStrut(6));
        message.add(t2);
        vide.add(message);

        // resultats
        JPanel resultats = Theme.carte(new BorderLayout(0, 10));
        JPanel entete = Theme.transparent(null);
        entete.setLayout(new BoxLayout(entete, BoxLayout.Y_AXIS));
        entete.add(resume);
        entete.add(Box.createVerticalStrut(3));
        entete.add(detailDesordre);
        entete.add(Box.createVerticalStrut(10));
        JPanel choixMesure = Theme.transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
        choixMesure.add(Theme.texte("Classer selon :  "));
        ButtonGroup groupe = new ButtonGroup();
        for (final Mesure m : new Mesure[]{Mesure.COMPARAISONS, Mesure.ACCES, Mesure.ECRITURES, Mesure.TEMPS}) {
            Bouton.Bascule b = new Bouton.Bascule(m == Mesure.ACCES ? "Acc\u00e8s aux donn\u00e9es" : m == Mesure.TEMPS
                    ? "Temps" : m.getLibelle());
            b.addActionListener(e -> actions.choisirMesure(m));
            groupe.add(b);
            boutonsMesure.put(m, b);
            choixMesure.add(b);
            choixMesure.add(Box.createHorizontalStrut(6));
        }
        echelleLog.setOpaque(false);
        echelleLog.setToolTipText("Utile quand les valeurs sont tr\u00e8s diff\u00e9rentes : chaque graduation vaut 10 fois la pr\u00e9c\u00e9dente.");
        echelleLog.addActionListener(e -> afficherMesure());
        entete.add(choixMesure);
        entete.add(Box.createVerticalStrut(10));
        entete.add(enseignement);
        entete.add(Box.createVerticalStrut(4));
        entete.add(nonMesures);
        resultats.add(entete, BorderLayout.NORTH);

        graphique.setEcouteurSelection(this::selectionnerAlgorithme);
        tableau.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableau.getSelectionModel().addListSelectionListener(e -> {
            int v = tableau.getSelectedRow();
            if (!e.getValueIsAdjusting() && v >= 0) {
                selectionnerAlgorithme(lignes.identifiant(tableau.convertRowIndexToModel(v)));
            }
        });
        tableau.getColumnModel().getColumn(0).setPreferredWidth(50);
        tableau.getColumnModel().getColumn(1).setPreferredWidth(200);
        for (int c = 2; c < 7; c++) {
            tableau.getColumnModel().getColumn(c).setPreferredWidth(100);
        }
        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab("Classement", Theme.defilement(graphique));
        onglets.addTab("Tableau d\u00e9taill\u00e9", Theme.defilementBorde(tableau));
        resultats.add(onglets, BorderLayout.CENTER);

        JPanel bas = Theme.transparent(new BorderLayout(10, 0));
        JPanel boutons = Theme.transparent(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        voir.addActionListener(e -> actions.voirEnAction(selection));
        voir.setToolTipText("Cliquez d'abord sur un algorithme du classement");
        exporter.addActionListener(e -> actions.exporter());
        exporter.setToolTipText("Enregistre toutes les mesures dans un fichier CSV (lisible par un tableur) ; "
                + "il peut aussi \u00eatre rouvert dans l'\u00e9cran R\u00e9sultats.");
        boutons.add(voir);
        boutons.add(exporter);
        bas.add(echelleLog, BorderLayout.CENTER);
        bas.add(boutons, BorderLayout.EAST);
        resultats.add(bas, BorderLayout.SOUTH);

        zoneResultats.add(vide, "vide");
        zoneResultats.add(resultats, "resultats");
        cartes.show(zoneResultats, "vide");
        return zoneResultats;
    }

    /** @param a les actions de l'utilisateur (le controleur). */
    public void setActions(Actions a) {
        this.actions = a;
    }

    /** @return le formulaire des donnees. */
    public PanneauParametres getPanneauParametres() {
        return parametres;
    }

    /** @return le nombre de tableaux a trier par algorithme. */
    public int getNombreTableaux() {
        return (Integer) nombreTableaux.getValue();
    }

    /** @return vrai si l'utilisateur veut mesurer les tris lents sur de grands tableaux. */
    public boolean isTrisLents() {
        return trisLents.isSelected();
    }

    /** @param algorithme l'algorithme a mettre en evidence dans le classement (ou null). */
    public void selectionnerAlgorithme(String algorithme) {
        selection = algorithme;
        graphique.setSelection(algorithme);
        voir.setEnabled(algorithme != null);
        voir.setToolTipText(algorithme == null ? "Cliquez d'abord sur un algorithme du classement"
                : "Voir \u00ab " + Libelles.algorithme(algorithme) + " \u00bb trier un petit tableau du m\u00eame type");
        int i = lignes.ligne(algorithme);
        if (i >= 0) {
            int v = tableau.convertRowIndexToView(i);
            if (tableau.getSelectedRow() != v) {
                tableau.getSelectionModel().setSelectionInterval(v, v);
            }
        }
    }

    private void actualiserEtat() {
        boolean enCours = modele.getEtat().estEnCours();
        lancer.setEnabled(!enCours);
        lancer.setText(enCours ? "Comparaison en cours\u2026" : "Comparer les algorithmes");
        parametres.setActif(!enCours);
        nombreTableaux.setEnabled(!enCours);
        trisLents.setEnabled(!enCours);
        exporter.setEnabled(!enCours && modele.getResultats() != null);
        if (modele.getEtat() == EtatTache.TERMINE || modele.getEtat() == EtatTache.ERREUR) {
            revalidate();
        }
    }

    private void afficherResultats() {
        ResultatsComparaison r = modele.getResultats();
        if (r == null) {
            cartes.show(zoneResultats, "vide");
            return;
        }
        ParametresTableau p = r.getParametres();
        resume.setText(Formats.entier(p.getTaille()) + " \u00e9l\u00e9ments \u00b7 " + p.getQuantite() + " % de d\u00e9sordre \u00b7 "
                + Libelles.forme(p.getForme()).toLowerCase(Theme.LANGUE) + " \u00b7 "
                + Libelles.repartition(p.getRepartition()).toLowerCase(Theme.LANGUE));
        MesuresDesordre d = r.getDesordre();
        detailDesordre.setText(Theme.html(r.getNombreTableaux() + " tableau" + (r.getNombreTableaux() > 1 ? "x" : "")
                + " par algorithme (graines " + p.getGraine() + " \u00e0 " + (p.getGraine() + r.getNombreTableaux() - 1)
                + ") \u00b7 calcul en " + Formats.duree(r.getDureeSecondes()) + " \u00b7 1er tableau : "
                + Formats.entier(d.getInversions()) + " inversions (" + Formats.significatif(d.getTauxInversions() * 100)
                + " % du maximum), " + Formats.entier(d.getDescentes() + 1L) + " s\u00e9quences croissantes", 640));
        List<String> ignores = new ArrayList<>();
        for (String a : r.getIgnores()) {
            ignores.add(Libelles.algorithme(a));
        }
        nonMesures.setText(ignores.isEmpty() ? "" : Theme.html("Non mesur\u00e9s (trop lents pour un tableau de cette "
                + "taille ; cochez \u00ab Inclure les tris lents \u00bb pour les mesurer quand m\u00eame) : "
                + String.join(", ", ignores) + ".", 640));
        lignes.setResultats(r, modele.getMesure());
        cartes.show(zoneResultats, "resultats");
        selectionnerAlgorithme(null);
        afficherMesure();
        actualiserEtat();
    }

    private void afficherMesure() {
        Mesure m = modele.getMesure();
        Bouton.Bascule b = boutonsMesure.get(m);
        if (b != null) {
            b.setSelected(true);
        }
        ResultatsComparaison r = modele.getResultats();
        if (r == null) {
            return;
        }
        List<GraphiqueBarres.Barre> barres = new ArrayList<>();
        List<String> classement = r.classement(m);
        for (String a : classement) {
            double v = r.valeur(a, m);
            barres.add(new GraphiqueBarres.Barre(a, Libelles.algorithme(a), v, Formats.mesure(m, v)));
        }
        graphique.setBarres(barres, echelleLog.isSelected());
        lignes.setResultats(r, m);
        enseignement.setText(Theme.html(enseignement(r, m, classement), 640));
        if (selection != null) {
            selectionnerAlgorithme(selection);
        }
    }

    /** Phrase de lecture du classement, pour un utilisateur non specialiste. */
    private static String enseignement(ResultatsComparaison r, Mesure m, List<String> classement) {
        if (classement.isEmpty()) {
            return " ";
        }
        String premier = classement.get(0);
        String dernier = classement.get(classement.size() - 1);
        double vPremier = r.valeur(premier, m);
        double vDernier = r.valeur(dernier, m);
        StringBuilder t = new StringBuilder();
        String nomMesure = m == Mesure.TEMPS ? "le plus rapide" : "le plus \u00e9conome";
        if (vPremier == 0 && classement.size() > 1) {
            t.append("**").append(Libelles.algorithme(premier)).append("** ne compare jamais deux \u00e9l\u00e9ments (tri par "
                    + "distribution). ");
            premier = classement.get(1);
            vPremier = r.valeur(premier, m);
            nomMesure = "Parmi les autres, le plus \u00e9conome";
        } else {
            nomMesure = Character.toUpperCase(nomMesure.charAt(0)) + nomMesure.substring(1);
        }
        t.append(nomMesure).append(" : **").append(Libelles.algorithme(premier)).append("** (")
                .append(Formats.mesure(m, vPremier)).append(").");
        if (vPremier > 0 && vDernier > vPremier) {
            t.append(m == Mesure.TEMPS ? " Le plus lent, **" : " Le moins efficace, **")
                    .append(Libelles.algorithme(dernier))
                    .append(m == Mesure.TEMPS ? "**, met " : "**, en demande ")
                    .append(Formats.significatif(vDernier / vPremier))
                    .append(m == Mesure.TEMPS ? " fois plus de temps." : " fois plus.");
        }
        if (m == Mesure.TEMPS) {
            t.append(" Le temps varie un peu d'une ex\u00e9cution \u00e0 l'autre ; les nombres d'op\u00e9rations, eux, sont exacts.");
        }
        return t.toString();
    }

    /** Lignes du tableau detaille. */
    private static final class ModeleLignes extends AbstractTableModel {
        private static final long serialVersionUID = 1L;
        private static final String[] COLONNES = {"Rang", "Algorithme", "Comparaisons", "Acc\u00e8s", "\u00c9critures",
            "Lectures", "Temps (ms)"};
        private static final Mesure[] MESURES = {Mesure.COMPARAISONS, Mesure.ACCES, Mesure.ECRITURES, Mesure.LECTURES,
            Mesure.TEMPS};
        private List<String> ordre = new ArrayList<>();
        private ResultatsComparaison resultats;

        void setResultats(ResultatsComparaison r, Mesure m) {
            this.resultats = r;
            this.ordre = r.classement(m);
            fireTableDataChanged();
        }

        String identifiant(int ligne) {
            return ordre.get(ligne);
        }

        int ligne(String identifiant) {
            return identifiant == null ? -1 : ordre.indexOf(identifiant);
        }

        @Override
        public int getRowCount() {
            return ordre.size();
        }

        @Override
        public int getColumnCount() {
            return COLONNES.length;
        }

        @Override
        public String getColumnName(int c) {
            return COLONNES[c];
        }

        @Override
        public Class<?> getColumnClass(int c) {
            return c == 0 ? Integer.class : c == 1 ? String.class : Double.class;
        }

        @Override
        public Object getValueAt(int ligne, int c) {
            String a = ordre.get(ligne);
            if (c == 0) {
                return ligne + 1;
            }
            if (c == 1) {
                return Libelles.algorithme(a);
            }
            return resultats.valeur(a, MESURES[c - 2]);
        }
    }
}
