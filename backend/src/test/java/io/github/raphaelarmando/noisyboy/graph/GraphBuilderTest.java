package io.github.raphaelarmando.noisyboy.graph;

import static io.github.raphaelarmando.noisyboy.graph.GraphFixtures.requirement;
import static io.github.raphaelarmando.noisyboy.graph.GraphFixtures.task;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import io.github.raphaelarmando.noisyboy.spec.SpecSet;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class GraphBuilderTest {

	@Test
	@Tag("REQ-004/AC-4")
	void ordersNodesByIdWithEachRequirementFollowedByItsCriteria() {
		SpecSet specs = new SpecSet(
				List.of(requirement("REQ-002", List.of()), requirement("REQ-001", List.of(), "AC-10", "AC-2", "AC-1")),
				List.of(task("TASK-002", List.of(), List.of(), List.of()),
						task("TASK-001", List.of(), List.of(), List.of())),
				List.of());

		Graph graph = GraphBuilder.build(specs, List.of(), List.of());

		assertThat(graph.nodes()).extracting(Node::id)
			.containsExactly("REQ-001", "REQ-001/AC-1", "REQ-001/AC-2", "REQ-001/AC-10", "REQ-002", "TASK-001",
					"TASK-002");
		assertThat(graph.schemaVersion()).isEqualTo(Graph.SCHEMA_VERSION);
	}

	@Test
	@Tag("REQ-004/AC-2")
	void createsTheFourEdgeTypesFromTheSpecs() {
		SpecSet specs = new SpecSet(
				List.of(requirement("REQ-001", List.of(), "AC-1"), requirement("REQ-002", List.of("REQ-001"))),
				List.of(task("TASK-001", List.of("REQ-001"), List.of("REQ-001/AC-1"), List.of()),
						task("TASK-002", List.of(), List.of(), List.of("TASK-001"))),
				List.of());

		Graph graph = GraphBuilder.build(specs, List.of(), List.of());

		assertThat(graph.edges()).containsExactly(new Edge("REQ-001", "REQ-001/AC-1", EdgeType.HAS_CRITERION),
				new Edge("REQ-002", "REQ-001", EdgeType.DEPENDS_ON),
				new Edge("TASK-001", "REQ-001/AC-1", EdgeType.COVERS),
				new Edge("TASK-001", "REQ-001", EdgeType.IMPLEMENTS),
				new Edge("TASK-002", "TASK-001", EdgeType.DEPENDS_ON));
	}

	@Test
	@Tag("REQ-004/AC-2")
	void leavesOutEdgesToUnknownNodesAndRepeatedEdges() {
		SpecSet specs = new SpecSet(List.of(requirement("REQ-001", List.of(), "AC-1")),
				List.of(task("TASK-001", List.of("REQ-001", "REQ-001", "REQ-999"), List.of("REQ-001/AC-7"),
						List.of())),
				List.of());

		Graph graph = GraphBuilder.build(specs, List.of(), List.of());

		assertThat(graph.edges()).containsExactly(new Edge("REQ-001", "REQ-001/AC-1", EdgeType.HAS_CRITERION),
				new Edge("TASK-001", "REQ-001", EdgeType.IMPLEMENTS));
	}

}
