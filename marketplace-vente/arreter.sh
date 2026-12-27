#!/usr/bin/env bash
# Arrête les applications lancées par demarrer.sh, puis les conteneurs (les données sont conservées).
cd "$(dirname "$0")"
for f in logs/*.pid; do
  [ -e "$f" ] || continue
  pid=$(cat "$f"); nom=$(basename "$f" .pid)
  if ps -o args= -p "$pid" 2>/dev/null | grep -qE "$nom.jar|next-server|next start"; then kill "$pid" && echo "Arrêté : $nom"; fi
  rm -f "$f"
done
docker compose -f infrastructure/docker-compose.yml down
