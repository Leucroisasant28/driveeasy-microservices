# DriveEasy – Plateforme Microservices Backend de Location de Véhicules

> **Projet :** Module Développement d'applications web et multimédia (J2EE, .Net..)  
> **Institution :** SESAME – LIM3 B/C  
> **Enseignant :** Karim Ben Romdhane  
> **Auteur :** Projet Individuel  
> **Technologies :** Java 21 / 17 · Spring Boot 3.3.5 · Spring Cloud 2023.0.3 · Eureka · Spring Cloud Config · Spring Cloud Gateway · OpenFeign · Zipkin · Docker  

---

## 1. Description du Projet

**DriveEasy** est une plateforme microservices distribuée de location de véhicules de courte et moyenne durée. Elle remplace l'ancienne architecture monolithique par un ensemble de services autonomes, résilients, configurés de manière centralisée et observables de bout en bout.

Conformément au cahier des charges, **toutes les données sont stockées exclusivement en RAM** (structures en mémoire `ConcurrentHashMap` thread-safe), sans aucune utilisation de base de données persistante externe, et initialisées au démarrage avec un jeu de données réaliste.

---

## 2. Architecture Globale & Ports Utilisés

| Composant | Technologie | Port | Rôle |
| :--- | :--- | :--- | :--- |
| **Zipkin** | Docker (`openzipkin/zipkin`) | **9411** | Traçage distribué des requêtes inter-services |
| **Service Registry** | Spring Cloud Netflix Eureka | **8761** | Annuaire de découverte dynamique des services |
| **Config Server** | Spring Cloud Config Server | **8888** | Configuration centralisée (profils `native` & externalisé) |
| **vehicule-service** | Spring Boot 3 Web | **8081** | Gestion du parc, statuts (DISPONIBLE, LOUE, MAINTENANCE) |
| **client-service** | Spring Boot 3 Web | **8082** | Gestion clients, conformité permis, calcul éligibilité |
| **location-service** | Spring Boot 3 Web + OpenFeign | **8083** | Orchestration du cycle de vie, calcul prix & pénalités |
| **API Gateway** | Spring Cloud Gateway (Netty) | **8080** | Point d'entrée unique, routage `lb://`, filtre de log, CORS |

---

## 3. Prérequis

- **Java JDK :** JDK 21 (ou JDK 17 LTS)
- **Apache Maven :** 3.8+ ou 3.9+
- **Docker :** Docker Desktop ou Docker Engine
- **Node.js :** v20+ / v22+ (pour le frontend Angular)

---

## 4. Instructions de Lancement Pas à Pas

### Ordre de démarrage recommandé :
1. **Zipkin (Docker)**
2. **Service Registry (Eureka)**
3. **Config Server**
4. **Microservices métier (`vehicule-service`, `client-service`, `location-service`)**
5. **API Gateway**

### Étape 1 : Démarrer Zipkin (Docker)
```bash
docker compose up -d
# ou directement :
docker run -d -p 9411:9411 --name driveeasy-zipkin openzipkin/zipkin:latest
```
*Vérification :* Ouvrir `http://localhost:9411/zipkin/`

### Étape 2 : Compiler et Packager le Backend
À la racine de `driveeasy-backend` :
```bash
mvn clean package -DskipTests
```

### Étape 3 : Démarrer les services

#### Terminal 1 – Service Registry (Eureka)
```bash
cd service-registry
mvn spring-boot:run
# ou : java -jar target/service-registry-1.0.0.jar
```
*Vérification :* Accéder au tableau de bord Eureka sur `http://localhost:8761`

#### Terminal 2 – Config Server
```bash
cd config-server
mvn spring-boot:run
# ou : java -jar target/config-server-1.0.0.jar
```
*Vérification :* `curl http://localhost:8888/vehicule-service/default`

#### Terminal 3 – Véhicule Service
```bash
cd vehicule-service
mvn spring-boot:run
# ou : java -jar target/vehicule-service-1.0.0.jar
```

#### Terminal 4 – Client Service
```bash
cd client-service
mvn spring-boot:run
# ou : java -jar target/client-service-1.0.0.jar
```

#### Terminal 5 – Location Service
```bash
cd location-service
mvn spring-boot:run
# ou : java -jar target/location-service-1.0.0.jar
```

#### Terminal 6 – API Gateway
```bash
cd api-gateway
mvn spring-boot:run
# ou : java -jar target/api-gateway-1.0.0.jar
```

---

## 5. Jeux de Données Initiaux (Chargés en RAM)

### Véhicules de démonstration
| ID | Immatriculation | Marque / Modèle | Année | Carburant | Prix/Jour | Statut |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| 1 | 220-TN-1044 | Renault Clio 5 | 2023 | ESSENCE | 85.00 € | DISPONIBLE |
| 2 | 215-TN-5521 | Peugeot 208 GT | 2023 | ESSENCE | 95.00 € | DISPONIBLE |
| 3 | 230-TN-8890 | VW Golf 8 R-Line | 2024 | DIESEL | 130.00 € | DISPONIBLE |
| 4 | 210-TN-3312 | Tesla Model 3 | 2024 | ELECTRIQUE | 180.00 € | DISPONIBLE |
| 5 | 198-TN-7764 | Mercedes Classe A 200 | 2022 | HYBRIDE | 150.00 € | LOUE |
| 6 | 205-TN-6641 | Toyota Yaris Cross | 2023 | HYBRIDE | 90.00 € | MAINTENANCE |

### Clients de test
| ID | CIN | Nom & Prénom | Âge | Statut Permis | Catégorie | Éligibilité |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| 1 | 09876543 | Ahmed Ben Romdhane | 38 ans | Valide (2028) | **VIP** (-10%) | Éligible |
| 2 | 07654321 | Sarra Trabelsi | 31 ans | Valide (2027) | **FIDELE** (-5%) | Éligible |
| 3 | 11223344 | Youssef Gharbi | 25 ans | Valide (2029) | **STANDARD** (0%) | Éligible |
| 4 | 08445566 | Karim Mansour | 34 ans | **Expiré (2023)** | STANDARD | **Refusé (Permis expiré)** |
| 5 | 14556677 | Cyrine Bouazizi | **19 ans** | Valide (2030) | STANDARD | **Refusé (< 21 ans)** |

---

## 6. Endpoints REST Exposés via la Passerelle (`http://localhost:8080/api`)

### Véhicules (`/api/vehicules`)
- `GET /api/vehicules` : Liste filtrable (`?categorie=&carburant=&statut=&prixMax=`)
- `GET /api/vehicules/{id}` : Détails d'un véhicule
- `POST /api/vehicules` : Ajout d'un véhicule (unicité immatriculation `409`, validations `400`)
- `PUT /api/vehicules/{id}` : Modification
- `DELETE /api/vehicules/{id}` : Suppression (refusée avec `400` si statut = `LOUE`)
- `PATCH /api/vehicules/{id}/statut` : Changement de statut (`DISPONIBLE`, `LOUE`, `MAINTENANCE`)
- `GET /api/vehicules/disponibles` : Véhicules disponibles

### Clients (`/api/clients`)
- `GET /api/clients` : Recherche par nom / CIN / email (`?q=...`)
- `GET /api/clients/{id}` : Détails d'un client
- `POST /api/clients` : Création client (unicité CIN, email, permis `409`)
- `PUT /api/clients/{id}` : Modification
- `DELETE /api/clients/{id}` : Suppression
- `GET /api/clients/{id}/eligibilite` : Vérification éligibilité (âge ≥ 21 ans et permis valide)
- `PATCH /api/clients/{id}/categorie` : Mise à jour catégorie fidélité (`STANDARD`, `FIDELE`, `VIP`)

### Locations (`/api/locations`)
- `GET /api/locations` : Liste filtrable par statut, client, véhicule, période
- `GET /api/locations/{id}` : Détail enrichi (agrégation synchrone Feign Client + Véhicule)
- `POST /api/locations/simulation` : Simulation tarifaire avec application remise fidélité
- `POST /api/locations` : Création réservation après contrôle d'éligibilité et de disponibilité
- `PATCH /api/locations/{id}/depart` : Démarrage location (`EN_COURS`, véhicule passe à `LOUE`)
- `PATCH /api/locations/{id}/retour` : Clôture (`TERMINEE`, calcul pénalité 1.5×tarif/jour retard, véhicule repasse à `DISPONIBLE`, promotion fidélité)
- `PATCH /api/locations/{id}/annulation` : Annulation contrat
- `GET /api/locations/statistiques` : Indicateurs CA total, CA du mois, taux d'occupation, top véhicules

---

## 7. Exemple de Requêtes de Démonstration (cURL)

### Simulation de prix (avec remise VIP 10%) :
```bash
curl -X POST http://localhost:8080/api/locations/simulation \
  -H "Content-Type: application/json" \
  -d '{
    "clientId": 1,
    "vehiculeId": 1,
    "dateDebut": "2026-11-20",
    "dateFinPrevue": "2026-11-25"
  }'
```

### Vérification d'éligibilité :
```bash
curl http://localhost:8080/api/clients/1/eligibilite
# Réponse : {"clientId":1,"eligible":true,"age":38,"permisValide":true,"motif":"Client éligible à la location."}

curl http://localhost:8080/api/clients/4/eligibilite
# Réponse : {"clientId":4,"eligible":false,"age":34,"permisValide":false,"motif":"Le permis de conduire a expiré le 2023-05-01."}
```
