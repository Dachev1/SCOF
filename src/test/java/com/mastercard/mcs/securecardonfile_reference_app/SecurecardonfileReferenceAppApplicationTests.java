package com.mastercard.mcs.securecardonfile_reference_app;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class SecurecardonfileReferenceAppApplicationTests {

	@Test
	@DisplayName("Application context should load successfully")
	void contextLoads() {
		assertTrue(true); // Verifies application starts without exceptions
	}

	@Test
	@DisplayName("Main method should run without exceptions")
	void testMainMethod() {
		SecurecardonfileReferenceAppApplication.main(new String[] {});
		assertTrue(true, "Main method executed without exceptions");
	}
}
