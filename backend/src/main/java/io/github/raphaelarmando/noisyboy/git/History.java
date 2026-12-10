package io.github.raphaelarmando.noisyboy.git;

import java.util.List;

// O que o histórico do git diz sobre as tarefas. Avisos não impedem a montagem do grafo:
// um commit antigo não pode ser corrigido sem reescrever o histórico.
public record History(List<FileChange> changes, List<String> warnings) {

	public History {
		changes = List.copyOf(changes);
		warnings = List.copyOf(warnings);
	}

	public static History empty() {
		return new History(List.of(), List.of());
	}

}
