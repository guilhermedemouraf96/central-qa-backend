package central.qa.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.info.BuildProperties;
import org.springframework.boot.test.context.SpringBootTest;

import io.swagger.v3.oas.models.OpenAPI;

@SpringBootTest
class BackendApplicationTests {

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
