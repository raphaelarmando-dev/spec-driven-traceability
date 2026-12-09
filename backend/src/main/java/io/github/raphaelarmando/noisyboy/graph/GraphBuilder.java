package io.github.raphaelarmando.noisyboy.graph;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import io.github.raphaelarmando.noisyboy.spec.Criterion;
import io.github.raphaelarmando.noisyboy.spec.Requirement;
import io.github.raphaelarmando.noisyboy.spec.SpecSet;
import io.github.raphaelarmando.noisyboy.spec.Task;

// Monta o grafo a partir das specs lidas. A ordem do resultado não depende da ordem da entrada,
// para a mesma entrada gerar sempre o mesmo JSON.
public final class GraphBuilder {

	// Critérios em ordem numérica: AC-2 antes de AC-10
	private static final Comparator<Criterion> CRITERION_ORDER = Comparator
		.comparingInt(criterion -> Integer.parseInt(criterion.id().substring("AC-".length())));

	private GraphBuilder() {
	}

	public static Graph build(SpecSet specs) {
		List<Requirement> requirements = specs.requirements()
			.stream()
			.sorted(Comparator.comparing(Requirement::id))
			.toList();
		List<Task> tasks = specs.tasks().stream().sorted(Comparator.comparing(Task::id)).toList();

		// Nós: cada requisito seguido dos seus critérios, depois as tarefas
		List<Node> nodes = new ArrayList<>();
		for (Requirement requirement : requirements) {
			nodes.add(Node.spec(requirement.id(), NodeType.REQUIREMENT, requirement.title(),
					requirement.status().value(), slashes(requirement.file())));
			requirement.criteria()
				.stream()
				.sorted(CRITERION_ORDER)
				.forEach(criterion -> nodes.add(Node.criterion(criterion.fullId(), criterion.text())));
		}
		for (Task task : tasks) {
			nodes.add(Node.spec(task.id(), NodeType.TASK, task.title(), task.status().value(), slashes(task.file())));
		}

		// Arestas: só entre nós que existem. Referência quebrada já é erro de leitura, não vira aresta solta.
		Set<String> nodeIds = new HashSet<>();
		nodes.forEach(node -> nodeIds.add(node.id()));
		List<Edge> edges = new ArrayList<>();
		for (Requirement requirement : requirements) {
			requirement.criteria()
				.forEach(criterion -> edges.add(new Edge(requirement.id(), criterion.fullId(), EdgeType.HAS_CRITERION)));
			requirement.dependsOn().forEach(ref -> edges.add(new Edge(requirement.id(), ref, EdgeType.DEPENDS_ON)));
		}
		for (Task task : tasks) {
			task.implementsIds().forEach(ref -> edges.add(new Edge(task.id(), ref, EdgeType.IMPLEMENTS)));
			task.covers().forEach(ref -> edges.add(new Edge(task.id(), ref, EdgeType.COVERS)));
			task.dependsOn().forEach(ref -> edges.add(new Edge(task.id(), ref, EdgeType.DEPENDS_ON)));
		}

		List<Edge> validEdges = edges.stream()
			.filter(edge -> nodeIds.contains(edge.to()))
			.distinct()
			.sorted(Edge.ORDER)
			.toList();
		return new Graph(Graph.SCHEMA_VERSION, nodes, validEdges);
	}

	// Caminho com "/" em qualquer sistema, para o JSON ser igual no Windows e no Linux
	private static String slashes(Path file) {
		return file == null ? null : file.toString().replace('\\', '/');
	}

}
