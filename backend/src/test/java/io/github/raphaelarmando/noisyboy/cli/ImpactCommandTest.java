package io.github.raphaelarmando.noisyboy.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

// O comando impact numa pasta temporária só com specs (sem git)
class ImpactCommandTest {

	@TempDir
	Path repository;

	private final ByteArrayOutputStream out = new ByteArrayOutputStream();

	private final ByteArrayOutputStream err = new ByteArrayOutputStream();

	private int run(String... args) {
		return ImpactCommand.run(args, new PrintStream(out, true, StandardCharsets.UTF_8),
				new PrintStream(err, true, StandardCharsets.UTF_8));
	}

	private void writeRequirement() throws IOException {
		Path file = repository.resolve("specs/requirements/REQ-001-exemplo.md");
		Files.createDirectories(file.getParent());
		Files.writeString(file, """
				---
				id: REQ-001
				title: Exemplo
				type: functional
				status: approved
				priority: must
				milestone: M0
				depends_on: []
				---

				## Critérios de aceite

				- **AC-1:** Dado algo, quando acontece, então funciona.
				""");
		Path task = repository.resolve("specs/tasks/TASK-001-exemplo.md");
		Files.createDirectories(task.getParent());
		Files.writeString(task, """
				---
				id: TASK-001
				title: Exemplo
				status: todo
				implements: [REQ-001]
				covers: [REQ-001/AC-1]
				depends_on: []
				milestone: M0
				---
				""");
	}

	@Test
	@Tag("REQ-013/AC-1")
	void printsTheImpactAsVersionedJson() throws IOException {
		writeRequirement();

		int exitCode = run(repository.toString(), "REQ-001");

		assertThat(exitCode).isZero();
		JsonNode json = JsonMapper.shared().readTree(out.toString(StandardCharsets.UTF_8));
		assertThat(json.get("schemaVersion").asInt()).isEqualTo(1);
		assertThat(json.get("type").asString()).isEqualTo("requirement");
		assertThat(json.get("affected").get(0).get("id").asString()).isEqualTo("REQ-001/AC-1");
		assertThat(json.get("affected").get(0).get("path")).hasSize(2);
		assertThat(json.get("affected").get(1).get("id").asString()).isEqualTo("TASK-001");
	}

	@Test
	void unknownIdIsAUsageError() throws IOException {
		writeRequirement();

		int exitCode = run(repository.toString(), "REQ-999");

		assertThat(exitCode).isEqualTo(GraphCommand.USAGE_ERROR);
		assertThat(out.toString(StandardCharsets.UTF_8)).isEmpty();
		assertThat(err.toString(StandardCharsets.UTF_8)).contains("REQ-999");
	}

}
