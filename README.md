# Analyse des algorithmes de tri

Il existe tout un bestiaire d'algorithmes de tri : certains peu efficaces, d'autres plus performants, d'autres encore dont la performance dépend de la structure des données à trier. Ce projet implémente **20 algorithmes de tri instrumentés**, un **générateur de tableaux dont on règle le désordre** (quantité, répartition et forme), une **visualisation pas à pas** des tris et une **campagne d'expériences** pour répondre à la question :

> *Quelle est l'efficacité (nombre de comparaisons, accès aux données, temps) des algorithmes en fonction du désordre des données (quantité et répartition) ?*

![Timsort trie un tableau dont 30 % des éléments sont mélangés](resultats/figures/visualisation_timsort.gif)

Le rapport complet est dans [`rapport/rapport.pdf`](rapport/rapport.pdf). Les données brutes et toutes les figures sont dans [`resultats/`](resultats/).

---

## Sommaire

1. [Démarrage rapide](#démarrage-rapide)
2. [Les 20 algorithmes](#les-20-algorithmes)
3. [Le générateur de désordre](#le-générateur-de-désordre)
4. [Utilisation](#utilisation)
5. [Résultats principaux](#résultats-principaux)
6. [Organisation du code](#organisation-du-code)
7. [Ce qui a changé dans cette version](#ce-qui-a-changé-dans-cette-version)

---

## Démarrage rapide

**Prérequis** : un JDK 8 ou plus récent (`javac`, `java`) ; Python 3 avec `matplotlib` et `pandas` pour les graphiques ; `PyQt5` en plus pour l'interface graphique Python.

```bash
python3 -m pip install matplotlib pandas PyQt5   # une seule fois
cd src
./compil.sh                                     # compile le programme et les tests dans ../build
./runTest.sh                                    # 39 tests JUnit
./runVisualisation.sh mel 200 30 uniforme TimSort   # voir un tri
./runSansInterface.sh mel 1000 30 uniforme 42   # comparer les 20 algorithmes
./runAvecInterface.sh                           # interface graphique complète
./runExperimentation.sh e                       # campagne complète (environ 5 min) + figures
```

Tous les scripts se lancent **depuis le dossier `src`**. Sous Windows, utilisez Git Bash : le séparateur de classpath est choisi automatiquement.

---

## Les 20 algorithmes

| Algorithme | Famille | Meilleur cas | Moyenne | Pire cas | Mémoire | Stable | Adaptatif |
|---|---|---|---|---|---|---|---|
| Tri à bulles (`TriABulles`) | échanges | O(n) | O(n²) | O(n²) | O(1) | oui | oui |
| Tri cocktail (`TriCocktail`) | échanges | O(n) | O(n²) | O(n²) | O(1) | oui | oui |
| Tri pair-impair (`TriPairImpair`) | échanges | O(n) | O(n²) | O(n²) | O(1) | oui | oui |
| Tri gnome (`TriGnome`) ★ | échanges | O(n) | O(n²) | O(n²) | O(1) | oui | oui |
| Tri à peigne (`TriAPeigne`) | échanges | O(n log n) | ≈ O(n log n) | O(n²) | O(1) | non | non |
| Tri par sélection (`TriParSelection`) | sélection | O(n²) | O(n²) | O(n²) | O(1) | non | non |
| Tri par cycles (`TriCycle`) ★ | sélection | O(n²) | O(n²) | O(n²) | O(1) | non | non |
| Tri par tas (`TriParTas`) | sélection | O(n log n) | O(n log n) | O(n log n) | O(1) | non | non |
| Smoothsort (`SmoothSort`) | sélection | O(n) | O(n log n) | O(n log n) | O(1) | non | oui |
| Tri par insertion (`TriParInsertion`) | insertion | O(n) | O(n²) | O(n²) | O(1) | oui | oui |
| Insertion binaire (`TriParInsertionBinaire`) ★ | insertion | O(n log n) comp. | O(n²) dépl. | O(n²) dépl. | O(1) | oui | oui |
| Tri de Shell (`TriDeShell`) | insertion | O(n log n) | ≈ O(n^1,25) | inconnu (Ciura) | O(1) | non | oui |
| Tri fusion (`TriFusion`) | fusion | O(n log n) | O(n log n) | O(n log n) | O(n) | oui | non |
| Fusion naturelle (`TriFusionNaturel`) ★ | fusion | O(n) | O(n log n) | O(n log n) | O(n) | oui | oui |
| Timsort (`TimSort`) | fusion | O(n) | O(n log n) | O(n log n) | O(n) | oui | oui |
| Quicksort, pivot = dernier (`Quicksort`) | partition | O(n log n) | O(n log n) | O(n²), **tableau trié** | O(log n) à O(n) | non | non |
| Quicksort, médiane de 3 (`QuicksortMedianeDe3`) ★ | partition | O(n log n) | O(n log n) | O(n²) (rare) | O(log n) | non | non |
| Introsort (`Introsort`) | partition | O(n log n) | O(n log n) | O(n log n) | O(log n) | non | non |
| Tri par casiers (`PigeonholeSort`) | distribution | O(n + k) | O(n + k) | O(n + k) | O(n + k) | oui | non |
| Tri par base LSD (`TriRadixLSD`) ★ | distribution | O(d(n + b)) | O(d(n + b)) | O(d(n + b)) | O(n + b) | oui | non |

★ : nouveaux algorithmes. La liste à jour est affichée par `java -cp ../build Execution.Catalogue` ; l'ajout d'un algorithme se fait à un seul endroit, `CatalogueTris.java`.

Tous les algorithmes travaillent sur un **`TableauInstrumente`** : chaque lecture, écriture et comparaison passe par lui, donc les mesures sont comptées de la même façon pour tous. Les tests vérifient des identités connues (le tri à bulles fait exactement autant d'échanges que d'inversions, le tri par sélection exactement n(n−1)/2 comparaisons, etc.) et que **notre Timsort fait exactement le même nombre de comparaisons que celui du JDK** (`Arrays.sort` sur des objets) sur 200 tableaux variés.

---

## Le générateur de désordre

On part du tableau trié 0, 1, …, n−1 et on désordonne k = n × *quantité* / 100 éléments. Trois paramètres indépendants décrivent le désordre :

| Paramètre | Valeurs | Signification |
|---|---|---|
| **quantité** | 0 à 100 (%) | proportion d'éléments déplacés |
| **répartition** | `debut`, `milieu`, `fin`, `zones`, `uniforme` | où se trouvent ces éléments : un bloc, 4 blocs réguliers, ou partout au hasard |
| **forme** | `mel`, `dec`, `alt`, `loc`, `ext` | comment ils sont permutés (voir ci-dessous) |

Exemples avec n = 20 et 40 % de désordre (graine 3) :

| Forme | Répartition | Tableau généré |
|---|---|---|
| `mel` mélange : aucun élément choisi ne reste à sa place | `fin` | `0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 14, 16, 15, 18, 13, 12, 19, 17` |
| `dec` décroissant : bloc à l'envers | `debut` | `7, 6, 5, 4, 3, 2, 1, 0, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19` |
| `alt` alterné : grand, petit, grand, petit… | `fin` | `0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 16, 12, 17, 13, 18, 14, 19, 15` |
| `loc` local : mélange par blocs de 8 cases voisines | `uniforme` | `0, 1, 2, 3, 4, 5, 6, 7, 13, 8, 12, 9, 10, 14, 15, 11, 16, 17, 18, 19` |
| `ext` éléments « étrangers » ajoutés à un tableau trié | `fin` | `0, 1, 3, 4, 6, 7, 10, 12, 15, 16, 18, 19, 14, 9, 8, 2, 5, 17, 11, 13` |

Le tableau est **toujours une permutation**, alors que l'ancien générateur produisait des doublons. Il est **reproductible** grâce à une graine. Les six noms de générateurs de la version précédente (`desordreintervalledec`, `desordreintervallesmel`, …) restent acceptés.

Le pourcentage seul ne dit pas tout du désordre. Pour chaque tableau, le programme calcule donc six **mesures de désordre** classiques (Mannila 1985, Estivill-Castro et Wood 1992) :

| Mesure | Définition |
|---|---|
| **Inv** | nombre d'inversions (couples mal ordonnés) |
| **Runs** | nombre de descentes, c'est-à-dire de séquences croissantes − 1 |
| **Rem** | nombre minimal d'éléments à retirer pour obtenir une suite triée |
| **Exc** | nombre minimal d'échanges pour trier |
| **Ham** | nombre d'éléments qui ne sont pas à leur place |
| **Max** | plus grande distance entre un élément et sa place |

---

## Utilisation

### Comparer tous les algorithmes sur une configuration

```bash
./runSansInterface.sh <generateur> <taille> <desordre> <repartition> [graine] [nombreZones]
./runSansInterface.sh ext 2000 10 fin 42
```

Chaque algorithme trie **20 tableaux différents** générés avec ces paramètres (graines consécutives), après une phase de chauffe de la JVM. Les résultats vont dans `src/ComparaisonTri/modele/donnees/resultatsTris.json` (chaque exécution) et `resultatsMoyensTris.json` (moyennes). Le menu propose ensuite trois choix : visualiser un tri, comparer les algorithmes (histogramme) ou afficher la dispersion des mesures (boîtes à moustaches et coefficient de variation). Les mesures disponibles sont les comparaisons, les lectures, les écritures (assignations), les accès totaux et le temps.

### Interface graphique

`./runAvecInterface.sh` ouvre un formulaire : taille, quantité, répartition, forme et graine. La fenêtre de résultats lance la comparaison, puis donne accès à la visualisation, à l'histogramme et à la dispersion.

### Visualisation d'un tri

```bash
./runVisualisation.sh mel 200 30 uniforme TimSort 42
./runVisualisation.sh ext 200 25 fin TriParInsertion 4 --capture tri.png 0.35   # image, sans fenêtre
./runVisualisation.sh dec 150 40 zones SmoothSort 1 --film images/ 90          # suite d'images
```

L'algorithme est exécuté une seule fois et **chaque opération est enregistrée**. La fenêtre rejoue ensuite cette trace :

- **Lecture / Pause**, et vitesse réglable de 1 à 100 000 opérations par seconde ;
- **Pas suivant / Pas précédent**, **Début / Fin** : on peut aussi revenir en arrière ;
- les compteurs (comparaisons, lectures, écritures, mémoire auxiliaire) affichés à chaque instant sont exactement ceux du banc d'essai ;
- jaune pour une comparaison, rouge pour une écriture ou un échange, bleu clair pour une lecture, vert quand le tableau est trié ;
- case **Son**, à la manière de *The Sound of Sorting* : la hauteur de la note dépend de la valeur.

![Interface de visualisation](resultats/figures/visualisation_interface.png)

### Campagne d'expériences

```bash
./runExperimentation.sh e [complet|quantite|repartition|taille|rapide] [graines]   # mesurer puis tracer
./runExperimentation.sh g                                                         # retracer les figures
./runExperimentation.sh a                                                         # explorer les résultats
```

Le plan complet comporte 152 configurations × 5 graines, soit 760 tableaux et 14 840 mesures ; il dure environ 5 minutes. Il comprend trois expériences :

- **quantité** : n = 5 000, répartition uniforme, 5 formes, quantité de 0 à 100 % ;
- **répartition** : n = 5 000, 5 répartitions × 5 formes × {5, 20, 50} % ;
- **taille** : n de 500 à 200 000 pour 1, 10 et 100 % de mélange (tris quadratiques limités à 20 000).

Les résultats sont écrits dans `resultats/campagne.csv`, les figures dans `resultats/figures/` et les tableaux (LaTeX et Markdown) dans `resultats/tableaux/`.

### Tests et documentation

```bash
./runTest.sh       # 39 tests : correction, permutation, stabilité, identités de comptage, générateur, mesures
./runJavadoc.sh    # documentation dans docs/api
```

---

## Résultats principaux

Ces résultats viennent de la campagne fournie (`resultats/campagne.csv`, 5 graines par configuration) et sont détaillés dans le rapport.

![Comparaisons par élément selon la quantité de désordre](resultats/figures/quantite_comparaisons_mel.png)

1. **Trois comportements opposés face au désordre.**
   - Les tris par sélection, par tas, par casiers et par base ont un coût quasi constant.
   - Les tris adaptatifs (insertion, Timsort, smoothsort, fusion naturelle) sont linéaires sur un tableau trié.
   - Le quicksort avec le dernier élément pour pivot devient **quadratique quand le désordre diminue**. Sur un tableau trié, il fait 2 500 comparaisons par élément, contre 14 sur un tableau aléatoire.
2. **Un faible désordre dispersé coûte déjà cher aux tris quadratiques.** Avec 1 % d'éléments mélangés au hasard, le tri à bulles fait déjà 86 % des comparaisons d'un tableau aléatoire. Quelques petits éléments placés loin à droite (les « tortues ») imposent environ n passes.
3. **La répartition compte, pas seulement la quantité.** Avec 5 % d'éléments étrangers, le tri à bulles fait 122 comparaisons par élément quand ils sont au début, mais 2 496 quand ils sont à la fin. Le tri cocktail supprime cet écart. Avec 5 % de mélange, Timsort fait 1,3 comparaison par élément quelle que soit la position du bloc. La fusion naturelle passe de 1,3 à 8,0 selon que le bloc est au début ou à la fin : c'est un effet de sa stratégie de fusion.
4. **Chaque tri adaptatif s'adapte à une mesure différente.** Le coût du tri par insertion suit les inversions (corrélation de rang 1,00), celui des tris à bulles et pair-impair suit le déplacement maximal (0,94 et 1,00), celui du tri par cycles suit Exc et Ham. Timsort retourne les blocs décroissants : il trie un tableau dont les 20 premiers pourcents sont à l'envers en 1,0 comparaison par élément, contre 2,2 pour la fusion naturelle et 101 pour l'insertion.
5. **Comparaisons, accès et temps ne disent pas la même chose.** L'insertion binaire fait 11 comparaisons par élément mais 1 252 écritures. Le tri par cycles fait 1 seule écriture par élément mais 7 500 comparaisons. En temps, les tris par distribution (casiers et base) sont 4 à 9 fois plus rapides que les meilleurs tris par comparaisons.
6. **Avec un pourcentage fixe de désordre dispersé, le nombre d'inversions croît en n².** Le tri par insertion reste donc quadratique même à 1 % (exposant empirique 1,94). Seul un désordre *local*, où chaque élément bouge d'au plus quelques cases, le rend linéaire : 2,9 comparaisons par élément pour 100 % de désordre local.

| | |
|---|---|
| ![Effet de la forme et de la répartition](resultats/figures/forme_repartition_comparaisons_5.png) | ![Corrélation avec les mesures de désordre](resultats/figures/correlations_comparaisons.png) |

---

## Organisation du code

```
src/
├── compil.sh, runTest.sh, runSansInterface.sh, runAvecInterface.sh,
│   runVisualisation.sh, runExperimentation.sh, runJavadoc.sh
├── ComparaisonTri/
│   ├── controleur/        VerifParams.java (paramètres, création des générateurs), VerifParamsVue.py
│   ├── modele/
│   │   ├── instrumentation/  TableauInstrumente, Compteurs, Observateur, TraceOperations
│   │   ├── algosTris/        Tri, TriImplementation, FicheAlgorithme, CatalogueTris, 20 algorithmes, tests
│   │   ├── generateur/       Generateur, GenerateurImpl, GenerateurDesordre, FormeDesordre,
│   │   │                     RepartitionDesordre, MesuresDesordre, anciens générateurs, tests
│   │   └── donnees/          BancDEssai (mesure), ResultatMesure, fichiers JSON
│   └── vue/
│       ├── FenetreVisualisation, AffichageTri, AffichageTableau, BoutonGUI,
│       │   LecteurTrace, SonTri                                 (Java / Swing)
│       └── FenetrePrincipale, FenetreResultats, ComparaisonAlgorithmes, EcartType,
│           Experimentation, AnalyseExperimentale                (Python)
└── Execution/
    ├── SansInterface/, AvecInterface/   comparaison pour une configuration (JSON)
    ├── Experimentation/                 campagne d'expériences (CSV)
    ├── Catalogue.java                   liste des algorithmes
    └── ExecTest.java                    lancement des tests JUnit
resultats/   campagne.csv, figures/, tableaux/
rapport/     rapport.pdf et ses sources LaTeX
docs/api/    Javadoc
```

---

## Ce qui a changé dans cette version

La version précédente comportait des erreurs qui faussaient la réponse à la question scientifique. Elles sont toutes corrigées et couvertes par des tests.

| Problème constaté | Conséquence | Correction |
|---|---|---|
| Comparaisons comptées seulement quand elles étaient vraies (bulles, cocktail, pair-impair, sélection, tas, peigne, Shell, insertion…) | Le tri par sélection affichait 14 495 comparaisons au lieu de 1 999 000 pour n = 2 000, d'où la conclusion erronée qu'il était sensible au désordre | Comptage centralisé dans `TableauInstrumente` |
| « Smoothsort » sans tas de Leonardo, terminé par un tri par insertion | Comportement quadratique | Vrai smoothsort de Dijkstra |
| « Timsort » sans détection des séquences existantes, insertions sur des tranches qui se chevauchent | 2,5 fois plus de comparaisons que le tri fusion, aucune adaptativité | Implémentation fidèle à OpenJDK, vérifiée par le nombre de comparaisons |
| Tri par insertion qui copiait le tableau à chaque étape, même sans visualisation | 400 Mo pour n = 10 000, temps faussés | Visualisation par trace d'opérations |
| Visualisation du tri fusion et de Timsort qui effaçait ses états à chaque appel récursif | Animation incohérente | Rejeu d'une trace unique |
| Introsort : profondeur limite en logarithme népérien, pas d'insertion finale | Bascule trop précoce vers le tas | 2·log₂ n, puis insertion sur les partitions de 16 éléments au plus |
| Générateurs produisant des doublons ; « début » et « fin » mêlaient position et quantité de désordre (15 contre 99 inversions pour le même pourcentage) | Effets de la répartition mal interprétés | Permutations, trois paramètres indépendants, mesures de désordre calculées |
| 50 répétitions sur le **même** tableau, sans chauffe de la JVM | La dispersion ne mesurait que le bruit du chronomètre | 20 tableaux différents, chauffe, médiane |
| Tests limités au nom des algorithmes et des générateurs | Aucune de ces erreurs n'était détectée | 39 tests JUnit |

---

*Projet réalisé par Christopher Bird, Quentin Rondeau et Matisse Senechal (Université de Caen Normandie).*
