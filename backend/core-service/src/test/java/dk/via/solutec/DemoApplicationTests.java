package dk.via.solutec;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "spring.config.import=optional:file:../../.env[.properties]")
class DemoApplicationTests {

	@Test
	void contextLoads() {
	}

}