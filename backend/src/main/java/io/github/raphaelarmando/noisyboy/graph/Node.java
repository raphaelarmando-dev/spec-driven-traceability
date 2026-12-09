package io.github.raphaelarmando.noisyboy.graph;

// Nó do grafo. Os campos que não se aplicam ao tipo ficam null e não aparecem no JSON:
// requisito e tarefa têm title, status e file; critério tem text.
public record Node(String id, NodeType type, String title, String status, String file, String text) {

	static Node spec(String id, NodeType type, String title, String status, String file) {
		return new Node(id, type, title, status, file, null);
	}

	static Node criterion(String id, String text) {
		return new Node(id, NodeType.CRITERION, null, null, null, text);
	}

}
