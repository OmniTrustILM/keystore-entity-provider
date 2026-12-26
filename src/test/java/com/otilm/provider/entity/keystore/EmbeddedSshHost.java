package com.otilm.provider.entity.keystore;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.apache.sshd.scp.server.ScpCommandFactory;
import org.apache.sshd.server.SshServer;
import org.apache.sshd.server.keyprovider.SimpleGeneratorHostKeyProvider;
import org.apache.sshd.server.shell.ProcessShellFactory;

/**
 * SSH server that runs the received commands in a local shell, with the keytool of the running JDK. The connector uses
 * the same path in /tmp on both sides of a transfer, so the server maps its side to a separate directory.
 */
class EmbeddedSshHost implements AutoCloseable {

    static final String USERNAME = "keystore-user";
    static final String PASSWORD = "keystore-user-password";
    static final String KEYSTORE_PASSWORD = "changeit";

    private static final String KEYTOOL_DIRECTORY = Path.of(System.getProperty("java.home"), "bin").toString();

    private final Path directory;
    private final SshServer server;

    EmbeddedSshHost(Path parent) throws IOException {
        directory = Files.createTempDirectory(Files.createDirectories(parent), "ssh-host").toAbsolutePath();

        ScpCommandFactory commands = new ScpCommandFactory.Builder()
                .withDelegate((channel,
                        command) -> new ProcessShellFactory(command, "/bin/sh", "-c",
                                "export LC_ALL=C PATH='" + KEYTOOL_DIRECTORY + "':\"$PATH\"; " + command)
                                .createShell(channel))
                .build();

        server = SshServer.setUpDefaultServer();
        server.setHost("127.0.0.1");
        server.setKeyPairProvider(new SimpleGeneratorHostKeyProvider());
        server
                .setPasswordAuthenticator(
                        (username, password, session) -> USERNAME.equals(username) && PASSWORD.equals(password));
        server
                .setCommandFactory((channel, command) -> commands
                        .createCommand(channel, command.replaceAll("/tmp/(?=[\\w-]{11}=)", directory + "/")));
        server.start();
    }

    int getPort() {
        return server.getPort();
    }

    Path createKeystore(String alias) throws IOException, InterruptedException {
        Path keystore = directory.resolve("keystore.p12");
        Files.deleteIfExists(keystore);
        generateKeyPair(keystore, alias, "RSA", "2048");
        return keystore;
    }

    void generateKeyPair(Path keystore, String alias, String algorithm, String size)
            throws IOException, InterruptedException {
        keytool("-genkeypair", "-keystore", keystore.toString(), "-storetype", "PKCS12", "-storepass",
                KEYSTORE_PASSWORD, "-alias", alias, "-keyalg", algorithm, "-keysize", size, "-dname", "CN=" + alias);
    }

    List<Path> transferredFiles() throws IOException {
        try (var files = Files.list(directory)) {
            return files.filter(file -> file.getFileName().toString().endsWith("=")).toList();
        }
    }

    private static void keytool(String... arguments) throws IOException, InterruptedException {
        List<String> command = new ArrayList<>(List.of(Path.of(KEYTOOL_DIRECTORY, "keytool").toString()));
        command.addAll(List.of(arguments));
        int exitCode = new ProcessBuilder(command)
                .redirectErrorStream(true)
                .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                .start()
                .waitFor();
        if (exitCode != 0) {
            throw new IllegalStateException("keytool failed with exit code " + exitCode);
        }
    }

    @Override
    public void close() throws IOException {
        server.stop(true);
    }
}
