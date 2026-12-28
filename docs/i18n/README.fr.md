# FrostGauge — Console de télémétrie manifold double & table PT CVC/R

**FrostGauge** (`com.northfield.frostgauge`) est une console de télémétrie terrain de niveau professionnel pour les frigoristes et techniciens CVC, développée nativement en Kotlin et Jetpack Compose.

## Capacités principales
- **Moteur PT NIST/ASHRAE 100 % hors ligne (32 fluides) :** Prend en charge les mélanges A2L (`R-454B`, `R-32`, `R-454A`, `R-454C`, `R-455A`, `R-1234yf`, `R-1234ze(E)`), HFC (`R-410A`, `R-404A`, `R-407C`, `R-134a`, `R-448A`, `R-449A`), substituts HCFC (`R-22`, `R-417A`, `R-438A`) et fluides naturels (`R-290`, `R-600a`, `R-744`, `R-717`) avec compensation d'altitude.
- **Séparation du glissement bulle/rosée des zéotropes :** Calcule automatiquement la surchauffe à partir du point de rosée vapeur et le sous-refroidissement à partir du point de bulle liquide.
- **Tableau de bord manifold double synchronisé :** Manomètres compound interactifs sous Compose `Canvas` (aspiration et liquide) avec arc de verdict de charge en direct (`OPTIMAL`, `UNDERCHARGED`, `OVERCHARGED`, `RESTRICTION`, `LOW_LOAD`).
- **Atouts natifs Android :** Widget Glance sur l'écran d'accueil pour le réglage rapide PT épinglé et notification persistante HUD d'intervention en toiture.
- **Fiches d'intervention & exports :** Base locale Room avec partage en texte brut, export CSV sécurisé contre l'injection de formules, sauvegarde/restauration JSON bornée et rapports d'inspection PDF personnalisés (Pro).
- **Fonctions Cloud & IA Pro (optionnelles) :** Lecteur photo de plaques signalétiques et codes défaut via Gemini 2.5 Flash, plus sauvegarde multi-tenant Firebase Auth et Cloud Firestore.

## Confidentialité et autorisations
Le manifold principal, la table PT et l'historique des fiches fonctionnent **100 % hors ligne**, sans publicité et sans connexion obligatoire. La synchronisation cloud et l'analyse IA des plaques ne s'exécutent que lorsque l'utilisateur les déclenche explicitement. Voir [PRIVACY_POLICY.fr.md](PRIVACY_POLICY.fr.md).

## Développeur
Northfield Software LTD · 89 Queens Head Road, Birmingham, UK · `maanindersinghsidhu@gmail.com`
