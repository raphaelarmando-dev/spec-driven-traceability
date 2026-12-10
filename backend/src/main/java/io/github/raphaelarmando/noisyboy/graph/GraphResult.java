package io.github.raphaelarmando.noisyboy.graph;

import java.util.List;

// Resultado da leitura de um repositório: o grafo, ou os erros que impediram de montá-lo.
// Avisos não impedem o grafo (por exemplo, um commit citando uma tarefa que não existe).
public record GraphResult(Graph graph, List<String> errors, List<String> warnings) {

	public GraphResult {
		errors = List.copyOf(errors);
		warnings = List.copyOf(warnings);
	}

	public boolean hasErrors() {
		return !errors.isEmpty();
	}

}
