package io.github.raphaelarmando.noisyboy.graph;

import static io.github.raphaelarmando.noisyboy.graph.GraphFixtures.requirement;
import static io.github.raphaelarmando.noisyboy.graph.GraphFixtures.task;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import io.github.raphaelarmando.noisyboy.spec.Requirement;
import io.github.raphaelarmando.noisyboy.spec.SpecSet;
import io.github.raphaelarmando.noisyboy.spec.Task;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class GraphJsonTest {

	private static final List<Requirement> REQUIREMENTS = List.of(requirement("REQ-001", List.of(), "AC-1", "AC-2"),
			requirement("REQ-002", List.of("REQ-001"), "AC-1"), requirement("REQ-003", List.of("REQ-002"), "AC-1"));

	private static final List<Task> TASKS = List.of(
			task("TASK-001", List.of("REQ-001"), List.of("REQ-001/AC-1", "REQ-001/AC-2"), List.of()),
			task("TASK-002", List.of("REQ-002"), List.of("REQ-002/AC-1"), List.of("TASK-001")),
			task("TASK-003", List.of("REQ-003"), List.of("REQ-003/AC-1"), List.of("TASK-002")));

	private static String json(List<Requirement> requirements, List<Task> tasks) {
		return GraphJson.write(GraphBuilder.build(new SpecSet(requirements, tasks, List.of()), List.of(), List.of()));
	}

	@Test
	@Tag("REQ-004/AC-2")
	void hasSchemaVersionAndTheRequiredFieldsInEveryNodeAndEdge() {
		JsonNode root = JsonMapper.shared().readTree(json(REQUIREMENTS, TASKS));

		assertThat(root.path("schemaVersion").isInt()).isTrue();
		assertThat(root.path("schemaVersion").intValue()).isEqualTo(Graph.SCHEMA_VERSION);
		assertThat(root.path("nodes").size()).isEqualTo(10);
		assertThat(root.path("edges").size()).isEqualTo(15);
		root.path("nodes").forEach(node -> {
			assertThat(node.path("id").isString()).as("node id in %s", node).isTrue();
			assertThat(node.path("type").isString()).as("node type in %s", node).isTrue();
		});
		root.path("edges").forEach(edge -> {
			assertThat(edge.path("from").isString()).as("edge from in %s", edge).isTrue();
			assertThat(edge.path("to").isString()).as("edge to in %s", edge).isTrue();
			assertThat(edge.path("type").isString()).as("edge type in %s", edge).isTrue();
		});
	}

	@Test
	@Tag("REQ-004/AC-2")
	void writesOnlyTheFieldsThatApplyToEachNodeType() {
		JsonNode nodes = JsonMapper.shared().readTree(json(REQUIREMENTS, TASKS)).path("nodes");

		JsonNode requirement = nodes.get(0);
		assertThat(requirement.propertyNames()).containsExactly("id", "type", "title", "status", "file");
		assertThat(requirement.path("file").stringValue()).isEqualTo("specs/requirements/REQ-001-x.md");

		JsonNode criterion = nodes.get(1);
		assertThat(criterion.propertyNames()).containsExactly("id", "type", "text", "covered");
		assertThat(criterion.path("id").stringValue()).isEqualTo("REQ-001/AC-1");
	}

	@Test
	@Tag("REQ-004/AC-4")
	void sameSpecsGiveTheSameTextWhateverTheInputOrder() {
		String first = json(REQUIREMENTS, TASKS);

		// Mesma entrada em outra ordem: semente fixa, para o teste repetir sempre igual
		List<Requirement> requirements = new ArrayList<>(REQUIREMENTS);
		List<Task> tasks = new ArrayList<>(TASKS);
		Collections.shuffle(requirements, new Random(42));
		Collections.shuffle(tasks, new Random(42));

		assertThat(json(REQUIREMENTS, TASKS)).isEqualTo(first);
		assertThat(json(requirements, tasks)).isEqualTo(first);
		assertThat(first).doesNotContain("\r");
	}

}
