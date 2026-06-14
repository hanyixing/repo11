package net.guides.springboot.todomanagement;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

/**
 * Smoke test that verifies the Spring application context starts successfully
 * (backed by the in-memory H2 database configured for the test profile).
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest
class TodoManagementSpringBoot2ApplicationTests {

	@Test
	void contextLoads() {
	}
}
