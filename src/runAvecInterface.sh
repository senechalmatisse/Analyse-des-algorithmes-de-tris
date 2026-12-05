#!/bin/bash
#
# $Author$
#
# $RCSfile$
#
# $Date$
#
# $Revision$
#
# FONCTION : Lancement de l'interface graphique (Python / PyQt5)
#
# PARAMETRES : Ce programme ne prend aucun parametre
#              Il doit etre lance depuis le dossier src, apres compil.sh
#

V_Vc_Class_Path="../build"

if [ ! -d "${V_Vc_Class_Path}/Execution" ]; then
  echo "Le projet n'est pas compile : lancement de compil.sh"
  ./compil.sh || exit 1
fi

python3 -c "import PyQt5, matplotlib, pandas" 2> /dev/null
V_N_Code_Retour=$?
if [ "${V_N_Code_Retour}" -ne "0" ]; then
  echo "Erreur : les modules Python PyQt5, matplotlib et pandas sont necessaires." >&2
  echo "Installation : python3 -m pip install PyQt5 matplotlib pandas" >&2
  exit 1
fi

python3 -m ComparaisonTri.vue.FenetrePrincipale
exit $?
