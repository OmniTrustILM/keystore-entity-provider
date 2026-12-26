---
sidebar_position: 1
---

# Keystore Entity Provider

The Keystore Entity Provider manages the certificates in Java keystores on your servers. It connects to a server over SSH and runs the Java `keytool` there, so you install nothing of the platform on the server.

## How it works

1. You register a server as an [entity](https://docs.otilm.com/docs/certificate-key/concept-design/core-components/entity), with its address and an SSH user.
2. You register each keystore file on this server as a [location](https://docs.otilm.com/docs/certificate-key/concept-design/core-components/location) of the entity.
3. The platform reads the certificates of the keystore into its inventory. From then on you add, renew and remove certificates from the platform.

| Term | Meaning |
|---|---|
| ILM Core | The central service of the platform. It calls the connector |
| Entity | One server that the connector reaches over SSH |
| Location | One keystore file on that server |
| Alias | The name of an entry in the keystore |

## What you can do

- Read the entries of JKS and PKCS#12 keystores.
- Push a certificate from the inventory to a keystore.
- Issue a certificate for a new key. The key is generated in the keystore and never leaves the server.
- Renew a certificate in its place in the keystore, with the same key.
- Remove an entry from a keystore.

## What it does not do

- It logs in to servers with a user and a password only, not with an SSH key.
- It connects to port 22 only.
- It works with keystores that exist, and does not remove the last entry of a keystore.
- It does not add the certificates of the CA by itself. [Add them first](integration-guide.md#add-the-certificates-of-the-ca).
- It does not restart the application that uses the keystore. Many applications read a changed keystore only after a restart.

The connector implements version 1 of the [Entity Provider](https://docs.otilm.com/docs/certificate-key/connectors/provider-interfaces/entity-provider) interface, with the kind `Keystore`.

## Where to start

1. [Prepare the database and the Secret](deployment/index.md), and deploy the connector.
2. [Prepare a server and connect its first keystore](integration-guide.md).
