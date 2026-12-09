#!/bin/bash
set -euo pipefail
for svc in identidad inventario incidencias atenciones; do
  upper=${svc^^}_PASSWORD
  pw=${!upper}
  psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname postgres --set=svc="$svc" --set=pw="$pw" <<'SQL'
SELECT format('CREATE ROLE %I LOGIN PASSWORD %L', 'sgitec_' || :'svc', :'pw') \gexec
SELECT format('CREATE DATABASE %I OWNER %I', 'sgitec_' || :'svc', 'sgitec_' || :'svc') \gexec
SELECT format('REVOKE CONNECT ON DATABASE %I FROM PUBLIC', 'sgitec_' || :'svc') \gexec
SQL
  case "$svc" in identidad) n=01;; inventario) n=02;; incidencias) n=03;; atenciones) n=04;; esac
  { echo "SET ROLE sgitec_$svc;"; cat "/sql/${n}_sgitec_${svc}.sql"; } | psql -v ON_ERROR_STOP=1 --set=cargar_demo="${CARGAR_DEMO:-true}" --username "$POSTGRES_USER" --dbname "sgitec_$svc"
done
