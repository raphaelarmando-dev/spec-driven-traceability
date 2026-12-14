package io.github.raphaelarmando.noisyboy.plan;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import io.github.raphaelarmando.noisyboy.graph.Edge;
import io.github.raphaelarmando.noisyboy.graph.EdgeType;
import io.github.raphaelarmando.noisyboy.graph.Graph;
import io.github.raphaelarmando.noisyboy.graph.Node;
import io.github.raphaelarmando.noisyboy.graph.NodeType;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

// Impacto sobre um grafo pequeno montado no teste.
// TASK-001 cobre o AC-1 do REQ-001 e mudou Reader.java; TASK-002 é de outro requisito e mudou o mesmo arquivo.
class ImpactTest {

	private static final Graph GRAPH = new Graph(1,
			List.of(node("REQ-001", NodeType.REQUIREMENT), node("REQ-001/AC-1", NodeType.CRITERION),
					node("REQ-002", NodeType.REQUIREMENT), node("REQ-002/AC-1", NodeType.CRITERION),
					node("TASK-001", NodeType.TASK), node("TASK-002", NodeType.TASK),
					node("ReaderTest.java#reads", NodeType.TEST), node("Reader.java", NodeType.FILE),
					node("Other.java", NodeType.FILE)),
			List.of(new Edge("REQ-001", "REQ-001/AC-1", EdgeType.HAS_CRITERION),
					new Edge("REQ-002", "REQ-001", EdgeType.DEPENDS_ON),
					new Edge("REQ-002", "REQ-002/AC-1", EdgeType.HAS_CRITERION),
					new Edge("REQ-001/AC-1", "ReaderTest.java#reads", EdgeType.TESTED_BY),
					new Edge("TASK-001", "REQ-001", EdgeType.IMPLEMENTS),
					new Edge("TASK-001", "REQ-001/AC-1", EdgeType.COVERS),
					new Edge("TASK-001", "Reader.java", EdgeType.CHANGED),
					new Edge("TASK-002", "REQ-002/AC-1", EdgeType.COVERS),
					new Edge("TASK-002", "Other.java", EdgeType.CHANGED),
					new Edge("TASK-002", "Reader.java", EdgeType.CHANGED)));

	private static Node node(String id, NodeType type) {
		return new Node(id, type, null, null, null, null, null);
	}

	private static Impact impactOf(String id) {
		return Impact.of(GRAPH, Impact.find(GRAPH, id).orElseThrow());
	}

	private static List<String> ids(Impact impact) {
		return impact.affected().stream().map(item -> item.node().id()).toList();
	}

	private static List<String> pathTo(Impact impact, String id) {
		return impact.affected().stream().filter(item -> item.node().id().equals(id)).findFirst().orElseThrow().path();
	}

	// O REQ-002 depende do REQ-001, mas depends_on fica de fora do impacto
	@Test
	@Tag("REQ-013/AC-1")
	void requirementReachesItsCriteriaTasksTestsAndFiles() {
		Impact impact = impactOf("REQ-001");

		assertThat(ids(impact)).containsExactly("REQ-001/AC-1", "TASK-001", "ReaderTest.java#reads", "Reader.java");
		assertThat(pathTo(impact, "ReaderTest.java#reads")).containsExactly("REQ-001", "REQ-001/AC-1",
				"ReaderTest.java#reads");
	}

	// TASK-001 é alcançada pelo requisito (implements) e pelo critério (covers): aparece uma vez, pelo mais curto
	@Test
	@Tag("REQ-013/AC-1")
	void aNodeReachableByTwoPathsAppearsOnceWithTheShortest() {
		Impact impact = impactOf("REQ-001");

		assertThat(pathTo(impact, "TASK-001")).containsExactly("REQ-001", "TASK-001");
		assertThat(pathTo(impact, "Reader.java")).containsExactly("REQ-001", "TASK-001", "Reader.java");
	}

	@Test
	@Tag("REQ-013/AC-2")
	void fileReachesTheTasksThatChangedItAndTheRequirementsAtRisk() {
		Impact impact = impactOf("Reader.java");

		assertThat(ids(impact)).containsExactly("REQ-001", "REQ-001/AC-1", "REQ-002", "REQ-002/AC-1", "TASK-001",
				"TASK-002");
		// Subindo pelo arquivo, o outro arquivo da mesma tarefa não entra
		assertThat(ids(impact)).doesNotContain("Other.java");
		assertThat(pathTo(impact, "REQ-002")).containsExactly("Reader.java", "TASK-002", "REQ-002/AC-1", "REQ-002");
	}

	@Test
	void onlyRequirementsAndFilesHaveImpact() {
		assertThatThrownBy(() -> impactOf("TASK-001")).isInstanceOf(IllegalArgumentException.class);
	}

}
