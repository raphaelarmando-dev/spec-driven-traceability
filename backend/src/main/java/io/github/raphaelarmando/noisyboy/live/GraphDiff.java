package io.github.raphaelarmando.noisyboy.live;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import io.github.raphaelarmando.noisyboy.graph.Graph;
import io.github.raphaelarmando.noisyboy.graph.Node;

// O que mudou de um grafo para o outro, por ID de nó
public record GraphDiff(List<String> added, List<String> removed, List<String> changed) {

	public static GraphDiff between(Graph before, Graph after) {
		Map<String, Node> old = before.nodes().stream().collect(Collectors.toMap(Node::id, Function.identity()));
		Map<String, Node> now = after.nodes().stream().collect(Collectors.toMap(Node::id, Function.identity()));
		return new GraphDiff(now.keySet().stream().filter(id -> !old.containsKey(id)).sorted().toList(),
				old.keySet().stream().filter(id -> !now.containsKey(id)).sorted().toList(),
				now.keySet().stream().filter(id -> old.containsKey(id) && !old.get(id).equals(now.get(id))).sorted().toList());
	}

	public boolean isEmpty() {
		return added.isEmpty() && removed.isEmpty() && changed.isEmpty();
	}

}
