package com.otilm.provider.entity.keystore.command;

public class KeytoolCommand {

    public static String prepareKeytoolListCommand(String keystorePath, String keystoreType, String keystorePassword) {
        return keytool("-list -rfc", keystorePath, keystoreType, keystorePassword);
    }

    public static String prepareKeytoolDetailCommand(String keystorePath, String keystoreType, String keystorePassword,
            String alias) {
        return keytool("-list -rfc", keystorePath, keystoreType, keystorePassword) + alias(alias);
    }

    public static String prepareKeytoolPushCertificateCommand(String keystorePath, String keystoreType,
            String keystorePassword, String certificateFilePath, String alias) {
        return keytool("-importcert", keystorePath, keystoreType, keystorePassword) + alias(alias) + " -file "
                + certificateFilePath + " -trustcacerts -noprompt";
    }

    public static String prepareKeytoolRemoveCertificateCommand(String keystorePath, String keystoreType,
            String keystorePassword, String alias) {
        return keytool("-delete", keystorePath, keystoreType, keystorePassword) + alias(alias);
    }

    public static String prepareKeytoolGenerateKeyPairCommand(String keystorePath, String keystoreType,
            String keystorePassword, String alias, KeyPairParameters keyPair) {
        return keytool("-genkeypair", keystorePath, keystoreType, keystorePassword) + alias(alias) + " -keyalg "
                + keyPair.keyalg() + " -keysize " + keyPair.keysize() + " -sigalg " + keyPair.sigalg() + " -keypass "
                + keystorePassword + " -dname '" + keyPair.dname() + "'";
    }

    public static String prepareKeytoolGenerateCsrCommand(String keystorePath, String keystoreType,
            String keystorePassword, String alias, String sigalg, String csrFilePath) {
        return keytool("-certreq", keystorePath, keystoreType, keystorePassword) + alias(alias) + " -sigalg " + sigalg
                + " -file " + csrFilePath;
    }

    private static String keytool(String operation, String keystorePath, String keystoreType, String keystorePassword) {
        return "keytool " + operation + " -keystore " + keystorePath + " -storetype " + keystoreType + " -storepass "
                + keystorePassword;
    }

    private static String alias(String alias) {
        return " -alias " + alias;
    }

    public record KeyPairParameters(String keyalg, String keysize, String sigalg, String dname) {
    }
}
