# Postman collection

Try the API of the connector by hand, without the platform: create an entity, read a keystore, generate a key, push a certificate and remove both again. The keystore is in a local container.

| File | Content |
|---|---|
| `keystore-entity-provider.postman_collection.json` | The requests, in four folders |
| `keystore-entity-provider.postman_environment.json` | The variables, with test values only |

## 1. Start the connector, a database and an SSH server

```sh
docker network create keystorenp
```

```sh
docker run -d --rm --name keystorenp-db --network keystorenp \
  -e POSTGRES_DB=keystore -e POSTGRES_USER=keystore -e POSTGRES_PASSWORD=local-test \
  postgres:18-alpine
```

The SSH server has the user `keystore`, `keytool`, and a keystore with one entry:

```sh
docker run -d --rm --name keystorenp-host --network keystorenp \
  eclipse-temurin:21-jdk-alpine sh -c '
    apk add --no-cache openssh-server openssh-client-default &&
    ssh-keygen -A &&
    adduser -D keystore && echo "keystore:local-test" | chpasswd &&
    ln -s "$JAVA_HOME/bin/keytool" /usr/bin/keytool &&
    su keystore -c "keytool -genkeypair -keystore /home/keystore/server.p12 -storetype PKCS12 \
      -storepass local-test -alias server -keyalg RSA -keysize 2048 -dname CN=server" &&
    exec /usr/sbin/sshd -D -e'
```

```sh
docker run -d --name keystorenp-connector --network keystorenp --restart on-failure \
  -p 127.0.0.1:8080:8080 \
  -e JDBC_URL=jdbc:postgresql://keystorenp-db:5432/keystore \
  -e JDBC_USERNAME=keystore -e JDBC_PASSWORD=local-test \
  hub.omnitrustregistry.com/ilm/keystore-entity-provider:develop-latest
```

The connector listens on `http://localhost:8080` after a few seconds. Everything is lost when the containers stop. To try your own build, use the tag of your image.

## 2. Set the variables

Import both files into Postman and select the environment. The defaults work for the containers above.

| Variable | Purpose |
|---|---|
| `connectorUrl` | Address of the connector |
| `sshHost`, `sshUser`, `sshPassword` | Address of the SSH server, as the connector sees it, and the login |
| `keystorePath`, `keystorePassword`, `keystoreType` | The keystore on this server |
| All others | Set by the requests, new for every run |

> **Warning:** The requests change the keystore. Do not use a keystore that an application needs.

## 3. Run the requests

Run the folders in order:

1. **Connector:** functions, health and attribute definitions.
2. **Manage a keystore:** creates an entity, reads the keystore, generates a key with a certificate request, and pushes a certificate.
3. **Errors:** requests that the connector refuses.
4. **Clean up:** removes the new entries and the entity.

To run everything from the command line, use [newman](https://github.com/postmanlabs/newman):

```sh
npx newman run docs/postman/keystore-entity-provider.postman_collection.json \
  -e docs/postman/keystore-entity-provider.postman_environment.json
```

## 4. Stop the containers

```sh
docker rm -f keystorenp-connector keystorenp-host keystorenp-db
```

```sh
docker network rm keystorenp
```
