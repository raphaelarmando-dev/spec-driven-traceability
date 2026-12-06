package io.github.raphaelarmando.noisyboy.status;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.info.BuildProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

// Teste de integração: contexto completo e requisição HTTP simulada
@Tag("integration")
@SpringBootTest
@AutoConfigureMockMvc
class StatusControllerIntegrationTest {

	@Autowired
	private MockMvcTester mvc;

	// Versão real do build, para o teste não quebrar a cada release
	@Autowired
	private BuildProperties buildProperties;

	@Test
	@Tag("REQ-001/AC-2")
	void statusEndpointRespondsWithNameAndVersion() {
		MvcTestResult result = mvc.get().uri("/api/status").exchange();

		assertThat(result).hasStatusOk();
		assertThat(result).bodyJson().extractingPath("$.name").isEqualTo("noisy-boy");
		assertThat(result).bodyJson().extractingPath("$.version").isEqualTo(buildProperties.getVersion());
	}

}
