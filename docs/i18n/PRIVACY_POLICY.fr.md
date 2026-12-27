# Politique de confidentialité — FrostGauge

**Date d'entrée en vigueur :** 27 décembre 2026  
**Développeur :** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Contact :** `maanindersinghsidhu@gmail.com`  
**Politique hébergée :** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#frostgauge

## 1. Architecture hors ligne prioritaire
FrostGauge effectue tous les calculs pression-température (PT) des fluides frigorigènes, de surchauffe, de sous-refroidissement et de diagnostic de charge localement sur votre appareil. Vous n'avez pas besoin de créer de compte ni d'être connecté à Internet pour utiliser la console manifold double, la table PT, le widget Glance ou le carnet local de fiches d'intervention.

## 2. Données stockées localement
Les relevés d'intervention, repères d'équipements, unités préférées (`°F / PSIG` ou `°C / bar`), l'altitude du site et les fluides favoris sont stockés localement sur votre appareil via Android Room et DataStore Preferences.

## 3. Synchronisation cloud et connexion Google optionnelles (Pro)
Si vous choisissez de vous connecter avec Google dans Paramètres pour activer la sauvegarde cloud multi-appareils, FrostGauge s'authentifie via Google Credential Manager et Firebase Identity Platform (`tenantId: frostgauge-63lfy`) et stocke uniquement vos fiches d'intervention synchronisées, vos équipements et vos préférences d'application dans votre espace privé Cloud Firestore (`/users/{uid}/...`).

## 4. Lecteur IA de plaques signalétiques optionnel (Pro)
Lorsque vous appuyez explicitement sur **Choisir une photo** dans le Lecteur IA de plaques & défauts, l'image sélectionnée est transmise via Firebase AI Logic (`gemini-2.5-flash`) uniquement pour extraire le fabricant, le modèle, le sous-refroidissement cible, le code du fluide et les notes de dépannage. Les images ne sont ni vendues ni utilisées à des fins publicitaires.

## 5. Achats et publicités
FrostGauge n'affiche **aucune publicité tierce** et n'intègre **aucun SDK de suivi publicitaire**. Les abonnements Pro et licences à vie sont traités exclusivement via Google Play Billing.

## 6. Suppression des données
Vous pouvez supprimer les fiches et équipements locaux à tout moment depuis l'application ou en effaçant les données de l'application. Pour demander la suppression des enregistrements synchronisés dans le cloud, écrivez à `maanindersinghsidhu@gmail.com`.
