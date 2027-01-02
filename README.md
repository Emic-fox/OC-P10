# Your Car Your Way : preuve de concept du tchat

Cette PoC valide un point de la nouvelle architecture : un client et un conseiller échangent en temps réel, et leurs messages sont enregistrés. Le reste de l'application (réservation, paiement, inscription) n'en fait pas partie.

**Technologies** : Java 25, Spring Boot 4.2, Angular 22, PostgreSQL 18, Caddy, Docker.

## Démarrage rapide

Seuls [Git](https://git-scm.com/downloads) et [Docker Desktop](https://www.docker.com/products/docker-desktop) sont nécessaires.

1. Récupérer le projet :

   ```powershell
   git clone https://github.com/Emic-fox/OC-P10.git
   cd OC-P10
   ```

2. Créer le fichier de configuration local :

   ```powershell
   Copy-Item .env.example .env
   ```

   Sous Mac ou Linux : `cp .env.example .env`.

   Dans `.env`, choisir `DB_PASSWORD` et `DEMO_PASSWORD` (sans `$` ni `#`), puis retirer le `#` devant `SPRING_PROFILES_ACTIVE=demo` pour créer les comptes de démonstration. Ce fichier contient des secrets et ne doit jamais être versionné.

3. Lancer l'application (plusieurs minutes la première fois) :

   ```powershell
   docker compose up -d --build --wait
   ```

4. Ouvrir <https://localhost>. Le navigateur affiche un avertissement, car le certificat est créé localement : choisir « Paramètres avancés », puis « Continuer ».

   > **Attention** : utiliser `localhost`, et non l'adresse `127.0.0.1` affichée par Docker Desktop. Le certificat est créé pour `localhost` seulement : avec `127.0.0.1`, le navigateur affiche `ERR_SSL_PROTOCOL_ERROR`, sans possibilité de continuer.

## Comptes de démonstration

Le mot de passe est la valeur de `DEMO_PASSWORD` dans `.env`.

| E-mail | Rôle |
|---|---|
| `claire@example.com` | Client |
| `paul@example.com` | Client |
| `sofia@example.com` | Conseillère |
| `martin@example.com` | Conseiller |

## Essayer le tchat

1. Se connecter avec Claire et envoyer un message.
2. Dans une fenêtre **privée**, se connecter avec Sofia et prendre la conversation en charge.
3. Échanger : les messages arrivent sans recharger la page.
4. Avec Sofia, cliquer sur « Proposer de terminer la conversation ». Avec Claire, confirmer ou refuser.

La PoC n'a pas de tests automatisés : ce scénario sert de vérification.

## Développer

Il faut en plus le JDK 25 et Node.js 26. Ouvrir trois terminaux à la racine :

```powershell
# 1. Base de données
docker compose up -d db

# 2. Back-end, sur le port 8080
cd back
.\mvnw spring-boot:run

# 3. Front-end, sur le port 4200
cd front
npm ci
npm start
```

Ouvrir <http://localhost:4200>. Le front-end se recharge à chaque modification. Sous Mac ou Linux, utiliser `./mvnw`.

## Structure du projet

```text
back/src/main/java/com/ycyw/
  users/    comptes et rôles
  auth/     connexion et droits d'accès
  chat/     conversations, messages, disponibilité des conseillers et WebSocket
back/src/main/resources/schema.sql    structure de la base
front/src/app/features/
  auth/     connexion
  chat/     écrans du client et du conseiller
front/src/app/shared/components/     bouton, champ de saisie et message d'erreur
back/Dockerfile     image du back-end
front/Dockerfile    image du front-end
front/Caddyfile     serveur web : fichiers Angular, transmission de /api et /ws au back-end
compose.yaml        lancement des trois conteneurs
```

## Les conteneurs

| Service | Rôle | Accès |
|---|---|---|
| `front` | Caddy : sert Angular et transmet l'API et le tchat au back-end | <https://localhost> |
| `back` | Spring Boot : règles métier, API REST et WebSocket | seulement par `front` |
| `db` | PostgreSQL | `localhost:5432` |

## Commandes utiles

| Besoin | Commande |
|---|---|
| Voir les journaux | `docker compose logs -f back` |
| Arrêter en gardant les données | `docker compose down` |
| Repartir d'une base vide | `docker compose down -v` |

## Problèmes fréquents

- **Le port 5432 est déjà utilisé** : changer `DB_PORT` dans `.env`.
- **Le port 80 ou 443 est déjà utilisé** : arrêter l'autre serveur web.
- **Le mot de passe est refusé après une modification de `.env`** : la base garde les anciennes valeurs. `docker compose down -v` la recrée, vide.

## Limites connues

- Les sessions et les connexions sont en mémoire : la PoC fonctionne avec un seul conteneur `back`, et un redémarrage déconnecte les utilisateurs.
- Un conseiller est disponible si sa page de tchat est ouverte. Avec plusieurs conteneurs `back`, il faudrait l'enregistrer en base : c'est le rôle de `lastActivityAt` dans la proposition d'architecture.
- Après une coupure, le tchat ne se reconnecte pas seul : il faut recharger la page.
- Si le client ne répond pas à la proposition de terminer, la conversation reste ouverte.
- Le certificat HTTPS est local. En production, il est fourni par l'hébergement.
