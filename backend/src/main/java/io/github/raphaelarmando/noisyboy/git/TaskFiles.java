package io.github.raphaelarmando.noisyboy.git;

import java.util.Set;

// Os arquivos de uma tarefa: as specs dela (tarefa e requisitos) e o código que os commits dela mudaram
public record TaskFiles(String taskId, Set<String> specs, Set<String> code) {

	public TaskFiles {
		specs = Set.copyOf(specs);
		code = Set.copyOf(code);
	}

}
