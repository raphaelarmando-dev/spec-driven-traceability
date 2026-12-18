package io.github.raphaelarmando.noisyboy.api;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;

// A API lê este próprio repositório (os testes rodam a partir de backend/)
@Tag("integration")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, properties = "noisy-boy.repository=..")
class AgentApiIntegrationTest {

	@LocalServerPort
	private int port;

	private HttpResponse<String> get(String path) throws IOException, InterruptedException {
		HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).build();
		return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
	}

	@Test
	@Tag("REQ-010/AC-1")
	void answersTheContextOfARealTaskAndRefusesAnUnknownOne() throws IOException, InterruptedException {
		HttpResponse<String> context = get("/api/tasks/TASK-028/context");

		assertThat(context.statusCode()).isEqualTo(200);
		assertThat(context.body()).contains("\"id\": \"TASK-028\"", "\"schemaVersion\": 1");
		assertThat(get("/api/tasks/TASK-999/context").statusCode()).isEqualTo(404);
	}

	@Test
	@Tag("REQ-010/AC-2")
	void answersTheVerificationOfARealTask() throws IOException, InterruptedException {
		HttpResponse<String> verification = get("/api/tasks/TASK-028/verification");

		assertThat(verification.statusCode()).isEqualTo(200);
		assertThat(verification.body()).contains("\"deliverable\"", "\"missing\"");
	}

	@Test
	@Tag("REQ-010/AC-3")
	void answersTheReadyTasks() throws IOException, InterruptedException {
		HttpResponse<String> ready = get("/api/tasks/ready");

		assertThat(ready.statusCode()).isEqualTo(200);
		assertThat(ready.body()).contains("\"tasks\"");
	}

}
