package io.github.raphaelarmando.noisyboy.graph;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import io.github.raphaelarmando.noisyboy.git.GitHistoryReader;
import io.github.raphaelarmando.noisyboy.git.History;
import io.github.raphaelarmando.noisyboy.marker.MarkerSet;
import io.github.raphaelarmando.noisyboy.marker.TestMarkerReader;
import io.github.raphaelarmando.noisyboy.spec.Criterion;
import io.github.raphaelarmando.noisyboy.spec.ReadError;
import io.github.raphaelarmando.noisyboy.spec.SpecReader;
import io.github.raphaelarmando.noisyboy.spec.SpecSet;
import io.github.raphaelarmando.noisyboy.spec.Task;

// Lê specs, testes e histórico de um repositório e monta o grafo.
// O comando "graph" e a API usam esta mesma classe, então os dois mostram sempre o mesmo grafo.
public final class RepositoryGraph {

	private RepositoryGraph() {
	}

	public static GraphResult read(Path folder) {
		SpecSet specs = new SpecReader().read(folder);
		if (specs.hasErrors()) {
			// Sem grafo: um grafo incompleto não pode passar por completo
			return failed(specs.errors().stream().map(ReadError::toString).toList());
		}

		// Os testes só são lidos com as specs certas, senão todo marcador pareceria errado
		MarkerSet tests = new TestMarkerReader().read(folder, criterionIds(specs));
		if (tests.hasErrors()) {
			return failed(tests.errors().stream().map(ReadError::toString).toList());
		}

		History history = new GitHistoryReader().read(folder, taskIds(specs));
		return new GraphResult(GraphBuilder.build(specs, tests.markers(), history.changes()), List.of(),
				history.warnings());
	}

	private static GraphResult failed(List<String> errors) {
		return new GraphResult(null, errors, List.of());
	}

	private static Set<String> taskIds(SpecSet specs) {
		return specs.tasks().stream().map(Task::id).collect(Collectors.toSet());
	}

	private static Set<String> criterionIds(SpecSet specs) {
		return specs.requirements()
			.stream()
			.flatMap(requirement -> requirement.criteria().stream())
			.map(Criterion::fullId)
			.collect(Collectors.toSet());
	}

}
