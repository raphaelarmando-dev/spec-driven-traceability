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

import io.github.raphaelarmando.noisyboy.cli.GraphCommand;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;

// A API e o comando leem este próprio repositório (os testes rodam a partir de backend/)
@Tag("integration")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, properties = "noisy-boy.repository=..")
class GraphApiIntegrationTest {

	@LocalServerPort
	private int port;

	@Test
	@Tag("REQ-007/AC-3")
	void returnsTheSameJsonAsTheGraphCommand() throws IOException, InterruptedException {
		HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/graph")).build();
		HttpResponse<String> response = HttpClient.newHttpClient()
			.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

		ByteArrayOutputStream out = new ByteArrayOutputStream();
		PrintStream err = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
		int exitCode = GraphCommand.run(new String[] { ".." }, new PrintStream(out, true, StandardCharsets.UTF_8), err);

		assertThat(exitCode).isZero();
		assertThat(response.statusCode()).isEqualTo(200);
		assertThat(response.headers().firstValue("Content-Type")).hasValueSatisfying(
				value -> assertThat(value).startsWith("application/json"));
		// O comando termina a saída com uma quebra de linha; o resto é igual
		assertThat(response.body() + "\n").isEqualTo(out.toString(StandardCharsets.UTF_8));
	}

}
