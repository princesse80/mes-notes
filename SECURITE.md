# Registre des failles

## Acteurs

### Acteurs légitimes
- Étudiants : consultation des notes et moyennes.
- Enseignants : saisie et modification des notes.
- Administrateurs : gestion du système et des comptes.

### Attaquants potentiels
- Étudiant malveillant.
- Personne extérieure non autorisée.
- Enseignant ou administrateur malveillant.

## Biens à protéger

Du plus au moins sensible :

1. Mots de passe et jetons d'authentification.
2. Notes et résultats des étudiants.
3. Données personnelles des utilisateurs.
4. Comptes et droits d'accès.
5. Disponibilité de l'application.

## Points d'entrée

- Page de connexion.
- Formulaires de saisie.
- Endpoints de l'API.
- URL et paramètres.
- Dépendances installées avec npm.

## Trois scénarios d'attaque

1. Un étudiant essaie de consulter les notes d'un autre étudiant sans autorisation.
2. Un attaquant essaie de voler des identifiants en utilisant une fausse page Web.
3. Un utilisateur malveillant essaie d'injecter du JavaScript dans un commentaire pour attaquer d'autres utilisateurs.

## Risque lié à npm install

La commande npm install télécharge des dépendances externes.
Un paquet malveillant ou compromis pourrait contenir du code dangereux
et exécuter des scripts lors de son installation.
