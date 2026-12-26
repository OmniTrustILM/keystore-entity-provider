package com.otilm.provider.entity.keystore;

import com.jayway.jsonpath.JsonPath;
import com.otilm.provider.entity.keystore.dao.EntityInstanceRepository;
import com.otilm.provider.entity.keystore.dao.entity.EntityInstance;
import com.otilm.provider.entity.keystore.enums.AuthenticationType;
import com.otilm.provider.entity.keystore.enums.JavaMigrationChecksums;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import java.security.cert.X509Certificate;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import org.apache.sshd.client.SshClient;
import org.apache.sshd.client.config.hosts.HostConfigEntry;
import org.hibernate.engine.spi.PersistentAttributeInterceptable;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Runs the whole connector, from the REST API to keytool on a remote host, with the database created by Flyway.
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:provider;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.flyway.enabled=true",
        "spring.flyway.table=keystore_schema_history",
        "spring.flyway.schemas=keystore",
        "spring.jpa.properties.hibernate.default_schema=keystore",
        "logging.level.com.otilm=DEBUG"})
class KeystoreEntityProviderTest {

    private static final String ENTITIES = "/v1/entityProvider/entities";
    private static final String USER_HOME = "user.home";

    private static String originalUserHome;
    private static EmbeddedSshHost host;

    @Autowired
    private WebApplicationContext context;
    @Autowired
    private SshClient sshClient;
    @Autowired
    private EntityInstanceRepository repository;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    private MockMvc mvc;
    private Path keystore;

    @BeforeAll
    static void startHost() throws IOException {
        Path target = Path.of("target");
        // The SSH client records host keys in the home directory of the user.
        originalUserHome = System.getProperty(USER_HOME);
        Path home = Files.createTempDirectory(Files.createDirectories(target), "home").toAbsolutePath();
        Files.createDirectory(home.resolve(".ssh"));
        System.setProperty(USER_HOME, home.toString());
        host = new EmbeddedSshHost(target);
    }

    @AfterAll
    static void stopHost() throws IOException {
        System.setProperty(USER_HOME, originalUserHome);
        host.close();
    }

    @BeforeEach
    void prepare() throws IOException, InterruptedException {
        // The connector always connects to port 22.
        sshClient
                .setHostConfigEntryResolver((name, port, local, username, proxy,
                        attributes) -> new HostConfigEntry(name, "127.0.0.1", host.getPort(), username));
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
        repository.deleteAll();
        keystore = host.createKeystore("server");
    }

    @Test
    void flywayMigratesTheDatabaseAtStartup() {
        List<Integer> checksums = jdbcTemplate
                .queryForList(
                        "select \"checksum\" from keystore.\"keystore_schema_history\" where \"version\" = '202211031300' and \"success\"",
                        Integer.class);

        assertEquals(List.of(JavaMigrationChecksums.V202211031300__AttributeV2Changes.getChecksum()), checksums);
    }

    @Test
    void hibernateEnhancesTheEntity() {
        assertTrue(PersistentAttributeInterceptable.class.isAssignableFrom(EntityInstance.class));
    }

    @Test
    void listsFunctionsAndHealth() throws Exception {
        mvc
                .perform(get("/v1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].functionGroupCode").value("entityProvider"))
                .andExpect(jsonPath("$[0].kinds[0]").value("Keystore"))
                .andExpect(jsonPath("$[0].endPoints[*].name",
                        hasItems("createEntityInstance", "pushCertificateToLocation")));
        mvc.perform(get("/v1/health")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("ok"));
    }

    @Test
    void listsEntityAttributes() throws Exception {
        mvc
                .perform(get("/v1/entityProvider/Keystore/attributes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name", hasItems("host", "authType", "credential")))
                .andExpect(jsonPath("$[1].content[0].data").value("Basic"))
                .andExpect(jsonPath("$[2].attributeCallback.mappings[0].to").value("credentialKind"));
        mvc
                .perform(get("/v1/entityProvider/Unknown/attributes"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Unsupported kind Unknown"));
        mvc
                .perform(json(post("/v1/entityProvider/Keystore/attributes/validate"), "[]"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$", hasSize(3)));
        mvc
                .perform(json(post("/v1/entityProvider/Keystore/attributes/validate"), "not json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void managesEntities() throws Exception {
        String uuid = createEntity("first");

        mvc.perform(get(ENTITIES)).andExpect(status().isOk()).andExpect(jsonPath("$[*].name", hasItem("first")));
        mvc
                .perform(get(ENTITIES + "/" + uuid))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attributes[0].content[0].data").value("keystore.example.com"));
        mvc
                .perform(json(post(ENTITIES), entity("first", EmbeddedSshHost.PASSWORD)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("already exists")));
        mvc.perform(json(post(ENTITIES), entity("second", "wrong"))).andExpect(status().isUnprocessableContent());
        mvc
                .perform(json(put(ENTITIES + "/" + uuid), entity("first", "wrong")))
                .andExpect(status().isUnprocessableContent());
        mvc
                .perform(json(put(ENTITIES + "/" + uuid), entity("renamed", EmbeddedSshHost.PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("renamed"));
        mvc.perform(delete(ENTITIES + "/" + uuid)).andExpect(status().isNoContent());
        mvc.perform(get(ENTITIES + "/" + uuid)).andExpect(status().isNotFound());
    }

    @Test
    void refusesEntityAttributesOfAnotherVersion() throws Exception {
        String uuid = createEntity("versioned");
        String request = entity("other", EmbeddedSshHost.PASSWORD)
                .replace("\"name\": \"host\", \"contentType\": \"string\", \"content\": [{",
                        "\"name\": \"host\", \"contentType\": \"string\", \"version\": \"v3\", \"content\": [{\"contentType\": \"string\", ");
        assertTrue(request.contains("\"v3\""));

        mvc
                .perform(json(post(ENTITIES), request))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$[0]", containsString("host")));
        mvc
                .perform(json(put(ENTITIES + "/" + uuid), request))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$[0]", containsString("host")));
    }

    @Test
    void validatesLocationAttributes() throws Exception {
        String entity = ENTITIES + "/" + createEntity("validated");

        mvc
                .perform(get(entity + "/location/attributes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name", hasItems("keystorePath", "keystorePassword", "keystoreType")));
        mvc
                .perform(json(post(entity + "/location/attributes/validate"), location("PKCS12")))
                .andExpect(status().isNoContent());
        mvc
                .perform(json(post(entity + "/location/attributes/validate"), location("BKS")))
                .andExpect(status().isUnprocessableContent());
        mvc
                .perform(get(entity + "/locations/push/attributes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name", hasItem("alias")));
        mvc
                .perform(json(post(entity + "/locations/push/attributes/validate"), "[" + alias("any") + "]"))
                .andExpect(status().isNoContent());
        mvc
                .perform(get(entity + "/locations/csr/attributes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name", hasItems("alias", "keyalg", "keysize", "dname", "sigalg")));
        mvc
                .perform(json(post(entity + "/locations/csr/attributes/validate"), "[]"))
                .andExpect(status().isUnprocessableContent());
    }

    @Test
    void listsKeystoreEntries() throws Exception {
        String entity = ENTITIES + "/" + createEntity("listed");
        host.generateKeyPair(keystore, "ec", "EC", "256");
        host.generateKeyPair(keystore, "dsa", "DSA", "2048");
        host.generateKeyPair(keystore, "ed", "Ed25519", "255");

        detail(entity)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.certificates", hasSize(4)))
                .andExpect(jsonPath("$.certificates[*].csrAttributes[?(@.name == 'keysize')].content[0].data",
                        containsInAnyOrder("2048", "256", "2048", "unknown")))
                .andExpect(jsonPath("$.metadata[0].content[0].data").value("SUN"));
    }

    @Test
    void reportsKeytoolErrors() throws Exception {
        String entity = ENTITIES + "/" + createEntity("failing");
        Files.writeString(keystore, "not a keystore");

        detail(entity)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("keytool error")));
        generateCsr(entity, false).andExpect(status().isBadRequest());
        generateCsr(entity, true).andExpect(status().isBadRequest());
        push(entity, certificate("server-copy"), "copy").andExpect(status().isBadRequest());
        push(entity, "AAAA", "copy").andExpect(status().isBadRequest());
        assertEquals(List.of(), host.transferredFiles());
    }

    @Test
    void pushesAndRemovesCertificate() throws Exception {
        String entity = ENTITIES + "/" + createEntity("pushed");
        String certificate = certificate("copied");

        String response = push(entity, certificate, "pushed")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.withKey").value(false))
                .andReturn()
                .getResponse()
                .getContentAsString();
        push(entity, certificate, "pushed")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("already exists")));
        assertTrue(openKeystore().isCertificateEntry("pushed"));

        remove(entity, response, "$.certificateMetadata")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.certificateMetadata", hasSize(2)));
        assertFalse(openKeystore().containsAlias("pushed"));
        remove(entity, response, "$.certificateMetadata")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Java keystore cannot be empty."));
        assertEquals(List.of(), host.transferredFiles());
    }

    @Test
    void removesNothingWithoutCertificateMetadata() throws Exception {
        String entity = ENTITIES + "/" + createEntity("untouched");
        push(entity, certificate("copied"), "pushed").andExpect(status().isOk());

        mvc
                .perform(json(post(entity + "/locations/remove"),
                        "{\"locationAttributes\": %s}".formatted(location("PKCS12"))))
                .andExpect(status().isOk());

        assertTrue(openKeystore().isCertificateEntry("pushed"));
    }

    @Test
    void refusesCertificateMetadataOfAnotherVersion() throws Exception {
        String entity = ENTITIES + "/" + createEntity("kept");
        String response = push(entity, certificate("copied"), "pushed")
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        String request = JsonPath
                .parse(response)
                .add("$.certificateMetadata", Map
                        .of("version", 3, "schemaVersion", "v3", "uuid", "0f3c1b52-6d0b-4f0e-8a53-2d6f0d4b7c11", "name",
                                "note", "type", "meta", "contentType", "string", "properties", Map.of("label", "Note"),
                                "content", List.of(Map.of("contentType", "string", "data", "any"))))
                .jsonString();

        remove(entity, request, "$.certificateMetadata")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$[0]", containsString("note")));

        assertTrue(openKeystore().isCertificateEntry("pushed"));
    }

    @Test
    void generatesCsr() throws Exception {
        String entity = ENTITIES + "/" + createEntity("requested");

        String response = generateCsr(entity, false)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pushAttributes[0].name").value("alias"))
                .andExpect(jsonPath("$.pushAttributes[0].contentType").value("string"))
                .andExpect(jsonPath("$.pushAttributes[0].content[0].data").value("requested"))
                .andReturn()
                .getResponse()
                .getContentAsString();
        String csr = new String(Base64.getDecoder().decode(JsonPath.<String>read(response, "$.csr")),
                StandardCharsets.UTF_8);
        assertTrue(csr.contains("BEGIN NEW CERTIFICATE REQUEST"));
        X509Certificate certificate = (X509Certificate) openKeystore().getCertificate("requested");
        assertEquals("CN=requested,O=Example Org", certificate.getSubjectX500Principal().getName());

        generateCsr(entity, true).andExpect(status().isOk());
        assertEquals(List.of(), host.transferredFiles());
    }

    @Test
    void readsEntityStoredByAnEarlierRelease() throws Exception {
        EntityInstance stored = new EntityInstance();
        stored.setUuid("5a3b2f0e-6f0c-4c39-9d5e-0f6a3f1f7a55");
        stored.setName("stored");
        stored.setHost("keystore.example.com");
        stored.setAuthenticationType(AuthenticationType.BASIC);
        stored.setAttributes(resource("stored-attributes-1.4.2.json"));
        stored.setCredentialData(resource("stored-credential-data-1.4.2.json"));
        repository.save(stored);

        String entity = ENTITIES + "/" + stored.getUuid();
        mvc
                .perform(get(entity))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attributes[*].name", hasItems("host", "authType", "credential")))
                .andExpect(jsonPath("$.attributes[2].content[0].data.kind").value("Basic"));
        detail(entity).andExpect(status().isOk()).andExpect(jsonPath("$.certificates", hasSize(1)));
    }

    private String createEntity(String name) throws Exception {
        String response = mvc
                .perform(json(post(ENTITIES), entity(name, EmbeddedSshHost.PASSWORD)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        String uuid = JsonPath.read(response, "$.uuid");
        assertNotNull(uuid);
        return uuid;
    }

    private ResultActions detail(String entity) throws Exception {
        return mvc
                .perform(json(post(entity + "/locations"),
                        "{\"locationAttributes\": %s}".formatted(location("PKCS12"))));
    }

    private ResultActions push(String entity, String certificate, String alias) throws Exception {
        return mvc.perform(json(post(entity + "/locations/push"), """
                {"certificate": "%s", "certificateType": "X.509", "locationAttributes": %s, "pushAttributes": [%s]}
                """.formatted(certificate, location("PKCS12"), alias(alias))));
    }

    private ResultActions remove(String entity, String response, String metadataPath) throws Exception {
        String metadata = JsonPath.parse(JsonPath.<Object>read(response, metadataPath)).jsonString();
        return mvc
                .perform(json(post(entity + "/locations/remove"),
                        "{\"locationAttributes\": %s, \"certificateMetadata\": %s}"
                                .formatted(location("PKCS12"), metadata)));
    }

    private ResultActions generateCsr(String entity, boolean renewal) throws Exception {
        String attributes = String
                .join(",", alias("requested"),
                        attribute("d76ae29c-45a8-4b01-a387-0285303db52e", "keyalg", "string", "\"RSA\""),
                        attribute("d98331cb-5af2-4a0a-b254-c694e9d3e130", "keysize", "string", "\"2048\""),
                        attribute("63b7bb4e-751d-4546-bf77-2eb8217e1207", "dname", "string",
                                "\"CN=requested, O=Example Org\""),
                        attribute("724c38bb-2d12-4986-a690-781d0382fe1f", "sigalg", "string", "\"SHA256withRSA\""));
        return mvc
                .perform(json(post(entity + "/locations/csr"),
                        "{\"locationAttributes\": %s, \"csrAttributes\": [%s], \"renewal\": %s}"
                                .formatted(location("PKCS12"), attributes, renewal)));
    }

    private String certificate(String alias) throws Exception {
        Path other = keystore.resolveSibling("other.p12");
        Files.deleteIfExists(other);
        host.generateKeyPair(other, alias, "RSA", "2048");
        return Base64.getEncoder().encodeToString(open(other).getCertificate(alias).getEncoded());
    }

    private KeyStore openKeystore() throws Exception {
        return open(keystore);
    }

    private static KeyStore open(Path path) throws Exception {
        return KeyStore.getInstance(path.toFile(), EmbeddedSshHost.KEYSTORE_PASSWORD.toCharArray());
    }

    private String location(String type) {
        return "[" + String
                .join(",",
                        attribute("12f55fa9-49a3-4afe-906b-ad48c76641ce", "keystorePath", "string",
                                "\"" + keystore + "\""),
                        attribute("12ad2fd2-6ca1-4770-a28d-c2eb35ed02da", "keystorePassword", "secret",
                                "{\"secret\": \"" + EmbeddedSshHost.KEYSTORE_PASSWORD + "\"}"),
                        attribute("731d8858-7c9c-4f84-8d87-937d81d3447b", "keystoreType", "string", "\"" + type + "\""))
                + "]";
    }

    private static String entity(String name, String password) {
        String credential = """
                {"uuid": "0b7ff6d6-3b2b-4a39-8a5c-3a0b1b0a9f11", "name": "ssh", "kind": "Basic", "attributes": [
                  {"version": 2, "uuid": "fe2d6d35-fb3d-4ea0-9f0b-7e39be93beeb", "name": "username", "type": "data",
                   "contentType": "string", "content": [{"data": "%s"}]},
                  {"version": 2, "uuid": "04506d45-c865-4ddc-b6fc-117ee5d5c8e7", "name": "password", "type": "data",
                   "contentType": "secret", "content": [{"data": {"secret": "%s"}}]}]}
                """.formatted(EmbeddedSshHost.USERNAME, password);
        return "{\"name\": \"%s\", \"kind\": \"Keystore\", \"attributes\": [%s]}"
                .formatted(name, String
                        .join(",",
                                attribute("5e9146a6-da8a-403f-99cb-d5d64d93ce1c", "host", "string",
                                        "\"keystore.example.com\""),
                                attribute("c6d5a3ef-bed6-49c6-ae51-2768026a8052", "authType", "string", "\"Basic\""),
                                attribute("931073c0-0765-4e6d-904e-8b6364bb66ec", "credential", "credential",
                                        credential)));
    }

    private static String alias(String alias) {
        return attribute("a89139d5-d0de-443a-ad54-9b98a592ab6c", "alias", "string", "\"" + alias + "\"");
    }

    private static String attribute(String uuid, String name, String contentType, String data) {
        return "{\"uuid\": \"%s\", \"name\": \"%s\", \"contentType\": \"%s\", \"content\": [{\"data\": %s}]}"
                .formatted(uuid, name, contentType, data);
    }

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
        return request.contentType(MediaType.APPLICATION_JSON).content(body);
    }

    private static String resource(String name) throws IOException {
        try (InputStream stream = new ClassPathResource(name).getInputStream()) {
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
