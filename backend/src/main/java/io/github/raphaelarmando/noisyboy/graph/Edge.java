package io.github.raphaelarmando.noisyboy.graph;

import java.util.Comparator;

// Aresta do grafo: de um nó para outro, com o tipo da ligação
public record Edge(String from, String to, EdgeType type) {

	// Ordem fixa das arestas no JSON: from, depois type, depois to
	static final Comparator<Edge> ORDER = Comparator.comparing(Edge::from)
		.thenComparing(edge -> edge.type().value())
		.thenComparing(Edge::to);

}
