package io.github.raphaelarmando.noisyboy.graph;

// Tipos de nó do grafo, com o nome usado no JSON
public enum NodeType {

	REQUIREMENT("requirement"), CRITERION("criterion"), TASK("task"), TEST("test"), FILE("file");

	private final String value;

	NodeType(String value) {
		this.value = value;
	}

	public String value() {
		return value;
	}

}
