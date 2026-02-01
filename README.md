# Gestion Pharmacie - JavaFX Application

## Description
Application de gestion d'une pharmacie développée en Java avec le framework JavaFX. Ce projet implémente une application complète de gestion incluant la base de données, les opérations CRUD, et les interfaces graphiques modernes.

## Structure du Projet

```
GestionPharmacie/
├── src/
│   ├── MainApp.java                          # Point d'entrée JavaFX
│   ├── module-info.java                      # Configuration du module Java
│   └── Pharmacie/
│       ├── model/                            # Classes entités
│       │   ├── Medicament.java
│       │   ├── MedicamentChimique.java
│       │   ├── MedicamentHomeopathique.java
│       │   ├── AppareilMedical.java
│       │   ├── ClientFidele.java
│       │   └── Vendable.java
│       ├── database/
│       │   ├── DBConnection.java
│       │   └── config.properties
│       ├── repository/                       # Couche d'accès aux données
│       │   ├── MedicamentRepository.java
│       │   ├── ClientFideleRepository.java
│       │   └── AppareilMedicalRepository.java
│       ├── service/                          # Couche métier avec Streams
│       │   ├── PharmacieService.java
│       │   └── StreamSearchService.java
│       ├── controller/                       # Contrôleurs JavaFX
│       │   ├── MainController.java
│       │   ├── MedicamentController.java
│       │   ├── ClientController.java
│       │   └── AchatController.java
│       ├── view/                             # FXML et styles
│       │   ├── Accueil.fxml
│       │   ├── MedicamentView.fxml
│       │   ├── ClientView.fxml
│       │   ├── AchatView.fxml
│       │   └── styles.css
│       └── util/                             # Exceptions et utilitaires
│           ├── Errorcredit.java
│           └── ValidationException.java
├── database/
│   ├── schema.sql                            # Schéma de base de données
│   └── data.sql                              # Données de test
├── config.properties                         # Configuration DB
├── lib/                                      # Bibliothèques externes
├── TODO.md                                   # Plan de développement
└── README.md                                 # Ce fichier
```

## Fonctionnalités Implémentées

### Partie Base de Données (14 points)
- [x] Schéma SQL complet avec tables normalisées
- [x] Connexion JDBC avec singleton
- [x] Opérations CRUD pour médicaments et clients
- [x] Recherche avec Streams Java 8
- [x] Achat avec facilités de paiement
- [x] Gestion des médicaments expirant bientôt avec 30% de remise

### Partie Interface Graphique (6 points)
- [x] Écran d'accueil ergonomique
- [x] Interface de gestion des médicaments (CRUD + Recherche)
- [x] Interface de gestion des clients
- [x] Interface de vente/achat
- [x] Affichage des médicaments expirant bientôt
- [x] Fenêtres d'alerte pour erreurs de saisie

## Prérequis

### Logiciels Requis
- **Java JDK 21** ou supérieur
- **MySQL/MariaDB** pour la base de données
- **JavaFX 21** (inclus ou séparé selon l'IDE)
- **Maven** ou **Gradle** (optionnel)

### Installation de JavaFX
Pour Eclipse ou VS Code avec JavaFX:
1. Télécharger JavaFX SDK depuis [openjfx.io](https://openjfx.io/)
2. Ajouter les modules JavaFX au classpath/modulepath

## Configuration

### 1. Base de Données MySQL

```sql
-- Créer la base de données
CREATE DATABASE gestion_pharmacie;

-- Exécuter le script de schéma
SOURCE database/schema.sql;
```

### 2. Configuration JDBC

Éditer `config.properties`:
```properties
db.url=jdbc:mysql://localhost:3306/gestion_pharmacie
db.username=votre_utilisateur
db.password=votre_mot_de_passe
```

## Compilation et Exécution

### Avec Eclipse
1. Importer le projet
2. Ajouter JavaFX au module path:
   - Properties → Java Build Path → Modulepath
   - Add Library → JavaFX SDK
3. Lancer `MainApp.java`

### Avec Ligne de Commande

```bash
# Compiler
javac --module-path /path/to/javafx-sdk-21/lib \
      --add-modules javafx.controls,javafx.fxml \
      -d bin src/**/*.java

# Exécuter
java --module-path /path/to/javafx-sdk-21/lib \
     --add-modules javafx.controls,javafx.fxml \
     -cp bin MainApp
```

## Utilisation de l'Application

### Écran d'Accueil
- Accès rapide aux différentes fonctionnalités
- Boutons pour naviguer vers les sections principales

### Gestion des Médicaments
- **Ajouter**: Remplir le formulaire et choisir le type (Chimique/Homeopathique)
- **Rechercher**: Par nom, premières lettres, ou catégorie (avec Streams)
- **Supprimer**: Sélectionner et supprimer
- **Médicaments expirant**: Affichage automatique avec 30% de remise

### Gestion des Clients
- **Ajouter**: CIN, nom, prénom, crédit initial
- **Rechercher**: Par nom avec filtrage Streams
- **Modifier crédit**: Via le menu contextuel

### Vente/Achat
- Vérifier le client par CIN
- Vérifier le médicament par numéro de série
- Choisir le mode de paiement (Espèces, Carte, Crédit)
- Option de paiement échelonné (1-3 tranches)

## Points Clés du Code

### Utilisation des Streams (Requirement)
```java
// Recherche par nom avec Streams
public List<Medicament> searchByNom(String nom) throws SQLException {
    return getAllMedicamentsStream()
            .filter(m -> m.getNom().toLowerCase().contains(nom.toLowerCase()))
            .collect(Collectors.toList());
}
```

### Gestion des Exceptions
```java
try {
    service.acheterMedicamentCredit(cin, medicament);
} catch (Errorcredit e) {
    MainApp.showErrorAlert("Crédit Insuffisant", e.getMessage());
}
```

## Auteurs
-Développé dans le cadre du Mini-Projet Java 2ème Année GI

## Licence
Ce projet est à usage éducatif.

