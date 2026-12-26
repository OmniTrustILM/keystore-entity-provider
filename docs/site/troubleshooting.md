---
sidebar_position: 5
---

# Troubleshooting

Start with the log of the connector. With Helm:

```bash
kubectl -n ilm logs deployment/keystore-entity-provider-deployment
```

With the Kubernetes Operator:

```bash
kubectl -n ilm logs deployment/keystore-entity-provider
```

## The connector does not start

| Symptom | Cause | Solution |
|---|---|---|
| The pod is in `CreateContainerConfigError`. With the Kubernetes Operator, there can also be no pod, and the `Connector` is `Failed` | The Secret or one of its two keys is missing | [Create the Secret](deployment/index.md#2-create-the-secret) in the namespace of the connector |
| The log says that the connection to the database was refused or timed out | The connector does not reach the database | Check the address and the port. With Helm, set `global.database.pgBouncer.enabled` to `false` if you do not use PgBouncer |
| The log says that the password authentication failed | The credentials of the database are wrong | Correct the Secret and restart the pod |
| The log says that the permission was denied | The database user may not create the schema | Make it the owner of the database, or grant it `CREATE` on the database |

## The platform does not reach the connector

| Symptom | Cause | Solution |
|---|---|---|
| The connector is offline in the platform | The URL is wrong, or a NetworkPolicy blocks ILM Core | Check the URL, and admit the pods of ILM Core |
| The registration fails | The connector was added as v2 | Add it as v1 |

## An entity cannot be saved

| Message | Cause | Solution |
|---|---|---|
| `UnresolvedAddressException` | The host name is unknown in the cluster | Check the name, or enter the IP address |
| `Connection refused`, or a timeout | The SSH service does not run on port 22, or a firewall blocks the cluster | Open port 22 for the cluster |
| `No more authentication methods available` | The user or the password is wrong, or the server does not allow a login with a password | Test the login with `ssh`. Check `PasswordAuthentication` in the configuration of the SSH server |
| `Server key did not validate` | The host key differs from the one in your `known_hosts` file | Find out why the key changed, then [update the file](deployment/configuration.md#check-the-host-keys-of-the-servers) |

The log can also contain the warnings `presented unverified` and `handleKnownHostsFileUpdateFailure`. They mean that the server is not in the `known_hosts` file. The connection still works. [Add the server](deployment/configuration.md#check-the-host-keys-of-the-servers) to check its key.

## A location cannot be created or synced

| Message | Cause | Solution |
|---|---|---|
| `Failed to initiate SSH session` | The connector cannot connect or log in to the server | Edit the entity, select the credential again, and save it: the connector tests the login and shows the reason |
| `Attribute content is malformed and does not contain data`, for `keystore.provider` | `keytool` gave no answer, usually because it is not in the `PATH` | [Check `keytool`](integration-guide.md#1-prepare-the-server) on the server |
| `Internal server error` | `keytool` may answer in another language than English | [Check the language of `keytool`](integration-guide.md#1-prepare-the-server) on the server |
| `Keystore file does not exist` | The path is wrong, or the SSH user may not read the file. A new location needs a keystore that exists | Correct the path, give the user access to the file, or create the keystore |
| `keystore password was incorrect` | The password of the keystore is wrong | Edit the location and enter the password |

## A certificate cannot be added

If you used **Issue** or **Renew**, the message can be in the history of the certificate.

| Message | Cause | Solution |
|---|---|---|
| `Failed to initiate SSH session` | The connector cannot connect or log in to the server, or `scp` is missing on the server | Edit the entity, select the credential again, and save it: the connector tests the login and shows the reason. If the login works, [check `scp`](integration-guide.md#1-prepare-the-server) |
| `alias <...> already exists` | The keystore has an entry with this alias | [Choose another alias](integration-guide.md#choose-an-alias) |
| `Failed to establish chain from reply` | A certificate of the CA is missing in the keystore | [Push the certificates of the CA](integration-guide.md#add-the-certificates-of-the-ca), then push the issued certificate with the alias of its key |
| `Permission denied` | The SSH user may not write to the keystore | Give the user write access to the file |
| An empty reason | `keytool` gave no answer, usually because it is not in the `PATH` | [Check `keytool`](integration-guide.md#1-prepare-the-server) on the server |

If **Issue** fails after the key was generated, the key can stay in the keystore. Use another alias for the next attempt, or delete the entry on the server with `keytool -delete`.

## A certificate cannot be renewed or removed

| Message | Cause | Solution |
|---|---|---|
| `Java keystore cannot be empty` | The certificate is the only entry of the keystore | Add another entry first |
| `has no key`, or `the CSR Attributes are not available` | The entry has no private key | Issue a new certificate instead |
| `No installed provider supports this key` | The signature algorithm of the current certificate does not fit the key | [Issue a new certificate](integration-guide.md#renew-or-remove-a-certificate) instead |
| `Certificate is not associated with any RA Profile` | The certificate was not issued through the platform | Assign an RA profile to the certificate |

## The application still uses the old certificate

Most applications read the keystore only when they start. Restart the application, or make it load the keystore again.
