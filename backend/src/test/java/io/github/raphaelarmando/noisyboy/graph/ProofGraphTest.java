package io.github.raphaelarmando.noisyboy.graph;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import io.github.raphaelarmando.noisyboy.proof.TestResult;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class ProofGraphTest {

	@Test
	@Tag("REQ-012/AC-2")
	void aCriterionIsProvenBrokenOrUnproven() {
		Graph graph = new Graph(Graph.SCHEMA_VERSION,
				List.of(Node.criterion("c1", "a", true), Node.criterion("c2", "b", true),
						Node.criterion("c3", "c", true), Node.test("ok", "ok", "T.java"),
						Node.test("bad", "bad", "T.java")),
				List.of(new Edge("c1", "ok", EdgeType.TESTED_BY), new Edge("c2", "ok", EdgeType.TESTED_BY),
						new Edge("c2", "bad", EdgeType.TESTED_BY)));

		Graph result = GraphBuilder.withProof(graph, Map.of("ok", TestResult.PASSED, "bad", TestResult.FAILED));

		assertThat(result.nodes()
			.stream()
			.filter(node -> node.type() == NodeType.CRITERION)
			.collect(Collectors.toMap(Node::id, Node::proof)))
			.containsExactlyInAnyOrderEntriesOf(Map.of("c1", "proven", "c2", "broken", "c3", "unproven"));
	}

}
