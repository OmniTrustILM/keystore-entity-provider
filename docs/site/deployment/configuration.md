---
sidebar_position: 3
---

# Configuration reference

The connector reads its settings from environment variables when it starts.

| Method | Where to set a variable |
|---|---|
| Helm | The chart value in the table |
| Kubernetes Operator | `spec.env` of the `Connector` resource, or `spec.secretRefs` for a value from the Secret |

<!-- ilm:parameters -->

| Variable | Default | Helm chart value | Description |
|---|---|---|---|
| `JDBC_URL` | none, required | set from `database.*` | JDBC URL of the PostgreSQL database |
| `JDBC_USERNAME` | none, required | `existingSecret`, key `username` | User of the database |
| `JDBC_PASSWORD` | none, required | `existingSecret`, key `password` | Password of the database user |
| `LOGGING_LEVEL_COM_OTILM` | `INFO` | `logging.level` | Level of the log lines of the connector: `TRACE`, `DEBUG`, `INFO`, `WARN` or `ERROR`. `DEBUG` and `TRACE` can write sensitive data to the log |
| `DB_SCHEMA` | `keystore` | `additionalEnv.variables` | Schema of the connector in the database |
| `PORT` | `8080` | `service.port` | Port the connector listens on |
| `JAVA_OPTS` | empty | `javaOpts` | Options of the Java virtual machine, such as `-Xmx512m` |

<!-- /ilm:parameters -->

## Set a variable that has no chart value

Add it to `additionalEnv.variables`:

```yaml
additionalEnv:
  variables:
    - name: DB_SCHEMA
      value: keystore_test
```

With the Kubernetes Operator, add it to `spec.env`.

## Check the host keys of the servers

By default, the connector accepts any SSH host key, so it does not notice when another machine answers in place of your server. Give it the host keys that you expect:

1. Collect the host keys of all servers, under the same names that you enter in the entities:

   ```bash
   ssh-keyscan server1.example.com server2.example.com > known_hosts
   ```

2. Compare the fingerprints with those on the servers. This command shows the fingerprints in the file. A server that it does not show has no valid entry, and the connector then accepts any key for it:

   ```bash
   ssh-keygen -lf known_hosts
   ```

3. Store the file in the cluster. The same command also updates it later:

   ```bash
   kubectl -n ilm create configmap keystore-entity-provider-known-hosts \
     --from-file=known_hosts --dry-run=client -o yaml | kubectl apply -f -
   ```

4. Mount it. With Helm:

   ```yaml
   additionalVolumes:
     - name: known-hosts
       configMap:
         name: keystore-entity-provider-known-hosts
   additionalVolumeMounts:
     - name: known-hosts
       mountPath: /opt/keystore-entity-provider/.ssh
       readOnly: true
   ```

   With the Kubernetes Operator, add this to `spec` of the `Connector` resource:

   ```yaml
   configMapRefs:
     - name: keystore-entity-provider-known-hosts
       type: volume
       mountPath: /opt/keystore-entity-provider/.ssh
   ```

The connector then refuses a server in the file that presents another key. It still accepts servers that are not in the file, so add each new server. When a server gets a new host key, update the file first, and check it as in step 2 before you store it. You do not have to restart the connector. With Helm, a change takes effect when Kubernetes has updated the mounted file, usually within two minutes. The operator replaces the pod.

## Credentials in the chart values

Without `existingSecret`, the chart creates the Secret `keystore-entity-provider-secret` from `database.username` and `database.password`. Helm then keeps these values in its release history, so prefer your own Secret. Your Secret must have another name than this one. When you change the user name or the password in the values and upgrade, the pod restarts.
