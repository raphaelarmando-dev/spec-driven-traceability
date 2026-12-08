package io.github.raphaelarmando.noisyboy.spec;

import java.nio.file.Path;

// Problema encontrado numa spec. O arquivo é relativo à raiz do repositório.
public record ReadError(Path file, String message) {

	@Override
	public String toString() {
		return file.toString().replace('\\', '/') + ": " + message;
	}

}
