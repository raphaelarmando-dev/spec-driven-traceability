package io.github.raphaelarmando.noisyboy.agent;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import io.github.raphaelarmando.noisyboy.graph.Edge;
import io.github.raphaelarmando.noisyboy.graph.EdgeType;
import io.github.raphaelarmando.noisyboy.graph.Graph;
import io.github.raphaelarmando.noisyboy.graph.Node;
import io.github.raphaelarmando.noisyboy.graph.NodeType;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

// Grafo pequeno montado à mão: TASK-2 depende da TASK-1 (done), cobre AC-1 e tem um arquivo
class AgentContractTest {

	private static Node node(String id, NodeType type, String title, String status, String file, String text,
			Boolean covered) {
		return new Node(id, type, title, status, file, text, covered);
	}

	private static final List<Node> NODES = List.of(node("REQ-001", NodeType.REQUIREMENT, "Req", "approved", "r.md", null, null),
			node("REQ-001/AC-1", NodeType.CRITERION, null, null, null, "texto", false),
			node("TASK-001", NodeType.TASK, "Primeira", "done", "t1.md", null, null),
			node("TASK-002", NodeType.TASK, "Segunda", "todo", "t2.md", null, null),
			node("TASK-003", NodeType.TASK, "Terceira", "todo", "t3.md", null, null),
			node("TASK-004", NodeType.TASK, "Quarta", "todo", "t4.md", null, null),
			node("T.java#works", NodeType.TEST, "works", null, "T.java", null, null),
			node("src/A.java", NodeType.FILE, null, null, "src/A.java", null, null));

	private static final List<Edge> EDGES = List.of(new Edge("TASK-002", "REQ-001", EdgeType.IMPLEMENTS),
			new Edge("TASK-002", "REQ-001/AC-1", EdgeType.COVERS), new Edge("TASK-002", "TASK-001", EdgeType.DEPENDS_ON),
			new Edge("TASK-002", "src/A.java", EdgeType.CHANGED),
			new Edge("REQ-001/AC-1", "T.java#works", EdgeType.TESTED_BY),
			new Edge("TASK-003", "TASK-002", EdgeType.DEPENDS_ON));

	private final AgentContract contract = new AgentContract(new Graph(Graph.SCHEMA_VERSION, NODES, EDGES));

	@Test
	@Tag("REQ-010/AC-1")
	void contextHasRequirementsCriteriaTestsDependenciesAndFiles() throws Exception {
		JsonNode json = new JsonMapper().readTree(AgentJson.context(contract.context("TASK-002").orElseThrow()));

		assertThat(json.path("task").path("id").asString()).isEqualTo("TASK-002");
		assertThat(json.path("requirements").get(0).path("id").asString()).isEqualTo("REQ-001");
		assertThat(json.path("criteria").get(0).path("tests").get(0).path("id").asString()).isEqualTo("T.java#works");
		assertThat(json.path("dependencies").get(0).path("done").asBoolean()).isTrue();
		assertThat(json.path("files").get(0).asString()).isEqualTo("src/A.java");
		assertThat(contract.context("TASK-999")).isEmpty();
		assertThat(contract.context("REQ-001")).isEmpty();
	}

	@Test
	@Tag("REQ-010/AC-2")
	void verificationListsWhatBlocksTheTask() throws Exception {
		// TASK-002: dependência done e o AC-1 tem teste, então a entrega está completa
		assertThat(contract.verification("TASK-002").orElseThrow().deliverable()).isTrue();

		// TASK-005 depende da TASK-003 (todo) e cobre o AC-2, que não tem teste
		List<Node> nodes = new java.util.ArrayList<>(NODES);
		nodes.add(node("REQ-001/AC-2", NodeType.CRITERION, null, null, null, "outro", false));
		nodes.add(node("TASK-005", NodeType.TASK, "Quinta", "todo", "t5.md", null, null));
		List<Edge> edges = new java.util.ArrayList<>(EDGES);
		edges.add(new Edge("TASK-005", "REQ-001/AC-2", EdgeType.COVERS));
		edges.add(new Edge("TASK-005", "TASK-003", EdgeType.DEPENDS_ON));

		AgentContract.Verification verification = new AgentContract(new Graph(Graph.SCHEMA_VERSION, nodes, edges))
			.verification("TASK-005")
			.orElseThrow();

		assertThat(verification.deliverable()).isFalse();
		assertThat(verification.missing()).containsExactly("TASK-003 is not done",
				"REQ-001/AC-2 has no test with its marker");
		JsonNode json = new JsonMapper().readTree(AgentJson.verification(verification));
		assertThat(json.path("criteria").get(0).path("hasTest").asBoolean()).isFalse();
		assertThat(json.path("deliverable").asBoolean()).isFalse();
	}

	@Test
	@Tag("REQ-010/AC-3")
	void readyListsOnlyTodoTasksWhoseDependenciesAreDone() {
		// TASK-002 (dependência done) e TASK-004 (sem dependência); a TASK-003 espera a TASK-002; a TASK-001 já está done
		assertThat(contract.ready()).extracting(Node::id).containsExactly("TASK-002", "TASK-004");
	}

	@Test
	@Tag("REQ-010/AC-4")
	void everyAnswerCarriesTheSchemaVersion() throws Exception {
		JsonMapper mapper = new JsonMapper();

		assertThat(mapper.readTree(AgentJson.ready(contract.ready())).path("schemaVersion").asInt()).isEqualTo(1);
		assertThat(mapper.readTree(AgentJson.context(contract.context("TASK-002").orElseThrow()))
			.path("schemaVersion")
			.asInt()).isEqualTo(1);
	}

}
