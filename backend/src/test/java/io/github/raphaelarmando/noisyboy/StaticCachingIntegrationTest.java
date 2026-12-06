package io.github.raphaelarmando.noisyboy;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

// Cache do frontend servido pelo jar: a tela nova aparece depois de trocar o jar.
// Depende do build do frontend copiado para static/ (rodar via ./mvnw).
@Tag("integration")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class StaticCachingIntegrationTest {

	private static final String ASSETS_PATTERN = "classpath:/static/assets/*";

	@LocalServerPort
	private int port;

	private final HttpClient http = HttpClient.newHttpClient();

	@Test
	@Tag("REQ-001/AC-6")
	void homePageIsAlwaysRevalidatedAndHasNoLastModified() throws IOException, InterruptedException {
		HttpResponse<String> response = get("/");

		assertThat(response.statusCode()).isEqualTo(200);
		assertThat(response.headers().firstValue("Cache-Control")).hasValueSatisfying(value -> assertThat(value)
			.contains("no-cache"));
		assertThat(response.headers().firstValue("Last-Modified")).isEmpty();
	}

	// O bug original: no jar, todo arquivo tem a data de 1980, e o navegador recebia 304.
	// Em target/classes as datas são reais, então usamos uma data no futuro: se o servidor
	// ainda comparasse datas, responderia 304 em qualquer ambiente.
	@Test
	@Tag("REQ-001/AC-6")
	void homePageIsNotAnsweredWithNotModifiedWhenTheBrowserDateIsNewer() throws IOException, InterruptedException {
		HttpRequest request = HttpRequest.newBuilder(URI.create(url("/")))
			.header("If-Modified-Since", "Fri, 01 Jan 2100 00:00:00 GMT")
			.build();

		HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());

		assertThat(response.statusCode()).isEqualTo(200);
		assertThat(response.body()).contains("<title>Noisy Boy</title>");
	}

	@Test
	@Tag("REQ-001/AC-6")
	void hashedAssetsAreCachedForOneYear() throws IOException, InterruptedException {
		String assetPath = firstAssetReferencedByHomePage();

		HttpResponse<String> response = get(assetPath);

		assertThat(response.statusCode()).isEqualTo(200);
		assertThat(response.headers().firstValue("Cache-Control")).hasValueSatisfying(value -> assertThat(value)
			.contains("max-age=31536000")
			.contains("immutable"));
	}

	// Sobra de build antigo: o nome do arquivo não aparece no index.html nem nos outros arquivos
	@Test
	@Tag("REQ-001/AC-6")
	void jarHoldsOnlyAssetsFromTheCurrentFrontendBuild() throws IOException, InterruptedException {
		Resource[] assets = new PathMatchingResourcePatternResolver().getResources(ASSETS_PATTERN);
		assertThat(assets).as("assets copied from the frontend build").isNotEmpty();

		StringBuilder references = new StringBuilder(get("/").body());
		for (Resource asset : assets) {
			String name = asset.getFilename();
			if (name.endsWith(".js") || name.endsWith(".css")) {
				references.append(new String(asset.getContentAsByteArray(), StandardCharsets.UTF_8));
			}
		}

		String[] orphans = Arrays.stream(assets)
			.map(Resource::getFilename)
			.filter(name -> !references.toString().contains(name))
			.toArray(String[]::new);

		assertThat(orphans).as("assets that nothing in the current build refers to").isEmpty();
	}

	private String firstAssetReferencedByHomePage() throws IOException, InterruptedException {
		Matcher matcher = Pattern.compile("(/assets/[^\"']+)").matcher(get("/").body());
		assertThat(matcher.find()).as("home page refers to an asset").isTrue();
		return matcher.group(1);
	}

	private HttpResponse<String> get(String path) throws IOException, InterruptedException {
		HttpRequest request = HttpRequest.newBuilder(URI.create(url(path))).build();
		return http.send(request, HttpResponse.BodyHandlers.ofString());
	}

	private String url(String path) {
		return "http://localhost:" + port + path;
	}

}
