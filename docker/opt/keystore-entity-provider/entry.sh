#!/bin/sh

home="/opt/keystore-entity-provider"
source ${home}/static-functions

log "INFO" "Launching the Keystore Entity Provider"
java $JAVA_OPTS -jar ./app.jar

#exec "$@"