package io.github.raphaelarmando.noisyboy.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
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

	@Test
	@Tag("REQ-013/AC-5")
	void milestoneOptionKeepsOnlyThatMilestone() {
		int exitCode = run("..", "--milestone", "M2");

		assertThat(exitCode).isZero();
		JsonNode json = JsonMapper.shared().readTree(out.toString(StandardCharsets.UTF_8));
		assertThat(json.get("milestone").asString()).isEqualTo("M2");
		json.get("order").forEach(task -> assertThat(task.get("milestone").asString()).isEqualTo("M2"));
		assertThat(json.get("criticalPath")).isNotEmpty();
	}

	@Test
	void wrongArgumentsPrintTheUsage() {
		int exitCode = run("..", "--milestone");

		assertThat(exitCode).isEqualTo(GraphCommand.USAGE_ERROR);
		assertThat(err.toString(StandardCharsets.UTF_8)).startsWith("usage:");
	}

}
