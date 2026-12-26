---
sidebar_position: 1
sidebar_label: Helm
---

# Deploy with Helm

First [prepare the database and the Secret](index.md).

## 1. Write the values

Save this as `values.yaml`, with the address of your database:

```yaml
existingSecret: keystore-entity-provider-credentials
database:
  host: postgres.example.com
  port: 5432
  name: keystore
global:
  database:
    pgBouncer:
      enabled: false    # connect to the database directly
```

By default, the chart connects through the PgBouncer of the platform, at `pg-bouncer-service:5432`. Turn it off as shown when you use your own database.

## 2. Restrict network access

The connector does not authenticate its callers, and the chart creates no NetworkPolicy. Anyone who reaches the connector can use it to access your servers. Admit only ILM Core before you install it. The network plugin of the cluster must enforce NetworkPolicies.

This example fits a platform that its Helm chart installed in the same namespace:

```yaml
apiVersion: networking.k8s.io/v1
kind: NetworkPolicy
metadata:
  name: keystore-entity-provider
  namespace: ilm
spec:
  podSelector:
    matchLabels:
      app.kubernetes.io/name: keystore-entity-provider
  policyTypes: [Ingress]
  ingress:
    - from:
        - podSelector:
            matchLabels:
              app.kubernetes.io/name: platform-core
        - podSelector:
            matchLabels:
              app.kubernetes.io/component: test-connection
      ports:
        - port: 8080
```

The second entry admits the pod that `helm test` starts. If the Kubernetes Operator installed the platform, the label of ILM Core is `app.kubernetes.io/name: core`. Check the labels of your Core pods:

```bash
kubectl -n ilm get pods --show-labels
```

Then save the policy as `networkpolicy.yaml` and apply it:

```bash
kubectl apply -f networkpolicy.yaml
```

## 3. Install the chart

Replace `<VERSION>` with a [released version](https://github.com/OmniTrustILM/keystore-entity-provider/releases) of the connector, 1.5.0 or later:

```bash
helm install keystore-entity-provider \
  oci://hub.omnitrustregistry.com/ilm-helm/keystore-entity-provider \
  --version <VERSION> --namespace ilm --values values.yaml --wait
```

## 4. Check the deployment

```bash
helm test keystore-entity-provider --namespace ilm
```

The phase of the test must be `Succeeded`. If the pod of the connector does not start, see [Troubleshooting](../troubleshooting.md).

## 5. Register the connector

1. In the platform, open **Connectors** and create a connector.
2. Enter the URL `http://keystore-entity-provider-service.ilm.svc.cluster.local:8080`, keep the authentication type `None`, and click **Connect**.
3. Select the tab **v1**. The connector has no interfaces of version 2.
4. Enter a name, for example `Keystore-Entity-Provider`, and create the connector.

Continue with the [integration guide](../integration-guide.md).

## Change other values

The [configuration reference](configuration.md) lists the settings of the connector. All values of the chart, with their descriptions:

```bash
helm show values oci://hub.omnitrustregistry.com/ilm-helm/keystore-entity-provider --version <VERSION>
```

Apply a change with `helm upgrade` and the same options as in step 3. After you change the Secret, restart the pod yourself:

```bash
kubectl -n ilm rollout restart deployment keystore-entity-provider-deployment
```

## Remove the connector

```bash
helm uninstall keystore-entity-provider --namespace ilm
```

The keystores on your servers do not change. The database, your Secret, the NetworkPolicy and the registration in the platform remain. Remove the registration in the platform by hand.
