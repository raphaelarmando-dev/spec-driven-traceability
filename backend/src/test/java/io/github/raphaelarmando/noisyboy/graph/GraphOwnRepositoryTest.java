package io.github.raphaelarmando.noisyboy.graph;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import io.github.raphaelarmando.noisyboy.marker.MarkerSet;
import io.github.raphaelarmando.noisyboy.marker.TestMarkerReader;
import io.github.raphaelarmando.noisyboy.spec.Criterion;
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

		Set<String> criteria = specs.requirements()
			.stream()
			.flatMap(requirement -> requirement.criteria().stream())
			.map(Criterion::fullId)
			.collect(Collectors.toSet());
		MarkerSet tests = new TestMarkerReader().read(Path.of(".."), criteria);

		Graph graph = GraphBuilder.build(specs, tests.markers(), List.of());

		// Nenhum marcador do projeto aponta para um critério que não existe
		assertThat(tests.errors()).isEmpty();
		// Um teste Java e um TypeScript de verdade, ligados aos seus critérios
		assertThat(graph.edges()).contains(new Edge("REQ-003/AC-4",
				"backend/src/test/java/io/github/raphaelarmando/noisyboy/spec/SpecReaderOwnRepositoryTest.java"
						+ "#readsTheSpecsOfThisRepositoryWithoutErrors",
				EdgeType.TESTED_BY),
				new Edge("REQ-001/AC-1", "frontend/src/App.test.tsx#[REQ-001/AC-1] renders the tool name",
						EdgeType.TESTED_BY));
		assertThat(graph.nodes()).extracting(Node::id).contains("REQ-003", "REQ-003/AC-1", "TASK-011", "TASK-012");
		assertThat(graph.edges()).contains(new Edge("TASK-011", "REQ-003", EdgeType.IMPLEMENTS),
				new Edge("TASK-012", "TASK-011", EdgeType.DEPENDS_ON));
		assertThat(GraphJson.write(graph)).startsWith("{\n  \"schemaVersion\": 1,");
	}

}
