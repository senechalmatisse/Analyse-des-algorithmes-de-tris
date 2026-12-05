"""
Dispersion des mesures : boites a moustaches a partir du fichier resultatsTris.json
(une mesure par tableau genere ; chaque tableau est different, la dispersion reflete donc
a la fois la variabilite des donnees et le bruit de mesure du temps).

Usage, depuis le dossier src :
    python3 -m ComparaisonTri.vue.EcartType ComparaisonTri/modele/donnees/resultatsTris.json [mesure] [image.png]
"""

import json
import sys

import numpy as np
import matplotlib
import matplotlib.pyplot as plt

from ComparaisonTri.vue.AnalyseExperimentale import style, NOMS, CATEGORIELLE, ENCRE_SECONDAIRE
from ComparaisonTri.vue.ComparaisonAlgorithmes import MESURES, ALIAS, description_generateur


class EcartType:
    """
    Boites a moustaches de la mesure choisie pour chaque algorithme, avec le coefficient de
    variation (ecart-type / moyenne) indique a droite.
    """

    def __init__(self, chemin_fichier_json, mesure):
        self.chemin_fichier_json = chemin_fichier_json
        self.mesure = ALIAS.get(mesure, mesure)

    def lire_donnees(self):
        """Lit le fichier JSON des resultats detailles."""
        with open(self.chemin_fichier_json, "r", encoding="utf-8") as fichier:
            return json.load(fichier)

    def afficher_ecart_type(self, fichier=None):
        """Affiche (ou enregistre) le graphique de boites a moustaches."""
        donnees = self.lire_donnees()
        mesure = self.mesure
        series = {}
        for algo, liste in donnees["resultats"].items():
            valeurs = np.array([r[mesure] for r in liste], dtype=float)
            if mesure == "tempsExecution":
                valeurs = 1000 * valeurs
            series[algo] = valeurs
        algorithmes = sorted(series, key=lambda a: np.median(series[a]))

        style()
        fig, ax = plt.subplots(figsize=(10, 7.5))
        # "orientation" remplace "vert" depuis Matplotlib 3.10 ; on reste compatible avec les versions anterieures
        version = tuple(int(x) for x in matplotlib.__version__.split(".")[:2] if x.isdigit())
        sens = {"orientation": "horizontal"} if version >= (3, 10) else {"vert": False}
        ax.boxplot([series[a] for a in algorithmes], widths=0.6, patch_artist=True, **sens,
                            medianprops={"color": "#ffffff", "linewidth": 1.5},
                            boxprops={"facecolor": CATEGORIELLE[0], "edgecolor": CATEGORIELLE[0]},
                            whiskerprops={"color": ENCRE_SECONDAIRE}, capprops={"color": ENCRE_SECONDAIRE},
                            flierprops={"marker": "o", "markersize": 3, "markerfacecolor": ENCRE_SECONDAIRE,
                                        "markeredgecolor": ENCRE_SECONDAIRE})
        ax.set_yticks(range(1, len(algorithmes) + 1))
        ax.set_yticklabels([NOMS.get(a, a) for a in algorithmes])
        ax.invert_yaxis()
        ax.grid(axis="y", visible=False)

        tout = np.concatenate([series[a] for a in algorithmes])
        positifs = tout[tout > 0]
        if len(positifs) and positifs.max() / positifs.min() > 100:
            ax.set_xscale("log")

        # Coefficient de variation (ecart-type relatif) a droite de chaque boite
        for k, algo in enumerate(algorithmes, start=1):
            v = series[algo]
            cv = np.std(v) / np.mean(v) if np.mean(v) > 0 else 0
            ax.annotate(f"σ/μ = {100 * cv:.0f} %", xy=(1.0, k), xycoords=("axes fraction", "data"),
                        xytext=(6, 0), textcoords="offset points", va="center", fontsize=7.5, color=ENCRE_SECONDAIRE)

        ax.set_xlabel(MESURES.get(mesure, mesure))
        ax.set_title(f"Dispersion de « {MESURES.get(mesure, mesure)} » sur {max(len(s) for s in series.values())} tableaux"
                     f" différents\n{description_generateur(donnees)}", loc="left", fontsize=11)
        fig.tight_layout()

        if fichier:
            fig.savefig(fichier)
            plt.close(fig)
        else:
            plt.show()


if __name__ == "__main__":
    if len(sys.argv) < 2:
        print(__doc__)
        sys.exit(1)
    chemin_fichier_json = sys.argv[1]

    if len(sys.argv) > 2:
        mesure = sys.argv[2]
    else:
        mesure = input(f"\nEntrez la mesure à afficher {list(MESURES)} : ").strip()
        while ALIAS.get(mesure, mesure) not in MESURES:
            print("Mesure invalide.")
            mesure = input(f"Entrez la mesure à afficher {list(MESURES)} : ").strip()

    EcartType(chemin_fichier_json, mesure).afficher_ecart_type(sys.argv[3] if len(sys.argv) > 3 else None)
