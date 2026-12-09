package io.github.raphaelarmando.noisyboy.graph;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;

import io.github.raphaelarmando.noisyboy.spec.SpecReader;
import io.github.raphaelarmando.noisyboy.spec.SpecSet;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

// Gera o grafo das specs deste repositório. O Maven roda dentro de backend/.
class GraphOwnRepositoryTest {

	@Test
	@Tag("REQ-004/AC-2")
	void buildsTheGraphOfThisRepository() {
		SpecSet specs = new SpecReader().read(Path.of(".."));

		Graph graph = GraphBuilder.build(specs);

		assertThat(graph.nodes()).extracting(Node::id).contains("REQ-003", "REQ-003/AC-1", "TASK-011", "TASK-012");
		assertThat(graph.edges()).contains(new Edge("TASK-011", "REQ-003", EdgeType.IMPLEMENTS),
				new Edge("TASK-012", "TASK-011", EdgeType.DEPENDS_ON));
		assertThat(GraphJson.write(graph)).startsWith("{\n  \"schemaVersion\": 1,");
	}

}
