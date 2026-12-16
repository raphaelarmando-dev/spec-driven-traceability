package io.github.raphaelarmando.noisyboy.graph;

import java.util.List;

import io.github.raphaelarmando.noisyboy.git.DriftCommit;

// Nó do grafo. Os campos que não se aplicam ao tipo ficam null e não aparecem no JSON:
// requisito e tarefa têm title, status e file; critério tem text e covered; teste tem title e file;
// arquivo tem só file.
// drift (tarefa e critério) traz os commits que mudaram o código depois da spec.
public record Node(String id, NodeType type, String title, String status, String file, String text, Boolean covered,
		List<DriftCommit> drift) {

	public Node {
		drift = drift == null || drift.isEmpty() ? null : List.copyOf(drift);
	}

	public Node(String id, NodeType type, String title, String status, String file, String text, Boolean covered) {
		this(id, type, title, status, file, text, covered, null);
	}

	Node withDrift(List<DriftCommit> commits) {
		return new Node(id, type, title, status, file, text, covered, commits);
	}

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
