---
sidebar_position: 2
sidebar_label: Kubernetes Operator
---

# Deploy with the Kubernetes Operator

The Kubernetes Operator deploys the connector from one resource. First [prepare the database and the Secret](index.md).

## 1. Create the `Connector` resource

Save this as `keystore-entity-provider.yaml`:

```yaml
apiVersion: otilm.com/v1alpha1
kind: Connector
metadata:
  name: keystore-entity-provider
  namespace: ilm
spec:
  replicas: 1
  image:
    repository: hub.omnitrustregistry.com/ilm/keystore-entity-provider
    tag: "<VERSION>"
  service:
    port: 8080
  securityContext:
    runAsNonRoot: true
    readOnlyRootFilesystem: true
  volumes:
    - name: tmp
      mountPath: /tmp
      emptyDir:
        medium: Memory
        sizeLimit: 1Mi
  env:
    - name: JDBC_URL
      value: "jdbc:postgresql://postgres.example.com:5432/keystore?characterEncoding=UTF-8"
  secretRefs:
    - name: keystore-entity-provider-credentials
      type: env
      keys:
        - secretKey: username
          envVar: JDBC_USERNAME
        - secretKey: password
          envVar: JDBC_PASSWORD
  probes:
    liveness:
      path: /health/liveness
    readiness:
      path: /health/readiness
    startup:
      path: /health/liveness
      failureThreshold: 45
  healthCheck:
    path: /v1/health
```

Adjust these values:

| Value | What to set |
|---|---|
| `namespace` | The namespace of the connector, where the Secret is. The examples use the namespace of the platform, `ilm`. For another one, change it in all commands and in the URL of the connector too |
| `<VERSION>` | A [released version](https://github.com/OmniTrustILM/keystore-entity-provider/releases) of the connector, 1.5.0 or later |
| `JDBC_URL` | The address and the name of your database |

The operator admits all pods in the namespace of the connector. If other workloads share this namespace, or the platform runs in another one, follow [Network access](#network-access) first.

Then apply the resource:

```bash
kubectl apply -f keystore-entity-provider.yaml
```

## 2. Check the deployment

```bash
kubectl -n ilm get connector keystore-entity-provider
```

Wait until `PHASE` is `Running` and `HEALTHY` is `True`. If the pod does not start, see [Troubleshooting](../troubleshooting.md).

## 3. Register the connector

The operator registers only connectors with interfaces of version 2, and this connector has version 1. Do not add `registration` to the resource. Register it by hand:

1. In the platform, open **Connectors** and create a connector.
2. Enter the URL `http://keystore-entity-provider.ilm.svc.cluster.local:8080`, keep the authentication type `None`, and click **Connect**.
3. Select the tab **v1**.
4. Enter a name, for example `Keystore-Entity-Provider`, and create the connector.

Continue with the [integration guide](../integration-guide.md).

## Network access

The connector does not authenticate its callers, so anyone who reaches it can use it to access your servers. The operator creates a NetworkPolicy that admits all pods in the namespace of the connector, and the operator itself. If the platform runs in another namespace, also apply this policy:

```yaml
apiVersion: networking.k8s.io/v1
kind: NetworkPolicy
metadata:
  name: keystore-entity-provider-platform    # the operator uses keystore-entity-provider
  namespace: ilm
spec:
  podSelector:
    matchLabels:
      app.kubernetes.io/name: keystore-entity-provider
  policyTypes: [Ingress]
  ingress:
    - from:
        - namespaceSelector:
            matchLabels:
              kubernetes.io/metadata.name: <PLATFORM_NAMESPACE>
          podSelector:
            matchLabels:
              app.kubernetes.io/name: core    # platform-core if Helm installed the platform
      ports:
        - port: 8080
```

If other workloads share the namespace, set `spec.networkPolicy.enabled` to `false` and apply your own policy first. It must admit ILM Core and the operator. The pods of the operator have the label `app.kubernetes.io/name: ilm-operator`. If the operator runs in another namespace, also add a `namespaceSelector` for it.

## Change or remove the connector

Change the resource and apply it again. The [configuration reference](configuration.md) lists the settings, and [The Connector CR](https://docs.otilm.com/docs/certificate-key/installation-guide/deployment/deployment-operator/custom-resources/connector) describes all fields. The operator restarts the pod when the Secret changes.

When you delete the resource, the keystores on your servers do not change. The database, the Secret and the registration in the platform remain. Remove the registration in the platform by hand.
