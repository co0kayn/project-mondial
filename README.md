# 🏆 Mondial 2030 - Système de Billetterie

## 📋 Description du Projet

**Mondial 2030 Ticketing** est une application de bureau JavaFX pour la gestion de la billetterie de la Coupe du Monde 2030. Cette application permet aux utilisateurs d'acheter des billets pour les matchs et aux administrateurs de gérer les matchs, les tickets et les utilisateurs.

L'application offre deux modes d'interface :
- **Mode WebView** : Affiche les pages HTML/CSS/JS existantes dans une fenêtre JavaFX
- **Mode Natif** : Interface JavaFX pure avec composants natifs

---

## 🛠️ Technologies Utilisées

| Technologie | Version | Description |
|-------------|---------|-------------|
| **Java** | 21 | Langage de programmation principal |
| **JavaFX** | 21 | Framework pour l'interface graphique desktop |
| **Maven** | 3.x | Gestion des dépendances et build |
| **Hibernate** | 6.4.1 | ORM pour la persistance des données |
| **PostgreSQL** | 15 | Base de données relationnelle |
| **Docker** | - | Conteneurisation de la base de données |

---

## 📁 Structure du Projet

```
mondial2030-backend/
├── pom.xml                          # Configuration Maven
├── docker-compose.yml               # Configuration Docker PostgreSQL
├── init-db.sql                      # Script d'initialisation de la BDD
├── src/
│   └── main/
│       ├── java/com/mondial2030/
│       │   ├── FxApplication.java           # Point d'entrée JavaFX
│       │   ├── TicketingApplication.java    # Classe principale (main)
│       │   ├── config/
│       │   │   └── HibernateUtil.java       # Configuration Hibernate
│       │   ├── controller/
│       │   │   ├── ApiController.java       # API REST pour WebView
│       │   │   ├── FxMainController.java    # Contrôleur mode WebView
│       │   │   └── NativeFxController.java  # Contrôleur mode Natif
│       │   ├── dao/
│       │   │   ├── AdminDAO.java            # Accès données Admin
│       │   │   ├── MatchDAO.java            # Accès données Match
│       │   │   ├── PurchaseDAO.java         # Accès données Achat
│       │   │   ├── StadeDAO.java            # Accès données Stade
│       │   │   ├── TicketDAO.java           # Accès données Ticket
│       │   │   └── UserDAO.java             # Accès données User
│       │   ├── model/
│       │   │   ├── Admin.java               # Entité Administrateur
│       │   │   ├── Match.java               # Entité Match
│       │   │   ├── Purchase.java            # Entité Achat
│       │   │   ├── Stade.java               # Entité Stade
│       │   │   ├── StatutMatch.java         # Enum statut match
│       │   │   ├── Ticket.java              # Entité Ticket
│       │   │   └── User.java                # Entité Utilisateur
│       │   └── service/
│       │       ├── AuthService.java         # Service d'authentification
│       │       └── TicketService.java       # Service de billetterie
│       └── resources/
│           ├── hibernate.cfg.xml            # Configuration Hibernate
│           └── static/                      # Pages Web (HTML/CSS/JS)
│               ├── index.html
│               ├── login.html
│               ├── matches.html
│               ├── tickets.html
│               ├── my-tickets.html
│               ├── admin.html
│               ├── css/
│               └── js/
```

---

## 🗃️ Modèle de Données

### Diagramme des Entités

```
┌─────────────┐       ┌─────────────┐       ┌─────────────┐
│   STADES    │       │   MATCHS    │       │   TICKETS   │
├─────────────┤       ├─────────────┤       ├─────────────┤
│ id (PK)     │◄──────│ stade_id(FK)│       │ id (PK)     │
│ nom         │       │ id (PK)     │◄──────│ match_id(FK)│
│ ville       │       │ code_match  │       │ code_ticket │
│ pays        │       │ equipe_dom  │       │ categorie   │
│ capacite    │       │ equipe_ext  │       │ prix        │
└─────────────┘       │ date_heure  │       │ disponible  │
                      │ prix_base   │       └─────────────┘
                      │ statut      │              │
                      └─────────────┘              │
                                                   │
┌─────────────┐       ┌─────────────┐              │
│   USERS     │       │  PURCHASES  │              │
├─────────────┤       ├─────────────┤              │
│ id (PK)     │◄──────│ user_id(FK) │              │
│ nom         │       │ id (PK)     │              │
│ email       │       │ ticket_id(FK)◄─────────────┘
│ password    │       │ date_achat  │
│ telephone   │       │ prix_total  │
└─────────────┘       └─────────────┘

┌─────────────┐
│   ADMINS    │
├─────────────┤
│ id (PK)     │
│ username    │
│ password    │
└─────────────┘
```

---

## 📦 Description des Classes

### 🎯 Model (Entités JPA/Hibernate)

| Classe | Description |
|--------|-------------|
| **Stade** | Représente un stade avec nom, ville, pays et capacité totale |
| **Match** | Représente un match avec équipes, date, stade, prix de base et statut |
| **Ticket** | Représente un billet avec catégorie, prix et disponibilité |
| **User** | Représente un utilisateur (client) avec ses informations personnelles |
| **Purchase** | Représente un achat de billet par un utilisateur |
| **Admin** | Représente un administrateur du système |
| **StatutMatch** | Enum pour les statuts : PROGRAMME, EN_COURS, TERMINE, ANNULE |

### 📊 DAO (Data Access Objects)

| Classe | Description |
|--------|-------------|
| **StadeDAO** | CRUD pour les stades |
| **MatchDAO** | CRUD pour les matchs |
| **TicketDAO** | CRUD pour les tickets |
| **UserDAO** | CRUD pour les utilisateurs |
| **PurchaseDAO** | CRUD pour les achats |
| **AdminDAO** | Authentification admin |

### ⚙️ Service

| Classe | Description |
|--------|-------------|
| **AuthService** | Gestion de l'authentification (login, register) |
| **TicketService** | Logique métier pour la billetterie |

### 🎮 Controller

| Classe | Description |
|--------|-------------|
| **FxMainController** | Contrôleur pour le mode WebView avec serveur HTTP intégré |
| **NativeFxController** | Contrôleur pour le mode JavaFX natif |
| **ApiController** | API REST pour les requêtes AJAX du mode WebView |

### 🔧 Config

| Classe | Description |
|--------|-------------|
| **HibernateUtil** | Singleton pour la SessionFactory Hibernate |

---

## ⚙️ Configuration Hibernate

Le fichier `hibernate.cfg.xml` configure la connexion à PostgreSQL :

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE hibernate-configuration PUBLIC
        "-//Hibernate/Hibernate Configuration DTD 3.0//EN"
        "http://www.hibernate.org/dtd/hibernate-configuration-3.0.dtd">
<hibernate-configuration>
    <session-factory>
        <!-- Connexion PostgreSQL -->
        <property name="hibernate.connection.driver_class">org.postgresql.Driver</property>
        <property name="hibernate.connection.url">jdbc:postgresql://localhost:5433/mondial2030</property>
        <property name="hibernate.connection.username">postgres</property>
        <property name="hibernate.connection.password">postgres</property>
        
        <!-- Dialecte et stratégie de nommage -->
        <property name="hibernate.dialect">org.hibernate.dialect.PostgreSQLDialect</property>
        <property name="hibernate.physical_naming_strategy">
            org.hibernate.boot.model.naming.CamelCaseToUnderscoresNamingStrategy
        </property>
        
        <!-- Validation du schéma -->
        <property name="hibernate.hbm2ddl.auto">validate</property>
        
        <!-- Entités mappées -->
        <mapping class="com.mondial2030.model.Stade"/>
        <mapping class="com.mondial2030.model.Match"/>
        <mapping class="com.mondial2030.model.Ticket"/>
        <mapping class="com.mondial2030.model.User"/>
        <mapping class="com.mondial2030.model.Purchase"/>
        <mapping class="com.mondial2030.model.Admin"/>
    </session-factory>
</hibernate-configuration>
```

---

## 🐳 Docker - Base de Données

### Configuration Docker Compose

```yaml
version: '3.8'
services:
  db:
    image: postgres:15
    container_name: mondial2030-db
    environment:
      POSTGRES_DB: mondial2030
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: postgres
    ports:
      - "5433:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data
      - ./init-db.sql:/docker-entrypoint-initdb.d/init-db.sql

volumes:
  postgres_data:
```

### Commandes Docker

```bash
# Démarrer la base de données
docker-compose up -d

# Voir les logs
docker-compose logs -f db

# Arrêter la base de données
docker-compose down

# Réinitialiser complètement la base de données
docker-compose down -v
docker-compose up -d
```

---

## 🚀 Lancement de l'Application

### Prérequis

1. **Java 21** installé
2. **Maven 3.x** installé
3. **Docker** installé et démarré

### Étapes

```bash
# 1. Démarrer la base de données PostgreSQL
docker-compose up -d

# 2. Compiler et lancer l'application
mvn clean javafx:run
```

### Choix du Mode

Au lancement, une fenêtre de dialogue permet de choisir :
- **Mode WebView** : Interface HTML/CSS/JS avec serveur HTTP intégré (port 8080)
- **Mode Natif** : Interface JavaFX pure avec composants natifs

---

## 👤 Authentification

### Utilisateur
- S'inscrire via le formulaire d'inscription
- Se connecter avec email et mot de passe

### Administrateur
- **Username** : `admin`
- **Password** : `admin`
- Accès via l'onglet "Admin" dans la fenêtre de connexion

---

## 📊 Panneau d'Administration

Le panneau admin (mode natif) permet de :

### 📈 Statistiques
- Nombre total de matchs
- Nombre de tickets vendus
- Nombre d'utilisateurs inscrits

### ⚽ Gestion des Matchs
- Voir tous les matchs
- Ajouter un nouveau match
- Modifier un match existant
- Supprimer un match

### 🎫 Gestion des Tickets
- Voir tous les tickets
- Générer des tickets pour un match
- Modifier le prix et la disponibilité

### 👥 Gestion des Utilisateurs
- Liste de tous les utilisateurs inscrits
- Voir leurs informations

---

## 📦 Dépendances Maven Principales

```xml
<!-- JavaFX -->
<dependency>
    <groupId>org.openjfx</groupId>
    <artifactId>javafx-controls</artifactId>
    <version>21</version>
</dependency>
<dependency>
    <groupId>org.openjfx</groupId>
    <artifactId>javafx-web</artifactId>
    <version>21</version>
</dependency>

<!-- Hibernate -->
<dependency>
    <groupId>org.hibernate.orm</groupId>
    <artifactId>hibernate-core</artifactId>
    <version>6.4.1.Final</version>
</dependency>

<!-- PostgreSQL -->
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <version>42.7.1</version>
</dependency>

<!-- JSON -->
<dependency>
    <groupId>com.google.code.gson</groupId>
    <artifactId>gson</artifactId>
    <version>2.10.1</version>
</dependency>
```

---

## 🏟️ Stades de la Coupe du Monde 2030

| Stade | Ville | Pays | Capacité |
|-------|-------|------|----------|
| Stade Mohammed V | Casablanca | Maroc | 67,000 |
| Complexe Moulay Abdellah | Rabat | Maroc | 52,000 |
| Grand Stade de Tanger | Tanger | Maroc | 45,000 |
| Grand Stade de Marrakech | Marrakech | Maroc | 45,000 |
| Grand Stade d'Agadir | Agadir | Maroc | 45,000 |
| Grand Stade de Fès | Fès | Maroc | 45,000 |
| Santiago Bernabéu | Madrid | Espagne | 85,000 |
| Camp Nou | Barcelone | Espagne | 105,000 |
| Metropolitano | Madrid | Espagne | 68,000 |
| La Cartuja | Séville | Espagne | 57,000 |
| San Mamés | Bilbao | Espagne | 53,000 |
| Estádio da Luz | Lisbonne | Portugal | 65,000 |
| Estádio do Dragão | Porto | Portugal | 50,000 |

---

## 📝 Licence

Ce projet est développé dans le cadre d'un projet académique.

---

## 👨‍💻 Auteur

Projet Mondial 2030 - Système de Billetterie JavaFX
