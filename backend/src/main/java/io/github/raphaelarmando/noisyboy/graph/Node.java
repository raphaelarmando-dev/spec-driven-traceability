package io.github.raphaelarmando.noisyboy.graph;

// Nó do grafo. Os campos que não se aplicam ao tipo ficam null e não aparecem no JSON:
// requisito e tarefa têm title, status e file; critério tem text e covered; teste tem title e file;
// arquivo tem só file.
public record Node(String id, NodeType type, String title, String status, String file, String text, Boolean covered) {

	static Node spec(String id, NodeType type, String title, String status, String file) {
		return new Node(id, type, title, status, file, null, null);
	}

	static Node criterion(String id, String text, boolean covered) {
		return new Node(id, NodeType.CRITERION, null, null, null, text, covered);
	}

	static Node test(String id, String name, String file) {
		return new Node(id, NodeType.TEST, name, null, file, null, null);
	}

	// O próprio caminho serve de id
	static Node file(String path) {
		return new Node(path, NodeType.FILE, null, null, path, null, null);
	}

}
