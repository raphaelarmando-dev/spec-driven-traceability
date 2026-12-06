package io.github.raphaelarmando.noisyboy;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// Sobe o contexto completo do Spring
@Tag("integration")
@SpringBootTest
class NoisyBoyApplicationTests {

	@Test
	@Tag("REQ-001/AC-2")
	void contextLoads() {
		// Falha se algum bean não puder ser criado
	}

}
