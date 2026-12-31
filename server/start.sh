#!/bin/sh
set -e
cd "$(dirname "$0")"
command -v java >/dev/null || { echo "Java 25가 필요합니다. https://adoptium.net"; exit 1; }
[ -f fabric-server.jar ] || curl -fL -o fabric-server.jar https://meta.fabricmc.net/v2/versions/loader/26.4/0.20.1/2.0.1/server/jar
if [ ! -f eula.txt ]; then
  printf '마인크래프트 사용권 계약(https://aka.ms/MinecraftEULA)에 동의합니까? [y/N] '
  read -r a; [ "$a" = y ] || [ "$a" = Y ] || exit 1
  echo eula=true > eula.txt
fi
exec java -Xms2G -Xmx"${MEM:-6G}" -XX:+UseZGC -jar fabric-server.jar nogui
