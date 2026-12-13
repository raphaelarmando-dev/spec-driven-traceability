package io.github.raphaelarmando.noisyboy.plan;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;

import io.github.raphaelarmando.noisyboy.graph.Edge;
import io.github.raphaelarmando.noisyboy.graph.EdgeType;
import io.github.raphaelarmando.noisyboy.graph.Graph;
import io.github.raphaelarmando.noisyboy.graph.Node;
import io.github.raphaelarmando.noisyboy.graph.NodeType;

// O que uma mudança num requisito ou num arquivo afeta.
// Busca em largura no grafo: cada nó é visitado uma vez, pelo caminho mais curto.
public record Impact(Node source, List<Affected> affected) {

	public static final int SCHEMA_VERSION = 1;

	// Um item afetado e o caminho de IDs que o liga à origem (a origem é o primeiro, o item é o último)
	public record Affected(Node node, List<String> path) {

		public Affected {
			path = List.copyOf(path);
		}

	}

	public Impact {
		affected = List.copyOf(affected);
	}

	// Só requisito e arquivo têm impacto
	public static boolean supports(Node node) {
		return node.type() == NodeType.REQUIREMENT || node.type() == NodeType.FILE;
	}

	public static Optional<Node> find(Graph graph, String id) {
		return graph.nodes().stream().filter(node -> node.id().equals(id)).findFirst();
	}

	public static Impact of(Graph graph, Node source) {
		if (!supports(source)) {
			throw new IllegalArgumentException("impact works on a requirement or a file: " + source.id());
		}
		Map<String, List<String>> next = neighbours(graph.edges(), source.type() == NodeType.REQUIREMENT);

		// De onde cada nó foi alcançado; serve também para marcar os visitados
		Map<String, String> from = new HashMap<>();
		from.put(source.id(), null);
		Queue<String> queue = new ArrayDeque<>(List.of(source.id()));
		while (!queue.isEmpty()) {
			String current = queue.remove();
			for (String neighbour : next.getOrDefault(current, List.of())) {
				if (!from.containsKey(neighbour)) {
					from.put(neighbour, current);
					queue.add(neighbour);
				}
			}
		}

		// Na ordem dos nós do grafo: requisitos e critérios, tarefas, testes e arquivos
		List<Affected> affected = graph.nodes()
			.stream()
			.filter(node -> !node.id().equals(source.id()) && from.containsKey(node.id()))
			.map(node -> new Affected(node, path(from, node.id())))
			.toList();
		return new Impact(source, affected);
	}

	// Para que lado cada aresta leva. A direção depende da pergunta:
	// do requisito descemos até o código; do arquivo subimos até os requisitos.
	// depends_on fica de fora: a pergunta é o que está ligado a este item, não o que vem depois dele.
	private static Map<String, List<String>> neighbours(List<Edge> edges, boolean fromRequirement) {
		Map<String, List<String>> next = new HashMap<>();
		for (Edge edge : edges) {
			if (edge.type() == EdgeType.DEPENDS_ON) {
				continue;
			}
			if (fromRequirement) {
				switch (edge.type()) {
					case HAS_CRITERION, TESTED_BY, CHANGED -> link(next, edge.from(), edge.to());
					// tarefa -> requisito ou critério: andamos ao contrário
					case IMPLEMENTS, COVERS -> link(next, edge.to(), edge.from());
					case DEPENDS_ON -> {
					}
				}
			}
			else {
				switch (edge.type()) {
					// arquivo -> tarefa, e critério -> requisito: ao contrário
					case CHANGED, HAS_CRITERION -> link(next, edge.to(), edge.from());
					case IMPLEMENTS, COVERS -> link(next, edge.from(), edge.to());
					case TESTED_BY, DEPENDS_ON -> {
					}
				}
			}
		}
		return next;
	}

	private static void link(Map<String, List<String>> next, String from, String to) {
		next.computeIfAbsent(from, key -> new ArrayList<>()).add(to);
	}

	private static List<String> path(Map<String, String> from, String id) {
		List<String> path = new ArrayList<>();
		for (String step = id; step != null; step = from.get(step)) {
			path.add(step);
		}
		return path.reversed();
	}

}
