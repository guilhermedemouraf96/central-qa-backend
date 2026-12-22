package central.qa.backend.jobs;

import java.util.UUID;

import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.notNullValue;
import org.junit.jupiter.api.BeforeEach;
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

class ListJobsApiIT {

        private static final String ADMIN_EMAIL = "admin@example.com";
        private static final String ADMIN_PASSWORD = "Admin123!Secure";

        @LocalServerPort
        private int port;

        private String firstJobName;
        private String secondJobName;

        @BeforeEach
        void setup() {
                String suffix = UUID.randomUUID().toString();
                firstJobName = "QA analyst " + suffix;
                secondJobName = "Software engineer " + suffix;
                createJob(firstJobName, "Quality assurance analyst");
                createJob(secondJobName, "Software engineer");
        }

        @Test
        @DisplayName("CT 01 - Listar todos os jobs")
        void ListarJobs() {
                given()
                .port(port)
                .contentType(ContentType.JSON)
                .when()
                .get("/jobs/list")
                .then()
                .statusCode(200)
                .body("response.status", org.hamcrest.Matchers.equalTo(true))
                .body("data.name", hasItems(firstJobName, secondJobName));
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

    private void createJob(String name, String description) {
        RequestSpecification admin = authenticated(ADMIN_EMAIL, ADMIN_PASSWORD);
        admin
                .contentType(ContentType.JSON)
                .body("""
                        {"name":"%s","description":"%s"}
                        """.formatted(name, description))
                .when()
                .post("/jobs/create")
                .then()
                .statusCode(200)
                .body("response.id", notNullValue())
                .extract()
                .path("response.id");
                
    }
}