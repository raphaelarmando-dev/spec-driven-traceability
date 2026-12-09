package io.github.raphaelarmando.noisyboy.spec;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

// Leitura do front matter: campos válidos viram dados; problemas viram erros sem parar a leitura.
class SpecReaderFrontMatterTest {

	private static final String VALID_REQUIREMENT = """
			---
			id: REQ-001
			title: Base do projeto
			type: non-functional
			status: approved
			priority: must
			milestone: M0
			depends_on: []
			---

			## Critérios de aceite

			- **AC-1:** Dado um clone limpo, quando eu rodo o build, então tudo passa.
			""";

	private static final String VALID_TASK = """
			---
			id: TASK-001
			title: Backend com endpoint de status
			status: done
			implements: [REQ-001]
			covers: [REQ-001/AC-1]
			depends_on: []
			milestone: M0
			---
			""";

	@TempDir
	Path root;

	private final SpecReader reader = new SpecReader();

	@Test
	@Tag("REQ-003/AC-1")
	void readsTheFrontMatterFieldsOfRequirementsAndTasks() throws IOException {
		write("specs/requirements/REQ-001-base.md", VALID_REQUIREMENT);
		write("specs/tasks/TASK-001-status.md", VALID_TASK);

		SpecSet specs = reader.read(root);

		assertThat(specs.errors()).isEmpty();
		assertThat(specs.requirements()).singleElement().satisfies(requirement -> {
			assertThat(requirement.id()).isEqualTo("REQ-001");
			assertThat(requirement.title()).isEqualTo("Base do projeto");
			assertThat(requirement.type()).isEqualTo("non-functional");
			assertThat(requirement.status()).isEqualTo(RequirementStatus.APPROVED);
			assertThat(requirement.priority()).isEqualTo("must");
			assertThat(requirement.milestone()).isEqualTo("M0");
			assertThat(requirement.file()).isEqualTo(Path.of("specs", "requirements", "REQ-001-base.md"));
		});
		assertThat(specs.tasks()).singleElement().satisfies(task -> {
			assertThat(task.id()).isEqualTo("TASK-001");
			assertThat(task.status()).isEqualTo(TaskStatus.DONE);
			assertThat(task.implementsIds()).containsExactly("REQ-001");
			assertThat(task.covers()).containsExactly("REQ-001/AC-1");
			assertThat(task.dependsOn()).isEmpty();
		});
	}

	@Test
	@Tag("REQ-003/AC-2")
	void brokenYamlIsReportedAndTheOtherFilesAreStillRead() throws IOException {
		write("specs/requirements/REQ-001-base.md", VALID_REQUIREMENT);
		write("specs/tasks/TASK-001-status.md", VALID_TASK);
		write("specs/tasks/TASK-002-broken.md", """
				---
				id: TASK-002
				title: [unclosed
				---
				""");

		SpecSet specs = reader.read(root);

		assertThat(messagesFor(specs, "TASK-002-broken.md")).singleElement()
			.satisfies(message -> assertThat(message).startsWith("invalid YAML in front matter"));
		assertThat(specs.requirements()).extracting(Requirement::id).containsExactly("REQ-001");
		assertThat(specs.tasks()).extracting(Task::id).containsExactly("TASK-001");
	}

	@Test
	@Tag("REQ-003/AC-2")
	void everyMissingFieldOfAFileIsReported() throws IOException {
		write("specs/requirements/REQ-001-base.md", """
				---
				id: REQ-001
				type: functional
				status: approved
				priority: must
				milestone: M1
				---

				## Critérios de aceite

				- **AC-1:** Dado algo, quando acontece, então funciona.
				""");

		SpecSet specs = reader.read(root);

		assertThat(messagesFor(specs, "REQ-001-base.md")).containsExactlyInAnyOrder("missing field 'title'",
				"missing field 'depends_on' (use [] for an empty list)");
		assertThat(specs.requirements()).isEmpty();
	}

	@Test
	@Tag("REQ-003/AC-2")
	void unknownStatusIsReportedWithTheAllowedValues() throws IOException {
		write("specs/tasks/TASK-001-status.md", VALID_TASK.replace("status: done", "status: finished"));

		SpecSet specs = reader.read(root);

		assertThat(messagesFor(specs, "TASK-001-status.md"))
			.containsExactly("unknown status 'finished' (expected: todo, doing, done, blocked, cancelled)");
	}

	@Test
	@Tag("REQ-003/AC-2")
	void fileWithoutFrontMatterIsReported() throws IOException {
		write("specs/requirements/REQ-001-base.md", "# Só um título, sem front matter\n");

		SpecSet specs = reader.read(root);

		assertThat(messagesFor(specs, "REQ-001-base.md"))
			.containsExactly("missing front matter: the file must start with a '---' line");
	}

	@Test
	@Tag("REQ-003/AC-2")
	void idThatDoesNotMatchTheFileNameIsReported() throws IOException {
		write("specs/requirements/REQ-002-base.md", VALID_REQUIREMENT);

		SpecSet specs = reader.read(root);

		assertThat(messagesFor(specs, "REQ-002-base.md")).containsExactly("id 'REQ-001' does not match the file name");
	}

	@Test
	void missingSpecsFolderIsReported() {
		SpecSet specs = reader.read(root);

		assertThat(specs.errors()).extracting(ReadError::toString)
			.containsExactly("specs/requirements: folder not found", "specs/tasks: folder not found");
	}

	private List<String> messagesFor(SpecSet specs, String fileName) {
		return specs.errors()
			.stream()
			.filter(error -> error.file().getFileName().toString().equals(fileName))
			.map(ReadError::message)
			.toList();
	}

	private void write(String relativePath, String content) throws IOException {
		Path file = root.resolve(relativePath);
		Files.createDirectories(file.getParent());
		Files.writeString(file, content, StandardCharsets.UTF_8);
	}

}
