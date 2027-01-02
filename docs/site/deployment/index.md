---
sidebar_position: 2
---

# Deployment

The connector is one container with a PostgreSQL database. Prepare the database and one Secret, then deploy with Helm or with the Kubernetes Operator.

## Before you begin

You need:

- the platform in version 2.21.0 or later
- a namespace in Kubernetes; the examples use `ilm`
- a PostgreSQL server, version 14 or later, that the cluster can reach
- network access from the cluster to port 22 of the servers with the keystores

The image and the chart are public, so you need no registry account.

## 1. Prepare the database

Create a user and a database, or use an existing one. The user must be allowed to create a schema:

```sql
CREATE USER keystore WITH PASSWORD '<DB_PASSWORD>';
CREATE DATABASE keystore OWNER keystore;
```

On its first start, the connector creates the schema `keystore` and its tables.

The database holds the SSH users and passwords of your servers in readable form. Restrict access to the database and to its backups.

## 2. Create the Secret

The Secret holds the credentials of the database:

```bash
kubectl -n ilm create secret generic keystore-entity-provider-credentials \
  --from-literal=username=keystore \
  --from-literal=password='<DB_PASSWORD>'
```

## 3. Deploy the connector

| | [Helm](helm.md) | [Kubernetes Operator](operator.md) |
|---|---|---|
| You write | A values file | A `Connector` resource |
| Registration in the platform | By hand, or automatic if you set it | By hand |
| Network access | You switch on a NetworkPolicy in the values | The operator creates a NetworkPolicy |
| Requires | Helm 3.8 or later | Kubernetes Operator 1.1.0 or later |

### As part of the platform chart

If you installed the platform with its Helm chart, you can deploy the connector with it. It then uses the database of the platform, and is registered and upgraded together with the platform. The platform chart decides the version of the connector: platform chart 2.21.0 installs version 1.4.2, and these pages describe version 1.5.0.

The connector uses the database in `global.database` of the platform values. If you set the database of ILM Core in another place, set the same values in `keystoreEntityProvider.database`.

To deploy it:

1. [Create the Secret](#2-create-the-secret) as above, with the user and the password of the platform database.
2. Add this to the values of the platform:

   ```yaml
   keystoreEntityProvider:
     enabled: true
     existingSecret: keystore-entity-provider-credentials
     networkPolicy:
       enabled: true
       ingress:
         - podSelector:
             matchLabels:
               app.kubernetes.io/name: platform-core
         - podSelector:
             matchLabels:
               app.kubernetes.io/component: test-connection
   ```

   The policy [restricts the network access](helm.md#2-restrict-network-access): it admits ILM Core and every pod in the namespace with the label `app.kubernetes.io/component: test-connection`, including the test pods of other connectors.

   **Platform chart 2.21.0 ignores `networkPolicy`**, because it installs a version of the connector before 1.5.0. With this platform chart, create a NetworkPolicy of your own before you continue. It must select the pods with the label `app.kubernetes.io/name: keystore-entity-provider` and admit only these sources on port 8080:

   - ILM Core, with the label `app.kubernetes.io/name: platform-core`
   - the job that registers the connectors, which calls the connector in this version, with the label `batch.kubernetes.io/job-name: <PLATFORM_RELEASE>-register-connectors-job`; `<PLATFORM_RELEASE>` is the name of the Helm release of the platform
   - the pod that `helm test` starts, with the label `app.kubernetes.io/name: keystore-entity-provider`

3. Upgrade the platform.
4. In the platform, open **Connectors** and approve `Keystore-Entity-Provider`.

Continue with the [integration guide](../integration-guide.md).

## Sizing

<!-- ilm:sizing -->

Neither method sets resource requests by default. If your cluster needs them, request 100m CPU and 450M memory: with Helm in `image.resources`, with the Kubernetes Operator in `spec.resources`. [Keep one replica](../operations.md#keep-one-replica).
