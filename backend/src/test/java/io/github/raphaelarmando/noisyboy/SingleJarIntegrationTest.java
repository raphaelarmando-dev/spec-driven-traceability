package io.github.raphaelarmando.noisyboy;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;

// Servidor real em porta aleatória: tela e API servidas pela mesma aplicação.
// Depende do build do frontend copiado para static/ (rodar via ./mvnw).
@Tag("integration")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class SingleJarIntegrationTest {

	@LocalServerPort
	private int port;

	private final HttpClient http = HttpClient.newHttpClient();

	@Test
	@Tag("REQ-001/AC-1")
	@Tag("REQ-001/AC-2")
	void servesFrontendAtRoot() throws IOException, InterruptedException {
		HttpResponse<String> response = get("/");

		assertThat(response.statusCode()).isEqualTo(200);
		assertThat(response.body()).contains("<title>Noisy Boy</title>");
	}

	@Test
	@Tag("REQ-001/AC-2")
	void servesApiAlongsideFrontend() throws IOException, InterruptedException {
		HttpResponse<String> response = get("/api/status");

		assertThat(response.statusCode()).isEqualTo(200);
		assertThat(response.body()).contains("\"name\":\"noisy-boy\"");
	}

	private HttpResponse<String> get(String path) throws IOException, InterruptedException {
		HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).build();
		return http.send(request, HttpResponse.BodyHandlers.ofString());
	}

}
