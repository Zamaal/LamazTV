# LamazTV — base OwnTV, étape 1

## Base
- OwnTV v5.2.2, commit initial 4205733704dcf6b06eed5f0cd88da3f26d86b5fd.
- Projet dérivé, licence et crédits d'origine conservés.
- Dépendances OwnTV Core et lecteur conservées aux versions épinglées d'origine.
- Identifiant Android indépendant : com.lamaztv.app.next. Pas de remplacement d'OwnTV ou de LamazTV RC7.

## Modifications
- Marque LamazTV, logo L + lecture, variantes d'icônes, bannières Android TV, écran de lancement et textes de marque.
- Palette sombre noir/prune, accent violet par défaut ; réglages d'apparence et thème clair conservés.
- Affiches verticales OwnTV restaurées dans Films, Séries, Accueil et Favoris.
- Navigation, catégories, menus, profil, import, EPG, chaînes, lecture, contrôles et moteur de données : code d'origine conservé.

## Compilation
Prérequis amont : JDK 25, Gradle 9.8.2 (wrapper), Android SDK 37 et accès aux dépôts Maven/Google/Gradle/OwnTV. Depuis ce dossier :
- Linux/macOS : `./gradlew :app:assembleX86_64Debug`
- Windows : `gradlew.bat :app:assembleX86_64Debug`
- ARM : `./gradlew :app:assembleStandardDebug`

La configuration de signature de production et la clé du service distant de métadonnées de l'auteur ne sont pas fournies. Un APK de développement est signé séparément ; l'accès au service distant et la restauration de sauvegardes doivent être testés avant diffusion. Le flux de mises à jour officiel OwnTV est conservé dans le code ; il faudra un dépôt de releases LamazTV pour publier ses propres mises à jour.

## Vérifications du 8 décembre 2026
- Compilation indépendante des ressources Android par aapt2 : réussite.
- Contrôle des différences Git (espaces et marqueurs de fusion) : réussite.
- Compilation d'application et tests fonctionnels : non validés. Gradle échoue sur la résolution des dépendances via la connexion directe ; le miroir de récupération n'a pas encore terminé. Aucun APK LamazTV issu de cette modification n'est validé.
