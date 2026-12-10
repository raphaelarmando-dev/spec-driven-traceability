package io.github.raphaelarmando.noisyboy.marker;

import java.util.List;

import io.github.raphaelarmando.noisyboy.spec.ReadError;

// Resultado da busca: os marcadores válidos e os problemas encontrados
public record MarkerSet(List<TestMarker> markers, List<ReadError> errors) {

	public MarkerSet {
		markers = List.copyOf(markers);
		errors = List.copyOf(errors);
	}

	public boolean hasErrors() {
		return !errors.isEmpty();
	}

}
