package io.github.raphaelarmando.noisyboy.graph;

import static io.github.raphaelarmando.noisyboy.graph.GraphFixtures.requirement;
import static io.github.raphaelarmando.noisyboy.graph.GraphFixtures.task;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import io.github.raphaelarmando.noisyboy.marker.TestMarker;
import io.github.raphaelarmando.noisyboy.spec.SpecSet;
import io.github.raphaelarmando.noisyboy.spec.Task;
import io.github.raphaelarmando.noisyboy.spec.TaskStatus;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

// Testes e cobertura no grafo
class GraphTestLinksTest {

	private static Task taskCovering(String id, TaskStatus status, String... criteria) {
		Task base = task(id, List.of("REQ-001"), List.of(criteria), List.of());
		return new Task(base.id(), base.title(), status, base.implementsIds(), base.covers(), base.dependsOn(),
				base.milestone(), base.file());
	}

	private static Boolean covered(Graph graph, String criterionId) {
		return graph.nodes().stream().filter(node -> node.id().equals(criterionId)).findFirst().orElseThrow().covered();
	}

	@Test
	@Tag("REQ-005/AC-1")
	void linksEachCriterionToItsTestsWithOneNodePerTest() {
		SpecSet specs = new SpecSet(List.of(requirement("REQ-001", List.of(), "AC-1", "AC-2")), List.of(), List.of());
		List<TestMarker> markers = List.of(new TestMarker("REQ-001/AC-1", "proves", "src/test/java/ATest.java"),
				new TestMarker("REQ-001/AC-2", "proves", "src/test/java/ATest.java"));

		Graph graph = GraphBuilder.build(specs, markers, List.of());

		String testId = "src/test/java/ATest.java#proves";
		assertThat(graph.nodes()).filteredOn(node -> node.type() == NodeType.TEST)
			.containsExactly(new Node(testId, NodeType.TEST, "proves", null, "src/test/java/ATest.java", null, null));
		assertThat(graph.edges()).contains(new Edge("REQ-001/AC-1", testId, EdgeType.TESTED_BY),
				new Edge("REQ-001/AC-2", testId, EdgeType.TESTED_BY));
	}

	@Test
	@Tag("REQ-005/AC-3")
	void aCriterionIsCoveredOnlyWhenEveryTaskThatListsItIsDone() {
		SpecSet specs = new SpecSet(List.of(requirement("REQ-001", List.of(), "AC-1", "AC-2", "AC-3")),
				List.of(taskCovering("TASK-001", TaskStatus.DONE, "REQ-001/AC-1", "REQ-001/AC-2"),
						taskCovering("TASK-002", TaskStatus.TODO, "REQ-001/AC-2")),
				List.of());

		Graph graph = GraphBuilder.build(specs, List.of(), List.of());

		assertThat(covered(graph, "REQ-001/AC-1")).isTrue();
		// Uma das duas tarefas ainda está pendente
		assertThat(covered(graph, "REQ-001/AC-2")).isFalse();
		// Nenhuma tarefa lista este
		assertThat(covered(graph, "REQ-001/AC-3")).isFalse();
	}

	@Test
	@Tag("REQ-005/AC-3")
	void cancelledTasksDoNotCountForCoverage() {
		SpecSet specs = new SpecSet(List.of(requirement("REQ-001", List.of(), "AC-1", "AC-2")),
				List.of(taskCovering("TASK-001", TaskStatus.DONE, "REQ-001/AC-1"),
						taskCovering("TASK-002", TaskStatus.CANCELLED, "REQ-001/AC-1", "REQ-001/AC-2")),
				List.of());

		Graph graph = GraphBuilder.build(specs, List.of(), List.of());

		assertThat(covered(graph, "REQ-001/AC-1")).isTrue();
		assertThat(covered(graph, "REQ-001/AC-2")).isFalse();
	}

}
