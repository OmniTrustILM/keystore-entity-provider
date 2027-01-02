# Keystore Entity Provider - ILM

> This repository is part of the commercial open-source project ILM. You can find more information about the project at [ILM](https://github.com/OmniTrustILM/ilm) repository, including the contribution guide.

This repository contains [Helm](https://helm.sh/) charts as part of the ILM platform.

## Prerequisites
- A Kubernetes version that the Kubernetes project still maintains
- Helm 3.8.0+
- A PostgreSQL version that the PostgreSQL project still supports

## Using this Chart

The platform chart `ilm` contains this chart under the key `keystoreEntityProvider`. To use it there, set `keystoreEntityProvider.enabled` to `true`, and put the other values of this chart, except `global`, under the same key. The platform chart registers the connector itself, so leave `registration` empty there. See [As part of the platform chart](../../../docs/site/deployment/index.md#as-part-of-the-platform-chart).

### Installation

**Create namespace**

We’ll need to define a Kubernetes namespace where the resources created by the Chart should be installed:
```bash
kubectl create namespace ilm
```

**Create `values.yaml`**

> **Note**
> You can also use the `--set` options of Helm to configure the chart.

Copy the default `values.yaml` of the chart version you install and modify the values accordingly:
```bash
helm show values --version <version> oci://hub.omnitrustregistry.com/ilm-helm/keystore-entity-provider > values.yaml
```
Now edit `values.yaml` to match your desired state. See [Configurable parameters](#configurable-parameters) for more information.

Set at least `existingSecret` and the `database` values. If you do not use PgBouncer, set `global.database.pgBouncer.enabled` to `false`; otherwise `database.host` and `database.port` have no effect. [Deploy with Helm](../../../docs/site/deployment/helm.md) shows the complete procedure.

**Install**

The connector does not authenticate its callers, and the chart creates a NetworkPolicy only if you enable it. [Restrict the network access](../../../docs/site/deployment/helm.md#2-restrict-network-access) before you install it.

For the basic installation, run:
```bash
helm install --namespace ilm --version <version> -f values.yaml ilm-keystore-entity-provider oci://hub.omnitrustregistry.com/ilm-helm/keystore-entity-provider
```

A development chart (`-develop`) defaults to the image of a release that may not exist yet. Add
`--set image.tag=develop-latest --set image.pullPolicy=Always` to run the latest development image with it.

**Save your configuration**

Always make sure you save the `values.yaml` and all `--set` and `--set-file` options you used. You will need to use the same options when you upgrade to new versions with Helm. In case you are changing the configuration, save the new configuration.

### Upgrade

> **Warning**
> Be sure that you always save your previous configuration!

For upgrading the installation, update your configuration. If your `values.yaml` is a copy of the defaults of an older version, remove `image.tag`, `image.digest` and `global.replicaCount` from it: otherwise the old image stays in use, and `replicaCount` has no effect. For the same reason, do not upgrade with `--reuse-values`. Then run:
```bash
helm upgrade --namespace ilm --version <version> -f values.yaml ilm-keystore-entity-provider oci://hub.omnitrustregistry.com/ilm-helm/keystore-entity-provider
```

> **Note**
> Check two settings before the first upgrade from version 1.4 or older if the release was installed with Helm 3, or with Helm 4 and `--server-side=false`:
> - a pull secret that is in `global.image.pullSecrets` and in `image.pullSecrets`
> - a variable in `additionalEnv.variables` or `global.additionalEnv.variables` that the chart also sets, such as `JAVA_OPTS`, or that is in both lists
>
> The older chart rendered them twice, and this upgrade removes both copies from the Deployment, although Helm reports success. To keep them, use Helm 4 with `--server-side=true` for this upgrade, or run the same upgrade twice. See [Upgrade from 2.1.0 or older](https://github.com/OmniTrustILM/helm-common#upgrade-from-210-or-older).

### Uninstall

You can use the `helm uninstall` command to uninstall the application:
```bash
helm uninstall --namespace ilm ilm-keystore-entity-provider
```

## Configurable parameters

You can find current values in the [values.yaml](values.yaml).
You can also specify each parameter using the `--set` or `--set-file` argument to `helm install`.

### Global parameters

Global values are used to define common parameters for the chart and all its sub-charts by exactly the same name.

| Parameter                                 | Default value          | Description                                                           |
|-------------------------------------------|------------------------|-----------------------------------------------------------------------|
| global.replicaCount                       | `""`                   | Number of replicas for the application; overrides `replicaCount`      |
| global.image.registry                     | `""`                   | Global docker registry name                                           |
| global.image.repository                   | `""`                   | Global docker image repository name                                   |
| global.image.pullSecrets                  | `[]`                   | Global array of secret names for image pull                           |
| global.volumes.ephemeral.type             | `""`                   | Global ephemeral volume type to be used                               |
| global.volumes.ephemeral.sizeLimit        | `""`                   | Global ephemeral volume size limit                                    |
| global.volumes.ephemeral.storageClassName | `""`                   | Global ephemeral volume storage class name for `storage` type         |
| global.volumes.ephemeral.custom           | `{}`                   | Global custom definition of the ephemeral volume for `custom` type    |
| global.database.type                      | `""`                   | Type of the database, currently only `postgresql` is supported        |
| global.database.host                      | `""`                   | Host where the database is located                                    |
| global.database.port                      | `""`                   | Port on which the database is listening                               |
| global.database.name                      | `""`                   | Database name                                                         |
| global.database.username                  | `""`                   | Username to access the database                                       |
| global.database.password                  | `""`                   | Password to access the database                                       |
| global.database.pgBouncer.enabled         | `true`                 | Enable pgBouncer for database connection pooling and management       |
| global.database.pgBouncer.host            | `"pg-bouncer-service"` | Host where the pgBouncer is located                                   |
| global.database.pgBouncer.port            | `5432`                 | Port on which the pgBouncer is listening                              |
| global.httpProxy                          | `""`                   | Proxy to be used to access external resources through http            |
| global.httpsProxy                         | `""`                   | Proxy to be used to access external resources through https           |
| global.noProxy                            | `""`                   | List of external resources that should not use proxy settings         |
| global.initContainers                     | `[]`                   | Global init containers                                                |
| global.sidecarContainers                  | `[]`                   | Global sidecar containers                                             |
| global.additionalVolumes                  | `[]`                   | Global additional volumes                                             |
| global.additionalVolumeMounts             | `[]`                   | Global additional volume mounts                                       |
| global.additionalPorts                    | `[]`                   | Global additional ports                                               |
| global.additionalEnv.variables            | `[]`                   | Global additional environment variables                               |
| global.additionalEnv.secrets              | `[]`                   | Global additional environment secrets                                 |
| global.additionalEnv.configMaps           | `[]`                   | Global additional environment config maps                             |

### Local parameters

The following values may be configured:

| Parameter                                    | Default value                         | Description                                                                                                            |
|----------------------------------------------|---------------------------------------|------------------------------------------------------------------------------------------------------------------------|
| nameOverride                                 | `keystore-entity-provider`                            | Override for the chart name. Used as the `app.kubernetes.io/name` selector label value and as input to the fullname helper. Pinned to keep selectors stable across chart renames; changing this requires manual cleanup of existing Deployments. |
| fullnameOverride                             | `""`                                                  | Override for the fully qualified app name.                                                                             |
| replicaCount                                 | `1`                                                   | Number of replicas for the application. Keep one replica, see [Operate the connector](../../../docs/site/operations.md#keep-one-replica) |
| strategy                                     | `{}`                                  | Update strategy of the Deployment; empty keeps the rolling update of Kubernetes. To change an installed release to `type: Recreate` with Helm 4, run the upgrade with `--server-side=false` |
| image.registry                               | `hub.omnitrustregistry.com`                           | Docker registry name for the image                                                                                     |
| image.repository                             | `ilm`                          | Docker image repository name                                                                                           |
| image.name                                   | `keystore-entity-provider` | Docker image name                                                                                                      |
| image.tag                                    | `""`                                  | Docker image tag; empty selects the chart's `appVersion`                                                               |
| image.digest                                 | `""`                                  | Docker image digest, will override tag if specified                                                                    |
| image.pullPolicy                             | `IfNotPresent`                        | Image pull policy                                                                                                      |
| image.pullSecrets                            | `[]`                                  | Array of secret names for image pull                                                                                   |
| image.command                                | `[]`                                  | Override the default command                                                                                           |
| image.args                                   | `[]`                                  | Override the default args                                                                                              |
| image.securityContext.runAsNonRoot           | `true`                                | Run the container as non-root user                                                                                     |
| image.securityContext.readOnlyRootFilesystem | `true`                                | Run the container with read-only root filesystem                                                                       |
| image.resources                              | `{}`                                  | The resources for the container                                                                                        |
| commonLabels                                 | `{}`                                  | Labels for every object of the chart and for the pod |
| commonAnnotations                            | `{}`                                  | Annotations for every object of the chart and for the pod |
| podLabels                                    | `{}`                                  | Labels to be added to the pod                                                                                          |
| podAnnotations                               | `{}`                                  | Annotations to be added to the pod                                                                                     |
| podSecurityContext                           | `{}`                                  | Pod security context                                                                                                   |
| volumes.ephemeral.type                       | `memory`                              | Ephemeral volume type to be used                                                                                       |
| volumes.ephemeral.sizeLimit                  | `"1Mi"`                               | Ephemeral volume size limit                                                                                            |
| volumes.ephemeral.storageClassName           | `""`                                  | Ephemeral volume storage class name for `storage` type                                                                 |
| volumes.ephemeral.custom                     | `{}`                                  | Custom definition of the ephemeral volume for `custom` type                                                            |
| database.type                                | `"postgresql"`                        | Type of the database, currently only `postgresql` is supported                                                         |
| database.host                                | `"host.docker.internal"`              | Host where the database is located                                                                                     |
| database.port                                | `5432`                                | Port on which the database is listening                                                                                |
| database.name                                | `"ilmdb"`                      | Database name                                                                                                          |
| database.username                            | `"ilmuser"`                    | Username to access the database                                                                                        |
| database.password                            | `"your-strong-password"`              | Password to access the database                                                                                        |
| httpProxy                                    | `""`                                  | Proxy to be used to access external resources through http                                                             |
| httpsProxy                                   | `""`                                  | Proxy to be used to access external resources through https                                                            |
| noProxy                                      | `""`                                  | List of external resources that should not use proxy settings                                                          |
| logging.level                                | `"INFO"`                              | Allowed values are `"INFO"`, `"DEBUG"`, `"WARN"`, `"TRACE"`, `"ERROR"`. `"DEBUG"` and `"TRACE"` can write sensitive data to the log                                                            |
| service.type                                 | `"ClusterIP"`                         | Type of the service that is exposed                                                                                    |
| service.port                                 | `8080`                                | Port number of the exposed service                                                                                     |
| javaOpts                                     | `""`                                  | Customize Java system properties                                                                                       |
| serviceAccount.create                        | `true`                                | Specifies whether a service account should be created                                                                  |
| serviceAccount.annotations                   | `{}`                                  | Annotations to add to the service account                                                                              |
| serviceAccount.name                          | `"keystore-entity-provider-sa"`       | The name of the service account to use. If not set and create is true, a name is generated using the fullname template |

#### Network, availability and metrics parameters

| Parameter                          | Default value   | Description                                                                                                |
|------------------------------------|-----------------|------------------------------------------------------------------------------------------------------------|
| networkPolicy.enabled              | `false`         | Create a NetworkPolicy for the connector                                                                   |
| networkPolicy.ingress              | `[]`            | Sources that are always admitted; empty admits all pods in the namespace of the release                    |
| networkPolicy.ingressFrom          | `[]`            | Further sources, as NetworkPolicy peers                                                                    |
| networkPolicy.egress               | `null`          | List of egress rules; `null` leaves outbound traffic unrestricted, and an empty list blocks all of it      |
| podDisruptionBudget.enabled        | `false`         | Create a PodDisruptionBudget. With one replica, the default blocks the drain of the node; set only `maxUnavailable: 1` to allow it |
| podDisruptionBudget.minAvailable   | `""`            | Pods that must stay available; without this value and `maxUnavailable` it is 1                             |
| podDisruptionBudget.maxUnavailable | `""`            | Pods that may be unavailable; ignored when `minAvailable` is set                                           |
| metrics.enabled                    | `false`         | Allow the ServiceMonitor. The connector has no metrics yet, so keep it off                                  |
| metrics.path                       | `"/v1/metrics"` | Path of the metrics                                                                                        |
| metrics.serviceMonitor.enabled     | `false`         | Create a ServiceMonitor; needs the Prometheus Operator and `metrics.enabled`                               |
| metrics.serviceMonitor.interval    | `""`            | Scrape interval; empty keeps the one of Prometheus                                                         |
| metrics.serviceMonitor.labels      | `{}`            | Labels of the ServiceMonitor                                                                               |

#### Registration parameters

A Job registers the connector in the platform with each installation and upgrade. It runs only if `registration` is set and the number of replicas is not 0. A failed registration does not fail the release; the log of the Job shows the reason. [Register the connector](../../../docs/site/deployment/helm.md#5-register-the-connector) has an example.

| Parameter                       | Default value | Description                                                                     |
|---------------------------------|---------------|---------------------------------------------------------------------------------|
| registration.platformUrl        | none          | Address of ILM Core with `/api` at the end, required                            |
| registration.name               | none          | Name of the connector in the platform; required for a version without a name    |
| registration.versions           | none          | Versions of the interface to register. Set `v1`: an empty list registers `v2`, which this connector does not have |
| registration.versions[].version | none          | `v1`, required for each entry                                                   |
| registration.versions[].name    | none          | Name for this version                                                           |

#### Parameters of the curl image

The registration Job and the pod of `helm test` use this image. They run on the nodes that `nodeSelector` and `tolerations` select.

| Parameter              | Default value               | Description                                                                |
|------------------------|-----------------------------|----------------------------------------------------------------------------|
| curl.image.registry    | `hub.omnitrustregistry.com` | Docker registry name for the image                                         |
| curl.image.repository  | `ilm`                       | Docker image repository name                                               |
| curl.image.name        | `curl`                      | Docker image name                                                          |
| curl.image.tag         | `8.24.0`                    | Docker image tag                                                           |
| curl.image.digest      | `""`                        | Docker image digest, will override tag if specified                        |
| curl.image.pullPolicy  | `IfNotPresent`              | Image pull policy                                                          |
| curl.image.pullSecrets | `[]`                        | Array of secret names for image pull; `image.pullSecrets` is not used here |
| curl.image.resources   | `{}`                        | The resources for the container                                            |

#### Customization parameters

| Parameter                | Default value | Description                        |
|--------------------------|---------------|------------------------------------|
| initContainers           | `[]`          | Init containers                    |
| sidecarContainers        | `[]`          | Sidecar containers                 |
| additionalVolumes        | `[]`          | Additional volumes                 |
| additionalVolumeMounts   | `[]`          | Additional volume mounts           |
| additionalPorts          | `[]`          | Additional ports                   |
| additionalEnv.variables  | `[]`          | Additional environment variables   |
| additionalEnv.secrets    | `[]`          | Additional environment secrets     |
| additionalEnv.configMaps | `[]`          | Additional environment config maps |

#### Probes parameters

For more details about probes, see the [Kubernetes documentation](https://kubernetes.io/docs/tasks/configure-pod-container/configure-liveness-readiness-startup-probes/).

| Parameter                                  | Default value | Description                                                                        |
|--------------------------------------------|---------------|------------------------------------------------------------------------------------|
| image.probes.liveness.enabled              | `false`       | Enable/disable liveness probe                                                      |
| image.probes.liveness.custom               | `{}`          | Custom liveness probe command. When defined, it will override the default command  |
| image.probes.liveness.initialDelaySeconds  | `60`          | Initial delay seconds for liveness probe                                           |
| image.probes.liveness.timeoutSeconds       | `5`           | Timeout seconds for liveness probe                                                 |
| image.probes.liveness.periodSeconds        | `10`          | Period seconds for liveness probe                                                  |
| image.probes.liveness.successThreshold     | `1`           | Success threshold for liveness probe                                               |
| image.probes.liveness.failureThreshold     | `3`           | Failure threshold for liveness probe                                               |
| image.probes.readiness.enabled             | `true`        | Enable/disable readiness probe                                                     |
| image.probes.readiness.custom              | `{}`          | Custom readiness probe command. When defined, it will override the default command |
| image.probes.readiness.initialDelaySeconds | `15`          | Initial delay seconds for readiness probe                                          |
| image.probes.readiness.timeoutSeconds      | `5`           | Timeout seconds for readiness probe                                                |
| image.probes.readiness.periodSeconds       | `10`          | Period seconds for readiness probe                                                 |
| image.probes.readiness.successThreshold    | `1`           | Success threshold for readiness probe                                              |
| image.probes.readiness.failureThreshold    | `3`           | Failure threshold for readiness probe                                              |
| image.probes.startup.enabled               | `true`        | Enable/disable startup probe                                                       |
| image.probes.startup.custom                | `{}`          | Custom startup probe command. When defined, it will override the default command   |
| image.probes.startup.initialDelaySeconds   | `15`          | Initial delay seconds for startup probe                                            |
| image.probes.startup.timeoutSeconds        | `5`           | Timeout seconds for startup probe                                                  |
| image.probes.startup.periodSeconds         | `10`          | Period seconds for startup probe                                                   |
| image.probes.startup.successThreshold      | `1`           | Success threshold for startup probe                                                |
| image.probes.startup.failureThreshold      | `45`          | Failure threshold for startup probe                                                |

### Additional parameters

Additional parameters may be found in the [values.yaml](values.yaml) and dependencies.
See dependent charts for the description of available parameters.

## Existing credential Secret

| Parameter | Default | Description |
| --- | --- | --- |
| `existingSecret` | `""` | Namespace-local Secret containing `username`, `password` |

If you set a name, the chart uses this Secret and ignores the credentials in the values. If it is empty, the chart creates a Secret from the values. Your Secret must exist in the namespace of the release before you install the chart. After you change it, restart the pod.
