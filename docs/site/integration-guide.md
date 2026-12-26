---
sidebar_position: 3
---

# Integration guide

Connect the first keystore: prepare the server, register it as an entity, register the keystore as a location, and add a certificate.

## Before you begin

You need:

- the connector, [deployed](deployment/index.md) and registered as a v1 connector
- the [Common Credential Provider](https://docs.otilm.com/docs/certificate-key/connectors/available-connectors/common-credential-provider/overview), which stores the SSH user and password in the platform
- a server with an SSH service on port 22 and an existing JKS or PKCS#12 keystore
- to issue certificates: an [RA profile](https://docs.otilm.com/docs/certificate-key/concept-design/core-components/ra-profile)

## 1. Prepare the server

The connector logs in with a user and a password, and runs `keytool` and `scp` as this user. The user needs:

| Requirement | How to check it from another machine |
|---|---|
| Login with a password | `ssh <USER>@<SERVER>` asks for a password and accepts it |
| `keytool` in the `PATH` of a command without a login shell | `ssh <USER>@<SERVER> keytool -help` shows the help |
| `keytool` answers in English | The help of the command above is in English. If not, set an English locale for the user, for example `LC_ALL=C.UTF-8` |
| `scp` on the server | `ssh <USER>@<SERVER> which scp` shows a path |
| Read and write access to the keystore file | `ssh <USER>@<SERVER> "test -r <KEYSTORE> && test -w <KEYSTORE>" && echo ok` shows `ok` |
| Write access to `/tmp` | `ssh <USER>@<SERVER> test -w /tmp && echo ok` shows `ok` |

If `keytool` works after a login but not with the command above, link it to a directory that is always in the `PATH`, for example:

```bash
ln -s /opt/java/bin/keytool /usr/local/bin/keytool
```

Use a user of its own for the connector, with access only to the keystores it manages. The keystore password is a parameter of the `keytool` command, so other users of the server can see it in the process list while the command runs.

If you have no keystore yet, create one with a first entry:

```bash
keytool -genkeypair -keystore /home/ilm/server.p12 -storetype PKCS12 \
  -alias initial -keyalg RSA -keysize 2048 -dname "CN=initial"
```

Back up the keystore before you connect it.

## 2. Create the credential

In the platform, open **Inventory > Credentials** and create a credential with the kind `Basic`. Enter the SSH user and its password.

## 3. Create the entity

Open **Inventory > Entities** and create an entity. Select the connector as **Entity Provider** and `Keystore` as **Kind**. The name must be unique in the connector.

| Attribute | Description |
|---|---|
| Hostname / IP address | Address of the server, without a port |
| Authentication Type | `Basic` |
| Credential | The credential from step 2 |

The connector logs in to the server before it saves the entity. If this fails, see [Troubleshooting](troubleshooting.md#an-entity-cannot-be-saved).

## 4. Create the location

Open **Inventory > Locations** and create a location for the entity:

| Attribute | Description |
|---|---|
| Keystore Path | Full path of the keystore file, without spaces. If you move the file, change the path here first: **Issue** and **Push** can create a new keystore at the old path |
| Keystore Password | Password of the keystore. The keys in it must have the same password |
| Keystore Type | `JKS` or `PKCS12` |

In the path and the password, use only letters, digits, `.`, `_`, `-` and, in the path, `/`. Do not start the password with `-`.

The location shows the certificates of the keystore. **Sync** reads them again after someone changed the keystore on the server.

The buttons **Push**, **Issue**, **Renew**, **Remove** and **Sync** are icons above the list of certificates. Point at an icon to see its name.

## 5. Add a certificate

### Add the certificates of the CA

`keytool` accepts an issued certificate for a key only if it can build the chain to a trusted CA. If the CA is not among the CAs that the Java of the server trusts, push its certificates first:

1. In the location, click **Push** and select the root certificate of the CA. Enter an alias, for example `my-root-ca`.
2. Do the same for each intermediate certificate, with another alias.

You do this once for each keystore.

### Issue a certificate for a new key

In the location, click **Issue**, select the RA profile, and enter:

| Attribute | Example | Description |
|---|---|---|
| Alias | `web-2027` | Name of the new entry. It must not exist in the keystore |
| Key algorithm | `RSA` | `RSA`, `EC` or another algorithm that `keytool` supports |
| Key size | `2048` | Size that fits the algorithm, for example `256` for `EC` |
| Distinguished name | `CN=web.example.com, O=Example` | Subject of the certificate request, without apostrophes |
| Signature algorithm | `SHA256withRSA` | Algorithm that fits the key, for example `SHA256withECDSA` for `EC` |

The connector generates the key in the keystore, and the platform requests the certificate and puts it into the same entry.

### Push a certificate from the inventory

In the location, click **Push**, select the certificate and enter an alias. This adds the certificate without a private key, for example to trust it.

### Choose an alias

The platform suggests the alias `ilm`. Replace it: the alias must be new in the keystore, so the suggested one works only once. Start with a letter or a digit, and use only letters, digits, `.`, `_` and `-`. The case makes no difference: `Web` and `web` are the same alias.

## 6. Check the result

The location lists an issued certificate before it is in the keystore. Open the certificate and check its history: it must contain `Pushed to Location`. On the server, this command shows the entry:

```bash
keytool -list -v -keystore /home/ilm/server.p12 -storetype PKCS12 -alias web-2027
```

Then make the application on the server load the keystore again.

## Renew or remove a certificate

Select the certificate in the location:

- **Renew** requests a new certificate for the same key and the same alias. The certificate needs an RA profile, and the entry needs a private key: you cannot renew a certificate that you added with **Push**. After a **Sync**, the request is signed with the signature algorithm of the current certificate. If it does not fit the key, for example an `EC` key with a certificate from an RSA CA, the renewal fails. Issue a new certificate instead.
- **Remove** deletes the entry from the keystore, with its private key. You cannot undo this. The last entry of a keystore cannot be removed. Remove entries one at a time.
