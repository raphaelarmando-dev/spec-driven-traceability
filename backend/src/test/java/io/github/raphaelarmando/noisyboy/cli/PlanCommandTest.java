package io.github.raphaelarmando.noisyboy.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

// O comando plan rodando nas specs do próprio repositório (a pasta acima de backend/)
class PlanCommandTest {

	private final ByteArrayOutputStream out = new ByteArrayOutputStream();

	private final ByteArrayOutputStream err = new ByteArrayOutputStream();

	private int run(String... args) {
		return PlanCommand.run(args, new PrintStream(out, true, StandardCharsets.UTF_8),
				new PrintStream(err, true, StandardCharsets.UTF_8));
	}

	@Test
	@Tag("REQ-013/AC-3")
	void printsTheOrderOfTheTasksOfThisRepository() {
		int exitCode = run("..");

		assertThat(exitCode).isZero();
		assertThat(err.toString(StandardCharsets.UTF_8)).isEmpty();
		JsonNode json = JsonMapper.shared().readTree(out.toString(StandardCharsets.UTF_8));
		assertThat(json.get("schemaVersion").asInt()).isEqualTo(1);

		List<String> order = new ArrayList<>();
		json.get("order").forEach(task -> order.add(task.get("id").asString()));
		// TASK-016 depende da TASK-012, e a TASK-020 da TASK-019
		assertThat(order).contains("TASK-001", "TASK-019", "TASK-020");
		assertThat(order.indexOf("TASK-012")).isLessThan(order.indexOf("TASK-016"));
		assertThat(order.indexOf("TASK-019")).isLessThan(order.indexOf("TASK-020"));
	}

	// Specs próprias: o resultado não pode depender de quais tarefas do repositório ainda estão abertas
	@Test
	@Tag("REQ-013/AC-5")
	void milestoneOptionKeepsOnlyThatMilestone(@TempDir Path repository) throws IOException {
		write(repository, "specs/requirements/REQ-001-exemplo.md", """
				---
				id: REQ-001
				title: Exemplo
				type: functional
				status: approved
				priority: must
				milestone: M2
				depends_on: []
				---

				## Critérios de aceite

				- **AC-1:** Dado algo, quando acontece, então funciona.
				""");
		writeTask(repository, "TASK-001", "done", "[]", "M2");
		writeTask(repository, "TASK-002", "todo", "[TASK-001]", "M2");
		writeTask(repository, "TASK-003", "todo", "[TASK-002]", "M2");
		writeTask(repository, "TASK-004", "todo", "[TASK-003]", "M3");

		int exitCode = run(repository.toString(), "--milestone", "M2");

		assertThat(exitCode).isZero();
		JsonNode json = JsonMapper.shared().readTree(out.toString(StandardCharsets.UTF_8));
		assertThat(json.get("milestone").asString()).isEqualTo("M2");
		assertThat(ids(json.get("order"))).containsExactly("TASK-001", "TASK-002", "TASK-003");
		assertThat(ids(json.get("criticalPath"))).containsExactly("TASK-002", "TASK-003");
	}

	private static List<String> ids(JsonNode tasks) {
		List<String> ids = new ArrayList<>();
		tasks.forEach(task -> ids.add(task.get("id").asString()));
		return ids;
	}

	private static void write(Path repository, String file, String content) throws IOException {
		Path path = repository.resolve(file);
		Files.createDirectories(path.getParent());
		Files.writeString(path, content);
	}

	private static void writeTask(Path repository, String id, String status, String dependsOn, String milestone)
			throws IOException {
		write(repository, "specs/tasks/" + id + "-exemplo.md", """
				---
				id: %s
				title: Exemplo
				status: %s
				implements: [REQ-001]
				covers: []
				depends_on: %s
				milestone: %s
				---
				""".formatted(id, status, dependsOn, milestone));
	}

	@Test
	void wrongArgumentsPrintTheUsage() {
		int exitCode = run("..", "--milestone");

		assertThat(exitCode).isEqualTo(GraphCommand.USAGE_ERROR);
		assertThat(err.toString(StandardCharsets.UTF_8)).startsWith("usage:");
	}

}
