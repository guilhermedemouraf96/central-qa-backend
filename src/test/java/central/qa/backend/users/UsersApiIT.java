package central.qa.backend.users;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.info.BuildProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import io.restassured.http.ContentType;
import central.qa.backend.entity.users.Users;
import central.qa.backend.repository.users.UsersRepository;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers(disabledWithoutDocker = true)
class UsersApiIT {

    @Container
    private static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("centralqa")
            .withUsername("centralqa")
            .withPassword("centralqa");

    @LocalServerPort
    private int port;

    @Autowired
    private BuildProperties buildProperties;

    @Autowired
    private UsersRepository usersRepository;

    @BeforeEach
    void clearUsers() {
        usersRepository.deleteAll();
    }

    @DynamicPropertySource
    static void configureDatasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Test
    void createUserPersistsThroughTheHttpApi() {
        String email = uniqueEmail();
        String password = "Secret123!";
        Number id = given()
                .port(port)
                .contentType(ContentType.JSON)
                .body(userRequest("Integration User", email, password))
        .when()
                .post("/auth/users/create")
        .then()
                .statusCode(200)
                .body("response.status", equalTo(true))
                .body("response.id", notNullValue())
                .extract()
                .path("response.id");

        Users persistedUser = usersRepository.findById(id.longValue()).orElseThrow();
        assertNotEquals(password, persistedUser.getPassword());

        given()
                .port(port)
        .when()
                .get("/auth/users/list/{id}", id.longValue())
        .then()
                .statusCode(200)
                .body("data.id", equalTo(id.intValue()))
                .body("data.name", equalTo("Integration User"))
                .body("data.email", equalTo(email))
                .body("data.password", nullValue());
    }

    @Test
    void listReturnsPersistedUsersInTheDataField() {
        String email = uniqueEmail();
        createUser(email, "Listed User");

        given()
                .port(port)
        .when()
                .get("/auth/users/list")
        .then()
                .statusCode(200)
                .body("response.status", equalTo(true))
                .body("data.size()", equalTo(1))
                .body("data[0].email", equalTo(email));
    }

    @Test
    void updateChangesPersistedFieldsAndEncodesTheNewPassword() {
        String email = uniqueEmail();
        long id = createUser(email, "Before Update");
        String newPassword = "Updated123!";

        given()
                .port(port)
                .contentType(ContentType.JSON)
                .body(userRequest("After Update", email, newPassword))
        .when()
                .put("/auth/users/update/{id}", id)
        .then()
                .statusCode(200)
                .body("data.name", equalTo("After Update"))
                .body("data.email", equalTo(email));

        Users persistedUser = usersRepository.findById(id).orElseThrow();
        assertNotEquals(newPassword, persistedUser.getPassword());
        assertNotNull(persistedUser.getUpdatedAt());
    }

    @Test
    void duplicateEmailReturnsConflictAndDoesNotCreateAnotherUser() {
        String email = uniqueEmail();
        createUser(email, "First User");

        given()
                .port(port)
                .contentType(ContentType.JSON)
                .body(userRequest("Duplicate User", email, "Secret123!"))
        .when()
                .post("/auth/users/create")
        .then()
                .statusCode(409)
                .body("error", equalTo("Dado já existente"))
                .body("message", equalTo("Email inserido já cadastrado"));

        org.junit.jupiter.api.Assertions.assertEquals(1, usersRepository.count());
    }

    @Test
    void updateRejectsAnEmailBelongingToAnotherUser() {
        String firstEmail = uniqueEmail();
        String secondEmail = uniqueEmail();
        long firstId = createUser(firstEmail, "First User");
        createUser(secondEmail, "Second User");

        given()
                .port(port)
                .contentType(ContentType.JSON)
                .body(userRequest("Should Not Persist", secondEmail, "Updated123!"))
        .when()
                .put("/auth/users/update/{id}", firstId)
        .then()
                .statusCode(409);

        given()
                .port(port)
        .when()
                .get("/auth/users/list/{id}", firstId)
        .then()
                .statusCode(200)
                .body("data.name", equalTo("First User"))
                .body("data.email", equalTo(firstEmail));
    }

    @Test
    void listReturnsUnprocessableWhenThereAreNoUsers() {
        given()
                .port(port)
        .when()
                .get("/auth/users/list")
        .then()
                .statusCode(422)
                .body("message", equalTo("Nenhum usuário encontrado"));
    }

    @Test
    void unknownUserIdReturnsUnprocessable() {
        given()
                .port(port)
        .when()
                .get("/auth/users/list/{id}", 404L)
        .then()
                .statusCode(422)
                .body("message", equalTo("Nenhum usuário encontrado com o ID: 404"));
    }

    @Test
    void invalidRequestReturnsFieldValidationErrors() {
        String invalidRequest = """
                {
                  "name": "",
                  "email": "not-an-email",
                  "password": "short",
                  "jobId": 0
                }
                """;

        given()
                .port(port)
                .contentType(ContentType.JSON)
                .body(invalidRequest)
        .when()
                .post("/auth/users/create")
        .then()
                .statusCode(400)
                .body("error", equalTo("Requisição inválida"))
                .body("errorsCampo.campo", hasItems("name", "email", "password", "jobId"));
    }

    @Test
    void openApiUsesTheMavenBuildVersion() {
        given()
                .port(port)
        .when()
                .get("/v3/api-docs")
        .then()
                .statusCode(200)
                .body("info.version", equalTo(buildProperties.getVersion()));
    }

    @Test
    void exportsOpenApiJsonAndYamlForTheBuild() throws IOException {
        Path outputDirectory = Path.of("target", "openapi");
        Files.createDirectories(outputDirectory);

        String json = given()
                .port(port)
        .when()
                .get("/v3/api-docs")
        .then()
                .statusCode(200)
                .extract()
                .asString();
        Files.writeString(outputDirectory.resolve("openapi.json"), json);

        String yaml = given()
                .port(port)
        .when()
                .get("/v3/api-docs.yaml")
        .then()
                .statusCode(200)
                .extract()
                .asString();
        Files.writeString(outputDirectory.resolve("openapi.yaml"), yaml);
    }

    private long createUser(String email, String name) {
        Number id = given()
                .port(port)
                .contentType(ContentType.JSON)
                .body(userRequest(name, email, "Secret123!"))
        .when()
                .post("/auth/users/create")
        .then()
                .statusCode(200)
                .extract()
                .path("response.id");
        return id.longValue();
    }

    private String userRequest(String name, String email, String password) {
        return """
                {
                  "name": "%s",
                  "email": "%s",
                  "password": "%s",
                  "jobId": 1
                }
                """.formatted(name, email, password);
    }

    private String uniqueEmail() {
        return "integration-" + UUID.randomUUID() + "@example.com";
    }
}
