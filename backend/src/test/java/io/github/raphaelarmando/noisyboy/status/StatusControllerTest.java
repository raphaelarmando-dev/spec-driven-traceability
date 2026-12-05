package io.github.raphaelarmando.noisyboy.status;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Properties;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.info.BuildProperties;

// Teste unitário: sem Spring, só o controller
class StatusControllerTest {

	@Test
	@Tag("REQ-001/AC-2")
	void returnsNameAndVersionFromBuildInfo() {
		Properties entries = new Properties();
		entries.setProperty("name", "noisy-boy");
		entries.setProperty("version", "1.2.3");
		StatusController controller = new StatusController(new BuildProperties(entries));

		StatusResponse response = controller.status();

		assertThat(response.name()).isEqualTo("noisy-boy");
		assertThat(response.version()).isEqualTo("1.2.3");
	}

}
