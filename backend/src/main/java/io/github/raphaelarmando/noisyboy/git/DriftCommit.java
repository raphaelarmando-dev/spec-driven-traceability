package io.github.raphaelarmando.noisyboy.git;

import java.util.List;

// Um commit que mudou o código depois da spec. Só o nome do autor: o e-mail não sai da máquina.
public record DriftCommit(String commit, String date, String author, String message, List<String> files) {

	public DriftCommit {
		files = List.copyOf(files);
	}

}
