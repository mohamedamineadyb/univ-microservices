#!/usr/bin/env bash
# TD1 §14 - Exécution individuelle des conteneurs (sans Docker Compose).
# Usage : bash scripts/run-individuel.sh start | verif | clean
# Les conteneurs sont préfixés "ind-" ; leurs noms DNS (alias réseau) sont ceux attendus par les services.
NET=univ-net
EUREKA=http://discovery-service:8761/eureka/
COMMON="-e EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=$EUREKA -e EUREKA_INSTANCE_PREFERIPADDRESS=true -e EUREKA_CLIENT_REGISTRYFETCHINTERVALSECONDS=5 -e CONFIG_SERVER_URI=http://config-service:8888 -e MANAGEMENT_ENDPOINT_HEALTH_PROBES_ENABLED=true"

up() { for i in $(seq 1 60); do curl -sf "localhost:$1/actuator/health" >/dev/null && return 0; sleep 3; done; echo "timeout $1"; }

start() {
  echo "\$ docker network create $NET"; docker network create $NET
  echo; echo "== 1. Infrastructure : bases PostgreSQL (une par service métier)"
  for s in catalogue commande paiement; do
    echo "\$ docker run -d --name ind-$s-db --network $NET --network-alias $s-db -e POSTGRES_DB=${s}_db -e POSTGRES_USER=$s -e POSTGRES_PASSWORD=*** postgres:16"
    docker run -d --name ind-$s-db --network $NET --network-alias $s-db -e POSTGRES_DB=${s}_db -e POSTGRES_USER=$s -e POSTGRES_PASSWORD=${s}_pwd postgres:16 >/dev/null
  done
  for s in catalogue commande paiement; do until docker exec ind-$s-db pg_isready -U $s -d ${s}_db >/dev/null 2>&1; do sleep 2; done; done
  echo; echo "== 2. Infrastructure : Eureka puis Config Server"
  echo "\$ docker run -d --name ind-discovery-service --network $NET --network-alias discovery-service -p 8761:8761 -e SPRING_PROFILES_ACTIVE=eureka discovery-service:1.0"
  docker run -d --name ind-discovery-service --network $NET --network-alias discovery-service -p 8761:8761 -e SPRING_PROFILES_ACTIVE=eureka -e EUREKA_SERVER_ENABLESELFPRESERVATION=false discovery-service:1.0 >/dev/null; up 8761
  echo "\$ docker run -d --name ind-config-service --network $NET --network-alias config-service -p 8888:8888 -e SPRING_PROFILES_ACTIVE=config,native config-service:1.0"
  docker run -d --name ind-config-service --network $NET --network-alias config-service -p 8888:8888 -e SPRING_PROFILES_ACTIVE=config,native -e SPRING_CLOUD_CONFIG_SERVER_NATIVE_SEARCHLOCATIONS=classpath:/configurations/ config-service:1.0 >/dev/null; up 8888
  echo; echo "== 3. Services métier (port publié + variables d'environnement propres)"
  for x in catalogue:8081 commande:8082 paiement:8083; do s=${x%:*}; p=${x#*:}
    echo "\$ docker run -d --name ind-$s-service --network $NET --network-alias $s-service -p $p:$p -e SPRING_PROFILES_ACTIVE=$s -e DB_URL=jdbc:postgresql://$s-db:5432/${s}_db -e DB_USER=$s -e DB_PASSWORD=*** -e EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=$EUREKA ... $s-service:1.0"
    docker run -d --name ind-$s-service --network $NET --network-alias $s-service -p $p:$p -e SPRING_PROFILES_ACTIVE=$s \
      -e DB_URL=jdbc:postgresql://$s-db:5432/${s}_db -e DB_USER=$s -e DB_PASSWORD=${s}_pwd $COMMON $s-service:1.0 >/dev/null; up $p
  done
  echo; echo "== 4. Gateway en dernier"
  echo "\$ docker run -d --name ind-gateway-service --network $NET --network-alias gateway-service -p 9000:9000 -e SPRING_PROFILES_ACTIVE=gateway ... gateway-service:1.0"
  docker run -d --name ind-gateway-service --network $NET --network-alias gateway-service -p 9000:9000 -e SPRING_PROFILES_ACTIVE=gateway $COMMON gateway-service:1.0 >/dev/null; up 9000
  echo; echo "Tous les conteneurs sont démarrés."
}

verif() {
  H='Content-Type: application/json'
  echo '$ docker ps --filter name=ind-'; docker ps --filter name=ind- --format "table {{.Names}}\t{{.Image}}\t{{.Status}}\t{{.Ports}}"
  echo; echo '$ docker logs --tail 3 ind-catalogue-service'; docker logs --tail 3 ind-catalogue-service 2>&1 | cut -c1-190
  for i in $(seq 1 30); do n=$(curl -s localhost:8761/eureka/apps -H 'Accept: application/json' | grep -oE '"app":"[A-Z-]+"' | wc -l); [ "$n" -ge 4 ] && break; sleep 3; done
  echo; echo "Eureka : $(curl -s localhost:8761/eureka/apps -H 'Accept: application/json' | grep -oE '"app":"[A-Z-]+"' | sed 's/"app"://' | tr '\n' ' ')"
  echo; echo '== Tests EN DIRECT (port de chaque service)'
  echo "POST :8081/api/v1/produits  -> $(curl -s -w ' [HTTP %{http_code}]' -X POST localhost:8081/api/v1/produits -H "$H" -d '{"nom":"Casque","description":"Bluetooth","prix":59.0,"quantiteStock":7}')"
  for i in $(seq 1 30); do [ "$(curl -s -o /dev/null -w '%{http_code}' -X POST localhost:8082/api/v1/commandes -H "$H" -d '{"lignes":[{"produitId":1,"quantite":1}]}')" = 201 ] && break; sleep 3; done
  echo "GET  :8082/api/v1/commandes -> $(curl -s -w ' [HTTP %{http_code}]' localhost:8082/api/v1/commandes | cut -c1-150)"
  echo "POST :8083/api/v1/paiements -> $(curl -s -w ' [HTTP %{http_code}]' -X POST localhost:8083/api/v1/paiements -H "$H" -d '{"commandeId":1,"modePaiement":"VIREMENT"}')"
  echo; echo '== Les mêmes API À TRAVERS LA GATEWAY (:9000, noms logiques lb://...)'
  for i in $(seq 1 30); do [ "$(curl -s -o /dev/null -w '%{http_code}' localhost:9000/api/v1/paiements)" = 200 ] && break; sleep 3; done
  for p in produits commandes paiements; do echo "GET :9000/api/v1/$p -> $(curl -s -w ' [HTTP %{http_code}]' localhost:9000/api/v1/$p | cut -c1-140)"; done
  echo; echo '== Pourquoi localhost ne désigne pas un autre conteneur'
  echo '$ docker exec ind-commande-service bash -c "</dev/tcp/localhost/8081"        # catalogue via localhost'
  MSYS_NO_PATHCONV=1 docker exec ind-commande-service bash -c '</dev/tcp/localhost/8081' 2>&1 | tail -1
  echo '$ docker exec ind-commande-service bash -c "</dev/tcp/catalogue-service/8081" # catalogue via son nom DNS'
  MSYS_NO_PATHCONV=1 docker exec ind-commande-service bash -c '</dev/tcp/catalogue-service/8081 && echo "connexion OK"'
}

clean() {
  docker rm -f ind-gateway-service ind-paiement-service ind-commande-service ind-catalogue-service ind-config-service ind-discovery-service ind-catalogue-db ind-commande-db ind-paiement-db >/dev/null 2>&1
  docker network rm $NET >/dev/null 2>&1; echo "conteneurs ind-* et réseau $NET supprimés"
}

"${1:-start}"
