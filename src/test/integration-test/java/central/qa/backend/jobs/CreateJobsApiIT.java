package central.qa.backend.jobs;

import static org.hamcrest.Matchers.notNullValue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import static io.restassured.RestAssured.given;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.datasource.url=jdbc:h2:mem:jobs-api-it;DB_CLOSE_DELAY=-1",
                "spring.datasource.driver-class-name=org.h2.Driver",
                "spring.datasource.username=sa",
                "spring.datasource.password=",
                "app.security.admin.email=admin@example.com",
                "app.security.admin.initial-password=Admin123!Secure",
                "app.security.password-reset-default=Reset123!Test",
                "app.security.jwt.secret=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA="
        })

        class CreateJobsApiIT {

        private static final String ADMIN_EMAIL = "admin@example.com";
        private static final String ADMIN_PASSWORD = "Admin123!Secure";

        @LocalServerPort
        private int port;

        @Test
        @DisplayName("CT 01 - Somente usuários administradores podem criar")
        void SomenteAdminsPodemCriarOuExcluirJobs() {
        RequestSpecification admin = authenticated(ADMIN_EMAIL, ADMIN_PASSWORD);
        admin
                .contentType(ContentType.JSON)
                .body("""
                        {"name":"QA analyst","description":"Quality assurance analyst"}
                        """)
                .when()
                .post("/jobs/create")
                        .then()
        .statusCode(200)
        .body("response.id", notNullValue())
        .extract()
        .path("response.id");

        }

        @Test
        @DisplayName("CT 02 - Tentativa de criar job sem autenticação")
        void TentativaDeCriarJobSemAutenticacao() {
                given()
                .port(port)
                .contentType(ContentType.JSON)
                .body("""
                        {"name":"QA analyst","description":"Quality assurance analyst"}
                        """)
                .when()
                .post("/jobs/create")
                .then()
                .statusCode(401);
        }

        @Test
        @DisplayName("CT 03 - Tentativa de criar job sem nome")
        void TentativaDeCriarJobSemNome() {
                      RequestSpecification admin = authenticated(ADMIN_EMAIL, ADMIN_PASSWORD);
        admin.  
                contentType(ContentType.JSON)
                .port(port)
                .body("""
                        {"description":"Quality assurance analyst"}
                        """)
                .when()
                .post("/jobs/create")
                .then()
                .statusCode(400);
        }

        @Test
        @DisplayName("CT 04 - Tentativa de criar job sem descrição")
        void TentativaDeCriarJobSemDescricao() {
                      RequestSpecification admin = authenticated(ADMIN_EMAIL, ADMIN_PASSWORD);
        admin.  
                contentType(ContentType.JSON)
                .port(port)
                .body("""
                        {"name":"QA analyst"}
                        """)
                .when()
                .post("/jobs/create")
                .then()
                .statusCode(400);
                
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
                .extract()
                .path("accessToken");

        return given()
                .port(port)
                .header("Authorization", "Bearer " + token);
    }
}