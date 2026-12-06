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
# FONCTION : Construction du fichier executable AnalyseDesTris.jar (application graphique,
#            bibliotheques incluses), compatible Java 8 et versions suivantes
#
# PARAMETRES : Ce programme ne prend aucun parametre
#              Il doit etre lance depuis le dossier src
#

V_Vc_Dossier_Lib="$(cd ../lib && pwd)"
V_Vc_Dossier_Travail="../build/jar"
V_Vc_Fichier_Jar="../AnalyseDesTris.jar"
V_Vc_Liste_Sources="../build/sources_jar.txt"
V_Vc_Manifeste="../build/manifeste.txt"
V_Vc_Json_Simple_Path="${V_Vc_Dossier_Lib}/json-simple-1.1.1.jar"
V_Vc_Junit_Path="${V_Vc_Dossier_Lib}/junit-4.9.jar"

case "$(uname -s)" in
  MINGW*|CYGWIN*|MSYS*) V_Vc_Separateur=";" ;;
  *) V_Vc_Separateur=":" ;;
esac

#
# Verifie la presence d'une commande du JDK
#   1: le nom de la commande
#
verifier_commande() {
  local P_E_Vc_Commande="${1}"

  if [ -z "$(command -v "${P_E_Vc_Commande}")" ]; then
    echo "Erreur : ${P_E_Vc_Commande} est introuvable. Installez un JDK (version 8 ou plus)." >&2
    exit 1
  fi
}

verifier_commande "javac"
verifier_commande "jar"

rm -rf "${V_Vc_Dossier_Travail}"
mkdir -p "${V_Vc_Dossier_Travail}"

# 1. Compilation de toutes les sources (tests compris, pour l'ecran "Verifier")
find ComparaisonTri Execution -name '*.java' > "${V_Vc_Liste_Sources}"
V_Vc_Classpath="${V_Vc_Json_Simple_Path}${V_Vc_Separateur}${V_Vc_Junit_Path}"
if javac --release 8 -version > /dev/null 2>&1; then
  # JDK 9 ou plus : bytecode et bibliotheque standard de Java 8
  javac --release 8 -encoding UTF-8 -nowarn -cp "${V_Vc_Classpath}" -d "${V_Vc_Dossier_Travail}" \
    @"${V_Vc_Liste_Sources}"
else
  javac -encoding UTF-8 -nowarn -cp "${V_Vc_Classpath}" -d "${V_Vc_Dossier_Travail}" @"${V_Vc_Liste_Sources}"
fi
V_N_Code_Retour=$?
rm -f "${V_Vc_Liste_Sources}"
if [ "${V_N_Code_Retour}" -ne "0" ]; then
  echo "Erreur de compilation." >&2
  exit 1
fi

# 2. Bibliotheques incluses dans le fichier (json-simple, JUnit et Hamcrest)
cd "${V_Vc_Dossier_Travail}" || exit 1
jar xf "${V_Vc_Json_Simple_Path}"
jar xf "${V_Vc_Junit_Path}"
rm -f META-INF/MANIFEST.MF
cd - > /dev/null || exit 1

# 3. Manifeste et archive
{
  echo "Main-Class: Execution.Application"
  echo "Implementation-Title: Analyse des algorithmes de tri"
  echo "Implementation-Version: $(date +%Y.%m.%d)"
  echo "Implementation-Vendor: Universite de Caen Normandie"
} > "${V_Vc_Manifeste}"
rm -f "${V_Vc_Fichier_Jar}"
jar cfm "${V_Vc_Fichier_Jar}" "${V_Vc_Manifeste}" -C "${V_Vc_Dossier_Travail}" .
V_N_Code_Retour=$?
rm -f "${V_Vc_Manifeste}"
rm -rf "${V_Vc_Dossier_Travail}"
if [ "${V_N_Code_Retour}" -ne "0" ]; then
  echo "Erreur lors de la creation de ${V_Vc_Fichier_Jar}." >&2
  exit 1
fi

echo "Application construite : ${V_Vc_Fichier_Jar} (double-cliquez dessus, ou utilisez les lanceurs)."
exit 0
