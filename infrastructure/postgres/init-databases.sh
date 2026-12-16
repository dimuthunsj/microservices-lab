#!/bin/sh
set -eu
for database in order_db inventory_db payment_db; do
  psql --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" --set=db="$database" <<'SQL'
SELECT format('CREATE DATABASE %I', :'db') WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = :'db')\gexec
SQL
done
