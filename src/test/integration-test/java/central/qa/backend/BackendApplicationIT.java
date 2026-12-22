package central.qa.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.info.BuildProperties;
import org.springframework.boot.test.context.SpringBootTest;

import io.swagger.v3.oas.models.OpenAPI;

@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:backend-context-it;DB_CLOSE_DELAY=-1",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"app.security.admin.email=admin@example.com",
		"app.security.admin.initial-password=Admin123!Secure",
		"app.security.password-reset-default=Reset123!Test",
		"app.security.jwt.secret=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA="
})
class BackendApplicationIT {

	@Autowired
	private BuildProperties buildProperties;

	@Autowired
	private OpenAPI openAPI;

	@Test
	void contextLoads() {
	}

	@Test
	void openApiVersionMatchesMavenBuildVersion() {
		assertEquals(buildProperties.getVersion(), openAPI.getInfo().getVersion());
	}

}
