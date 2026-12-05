"""
Analyse des resultats de la campagne d'experimentations.

Lit le fichier CSV produit par ``Execution.Experimentation.ExecProgramme`` et produit les
figures (PNG) et les tableaux (LaTeX et Markdown) utilises dans le rapport.

Usage, depuis le dossier ``src`` :

    python3 -m ComparaisonTri.vue.AnalyseExperimentale ../resultats/campagne.csv ../resultats

Le module fonctionne sans interface graphique (backend Agg) ; les fonctions ``figure_*``
renvoient des figures matplotlib et peuvent aussi etre affichees a l'ecran
(voir ``ComparaisonTri/vue/Experimentation.py``).
"""

import os
import sys

import numpy as np
import pandas as pd
import matplotlib

if __name__ == "__main__":
    matplotlib.use("Agg")

import matplotlib.pyplot as plt
from matplotlib.colors import LinearSegmentedColormap, LogNorm, TwoSlopeNorm

# ----------------------------------------------------------------------------- charte graphique

ENCRE = "#191919"
ENCRE_SECONDAIRE = "#666666"
GRILLE = "#e7e7e7"
AXE = "#c2c2c2"
CONTEXTE = "#d4d4d4"
FOND = "#ffffff"

# Palette categorielle (ordre fixe, valide pour les daltonismes courants)
CATEGORIELLE = ["#257de0", "#f47230", "#00b894", "#f2a600", "#ee7fac", "#008a17", "#6a4ce2", "#ec4647"]

# Rampe sequentielle (une seule teinte, du clair au fonce)
BLEUS = ["#cce3fd", "#9dc8f7", "#6aabf1", "#338ced", "#2370cd", "#1757ac", "#0e3d7e"]
ROUGES = ["#fbdada", "#f5aeae", "#f07d7d", "#ec4647", "#c8302f", "#9c2122", "#701515"]
SEQUENTIELLE = LinearSegmentedColormap.from_list("bleus", BLEUS)
DIVERGENTE = LinearSegmentedColormap.from_list("bleu_rouge", list(reversed(BLEUS)) + ["#efefef"] + ROUGES)

NOMS = {
    "TriABulles": "Tri à bulles",
    "TriCocktail": "Tri cocktail",
    "TriPairImpair": "Tri pair-impair",
    "TriGnome": "Tri gnome",
    "TriAPeigne": "Tri à peigne",
    "TriParSelection": "Tri par sélection",
    "TriCycle": "Tri par cycles",
    "TriParTas": "Tri par tas",
    "SmoothSort": "Smoothsort",
    "TriParInsertion": "Tri par insertion",
    "TriParInsertionBinaire": "Insertion binaire",
    "TriDeShell": "Tri de Shell",
    "TriFusion": "Tri fusion",
    "TriFusionNaturel": "Fusion naturelle",
    "TimSort": "Timsort",
    "Quicksort": "Quicksort (pivot dernier)",
    "QuicksortMedianeDe3": "Quicksort (médiane de 3)",
    "Introsort": "Introsort",
    "PigeonholeSort": "Tri par casiers",
    "TriRadixLSD": "Tri par base (LSD)",
}
ORDRE = list(NOMS)

FORMES = {"mel": "mélange", "dec": "décroissant", "alt": "alterné", "loc": "local", "ext": "étrangers"}
REPARTITIONS = {"debut": "début", "milieu": "milieu", "fin": "fin", "zones": "4 zones", "uniforme": "uniforme"}

MESURES = {
    "comparaisons": ("Comparaisons par élément", 1.0),
    "acces": ("Accès aux données par élément", 1.0),
    "ecritures": ("Écritures par élément", 1.0),
    "tempsNs": ("Temps par élément (ns)", 1.0),
}


def style():
    """Applique la charte graphique (traits fins, grille discrete, police sans empattement)."""
    plt.rcParams.update({
        "figure.facecolor": FOND,
        "axes.facecolor": FOND,
        "axes.edgecolor": AXE,
        "axes.linewidth": 0.8,
        "axes.labelcolor": ENCRE_SECONDAIRE,
        "axes.titlecolor": ENCRE,
        "axes.titlesize": 10,
        "axes.labelsize": 9,
        "axes.grid": True,
        "axes.spines.top": False,
        "axes.spines.right": False,
        "grid.color": GRILLE,
        "grid.linewidth": 0.6,
        "xtick.color": ENCRE_SECONDAIRE,
        "ytick.color": ENCRE_SECONDAIRE,
        "xtick.labelsize": 8,
        "ytick.labelsize": 8,
        "legend.fontsize": 8,
        "legend.frameon": False,
        "font.family": "DejaVu Sans",
        "savefig.dpi": 200,
        "savefig.bbox": "tight",
    })


# ----------------------------------------------------------------------------- donnees


def charger(chemin):
    """Charge le CSV de la campagne et ajoute les grandeurs par element."""
    d = pd.read_csv(chemin)
    d = d[d["trie"] == 1].copy()
    for colonne in ["comparaisons", "acces", "ecritures", "lectures", "tempsNs"]:
        d[colonne + "ParElement"] = d[colonne] / d["taille"]
    d["nom"] = d["algorithme"].map(NOMS).fillna(d["algorithme"])
    # Le plan "rapide" est une version reduite de l'experience "quantite"
    if "quantite" not in set(d["experience"]) and "rapide" in set(d["experience"]):
        d.loc[d["experience"] == "rapide", "experience"] = "quantite"
    return d


def taille_principale(d):
    """Taille n utilisee par les experiences quantite et repartition (5 000 dans la campagne complete)."""
    t = d[d.experience.isin(["quantite", "repartition"])]["taille"]
    return int(t.mode().iloc[0]) if len(t) else int(d["taille"].mode().iloc[0])


def texte_n(n):
    return f"n = {n:,}".replace(",", " ")


def agreger(d, mesure):
    """Valeur representative par configuration : mediane pour le temps (bruit), moyenne sinon."""
    colonne = mesure + "ParElement"
    cles = ["experience", "taille", "forme", "repartition", "desordre", "algorithme"]
    if mesure == "tempsNs":
        return d.groupby(cles)[colonne].median().reset_index()
    return d.groupby(cles)[colonne].mean().reset_index()


def reference_aleatoire(d, mesure, taille=None):
    """Cout par element sur un tableau completement melange (100 %, uniforme)."""
    taille = taille or taille_principale(d)
    a = agreger(d[(d.experience == "quantite") & (d.forme == "mel") & (d.desordre == 100) & (d.taille == taille)], mesure)
    return a.set_index("algorithme")[mesure + "ParElement"]


def format_court(v):
    """Nombre court pour les annotations (1,2 ; 35 ; 2,5 k)."""
    if pd.isna(v):
        return ""
    if v == 0:
        return "0"
    if v >= 9_950_000:
        return f"{v / 1e6:.0f} M"
    if v >= 999_500:
        return f"{v / 1e6:.1f} M".replace(".", ",")
    if v >= 9950:
        return f"{v / 1000:.0f} k"
    if v >= 1000:
        return f"{v / 1000:.1f} k".replace(".", ",")
    if v >= 10:
        return f"{v:.0f}"
    return f"{v:.1f}".replace(".", ",")


# ----------------------------------------------------------------------------- figures


def figure_quantite(d, mesure="comparaisons", forme="mel", repartition="uniforme"):
    """Petits multiples : cout par element en fonction de la quantite de desordre, un panneau par
    algorithme (en bleu), les autres algorithmes en gris pour le contexte."""
    a = agreger(d[(d.experience == "quantite") & (d.forme == forme) & (d.repartition == repartition)], mesure)
    colonne = mesure + "ParElement"
    table = a.pivot_table(index="algorithme", columns="desordre", values=colonne)
    algos = [x for x in ORDRE if x in table.index]

    fig, axes = plt.subplots(4, 5, figsize=(12.5, 9.2), sharex=True, sharey=True)
    x = table.columns.values
    for ax, algo in zip(axes.flat, algos):
        for autre in algos:
            y = table.loc[autre].values.astype(float)
            y = np.where(y > 0, y, np.nan)
            ax.plot(x, y, color=CONTEXTE, linewidth=0.7, zorder=1)
        y = table.loc[algo].values.astype(float)
        y = np.where(y > 0, y, np.nan)
        ax.plot(x, y, color=CATEGORIELLE[0], linewidth=2, marker="o", markersize=3.2, zorder=3)
        ax.set_title(NOMS[algo], loc="left", fontsize=9.5)
        if np.all(np.isnan(y)):
            ax.text(0.5, 0.5, "aucune comparaison\n(tri par distribution)", transform=ax.transAxes, ha="center",
                    va="center", fontsize=8, color=ENCRE_SECONDAIRE)
        ax.set_xscale("symlog", linthresh=1)
        ax.set_yscale("log")
        ax.set_xticks([0, 1, 10, 100])
        ax.set_xticklabels(["0", "1", "10", "100"])
    for ax in axes.flat[len(algos):]:
        ax.set_visible(False)
    for ax in axes[-1, :]:
        ax.set_xlabel("Quantité de désordre (%)")
    for ax in axes[:, 0]:
        ax.set_ylabel(MESURES[mesure][0])
    fig.suptitle(f"{MESURES[mesure][0]} selon la quantité de désordre (forme « {FORMES[forme]} », "
                 f"répartition {REPARTITIONS[repartition]}, {texte_n(taille_principale(d))})", x=0.01, ha="left", fontsize=12, color=ENCRE)
    fig.tight_layout(rect=(0, 0, 1, 0.97))
    return fig


def figure_tableau_couleur(table, titre, etiquette, norme, cmap, annoter=True, format_valeur=format_court,
                           largeur=11, hauteur=7.2, separateurs=None):
    """Carte de chaleur annotee (graphique + tableau) : lignes = algorithmes."""
    fig, ax = plt.subplots(figsize=(largeur, hauteur))
    valeurs = table.values.astype(float)
    masque = np.ma.masked_invalid(valeurs)
    image = ax.imshow(masque, aspect="auto", cmap=cmap, norm=norme, interpolation="nearest")
    ax.set_yticks(range(len(table.index)))
    ax.set_yticklabels([NOMS.get(a, a) for a in table.index])
    ax.set_xticks(range(len(table.columns)))
    ax.set_xticklabels([str(c) for c in table.columns])
    ax.tick_params(length=0)
    ax.grid(False)
    for cote in ["top", "right", "left", "bottom"]:
        ax.spines[cote].set_visible(False)
    ax.set_xticks(np.arange(-0.5, len(table.columns), 1), minor=True)
    ax.set_yticks(np.arange(-0.5, len(table.index), 1), minor=True)
    ax.grid(which="minor", color=FOND, linewidth=1.5)
    ax.tick_params(which="minor", length=0)
    if separateurs:
        for position in separateurs:
            ax.axvline(position - 0.5, color=FOND, linewidth=5)
    if annoter:
        for i in range(valeurs.shape[0]):
            for j in range(valeurs.shape[1]):
                v = valeurs[i, j]
                if np.isnan(v):
                    ax.text(j, i, "–", ha="center", va="center", fontsize=7, color=ENCRE_SECONDAIRE)
                    continue
                rgba = cmap(norme(v)) if norme is not None else cmap(v)
                luminance = 0.2126 * rgba[0] + 0.7152 * rgba[1] + 0.0722 * rgba[2]
                ax.text(j, i, format_valeur(v), ha="center", va="center", fontsize=7,
                        color="#ffffff" if luminance < 0.5 else ENCRE)
    barre = fig.colorbar(image, ax=ax, fraction=0.03, pad=0.02)
    barre.set_label(etiquette, color=ENCRE_SECONDAIRE, fontsize=8)
    barre.outline.set_visible(False)
    barre.ax.tick_params(labelsize=7, colors=ENCRE_SECONDAIRE)
    ax.set_title(titre, loc="left", fontsize=11)
    fig.tight_layout()
    return fig


def figure_heatmap_quantite(d, mesure="comparaisons", forme="mel", repartition="uniforme"):
    """Tableau colore : cout par element pour chaque algorithme et chaque quantite de desordre."""
    a = agreger(d[(d.experience == "quantite") & (d.forme == forme) & (d.repartition == repartition)], mesure)
    table = a.pivot_table(index="algorithme", columns="desordre", values=mesure + "ParElement")
    table = table.reindex([x for x in ORDRE if x in table.index])
    table.columns = [f"{c} %" for c in table.columns]
    positifs = table.values[table.values > 0]
    if positifs.size == 0:
        positifs = np.array([1.0, 10.0])
    norme = LogNorm(vmin=max(0.5, positifs.min()), vmax=max(positifs.max(), 1.0))
    affichee = table.where(table > 0)
    fig = figure_tableau_couleur(
        affichee, f"{MESURES[mesure][0]} (forme « {FORMES[forme]} », répartition {REPARTITIONS[repartition]}, {texte_n(taille_principale(d))})",
        MESURES[mesure][0] + " (échelle log)", norme, SEQUENTIELLE)
    return fig, table


def figure_forme_repartition(d, mesure="comparaisons", quantite=20):
    """Cout relatif au tableau aleatoire, pour chaque forme et chaque repartition du desordre.
    Bleu : moins couteux qu'un tableau aleatoire ; rouge : plus couteux."""
    a = agreger(d[(d.experience == "repartition") & (d.desordre == quantite)], mesure)
    reference = reference_aleatoire(d, mesure)
    a["ratio"] = a[mesure + "ParElement"] / a["algorithme"].map(reference)
    colonnes = [(f, r) for f in FORMES for r in REPARTITIONS]
    table = a.pivot_table(index="algorithme", columns=["forme", "repartition"], values="ratio")
    table = table.reindex(index=ORDRE, columns=colonnes)
    log2 = np.log2(table.where(table > 0))
    log2.columns = [REPARTITIONS[r] for _, r in colonnes]
    limite = 6
    norme = TwoSlopeNorm(vmin=-limite, vcenter=0, vmax=limite)

    def format_ratio(v):
        r = 2 ** v
        if r >= 9.95:
            return f"×{r:.0f}"
        if r >= 0.995:
            return f"×{r:.1f}".replace(".", ",")
        if r < 0.005:
            return "<0,01"
        return f"{r:.2f}".replace(".", ",")

    fig = figure_tableau_couleur(
        log2, "", "coût / coût sur tableau aléatoire (échelle log2)", norme, DIVERGENTE, annoter=True,
        format_valeur=format_ratio, largeur=15, hauteur=7.9, separateurs=[5, 10, 15, 20])
    ax = fig.axes[0]
    for k, forme in enumerate(FORMES):
        ax.text(5 * k + 2, -0.75, f"forme « {FORMES[forme]} »", ha="center", va="bottom", fontsize=9, color=ENCRE)
    barre = fig.axes[1]
    graduations = [-6, -4, -2, 0, 2, 4, 6]
    barre.set_yticks(graduations)
    barre.set_yticklabels([("×" + str(2 ** g)) if g >= 0 else f"1/{2 ** -g}" for g in graduations])
    fig.suptitle(f"{MESURES[mesure][0]} relativement à un tableau aléatoire — {quantite} % de désordre, {texte_n(taille_principale(d))} "
                 f"(bleu : moins coûteux, rouge : plus coûteux)", x=0.01, ha="left", fontsize=11, color=ENCRE)
    fig.tight_layout(rect=(0, 0, 1, 0.96))
    for etiquette in ax.get_xticklabels():
        etiquette.set_rotation(0)
        etiquette.set_fontsize(7.5)
    return fig, table


def exposants(d, mesure="comparaisons", taille_min=2000):
    """Exposant empirique b de cout ~ n^b (regression log-log sur n >= taille_min)."""
    t = d[(d.experience == "taille") & (d.taille >= taille_min)]
    a = t.groupby(["algorithme", "desordre", "taille"])[mesure].median().reset_index()
    resultats = {}
    for (algo, q), groupe in a.groupby(["algorithme", "desordre"]):
        groupe = groupe[groupe[mesure] > 0]
        if len(groupe) >= 3:
            pente = np.polyfit(np.log(groupe["taille"]), np.log(groupe[mesure]), 1)[0]
            resultats[(algo, q)] = pente
    s = pd.Series(resultats)
    table = s.unstack()
    table = table.reindex([x for x in ORDRE if x in table.index])
    table.columns = [f"{c} %" for c in table.columns]
    return table


def figure_taille(d, mesure="comparaisons"):
    """Passage a l'echelle : cout par element en fonction de n (log-log) pour 1 %, 10 % et 100 %."""
    choisis = ["TriParInsertion", "TriABulles", "TriDeShell", "TriFusion", "TimSort", "Introsort"]
    a = agreger(d[d.experience == "taille"], mesure)
    quantites = sorted(a.desordre.unique())
    fig, axes = plt.subplots(1, len(quantites), figsize=(12.5, 4.2), sharey=True)
    for ax, q in zip(axes, quantites):
        for couleur, algo in zip(CATEGORIELLE, choisis):
            s = a[(a.desordre == q) & (a.algorithme == algo)].sort_values("taille")
            y = s[mesure + "ParElement"].where(s[mesure + "ParElement"] > 0)
            ax.plot(s["taille"], y, color=couleur, linewidth=2, marker="o", markersize=3.5, label=NOMS[algo])
        ax.set_xscale("log")
        ax.set_yscale("log")
        ax.set_title(f"{q} % de désordre (mélange uniforme)", loc="left")
        ax.set_xlabel("Taille n du tableau")
    axes[0].set_ylabel(MESURES[mesure][0])
    axes[-1].legend(loc="upper left", bbox_to_anchor=(1.01, 1))
    fig.suptitle(f"{MESURES[mesure][0]} selon la taille du tableau (tris quadratiques limités à n = 20 000)",
                 x=0.01, ha="left", fontsize=12, color=ENCRE)
    fig.tight_layout(rect=(0, 0, 1, 0.94))
    return fig


def correlations(d, mesure="comparaisons"):
    """Correlation de Spearman entre le cout et chaque mesure de desordre (toutes les instances
    n = 5 000 : 5 formes x 5 repartitions x plusieurs quantites)."""
    t = d[(d.taille == taille_principale(d)) & (d.experience.isin(["quantite", "repartition"]))]
    mesures_desordre = {"inversions": "Inv", "descentes": "Runs", "rem": "Rem", "exc": "Exc", "ham": "Ham",
                        "deplacementMax": "Max"}
    lignes = {}
    for algo, groupe in t.groupby("algorithme"):
        # Cout quasi constant (variation < 5 %) : une correlation de rang n'aurait pas de sens
        if groupe[mesure].min() <= 0 or groupe[mesure].max() / groupe[mesure].min() < 1.05:
            lignes[algo] = {v: np.nan for v in mesures_desordre.values()}
            continue
        rangs_cout = groupe[mesure].rank()
        lignes[algo] = {nom: rangs_cout.corr(groupe[colonne].rank()) for colonne, nom in mesures_desordre.items()}
    table = pd.DataFrame(lignes).T
    return table.reindex([x for x in ORDRE if x in table.index])


def figure_correlations(d, mesure="comparaisons"):
    table = correlations(d, mesure)
    norme = TwoSlopeNorm(vmin=-1, vcenter=0, vmax=1)
    fig = figure_tableau_couleur(
        table, f"Corrélation de rang (Spearman) entre {MESURES[mesure][0].lower()}\net chaque mesure de désordre "
               f"({texte_n(taille_principale(d))}, toutes formes et répartitions)",
        "corrélation de rang", norme, DIVERGENTE,
        format_valeur=lambda v: f"{v:+.2f}".replace(".", ","), largeur=8.4, hauteur=7.6)
    fig.text(0.01, 0.005, "– : coût constant à 5 % près, quel que soit le désordre", fontsize=8, color=ENCRE_SECONDAIRE)
    return fig, table


def figure_profil_aleatoire(d):
    """Comparaisons, acces et temps par element sur un tableau aleatoire : barres classees."""
    mesures = ["comparaisons", "acces", "tempsNs"]
    references = {m: reference_aleatoire(d, m) for m in mesures}
    ordre = references["tempsNs"].sort_values().index.tolist()
    fig, axes = plt.subplots(1, 3, figsize=(12.5, 6.2), sharey=True)
    for ax, m in zip(axes, mesures):
        valeurs = references[m].reindex(ordre)
        positions = np.arange(len(ordre))
        ax.barh(positions, valeurs.where(valeurs > 0, np.nan), color=CATEGORIELLE[0], height=0.72)
        ax.set_xscale("log")
        ax.set_title(MESURES[m][0], loc="left")
        ax.grid(axis="y", visible=False)
        ax.set_xlim(left=1, right=valeurs.max() * 6)
        for p, v in zip(positions, valeurs):
            if v > 0:
                ax.text(v * 1.08, p, format_court(v), va="center", fontsize=7, color=ENCRE)
            else:
                ax.text(1.1, p, "0 (aucune comparaison)", va="center", fontsize=7, color=ENCRE_SECONDAIRE)
    axes[0].set_yticks(np.arange(len(ordre)))
    axes[0].set_yticklabels([NOMS[a] for a in ordre])
    axes[0].invert_yaxis()
    fig.suptitle(f"Coût sur un tableau complètement mélangé ({texte_n(taille_principale(d))}), classé par temps croissant",
                 x=0.01, ha="left", fontsize=12, color=ENCRE)
    fig.tight_layout(rect=(0, 0, 1, 0.95))
    return fig, pd.DataFrame(references).reindex(ordre)


def classement(d, mesure="tempsNs", forme_filtre=None):
    """Les trois algorithmes les moins couteux pour chaque configuration de l'experience quantite."""
    a = agreger(d[(d.experience == "quantite")], mesure)
    lignes = []
    for (forme, q), groupe in a.groupby(["forme", "desordre"]):
        if forme_filtre and forme != forme_filtre:
            continue
        meilleurs = groupe.sort_values(mesure + "ParElement").head(3)
        lignes.append({"forme": FORMES[forme], "desordre": q,
                       "podium": ", ".join(NOMS[a] for a in meilleurs.algorithme)})
    return pd.DataFrame(lignes)


# ----------------------------------------------------------------------------- tableaux


def vers_latex(table, legende, etiquette, format_valeur=format_court, premiere_colonne="Algorithme"):
    """Tableau LaTeX (booktabs) sans dependance a jinja2."""
    colonnes = list(table.columns)
    lignes = ["\\begin{table}[H]", "\\centering", "\\small",
              "\\begin{tabular}{l" + "r" * len(colonnes) + "}", "\\toprule",
              premiere_colonne + " & " + " & ".join(str(c).replace("%", "\\%") for c in colonnes) + " \\\\",
              "\\midrule"]
    for index, ligne in table.iterrows():
        valeurs = [format_valeur(v) if not pd.isna(v) else "--" for v in ligne.values]
        lignes.append(NOMS.get(index, str(index)) + " & " + " & ".join(valeurs) + " \\\\")
    lignes += ["\\bottomrule", "\\end{tabular}", f"\\caption{{{legende}}}", f"\\label{{{etiquette}}}", "\\end{table}"]
    return "\n".join(lignes) + "\n"


def vers_markdown(table, format_valeur=format_court, premiere_colonne="Algorithme"):
    colonnes = [str(c) for c in table.columns]
    lignes = ["| " + premiere_colonne + " | " + " | ".join(colonnes) + " |",
              "|---|" + "---:|" * len(colonnes)]
    for index, ligne in table.iterrows():
        valeurs = [format_valeur(v) if not pd.isna(v) else "–" for v in ligne.values]
        lignes.append("| " + NOMS.get(index, str(index)) + " | " + " | ".join(valeurs) + " |")
    return "\n".join(lignes) + "\n"


# ----------------------------------------------------------------------------- programme principal


def produire_tout(chemin_csv, dossier):
    style()
    figures = os.path.join(dossier, "figures")
    tableaux = os.path.join(dossier, "tableaux")
    os.makedirs(figures, exist_ok=True)
    os.makedirs(tableaux, exist_ok=True)
    d = charger(chemin_csv)

    def enregistrer(fig, nom):
        fig.savefig(os.path.join(figures, nom))
        plt.close(fig)
        print("  figure  ", nom)

    def ecrire(texte, nom):
        with open(os.path.join(tableaux, nom), "w", encoding="utf-8") as f:
            f.write(texte)
        print("  tableau ", nom)

    # 1. Quantite de desordre
    for mesure in ["comparaisons", "acces", "tempsNs"]:
        enregistrer(figure_quantite(d, mesure), f"quantite_{mesure}_mel.png")
    for forme in FORMES:
        for mesure in ["comparaisons", "acces", "tempsNs"]:
            fig, table = figure_heatmap_quantite(d, mesure, forme)
            enregistrer(fig, f"tableau_{mesure}_{forme}.png")
            ecrire(vers_latex(table, f"{MESURES[mesure][0]} selon la quantité de désordre "
                                     f"(forme « {FORMES[forme]} », répartition uniforme, $n = {taille_principale(d)}$).",
                              f"tab:{mesure}-{forme}"), f"{mesure}_{forme}.tex")
            ecrire(vers_markdown(table), f"{mesure}_{forme}.md")
    enregistrer(figure_quantite(d, "comparaisons", "loc"), "quantite_comparaisons_loc.png")

    experiences = set(d["experience"])

    # 2. Forme et repartition
    if "repartition" in experiences:
        for mesure in ["comparaisons", "acces", "tempsNs"]:
            for quantite in sorted(d[d.experience == "repartition"]["desordre"].unique()):
                fig, _ = figure_forme_repartition(d, mesure, quantite)
                enregistrer(fig, f"forme_repartition_{mesure}_{quantite}.png")

    # 3. Taille
    if "taille" not in experiences:
        print("  (pas d'experience 'taille' dans ce fichier)")
    for mesure in (["comparaisons", "tempsNs"] if "taille" in experiences else []):
        enregistrer(figure_taille(d, mesure), f"taille_{'temps' if mesure == 'tempsNs' else mesure}.png")
    for mesure in (["comparaisons", "tempsNs"] if "taille" in experiences else []):
        table = exposants(d, mesure)
        quoi = "le nombre total de comparaisons" if mesure == "comparaisons" else "le temps total"
        ecrire(vers_latex(table, f"Exposant empirique $b$ tel que {quoi} soit proche de $C\\,n^b$ "
                                 f"(régression log-log sur $n \\geq 2\\,000$, mélange uniforme). "
                                 f"$b \\approx 1$ : linéaire ; $b \\approx 1{{,}}1$ : $n \\log n$ ; $b \\approx 2$ : quadratique.",
                          f"tab:exposants-{mesure}",
                          format_valeur=lambda v: f"{v:.2f}".replace(".", ",")), f"exposants_{mesure}.tex")
        ecrire(vers_markdown(table, format_valeur=lambda v: f"{v:.2f}".replace(".", ",")), f"exposants_{mesure}.md")

    # 4. Mesures de desordre
    for mesure in ["comparaisons", "acces"]:
        fig, table = figure_correlations(d, mesure)
        enregistrer(fig, f"correlations_{mesure}.png")
        ecrire(vers_markdown(table, format_valeur=lambda v: f"{v:+.2f}".replace(".", ",")), f"correlations_{mesure}.md")

    # 5. Tableau aleatoire et classements
    fig, table = figure_profil_aleatoire(d)
    enregistrer(fig, "profil_aleatoire.png")
    table.columns = ["Comparaisons / n", "Accès / n", "Temps / n (ns)"]
    ecrire(vers_latex(table, f"Coût par élément sur un tableau complètement mélangé ($n = {taille_principale(d)}$), "
                             "classé par temps croissant.", "tab:aleatoire"), "aleatoire.tex")
    ecrire(vers_markdown(table), "aleatoire.md")
    podium = classement(d)
    ecrire(podium.to_csv(index=False), "podium_temps.csv")
    print("Termine :", len(os.listdir(figures)), "figures,", len(os.listdir(tableaux)), "tableaux.")


if __name__ == "__main__":
    if len(sys.argv) < 2:
        print("Usage : python3 -m ComparaisonTri.vue.AnalyseExperimentale <campagne.csv> [dossier_sortie]")
        sys.exit(1)
    produire_tout(sys.argv[1], sys.argv[2] if len(sys.argv) > 2 else os.path.dirname(os.path.abspath(sys.argv[1])))
