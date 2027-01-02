---
sidebar_position: 4
---

# Operate the connector

## Monitor the connector

| Path | Content |
|---|---|
| `/v1/health` | Whether the connector answers |
| `/health/liveness`, `/health/readiness` | The probes of Kubernetes |

None of them checks the database or the servers. The platform can show the connector as healthy while a server is unreachable, so watch the results of the operations as well.

The connector has no metrics. It writes its log to the standard output.

## Keep one replica

Run only one replica. The connector runs its `keytool` commands one after the other, but several replicas do not wait for each other: two of them could change the same keystore at the same time, and one change would be lost. For the same reason, do not change a keystore on the server while the platform works with it.

If the pod fails, Kubernetes replaces it. The entities stay in the database.

## Time limits

The connector waits up to 30 seconds for the connection to a server, up to 30 seconds for the login, and up to 30 seconds for a `keytool` command. The time limits cannot be changed.

## Change the password of a server or a keystore

The connector keeps its own copy of the SSH credentials. After you change the password on the server:

1. Change the credential in the platform.
2. Edit the entity, select the credential again, and save it. The connector tests the login.

After you change the password of a keystore, edit its location and enter the new password.

## Back up the database

The database holds the entities, with the SSH users and passwords in readable form. Back up the schema of the connector, `keystore` unless you changed `DB_SCHEMA`, and protect the backup like the passwords themselves. The platform refers to the entities: without them, it cannot reach the keystores.

The keystores are only on your servers. The backup of the database does not contain them.

## Upgrade

1. Back up the database.
2. Do not add, renew or remove certificates until the upgrade is complete: the old and the new pod run together for a short time.
3. Install the new version:
   - With the Kubernetes Operator, change `spec.image.tag` and apply the resource.
   - With Helm, use the values of your installation. Remove `image.tag` and `image.digest` from them first if you did not set them on purpose: otherwise the old image stays in use. If your Helm release has another name, use it in the command.

     ```bash
     helm upgrade keystore-entity-provider \
       oci://hub.omnitrustregistry.com/ilm-helm/keystore-entity-provider \
       --version <VERSION> --namespace ilm --values values.yaml --wait
     ```

   - As part of the platform chart, upgrade the platform.

4. Sync one location to check the connection.

The connector updates its tables when it starts. To go back to an older version, stop the connector, restore the backup, and then install the older version.

### Upgrade to 1.5.0

This applies to the Helm chart only:

- `replicaCount` now takes effect. Before, `global.replicaCount` always replaced it. In the platform chart, it still does. [Keep it at 1](#keep-one-replica).
- The chart creates no autoscaler, so the `autoscaling` limits have no effect. If you run an autoscaler of your own, keep `autoscaling.enabled: true`: the chart then does not set the number of replicas, and `replicaCount` has no effect. Otherwise, remove the `autoscaling` block and set the number with `replicaCount`.
