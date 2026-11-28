# Darija Translator

Service REST (Jakarta RESTful Web Services) qui traduit un texte vers la Darija marocaine grâce à un LLM (Google Gemini), avec ses clients.

## Contenu

| Dossier | Description |
|---|---|
| `server/` | Service REST Java (Maven, WildFly), sécurisé par Basic Auth |
| `extension/` | Extension Chrome (Manifest V3, side panel, menu clic droit) |
| `client-python/` | Client en ligne de commande |
| `client-php/` | Client web PHP |

## Configuration (variables d'environnement)

Aucun secret n'est stocké dans le dépôt.

| Variable | Rôle |
|---|---|
| `GEMINI_API_KEY` | Clé API Gemini (serveur) |
| `GEMINI_MODEL` | Modèle Gemini utilisé (serveur) |
| `DARIJA_USER` / `DARIJA_PASSWORD` | Identifiants Basic Auth (clients Python et PHP) |

*README détaillé (installation, architecture, UML) à compléter.*
