# Configuration Firebase

1. Créez un projet Firebase et ajoutez une application Android dont l'identifiant est `com.example.greentime`.
2. Téléchargez `google-services.json` et placez-le dans `app/google-services.json` (ce fichier n'est pas inclus dans le dépôt).
3. Dans Firebase Authentication, activez le fournisseur **Adresse e-mail/Mot de passe**.
4. Créez une base Cloud Firestore et publiez les règles du fichier `firestore.rules`.

L'application enregistre uniquement le nom d'utilisateur et les impacts quotidiens agrégés (CO₂e, eau, énergie et jours-arbre), jamais les applications utilisées ni leurs données d'usage. Les classements sont triés du plus faible au plus élevé impact CO₂e. Les scores du jour sont identifiés par la date UTC; chaque score est actualisé quand l'utilisateur ouvre l'onglet Social.

Sans `google-services.json`, l'application compile mais les fonctions de compte affichent un message de configuration Firebase.
