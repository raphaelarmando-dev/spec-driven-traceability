package io.github.raphaelarmando.noisyboy;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

// O README é a vitrine do repositório: o selo do CI e o nome não podem sumir sem ninguém perceber.
// Teste unitário: só lê arquivos, não sobe o Spring. O Maven roda dentro de backend/.
class ReadmeTest {

	private static final Path REPOSITORY_ROOT = Path.of("..");

	private final String readme = readReadme();

	@Test
	@Tag("REQ-001/AC-5")
	void ciBadgeShowsTheStateOfTheMainBranchWorkflow() {
		String workflow = "https://github.com/raphaelarmando-dev/spec-driven-traceability/actions/workflows/ci.yml";

		// Imagem do selo, filtrada pela branch main, dentro de um link para a página do workflow
		assertThat(readme).contains(workflow + "/badge.svg?branch=main");
		assertThat(readme).contains("<a href=\"" + workflow + "\">");
	}

	@Test
	@Tag("REQ-001/AC-5")
	void readmeStartsWithTheNoisyBoyTitle() {
		assertThat(readme.lines().findFirst()).hasValueSatisfying(firstLine -> assertThat(firstLine)
			.startsWith("<h1")
			.contains("NOISY BOY"));
	}

	@Test
	@Tag("REQ-001/AC-5")
	void coverImageReferencedByTheReadmeExists() {
		String cover = "docs/images/home.png";

		assertThat(readme).contains("src=\"" + cover + "\"");
		assertThat(REPOSITORY_ROOT.resolve(cover)).isRegularFile();
	}

	@Test
	void readmeStatesThatTheProjectIsNotAffiliatedWithRealSteel() {
		assertThat(readme).contains("not affiliated with, endorsed by or sponsored by Real Steel");
	}

	private static String readReadme() {
		try {
			return Files.readString(REPOSITORY_ROOT.resolve("README.md"), StandardCharsets.UTF_8);
		}
		catch (IOException e) {
			throw new IllegalStateException("README.md not found; run the tests from backend/", e);
		}
	}

}
