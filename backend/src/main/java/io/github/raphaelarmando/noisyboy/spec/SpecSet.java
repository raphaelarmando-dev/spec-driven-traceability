package io.github.raphaelarmando.noisyboy.spec;

import java.util.List;

// Resultado da leitura: o que foi lido e os problemas encontrados
public record SpecSet(List<Requirement> requirements, List<Task> tasks, List<ReadError> errors) {

	public SpecSet {
		requirements = List.copyOf(requirements);
		tasks = List.copyOf(tasks);
		errors = List.copyOf(errors);
	}

	public boolean hasErrors() {
		return !errors.isEmpty();
	}

}
