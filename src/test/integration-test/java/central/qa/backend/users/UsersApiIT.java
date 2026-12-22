package central.qa.backend.users;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.info.BuildProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import central.qa.backend.entity.users.Users;
import central.qa.backend.entity.jobs.Jobs;
import central.qa.backend.repository.jobs.JobsRepository;
import central.qa.backend.repository.users.UsersRepository;
import static io.restassured.RestAssured.given;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.datasource.url=jdbc:h2:mem:users-api-it;DB_CLOSE_DELAY=-1",
                "spring.datasource.driver-class-name=org.h2.Driver",
                "spring.datasource.username=sa",
                "spring.datasource.password=",
                "app.security.admin.email=admin@example.com",
                "app.security.admin.initial-password=Admin123!Secure",
                "app.security.password-reset-default=Reset123!Test",
                "app.security.jwt.secret=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA="
        })
class UsersApiIT {

    private static final String ADMIN_EMAIL = "admin@example.com";
    private static final String ADMIN_PASSWORD = "Admin123!Secure";

    @LocalServerPort
    private int port;

    @Autowired
    private BuildProperties buildProperties;

    @Autowired
    private UsersRepository usersRepository;

    @Autowired
    private JobsRepository jobsRepository;

    private Long jobId;

    @Value("${app.security.admin.email}")
    private String adminEmail;

    @BeforeEach
    void clearUsers() {
        jobId = jobsRepository.findAll().stream()
                .findFirst()
                .orElseGet(() -> jobsRepository.save(Jobs.builder()
                        .name("Integration Job")
                        .description("Job used by the users API integration tests")
                        .build()))
                .getId();
        usersRepository.findAll().stream()
                .filter(user -> !user.getEmail().equalsIgnoreCase(adminEmail))
                .forEach(usersRepository::delete);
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
        assertEquals(jobId, persistedUser.getJobId().getId());

        authenticated(email, password)
        .when()
                .get("/auth/users/list/{id}", id.longValue())
        .then()
                .statusCode(200)
                .body("data.id", equalTo(id.intValue()))
                .body("data.name", equalTo("Integration User"))
                .body("data.email", equalTo(email))
                .body("data.jobId", equalTo(jobId.intValue()))
                .body("data.password", nullValue());
    }

    @Test
    void listReturnsPersistedUsersInTheDataField() {
        String email = uniqueEmail();
        createUser(email, "Listed User");

        authenticated(ADMIN_EMAIL, ADMIN_PASSWORD)
        .when()
                .get("/auth/users/list")
        .then()
                .statusCode(200)
                .body("response.status", equalTo(true))
                .body("data.size()", equalTo(2))
                .body("data.email", hasItems(ADMIN_EMAIL, email));
    }

    @Test
    void updateChangesPersistedFieldsAndEncodesTheNewPassword() {
        String email = uniqueEmail();
        long id = createUser(email, "Before Update");
        String newPassword = "Updated123!";

        authenticated(email, "Secret123!")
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
    void adminCanResetPasswordWithoutSendingANewPassword() {
        String email = uniqueEmail();
        long id = createUser(email, "Password Reset User");

        authenticated(ADMIN_EMAIL, ADMIN_PASSWORD)
                .contentType(ContentType.JSON)
                .body("""
                        {"email":"%s"}
                        """.formatted(email))
        .when()
                .put("/auth/users/reset-password")
        .then()
                .statusCode(200)
                .body("data.email", equalTo(email));

        authenticated(email, "Reset123!Test")
        .when()
                .get("/auth/users/list/{id}", id)
        .then()
                .statusCode(200)
                .body("data.id", equalTo((int) id));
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

        org.junit.jupiter.api.Assertions.assertEquals(2, usersRepository.count());
    }

    @Test
    void emailAvailabilityCanBeCheckedWithoutAuthentication() {
        String email = uniqueEmail();

        given()
                .port(port)
                .contentType(ContentType.JSON)
                .body("""
                        {"email":"%s"}
                        """.formatted(email))
        .when()
                .post("/auth/users/check-email")
        .then()
                .statusCode(200)
        .body("available", equalTo(true))
        .body("exists", equalTo(false));

        createUser(email, "Existing User");

        given()
                .port(port)
                .contentType(ContentType.JSON)
                .body("""
                        {"email":"%s"}
                        """.formatted(email.toUpperCase()))
        .when()
                .post("/auth/users/check-email")
        .then()
                .statusCode(200)
                .body("available", equalTo(false))
                .body("exists", equalTo(true));

        given()
                .port(port)
                .contentType(ContentType.JSON)
                .body("""
                        {"email":"%s"}
                        """.formatted(ADMIN_EMAIL))
        .when()
                .post("/auth/users/check-email")
        .then()
                .statusCode(200)
                .body("available", equalTo(false))
                .body("exists", equalTo(true));
    }

    @Test
    void updateRejectsAnEmailBelongingToAnotherUser() {
        String firstEmail = uniqueEmail();
        String secondEmail = uniqueEmail();
        long firstId = createUser(firstEmail, "First User");
        createUser(secondEmail, "Second User");

        authenticated(firstEmail, "Secret123!")
                .contentType(ContentType.JSON)
                .body(userRequest("Should Not Persist", secondEmail, "Updated123!"))
        .when()
                .put("/auth/users/update/{id}", firstId)
        .then()
                .statusCode(409);

        authenticated(firstEmail, "Secret123!")
        .when()
                .get("/auth/users/list/{id}", firstId)
        .then()
                .statusCode(200)
                .body("data.name", equalTo("First User"))
                .body("data.email", equalTo(firstEmail));
    }

    @Test
    void unauthenticatedRequestsCannotReadUserData() {
        given()
                .port(port)
        .when()
                .get("/auth/users/list")
        .then()
                .statusCode(401);

        given()
                .port(port)
        .when()
                .get("/auth/users/list/{id}", 1L)
        .then()
                .statusCode(401);
    }

    @Test
    void regularUserCannotListAllUsers() {
        String email = uniqueEmail();
        createUser(email, "Regular User");

        authenticated(email, "Secret123!")
        .when()
                .get("/auth/users/list")
        .then()
                .statusCode(403);
    }

    @Test
    void databaseAdminFlagGrantsAdminRoleOnNextLogin() {
        String email = uniqueEmail();
        long id = createUser(email, "Promoted User");
        Users user = usersRepository.findById(id).orElseThrow();
        user.setIsAdmin(true);
        usersRepository.save(user);

        authenticated(email, "Secret123!")
        .when()
                .get("/auth/users/list")
        .then()
                .statusCode(200)
                .body("data.email", hasItems(ADMIN_EMAIL, email));
    }

    @Test
    void userCannotReadOrUpdateAnotherUsersRecord() {
        String firstEmail = uniqueEmail();
        String secondEmail = uniqueEmail();
        createUser(firstEmail, "First User");
        long secondId = createUser(secondEmail, "Second User");

        authenticated(firstEmail, "Secret123!")
        .when()
                .get("/auth/users/list/{id}", secondId)
        .then()
                .statusCode(403);

        authenticated(firstEmail, "Secret123!")
                .contentType(ContentType.JSON)
                .body(userRequest("Changed By Another User", secondEmail, "Updated123!"))
        .when()
                .put("/auth/users/update/{id}", secondId)
        .then()
                .statusCode(403);

        org.junit.jupiter.api.Assertions.assertEquals(
                "Second User", usersRepository.findById(secondId).orElseThrow().getName());
    }

    @Test
    void publicRegistrationCannotClaimTheConfiguredAdminEmail() {
        given()
                .port(port)
                .contentType(ContentType.JSON)
                .body(userRequest("Impersonator", ADMIN_EMAIL.toUpperCase(), "Secret123!"))
        .when()
                .post("/auth/users/create")
        .then()
                .statusCode(409)
                .body("message", equalTo("O e-mail administrativo está reservado"));
    }

    @Test
    void loginRejectsInvalidCredentials() {
        given()
                .port(port)
                .contentType(ContentType.JSON)
                .body("""
                        {"email":"admin@example.com","password":"WrongPassword123!"}
                        """)
        .when()
                .post("/auth/users/login")
        .then()
                .statusCode(401);
    }

    @Test
    void unknownUserIdReturnsUnprocessable() {
        String email = uniqueEmail();
        createUser(email, "Existing User");

        authenticated(email, "Secret123!")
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

    private RequestSpecification authenticated(String email, String password) {
        String token = given()
                .port(port)
                .contentType(ContentType.JSON)
                .body("""
                        {"email":"%s","password":"%s"}
                        """.formatted(email, password))
        .when()
                .post("/auth/users/login")
        .then()
                .statusCode(200)
                .body("tokenType", equalTo("Bearer"))
                .extract()
                .path("accessToken");

        return given()
                .port(port)
                .header("Authorization", "Bearer " + token);
    }

    private String userRequest(String name, String email, String password) {
        return """
                {
                  "name": "%s",
                  "email": "%s",
                  "password": "%s",
                  "jobId": %d
                }
                """.formatted(name, email, password, jobId);
    }

    private String uniqueEmail() {
        return "integration-" + UUID.randomUUID() + "@example.com";
    }
}
