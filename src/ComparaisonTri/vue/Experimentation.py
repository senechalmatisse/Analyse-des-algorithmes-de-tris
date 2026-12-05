"""
Exploration interactive des resultats de la campagne d'experimentations (fichier CSV).

Usage, depuis le dossier src :
    python3 -m ComparaisonTri.vue.Experimentation [../resultats/campagne.csv]

Avec PyQt5, une fenetre permet de choisir la figure, la mesure, la forme du desordre et la
quantite ; sans PyQt5, un menu texte equivalent est propose dans le terminal.
"""

import os
import sys

import matplotlib.pyplot as plt

from ComparaisonTri.vue import AnalyseExperimentale as analyse

CHEMIN_DEFAUT = os.path.join("..", "resultats", "campagne.csv")

FIGURES = {
    "Coût selon la quantité de désordre (petits multiples)": "quantite",
    "Tableau coloré : coût par algorithme et par quantité": "tableau",
    "Effet de la forme et de la répartition (relatif au tableau aléatoire)": "forme_repartition",
    "Passage à l'échelle (taille n)": "taille",
    "Corrélation avec les mesures de désordre": "correlations",
    "Profil sur tableau aléatoire": "profil",
}
MESURES = {"Comparaisons": "comparaisons", "Accès aux données": "acces", "Écritures": "ecritures", "Temps": "tempsNs"}
FORMES = {v: k for k, v in analyse.FORMES.items()}
QUANTITES = ["5", "20", "50"]


class Experimentation:
    """Charge le CSV de la campagne et trace les figures demandees."""

    def __init__(self, chemin=CHEMIN_DEFAUT):
        self.chemin = chemin
        self.donnees = None
        self.mesure = "comparaisons"

    def charger_donnees(self):
        if self.donnees is None:
            self.donnees = analyse.charger(self.chemin)
        return self.donnees

    def figure(self, type_figure, mesure="comparaisons", forme="mel", quantite=20):
        """Construit la figure demandee (objet matplotlib)."""
        d = self.charger_donnees()
        analyse.style()
        if type_figure == "quantite":
            return analyse.figure_quantite(d, mesure, forme)
        if type_figure == "tableau":
            return analyse.figure_heatmap_quantite(d, mesure, forme)[0]
        if type_figure == "forme_repartition":
            return analyse.figure_forme_repartition(d, mesure, int(quantite))[0]
        if type_figure == "taille":
            return analyse.figure_taille(d, mesure)
        if type_figure == "correlations":
            return analyse.figure_correlations(d, mesure)[0]
        return analyse.figure_profil_aleatoire(d)[0]

    def tracer_graphique(self, type_figure="quantite", mesure="comparaisons", forme="mel", quantite=20):
        self.figure(type_figure, mesure, forme, quantite)
        plt.show()

    def choisir_mesure(self):
        """Fenetre de choix (PyQt5), ou menu texte si PyQt5 n'est pas installe."""
        try:
            from PyQt5.QtWidgets import QApplication, QWidget, QFormLayout, QComboBox, QPushButton, QLabel
        except ImportError:
            self.menu_texte()
            return

        app = QApplication.instance() or QApplication([])
        fenetre = QWidget()
        fenetre.setWindowTitle("Résultats de la campagne d'expérimentations")
        formulaire = QFormLayout()
        combo_figure, combo_mesure, combo_forme, combo_quantite = QComboBox(), QComboBox(), QComboBox(), QComboBox()
        combo_figure.addItems(list(FIGURES))
        combo_mesure.addItems(list(MESURES))
        combo_forme.addItems(list(FORMES))
        combo_quantite.addItems(QUANTITES)
        combo_quantite.setCurrentText("20")
        formulaire.addRow("Figure :", combo_figure)
        formulaire.addRow("Mesure :", combo_mesure)
        formulaire.addRow("Forme du désordre :", combo_forme)
        formulaire.addRow("Quantité (forme x répartition) :", combo_quantite)
        bouton_afficher = QPushButton("Afficher")
        bouton_exporter = QPushButton("Exporter toutes les figures dans ../resultats")
        etat = QLabel("")

        def afficher():
            self.tracer_graphique(FIGURES[combo_figure.currentText()], MESURES[combo_mesure.currentText()],
                                  FORMES[combo_forme.currentText()], combo_quantite.currentText())

        def exporter():
            analyse.produire_tout(self.chemin, os.path.dirname(os.path.abspath(self.chemin)))
            etat.setText("Figures et tableaux exportés dans resultats/figures et resultats/tableaux.")

        bouton_afficher.clicked.connect(afficher)
        bouton_exporter.clicked.connect(exporter)
        formulaire.addRow(bouton_afficher)
        formulaire.addRow(bouton_exporter)
        formulaire.addRow(etat)
        fenetre.setLayout(formulaire)
        fenetre.show()
        app.exec_()

    def menu_texte(self):
        """Equivalent en mode texte de la fenetre de choix."""
        types = list(FIGURES.values())
        print("Figures disponibles :")
        for k, libelle in enumerate(FIGURES, start=1):
            print(f"  {k}. {libelle}")
        choix = int(input("Numéro de la figure : ").strip() or "1")
        mesure = input(f"Mesure {list(MESURES.values())} [comparaisons] : ").strip() or "comparaisons"
        forme = input(f"Forme {list(analyse.FORMES)} [mel] : ").strip() or "mel"
        self.tracer_graphique(types[choix - 1], mesure, forme, 20)


if __name__ == "__main__":
    chemin = sys.argv[1] if len(sys.argv) > 1 else CHEMIN_DEFAUT
    if not os.path.exists(chemin):
        print(f"Fichier introuvable : {chemin}. Lancez d'abord la campagne (runExperimentation.sh, choix e).")
        sys.exit(1)
    Experimentation(chemin).choisir_mesure()
