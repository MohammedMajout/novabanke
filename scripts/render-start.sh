#!/bin/sh
set -eu

# Render fournit DATABASE_URL au format postgresql://user:password@host/db
if [ -n "${DATABASE_URL:-}" ]; then
  rest="${DATABASE_URL#*://}"
  userpass="${rest%%@*}"
  hostdb="${rest#*@}"
  export DB_USER="${userpass%%:*}"
  export DB_PASSWORD="${userpass#*:}"
  hostport="${hostdb%%/*}"
  db="${hostdb#*/}"
  db="${db%%\?*}"
  case "$hostport" in
    *:*) ;;
    *) hostport="${hostport}:5432" ;;
  esac
  export DB_URL="jdbc:postgresql://${hostport}/${db}?sslmode=prefer"
fi

exec java -jar target/novabank.war
