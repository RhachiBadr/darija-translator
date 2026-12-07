# Darija Translator

Service web RESTful Java qui traduit un texte vers la **Darija marocaine** (arabe dialectal marocain) grâce à un LLM, avec quatre clients : une extension Chrome, un client Python, un client PHP et une application mobile React Native.

> Mini Project : LLM-powered RESTful Web Service

**Démo vidéo :** Lien Drive https://drive.google.com/file/d/13-TCkdbi05qiPlnLeqcb8hY6l2KxBsHv/view?usp=drive_link .

---

## Sommaire

1. [Fonctionnalités](#fonctionnalités)
2. [Architecture](#architecture)
3. [Structure du dépôt](#structure-du-dépôt)
4. [Prérequis](#prérequis)
5. [Configuration](#configuration)
6. [Installation du serveur](#installation-du-serveur)
7. [API REST](#api-rest)
8. [Les clients](#les-clients)
9. [Fournisseurs de LLM : Gemini et Ollama](#fournisseurs-de-llm--gemini-et-ollama)
10. [Sécurité](#sécurité)
11. [Tests effectués](#tests-effectués)
12. [Comparatif Gemini et Atlas-Chat-2B](#comparatif-gemini-et-atlas-chat-2b)
13. [Limites et pistes d'amélioration](#limites-et-pistes-damélioration)

---

## Fonctionnalités

- Endpoint REST `POST /api/translator/translate` (Jakarta RESTful Web Services), classe `TranslatorResource`, méthode `translate()`.
- Authentification **HTTP Basic** déclarée dans `web.xml` et gérée par WildFly (rôle `translator`).
- **Deux fournisseurs de LLM interchangeables** (motif *Strategy*) :
  - **Google Gemini** (cloud), fournisseur par défaut ;
  - **Ollama** avec le modèle **Atlas-Chat-2B**, spécialisé en Darija (exécution 100 % locale).
- Clients : extension Chrome (Manifest V3, panneau latéral, menu clic droit), Python, PHP, React Native (Expo).
- Diagrammes UML : classes, déploiement, séquence.

## Architecture

```
Extension Chrome ─┐
Client PHP        │
Client Python     ├── HTTP + Basic Auth ──► WildFly : TranslatorResource ──► TranslationProvider
Application mobile┘                                                          ├─ GeminiClient ──► API Gemini (HTTPS)
                                                                             └─ OllamaClient ──► Ollama (localhost:11434)
```

Le serveur est la seule partie qui connaît les LLM : les clients envoient un texte et affichent la traduction. La clé API Gemini reste donc côté serveur. Ollama traite les requêtes localement si l'URL configurée pointe vers une instance locale; le téléchargement initial du modèle nécessite une connexion Internet.

### Diagrammes UML

Images des diagrammes dans [`docs/uml/`](docs/uml/).

**Diagramme de classes**

![Diagramme de classes](docs/uml/class-diagram.png)

**Diagramme de déploiement**

![Diagramme de déploiement](docs/uml/deployment-diagram.png)

**Diagramme de séquence (extension Chrome)**

![Diagramme de séquence](docs/uml/sequence-extension.png)

## Structure du dépôt

```
darija-translator/
├── server/            Service REST (Maven, WAR pour WildFly)
├── extension/         Extension Chrome (Manifest V3)
├── client-python/     Client en ligne de commande
├── client-php/        Client web PHP
├── client-mobile/     Application React Native (Expo)
├── docs/uml/          Images des diagrammes UML (.png)
└── README.md
```

Classes principales du serveur (`server/src/main/java/ma/rhia/translator/darijatranslator/`) :

| Classe | Rôle |
|---|---|
| `RestApplication` | Active JAX-RS sous le préfixe `/api` |
| `TranslatorResource` | Ressource REST : valide la requête et délègue la traduction |
| `TranslationProvider` | Interface commune (contrat `translate(text)`) et consigne système partagée |
| `GeminiClient` | Fournisseur Gemini (API HTTPS) |
| `OllamaClient` | Fournisseur Ollama (API locale) |
| `ProviderFactory` | Choisit le fournisseur selon `TRANSLATOR_PROVIDER` |
| `TranslationRequest` / `TranslationResponse` | Objets échangés en JSON |

## Prérequis

| Composant | Version / outil |
|---|---|
| JDK | 17 ou plus |
| Serveur d'application | WildFly 42 (Jakarta EE 11) |
| Maven | inclus via `mvnw` |
| Clé API Gemini | Google AI Studio (gratuit, quotas limités) |
| Ollama (optionnel) | ollama.com |
| Chrome | version 116 ou plus (API `sidePanel`) |
| Python | 3.9 ou plus, paquet `requests` |
| PHP | 8.x avec l'extension `curl` activée |
| Node.js (LTS) + Expo Go | pour l'application mobile |

## Configuration

**Aucun secret n'est stocké dans le dépôt.** Tout passe par des variables d'environnement ou des options JVM (`-D...`).

### Serveur

| Variable | Rôle | Défaut |
|---|---|---|
| `GEMINI_API_KEY` | Clé API Gemini | (obligatoire pour Gemini) |
| `GEMINI_MODEL` | Modèle Gemini utilisé | `gemini-3.5-flash-lite` |
| `TRANSLATOR_PROVIDER` | `gemini` ou `ollama` | `gemini` |
| `OLLAMA_MODEL` | Nom exact du modèle Ollama | (obligatoire pour Ollama) |
| `OLLAMA_URL` | Adresse d'Ollama | `http://localhost:11434` |

Le serveur lit d'abord les variables d'environnement, puis les propriétés Java (`-DNOM=valeur`), par exemple dans les *VM options* d'IntelliJ. Une variable d'environnement définie prend donc priorité sur la propriété `-D` correspondante. Ces valeurs sont lues au démarrage de l'application : redémarre ou redéploie le WAR après les avoir modifiées.

### Clients Python et PHP

| Variable | Rôle |
|---|---|
| `DARIJA_USER` / `DARIJA_PASSWORD` | Identifiants Basic Auth |
| `DARIJA_API_URL` | URL de l'API (valeur par défaut : locale) |

L'extension Chrome et l'application mobile demandent aussi l'URL et les identifiants dans leurs réglages.

## Installation du serveur

### 1. Créer l'utilisateur de l'API dans WildFly

```bat
cd %WILDFLY_HOME%\bin
add-user.bat -a -u <utilisateur> -g translator
```

Il s'agit d'un utilisateur d'**application** (option `-a`) appartenant au rôle `translator`. L'outil demande le mot de passe interactivement. Évite de le passer avec `-p` dans la commande, car il pourrait rester dans l'historique du terminal. Redémarre WildFly après la création.

### 2. Compiler

```powershell
cd server
.\mvnw.cmd clean package
```

Sous Linux/macOS, utilise `./mvnw clean package`.

Le fichier `server/target/darija-translator-1.0-SNAPSHOT.war` est produit.

### 3. Déployer et démarrer

Copie le WAR dans `standalone/deployments/` de WildFly (ou déploie depuis IntelliJ), avec les variables de configuration définies, puis démarre WildFly.

URL de l'API :

```
http://localhost:8080/darija-translator-1.0-SNAPSHOT/api/translator/translate
```

## API REST

### `POST /api/translator/translate`

En-têtes :

```
Content-Type: application/json
Authorization: Basic base64(utilisateur:mot_de_passe)
```

Corps :

```json
{ "text": "Hello, how are you?" }
```

Réponse `200 OK` :

```json
{
  "original": "Hello, how are you?",
  "translation": "...",
  "provider": "GeminiClient"
}
```

| Code | Signification |
|---|---|
| `200` | Traduction réussie |
| `400` | Champ `text` manquant ou vide |
| `401` | Authentification absente ou incorrecte |
| `502` | Le fournisseur de LLM n'a pas pu répondre |

Exemple avec cURL :

```bash
curl -u utilisateur:mot_de_passe -X POST \
  "http://localhost:8080/darija-translator-1.0-SNAPSHOT/api/translator/translate" \
  -H "Content-Type: application/json" \
  -d '{"text":"Hello, how are you?"}'
```

## Les clients

### Extension Chrome (`extension/`)

1. Démarre WildFly et vérifie que l'API est accessible.
2. Ouvre `chrome://extensions` et active le **mode développeur**.
3. **Charger l'extension non empaquetée** : sélectionne le dossier `extension/`.
4. Ouvre le panneau latéral (clic sur l'icône), déplie **Réglages du serveur** et renseigne l'URL, l'utilisateur et le mot de passe. Par défaut, l'extension vise `localhost:8080`.
5. Sur une page web, sélectionne du texte puis **clic droit > Traduire en Darija** : le panneau s'ouvre, le texte est collé automatiquement et la traduction s'affiche. Le bouton **Utiliser la sélection** fait la même chose depuis le panneau.

Les identifiants sont stockés localement dans `chrome.storage.local` (en clair, voir [Sécurité](#sécurité)).

### Client Python (`client-python/`)

```powershell
py -m pip install requests
$env:DARIJA_USER = "ton-utilisateur"
$env:DARIJA_PASSWORD = "ton-mot-de-passe"
chcp 65001
py .\client-python\translate_client.py "Hello, how are you?"
```

Exécute ces commandes depuis la racine du dépôt. Sans texte après le nom du script, le client ouvre une boucle interactive. `chcp 65001` aide à afficher l'arabe dans la console Windows.

### Client PHP (`client-php/`)

```powershell
$env:DARIJA_USER = "ton-utilisateur"
$env:DARIJA_PASSWORD = "ton-mot-de-passe"
php -S 127.0.0.1:8000 -t client-php
```

Lance la commande depuis la racine du dépôt, puis ouvre `http://127.0.0.1:8000`. Le serveur PHP appelle l'API : les identifiants sont utilisés côté serveur PHP et ne sont pas inclus dans la page HTML.

### Application mobile (`client-mobile/`, React Native + Expo)

```bash
cd client-mobile
npm install
npx expo start
```

Scanne le QR code avec **Expo Go** (le téléphone et le PC doivent être sur le même Wi-Fi). Un téléphone ne peut pas utiliser `localhost` pour joindre le PC : dans les réglages de l'application, saisis l'URL avec **l'adresse IP locale du PC**, par exemple `http://192.168.1.23:8080/darija-translator-1.0-SNAPSHOT/api/translator/translate`.

Côté PC, pour que le téléphone atteigne WildFly :

- démarrer WildFly avec `-Djboss.bind.address=0.0.0.0` dans les options JVM (par exemple les *VM options* IntelliJ) ;
- autoriser le port 8080 dans le pare-feu Windows (profil réseau privé) ;
- noter que cette option expose WildFly sur les interfaces réseau disponibles : ne l'active que sur un réseau de confiance et limite l'accès avec le pare-feu.

## Fournisseurs de LLM : Gemini et Ollama

### Gemini (par défaut)

Définir `GEMINI_API_KEY` (et éventuellement `GEMINI_MODEL`), puis démarrer le serveur.

### Ollama avec Atlas-Chat-2B (local)

1. Installer Ollama.
2. Télécharger et démarrer le modèle :
   ```bash
   ollama run hf.co/mradermacher/Atlas-Chat-2B-GGUF:Q4_K_M
   ```
   Vérifie qu'il est disponible avec `ollama list`. Ollama doit être accessible depuis la machine qui exécute WildFly.
3. Ajouter aux options JVM de WildFly :
   ```
   -DTRANSLATOR_PROVIDER=ollama -DOLLAMA_MODEL=hf.co/mradermacher/Atlas-Chat-2B-GGUF:Q4_K_M
   ```
4. Redémarrer WildFly. Le champ `provider` de la réponse vaut alors `OllamaClient`.

Si WildFly et Ollama ne tournent pas sur la même machine, configure `OLLAMA_URL` avec l'adresse joignable depuis WildFly. Dans un conteneur, `localhost` désigne le conteneur lui-même, pas automatiquement l'hôte Windows.

Atlas-Chat est publié sous licence Gemma : consulter la page du modèle sur Hugging Face.

## Sécurité

- **Basic Auth** déclarée dans `web.xml` : toutes les URL `/api/*` exigent le rôle `translator`.
- La clé Gemini n'est jamais dans le code ni sur GitHub : elle vit côté serveur uniquement.
- Les erreurs renvoyées au client sont génériques (pas de détail interne du fournisseur).
- **Limites connues :** Basic Auth transmet les identifiants simplement encodés en base64. En production, il faut impérativement **HTTPS**. Les identifiants sont aussi stockés en clair dans l'extension Chrome et à ressaisir dans l'application mobile : acceptable pour un projet pédagogique, pas pour un produit.

## Tests effectués

| # | Test | Résultat |
|---|---|---|
| 1 | Requête sans authentification | `401` |
| 2 | Mauvais mot de passe | `401` |
| 3 | Bons identifiants | `200` et traduction |
| 4 | Corps `{"text":""}` | `400` |
| 5 | Fournisseur Gemini | `provider: GeminiClient` |
| 6 | Fournisseur Ollama | `provider: OllamaClient` |
| 7 | Extension Chrome (clic droit et bouton) | OK |
| 8 | Client Python | OK |
| 9 | Client PHP | OK |
| 10 | Application mobile (Expo Go) | OK |

## Comparatif Gemini et Atlas-Chat-2B

Les temps de réponse dépendent du réseau, du matériel, du chargement à froid du modèle et de la longueur du texte. Les valeurs ci-dessous ne sont pas des garanties. Pour une comparaison reproductible, indique le matériel utilisé et mesure plusieurs requêtes avec les mêmes textes.

| Critère | Gemini (cloud) | Atlas-Chat-2B (Ollama, local) |
|---|---|---|
| Qualité de la Darija | À COMPLÉTER | À COMPLÉTER |
| Temps de réponse | Environ 6 s mesurés sur une phrase courte (à documenter avec l'environnement de test) | Environ 2 s à chaud sur une phrase courte (à documenter avec le matériel) |
| Connexion Internet requise pour traduire | Oui | Non (si Ollama et le modèle sont déjà installés) |
| Données envoyées à un tiers | Oui (Google) | Non, le texte reste sur la machine |
| Coût / quotas | Quotas gratuits limités | Aucun |
| Matériel | Aucun | ~2 Go de RAM pour le modèle quantifié |

## Limites et pistes d'amélioration

- **HTTPS** : Basic Auth encode les identifiants en Base64, mais ne les chiffre pas. Utilise HTTPS hors d'un environnement local de démonstration.
- **Identifiants des clients** : l'extension les conserve dans le stockage local du navigateur; l'application mobile les garde dans son état en mémoire et les demande à nouveau après redémarrage.
- **Délais d'attente** : les clients Python, PHP et mobile ont actuellement un délai de 40 secondes, tandis que l'appel Ollama du serveur peut attendre jusqu'à 120 secondes. Une génération lente peut donc être interrompue côté client avant que le serveur ne réponde.
- **Réseau local** : l'URL `localhost` ne convient qu'à un client exécuté sur la même machine que WildFly. Pour un téléphone, utilise l'adresse IP du PC et protège le port avec le pare-feu.
- **Mesure de qualité** : compléter le comparatif avec un petit jeu de phrases identiques, des critères d'évaluation et le matériel utilisé.

## Auteur

Badr Rhachi
