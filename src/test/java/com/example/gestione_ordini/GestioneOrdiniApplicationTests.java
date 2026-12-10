package com.example.gestione_ordini;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(properties = {
		"spring.flyway.baseline-on-migrate=true",
		"spring.jpa.hibernate.ddl-auto=validate"
})
@ActiveProfiles("dev")
class GestioneOrdiniApplicationTests {

	@Test
	void contextLoads() {
	}

}
