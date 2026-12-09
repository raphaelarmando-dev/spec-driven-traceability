package io.github.raphaelarmando.noisyboy.spec;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

// Ciclo de vida de uma tarefa (specs/README.md)
public enum TaskStatus {

	TODO, DOING, DONE, BLOCKED, CANCELLED;

	// Como aparece no front matter: em minúsculas
	public String value() {
		return name().toLowerCase(Locale.ROOT);
	}

	static Optional<TaskStatus> fromValue(String value) {
		return Arrays.stream(values()).filter(status -> status.value().equals(value)).findFirst();
	}

}
