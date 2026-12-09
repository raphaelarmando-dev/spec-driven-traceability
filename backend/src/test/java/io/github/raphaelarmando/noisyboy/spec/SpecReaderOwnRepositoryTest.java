package io.github.raphaelarmando.noisyboy.spec;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

// O projeto lê as próprias specs: se alguém escrever uma spec fora do formato, este teste falha.
// Teste unitário: só lê arquivos, não sobe o Spring. O Maven roda dentro de backend/.
class SpecReaderOwnRepositoryTest {

	private static final Path REPOSITORY_ROOT = Path.of("..");

	@Test
	@Tag("REQ-003/AC-4")
	void readsTheSpecsOfThisRepositoryWithoutErrors() {
		SpecSet specs = new SpecReader().read(REPOSITORY_ROOT);

		assertThat(specs.errors()).as("problems found in specs/").isEmpty();
	}

	// Garante que o teste acima não passa "vazio" por a pasta ter mudado de lugar
	@Test
	@Tag("REQ-003/AC-4")
	void findsTheKnownSpecsOfThisRepository() {
		SpecSet specs = new SpecReader().read(REPOSITORY_ROOT);

		assertThat(specs.requirements()).extracting(Requirement::id).contains("REQ-001", "REQ-002", "REQ-003");
		assertThat(specs.tasks()).extracting(Task::id).contains("TASK-001", "TASK-010", "TASK-011");
		assertThat(specs.requirements()).allSatisfy(requirement -> assertThat(requirement.criteria()).isNotEmpty());
	}

}
