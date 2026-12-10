package io.github.raphaelarmando.noisyboy.graph;

import static io.github.raphaelarmando.noisyboy.graph.GraphFixtures.task;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import io.github.raphaelarmando.noisyboy.git.FileChange;
import io.github.raphaelarmando.noisyboy.spec.SpecSet;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

// Arquivos no grafo
class GraphFileLinksTest {

	@Test
	@Tag("REQ-006/AC-1")
	void linksEachTaskToItsFilesWithOneNodePerFile() {
		SpecSet specs = new SpecSet(List.of(), List.of(task("TASK-001", List.of(), List.of(), List.of()),
				task("TASK-002", List.of(), List.of(), List.of())), List.of());
		List<FileChange> changes = List.of(new FileChange("TASK-002", "src/B.java"),
				new FileChange("TASK-002", "src/A.java"), new FileChange("TASK-001", "src/A.java"));

		Graph graph = GraphBuilder.build(specs, List.of(), changes);

		assertThat(graph.nodes()).filteredOn(node -> node.type() == NodeType.FILE)
			.extracting(Node::id)
			.containsExactly("src/A.java", "src/B.java");
		assertThat(graph.edges()).containsExactly(new Edge("TASK-001", "src/A.java", EdgeType.CHANGED),
				new Edge("TASK-002", "src/A.java", EdgeType.CHANGED),
				new Edge("TASK-002", "src/B.java", EdgeType.CHANGED));
	}

}
