package io.github.raphaelarmando.noisyboy.graph;

// Tipos de aresta do grafo, com o nome usado no JSON
public enum EdgeType {

	// requisito -> critério
	HAS_CRITERION("has_criterion"),
	// tarefa -> requisito
	IMPLEMENTS("implements"),
	// tarefa -> critério
	COVERS("covers"),
	// tarefa -> arquivo
	CHANGED("changed"),
	// critério -> teste
	TESTED_BY("tested_by"),
	// requisito -> requisito ou tarefa -> tarefa
	DEPENDS_ON("depends_on");

	private final String value;

	EdgeType(String value) {
		this.value = value;
	}

	public String value() {
		return value;
	}

}
