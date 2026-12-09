package io.github.raphaelarmando.noisyboy.spec;

// Arquivo que não dá para ler como spec (sem front matter ou com YAML quebrado)
class SpecFormatException extends Exception {

	SpecFormatException(String message) {
		super(message);
	}

}
