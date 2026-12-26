# Deploying keystore-entity-provider with the ILM operator

`keystore-entity-provider.connector.yaml` is a `Connector` resource for a cluster where the ILM operator runs. From it the operator renders a Deployment, a Service, a ServiceAccount and a NetworkPolicy. Use it instead of the Helm chart in [`deploy/charts/keystore-entity-provider`](../charts/keystore-entity-provider), not together with it.

## Prerequisites

- The ILM operator 1.1.0 or later and its `Connector` CRD.
- A PostgreSQL database, and a user that may create a schema in it.
- The Secret `keystore-entity-provider-credentials` in the namespace of the connector, with the keys `username` and `password`. [Prepare the deployment](../../docs/site/deployment/index.md#2-create-the-secret) shows how to create it.

## Apply the manifest

1. Replace the placeholders:

   | Placeholder | Value |
   |---|---|
   | `<NAMESPACE>` | Namespace of the connector, for example `ilm` |
   | `<IMAGE_TAG>` | Released version of the connector |
   | `<JDBC_URL>` | JDBC URL of the database, for example `jdbc:postgresql://postgres.ilm.svc:5432/keystore?characterEncoding=UTF-8` |

2. If other workloads share the namespace, or the platform runs in another one, [restrict the network access](../../docs/site/deployment/operator.md#network-access) first: the connector does not authenticate its callers.
3. Apply it, and wait until the phase is `Running`:

   ```bash
   kubectl apply -f keystore-entity-provider.connector.yaml
   kubectl -n <NAMESPACE> get connector keystore-entity-provider
   ```

4. Register the connector in the platform by hand, with the version `v1`. The operator registers v2 connectors only.

[Deploy with the Kubernetes Operator](../../docs/site/deployment/operator.md) describes the registration, the NetworkPolicy, and what remains when the resource is deleted.
