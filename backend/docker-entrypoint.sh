#!/bin/sh
set -eu

if [ -n "${DATABASE_URL:-}" ]; then
  case "$DATABASE_URL" in
    postgres://*|postgresql://*)
      jdbc_url=$(printf '%s' "$DATABASE_URL" | sed 's/^postgres:/jdbc:postgresql:/; s/^postgresql:/jdbc:postgresql:/')
      export DATABASE_JDBC_URL="$jdbc_url"
      ;;
  esac
fi

exec java -jar app.jar
