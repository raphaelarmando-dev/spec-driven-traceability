package io.github.raphaelarmando.noisyboy.graph;

import java.util.List;

// Grafo de rastreabilidade: nós e arestas já na ordem em que vão para o JSON
public record Graph(int schemaVersion, List<Node> nodes, List<Edge> edges) {

	// Sobe só quando o formato muda de um jeito que quebra quem já lê o JSON
	public static final int SCHEMA_VERSION = 1;

	public Graph {
		nodes = List.copyOf(nodes);
		edges = List.copyOf(edges);
	}

}
