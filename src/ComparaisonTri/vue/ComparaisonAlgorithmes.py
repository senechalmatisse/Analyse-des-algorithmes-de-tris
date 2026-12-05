"""
Comparaison des algorithmes a partir du fichier resultatsMoyensTris.json produit par le
programme Java (moyennes sur plusieurs tableaux generes avec les memes parametres).

Usage, depuis le dossier src :
    python3 -m ComparaisonTri.vue.ComparaisonAlgorithmes ComparaisonTri/modele/donnees/resultatsMoyensTris.json [mesure] [image.png]
"""

import json
import sys

import numpy as np
import matplotlib.pyplot as plt

from ComparaisonTri.vue.AnalyseExperimentale import style, NOMS, CATEGORIELLE, ENCRE, format_court

# Cle JSON -> libelle
MESURES = {
    "comparaisons": "Comparaisons",
    "acces": "Accès aux données (lectures + écritures, y compris mémoire auxiliaire)",
    "lectures": "Lectures dans le tableau",
    "ecritures": "Écritures dans le tableau (assignations)",
    "tempsExecution": "Temps d'exécution (ms)",
}

# Anciens noms de mesures acceptes
ALIAS = {"assignations": "ecritures"}


def description_generateur(donnees):
    """Texte court decrivant le generateur qui a produit les tableaux."""
    return (f"n = {donnees.get('tailleTableau')}, {donnees.get('desordre')} % de désordre "
            f"(forme {donnees.get('forme', '?')}, répartition {donnees.get('repartition', '?')})")


class ComparaisonAlgorithmes:
    """
    Comparaison des algorithmes de tri pour une mesure donnee.

    Attributes:
        chemin_fichier_json (str): Le chemin vers le fichier JSON des resultats moyens.
        mesure (str): La mesure a comparer (cle de MESURES).
    """

    def __init__(self, chemin_fichier_json, mesure):
        self.chemin_fichier_json = chemin_fichier_json
        self.mesure = ALIAS.get(mesure, mesure)

    def lire_resultats_comparaisons_tris(self):
        """Lit le fichier JSON des resultats moyens."""
        with open(self.chemin_fichier_json, "r", encoding="utf-8") as fichier:
            return json.load(fichier)

    def afficher_histogramme(self, mesure=None, fichier=None):
        """
        Barres horizontales classees par valeur croissante pour la mesure choisie.
        Si fichier est donne, l'image est enregistree au lieu d'etre affichee.
        """
        mesure = ALIAS.get(mesure, mesure) if mesure else self.mesure
        donnees = self.lire_resultats_comparaisons_tris()
        resultats = donnees["resultats"]

        valeurs = {algo: res[mesure] for algo, res in resultats.items()}
        if mesure == "tempsExecution":
            valeurs = {algo: 1000 * v for algo, v in valeurs.items()}
        algorithmes = sorted(valeurs, key=valeurs.get)
        y = np.array([valeurs[a] for a in algorithmes], dtype=float)

        style()
        fig, ax = plt.subplots(figsize=(10, 7))
        positions = np.arange(len(algorithmes))
        ax.barh(positions, np.where(y > 0, y, np.nan), color=CATEGORIELLE[0], height=0.72)
        positifs = y[y > 0]
        echelle_log = len(positifs) > 0 and positifs.max() / positifs.min() > 100
        if echelle_log:
            ax.set_xscale("log")
        for p, v in zip(positions, y):
            if v > 0:
                ax.text(v * (1.06 if echelle_log else 1.0) + (0 if echelle_log else positifs.max() * 0.01), p,
                        format_court(v), va="center", fontsize=8, color=ENCRE)
            else:
                ax.text(0.01, p, "0", transform=ax.get_yaxis_transform(), va="center", fontsize=8, color=ENCRE)
        ax.set_yticks(positions)
        ax.set_yticklabels([NOMS.get(a, a) for a in algorithmes])
        ax.invert_yaxis()
        ax.grid(axis="y", visible=False)
        ax.set_xlabel(MESURES.get(mesure, mesure) + (" — échelle logarithmique" if echelle_log else ""))
        nombre = donnees.get("executions", "?")
        ax.set_title(f"{MESURES.get(mesure, mesure)} — moyenne sur {nombre} tableaux\n{description_generateur(donnees)}",
                     loc="left", fontsize=11)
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

    ComparaisonAlgorithmes(chemin_fichier_json, mesure).afficher_histogramme(mesure, sys.argv[3] if len(sys.argv) > 3 else None)
