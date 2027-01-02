# syntax=docker/dockerfile:1

# Étape 1 : compilation d'Angular
FROM node:26-alpine AS build
WORKDIR /src
COPY package.json package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY . .
RUN npm run build

# Étape 2 : fichiers servis par Caddy
FROM caddy:2.11-alpine
# Utilisateur non root, propriétaire des dossiers où Caddy range ses certificats et sa configuration
RUN addgroup -S web && adduser -S -D -H -G web web \
    && chown -R web:web /data /config
COPY Caddyfile /etc/caddy/Caddyfile
COPY --from=build /src/dist/front/browser /srv
USER web
HEALTHCHECK --interval=10s --timeout=3s --start-period=10s --retries=3 \
    CMD wget -q -O /dev/null --no-check-certificate https://localhost/ || exit 1
