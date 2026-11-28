import os
import sys

import requests

API_URL = os.getenv(
    "DARIJA_API_URL",
    "http://localhost:8080/darija-translator-1.0-SNAPSHOT/api/translator/translate",
)
USER = os.getenv("DARIJA_USER", "")
PASSWORD = os.getenv("DARIJA_PASSWORD", "")


def translate(text: str) -> str:
    response = requests.post(
        API_URL,
        json={"text": text},          # requests ajoute Content-Type: application/json
        auth=(USER, PASSWORD),        # requests fabrique le header Basic Auth
        timeout=40,                   # Gemini peut prendre plusieurs secondes
    )
    if response.status_code == 401:
        raise RuntimeError("Identifiants incorrects (401). Vérifie DARIJA_USER et DARIJA_PASSWORD.")
    response.raise_for_status()
    return response.json()["translation"]


def main() -> None:
    sys.stdout.reconfigure(encoding="utf-8")  # pour afficher l'arabe correctement

    if not USER or not PASSWORD:
        sys.exit("Définis les variables DARIJA_USER et DARIJA_PASSWORD.")

    try:
        if len(sys.argv) > 1:                     # mode 1 : python translate_client.py "Hello"
            print(translate(" ".join(sys.argv[1:])))
        else:                                     # mode 2 : boucle interactive
            print("Texte à traduire (ligne vide pour quitter) :")
            while True:
                text = input("> ").strip()
                if not text:
                    break
                print(translate(text))
    except requests.exceptions.ConnectionError:
        sys.exit("Serveur injoignable : WildFly est-il démarré ?")
    except (requests.exceptions.RequestException, RuntimeError) as e:
        sys.exit(f"Erreur : {e}")


if __name__ == "__main__":
    main()