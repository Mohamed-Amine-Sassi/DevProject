#!/usr/bin/env bash
# Démarre l'infrastructure (Docker) puis les 5 applications Spring Boot et le frontend Next.js.
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p logs
command -v npm > /dev/null || { echo "Node.js 20.9 ou plus est nécessaire pour le frontend"; exit 1; }
export NEXT_TELEMETRY_DISABLED=1
if compgen -G "logs/*.pid" > /dev/null; then echo "Déjà démarré ? Lancez d'abord ./arreter.sh"; exit 1; fi

docker compose -f infrastructure/docker-compose.yml up -d --wait
# Backend et frontend sont compilés en même temps.
(cd frontend && { [ -d node_modules ] || npm ci --no-audit --no-fund; } && npm run build) > logs/frontend-build.log 2>&1 & build=$!
mvn -q package
wait "$build" || { echo "ÉCHEC : compilation du frontend, voir logs/frontend-build.log"; exit 1; }

lancer() { # nom port
  nohup java -Xmx256m -jar "$1/target/$1.jar" > "logs/$1.log" 2>&1 &
  echo $! > "logs/$1.pid"
}
attendre() { # nom port chemin
  for _ in $(seq 90); do curl -fs "http://localhost:$2$3" > /dev/null && { echo "OK  $1 (:$2)"; return; }; sleep 1; done
  echo "ÉCHEC : $1 ne répond pas, voir logs/$1.log"; exit 1
}
lancer discovery-server; attendre discovery-server 8761 /
# Catalogue et Paiement s'enregistrent d'abord dans Eureka : Vente les connaît dès son démarrage.
lancer catalogue-service; lancer paiement-service
attendre catalogue-service 8761 /eureka/apps/catalogue-service
attendre paiement-service 8761 /eureka/apps/paiement-service
lancer vente-service
attendre vente-service 8761 /eureka/apps/vente-service
lancer api-gateway
attendre api-gateway 8090 "/api/ventes?vendeurId=1"
attendre catalogue-via-gateway 8090 /api/produits
(cd frontend && exec nohup node node_modules/next/dist/bin/next start -p 3000) > logs/frontend.log 2>&1 &
echo $! > logs/frontend.pid
attendre frontend 3000 /api/produits
echo "Prêt : http://localhost:3000"
