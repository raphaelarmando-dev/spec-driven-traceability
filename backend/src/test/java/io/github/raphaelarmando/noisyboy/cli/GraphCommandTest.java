package io.github.raphaelarmando.noisyboy.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.lib.PersonIdent;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

// Testes unitários: chamam o comando direto, sem Spring e sem servidor
class GraphCommandTest {

	@TempDir
	Path repository;

	private final ByteArrayOutputStream out = new ByteArrayOutputStream();

	private final ByteArrayOutputStream err = new ByteArrayOutputStream();

	private int run(String... args) {
		return GraphCommand.run(args, new PrintStream(out, true, StandardCharsets.UTF_8),
				new PrintStream(err, true, StandardCharsets.UTF_8));
	}

	private void write(String file, String content) throws IOException {
		Path path = repository.resolve(file);
		Files.createDirectories(path.getParent());
		Files.writeString(path, content);
	}

	private void writeRequirement(String title, String status) throws IOException {
		write("specs/requirements/REQ-001-exemplo.md", """
				---
				id: REQ-001
				title: %s
				type: functional
				status: %s
				priority: must
				milestone: M0
				depends_on: []
				---

				## Critérios de aceite

				- **AC-1:** Dado algo, quando acontece, então funciona.
				""".formatted(title, status));
	}

	private void writeTask() throws IOException {
		write("specs/tasks/TASK-001-exemplo.md", """
				---
				id: TASK-001
				title: Tarefa
				status: todo
				implements: [REQ-001]
				covers: [REQ-001/AC-1]
				depends_on: []
				milestone: M0
				---
				""");
	}

	@Test
	@Tag("REQ-004/AC-1")
	void printsTheGraphAsJsonAndExitsWithZero() throws IOException {
		writeRequirement("Requisito", "approved");
		writeTask();

		int exitCode = run(repository.toString());

		assertThat(exitCode).isZero();
		assertThat(err.toString(StandardCharsets.UTF_8)).isEmpty();
		JsonNode graph = JsonMapper.shared().readTree(out.toString(StandardCharsets.UTF_8));
		assertThat(graph.path("nodes").size()).isEqualTo(3);
		assertThat(graph.path("edges").size()).isEqualTo(3);
	}

	@Test
	@Tag("REQ-004/AC-1")
	void keepsAccentsInTheOutput() throws IOException {
		writeRequirement("Rastreabilidade e validação", "approved");
		writeTask();

		run(repository.toString());

		assertThat(out.toString(StandardCharsets.UTF_8)).contains("Rastreabilidade e validação");
	}

	@Test
	@Tag("REQ-004/AC-3")
	void listsEveryErrorAndPrintsNoJsonWhenASpecIsBroken() throws IOException {
		writeRequirement("Requisito", "banana");
		writeTask();

		int exitCode = run(repository.toString());

		assertThat(exitCode).isEqualTo(GraphCommand.SPEC_ERRORS);
		assertThat(out.toString(StandardCharsets.UTF_8)).isEmpty();
		// O status inválido e, por causa dele, a tarefa apontando para um requisito que não foi lido
		assertThat(err.toString(StandardCharsets.UTF_8)).contains("specs/requirements/REQ-001-exemplo.md", "banana",
				"specs/tasks/TASK-001-exemplo.md");
	}

	@Test
	@Tag("REQ-006/AC-2")
	void stillPrintsTheGraphWhenACommitRefersToAnUnknownTask() throws IOException, GitAPIException {
		writeRequirement("Requisito", "approved");
		writeTask();
		PersonIdent author = new PersonIdent("Teste", "teste@example.com");
		try (Git git = Git.init().setDirectory(repository.toFile()).setInitialBranch("main").call()) {
			git.add().addFilepattern(".").call();
			git.commit()
				.setMessage("docs: specs\n\nRefs: TASK-001, TASK-999")
				.setAuthor(author)
				.setCommitter(author)
				.setSign(false)
				.call();
		}

		int exitCode = run(repository.toString());

		assertThat(exitCode).isZero();
		assertThat(err.toString(StandardCharsets.UTF_8)).contains("unknown task 'TASK-999'");
		assertThat(out.toString(StandardCharsets.UTF_8)).contains("\"changed\"");
	}

	@Test
	@Tag("REQ-004/AC-3")
	void failsWhenTheFolderHasNoSpecs() {
		int exitCode = run(repository.toString());

		assertThat(exitCode).isEqualTo(GraphCommand.SPEC_ERRORS);
		assertThat(out.toString(StandardCharsets.UTF_8)).isEmpty();
		assertThat(err.toString(StandardCharsets.UTF_8)).contains("folder not found");
	}

	@Test
	@Tag("REQ-004/AC-3")
	void explainsTheUsageWhenTheFolderIsMissing() {
		int exitCode = run();

		assertThat(exitCode).isEqualTo(GraphCommand.USAGE_ERROR);
		assertThat(out.toString(StandardCharsets.UTF_8)).isEmpty();
		assertThat(err.toString(StandardCharsets.UTF_8)).startsWith("usage:");
	}

}
