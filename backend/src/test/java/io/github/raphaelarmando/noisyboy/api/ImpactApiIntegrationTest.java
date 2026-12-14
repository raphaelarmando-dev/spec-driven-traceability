package io.github.raphaelarmando.noisyboy.api;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

import io.github.raphaelarmando.noisyboy.cli.ImpactCommand;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;

// A API e o comando leem este próprio repositório (os testes rodam a partir de backend/)
@Tag("integration")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, properties = "noisy-boy.repository=..")
class ImpactApiIntegrationTest {

	@LocalServerPort
	private int port;

	private HttpResponse<String> get(String id) throws IOException, InterruptedException {
		HttpRequest request = HttpRequest
			.newBuilder(URI.create("http://localhost:" + port + "/api/impact?id=" + id))
			.build();
		return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
	}

	@Test
	@Tag("REQ-013/AC-1")
	void returnsTheSameJsonAsTheImpactCommand() throws IOException, InterruptedException {
		HttpResponse<String> response = get("REQ-013");

		ByteArrayOutputStream out = new ByteArrayOutputStream();
		PrintStream err = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
		int exitCode = ImpactCommand.run(new String[] { "..", "REQ-013" },
				new PrintStream(out, true, StandardCharsets.UTF_8), err);

		assertThat(exitCode).isZero();
		assertThat(response.statusCode()).isEqualTo(200);
		assertThat(response.body() + "\n").isEqualTo(out.toString(StandardCharsets.UTF_8));
	}

	@Test
	void unknownIdIsNotFound() throws IOException, InterruptedException {
		assertThat(get("REQ-999").statusCode()).isEqualTo(404);
	}

}
