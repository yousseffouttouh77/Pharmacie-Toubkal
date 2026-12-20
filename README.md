# Pharmacie Toubkal

Application de bureau pour gérer les ventes, les approvisionnements et les stocks d’une pharmacie. Chaque vente conserve le prix appliqué en caisse, même si le tarif du médicament change ensuite.

**Projet de fin de module · Systèmes d’information · 2026–2027**  
Réalisé par **Youssef FOUTTOUH** · Encadré par **M. Essaid El Bachari**

[Rapport du projet](./4_Rapport/) · [Modèles MERISE](./1_Conception_MERISE/) · [Script SQL](./2_Base_de_donnees/pharmacie_db.sql) · [Code Java](./3_Application_Java%20-/src/main/java/ma/pharmacie/)

## Fonctionnalités

| Module | Opérations |
| --- | --- |
| Accès | Connexion, contrôle du statut du compte et déconnexion |
| Médicaments | Gestion des fiches et des catégories, recherche par identifiant, nom, code-barres ou catégorie |
| Clients et fournisseurs | Ajout, recherche, modification et suppression de fiches |
| Caisse | Panier, calcul du total, contrôle du stock, reçu et détail des ventes passées |
| Approvisionnements | Saisie des factures, réception des produits et mise à jour du stock |
| Tableau de bord | Indicateurs de gestion, produits sous le seuil et dernières ventes |

## Démarrage sous Windows

Prévoir un **JDK 17**, **Maven** et **XAMPP** avec MariaDB sur le port 3306. Télécharger et extraire le dépôt ou le cloner, puis ouvrir PowerShell à la racine du projet.

### 1. Initialiser la base de démonstration

1. Démarrer Apache et MySQL dans XAMPP.
2. Dans [phpMyAdmin](http://localhost/phpmyadmin/), ouvrir l’onglet **Importer** au niveau du serveur et choisir `2_Base_de_donnees/pharmacie_db.sql`.
3. Relever la valeur **mot_de_passe_local** renvoyée par la dernière requête. Le compte de démonstration est **admin**.

Le script crée `pharmacie_toubkal_soutenance` avec neuf tables et des données fictives. Si cette base existe déjà, conserver ses identifiants et ne pas relancer le script. Si le mot de passe généré ne s’affiche pas, définir un mot de passe de test dans le champ `MOT_DE_PASSE` de la ligne `admin` de la table `utilisateur` de cette base locale.

### 2. Compiler et lancer

Le dépôt contient les sources. Exécuter les commandes suivantes dans l’ordre et corriger toute erreur avant de passer à la suivante.

```powershell
Set-Location "3_Application_Java -"
mvn dependency:copy-dependencies "-DoutputDirectory=lib"
$sources = (Get-ChildItem src -Recurse -Filter *.java).FullName
javac --release 17 -encoding UTF-8 -cp "lib/*" -d out $sources
jar cfm PharmacieToubkal.jar manifest.txt -C out .
.\Lancer_Demo.bat
```

Maven télécharge FlatLaf 3.5.4 et MySQL Connector/J 8.4.0. Conserver le dossier `lib` à côté du JAR. Pour les lancements suivants, ouvrir **Lancer_Demo.bat**.

La connexion JDBC utilise par défaut le compte local XAMPP `root` sans mot de passe. Si la configuration diffère, définir les variables d’environnement `PHARMACIE_USER` et `PHARMACIE_PASSWORD` avant le lancement. Ces paramètres sont distincts des identifiants de l’application.

## Parcours de démonstration

Avant toute modification, le tableau de bord doit présenter les valeurs suivantes.

| Médicaments | Clients | Fournisseurs | Ventes | Chiffre d’affaires | Alertes |
| ---: | ---: | ---: | ---: | ---: | ---: |
| 30 | 15 | 6 | 20 | 3 038,00 DH | 5 |

1. **Recherche** — Dans Médicaments & Stock, saisir `#1` pour retrouver le paracétamol. Le stock de 3 unités est inférieur au seuil de 10.
2. **Historique** — Sélectionner la vente n° 1 et ouvrir **Voir les détails**. Deux unités à 12,50 DH et une à 20,00 DH donnent un total de 45,00 DH.
3. **Réception** — Enregistrer une livraison de 7 unités de paracétamol avec une nouvelle référence de facture. Actualiser le tableau de bord. Le stock atteint le seuil de 10 et le nombre d’alertes passe de 5 à 4.

## Conception et limites

Les modèles MCD, MLD, MCT et MOT décrivent les données et les traitements. L’application sépare les classes métier, l’accès aux données par JDBC et les interfaces Swing. Les transactions regroupent l’enregistrement des lignes et la mise à jour du stock.

Cette version pédagogique conserve les mots de passe en clair. Utiliser uniquement des données fictives et des identifiants réservés à la démonstration locale.

