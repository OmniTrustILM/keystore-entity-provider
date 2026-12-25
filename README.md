# Keystore Entity Provider

> This repository is part of the commercial open-source project ILM. You can find more information about the project at the [ILM](https://github.com/OmniTrustILM/ilm) repository, including the contribution guide.

Keystore Entity Provider `Connector` is the implementation of the following `Function Groups` and `Kinds`:

| Function Group    | Kind       |
|-------------------|------------|
| `Entity Provider` | `Keystore` |

Keystore Entity Provider implements automation of certificate management related tasks on the software keystore:
- JKS
- PKCS#12

It is compatible with the `Entity Ptovider` interface. This entity provider utilizes the SSH authorized connection with the servers and provider the location configuration of the keystores with access to generate and manipulate the content.

Keystore Entity Provider `Connector` allows you to perform the following operations:
- Register servers (with SSH access)
- Register keystore locations
- Publish certificate to the keystore
- Generate key pair and request certificate (CSR)
- Remove certificates (and keys) from the keystore
- Automatically renew certificates in the keystore

## Database requirements

Keystore Entity Provider `Connector` requires the PostgreSQL database to store the data.

## Short Process Description

Keystore Entity Provider `Connector` provides access to the keystore locations on the remote servers. Multiple locations on one server are supported. The `Connector` can create multiple `Entities` and automate the certificate lifecycle on associated locations.

The certificate operations are provided by the ILM `Core` platform consistently across `Entity Providers`.

To know more about the `Core`, refer to [ILM Core](https://github.com/OmniTrustILM/core)

### `Entity` attributes

The attributes for creating a new `Entity` includes:
- Hostname / IP Address of the `Entity`
- Type of the authentication
- Credential

### `Location` attributes

The attributes for creating a new `Location` includes:
- Keystore Path
- Keystore Password
- Keystore Type

## Interfaces

Keystore Entity Provider implements `Entity Provider` interfaces. To learn more about the interfaces and end points, refer to the [ILM Interfaces](https://github.com/OmniTrustILM/interfaces).

For more information, please refer to the [ILM documentation](https://docs.otilm.com).

## Docker container

Keystore Entity Provider `Connector` is provided as a Docker container. Use the `hub.omnitrustregistry.com/ilm/keystore-entity-provider:tagname` to pull the required image from the repository. It can be configured using the following environment variables:

| Variable        | Description                                              | Required                                           | Default value |
|-----------------|----------------------------------------------------------|----------------------------------------------------|---------------|
| `JDBC_URL`      | JDBC URL for database access                             | ![](https://img.shields.io/badge/-YES-success.svg) | `N/A`         |
| `JDBC_USERNAME` | Username to access the database                          | ![](https://img.shields.io/badge/-YES-success.svg) | `N/A`         |
| `JDBC_PASSWORD` | Password to access the database                          | ![](https://img.shields.io/badge/-YES-success.svg) | `N/A`         |
| `DB_SCHEMA`     | Database schema to use                                   | ![](https://img.shields.io/badge/-NO-red.svg)      | `keystore`    |
| `PORT`          | Port where the service is exposed                        | ![](https://img.shields.io/badge/-NO-red.svg)      | `8080`        |
| `JAVA_OPTS`     | Customize Java system properties for running application | ![](https://img.shields.io/badge/-NO-red.svg)      | `N/A`         |
