package io.github.raphaelarmando.noisyboy.graph;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import io.github.raphaelarmando.noisyboy.git.DriftReader;
import io.github.raphaelarmando.noisyboy.git.FileChange;
import io.github.raphaelarmando.noisyboy.git.GitHistoryReader;
import io.github.raphaelarmando.noisyboy.git.History;
import io.github.raphaelarmando.noisyboy.git.TaskFiles;
import io.github.raphaelarmando.noisyboy.marker.MarkerSet;
import io.github.raphaelarmando.noisyboy.marker.TestMarkerReader;
import io.github.raphaelarmando.noisyboy.proof.Proof;
import io.github.raphaelarmando.noisyboy.proof.ProofReader;
import io.github.raphaelarmando.noisyboy.spec.Criterion;
import io.github.raphaelarmando.noisyboy.spec.ReadError;
import io.github.raphaelarmando.noisyboy.spec.Requirement;
import io.github.raphaelarmando.noisyboy.spec.SpecReader;
import io.github.raphaelarmando.noisyboy.spec.SpecSet;
import io.github.raphaelarmando.noisyboy.spec.Task;
import io.github.raphaelarmando.noisyboy.spec.TaskStatus;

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
		Graph graph = GraphBuilder.build(specs, tests.markers(), history.changes());
		graph = GraphBuilder.withDrift(graph, new DriftReader().read(folder, taskFiles(specs, history.changes())));
		Proof proof = new ProofReader().read(folder, tests.markers());
		graph = GraphBuilder.withProof(graph, proof.results());
		List<String> warnings = new ArrayList<>(history.warnings());
		warnings.addAll(proof.warnings());
		graph = graph.withRoot(slashes(folder.toAbsolutePath().normalize()));
		return new GraphResult(graph, List.of(), warnings);
	}

	// Specs e código de cada tarefa. Documentação, imagens e lock files mudam sem mudar o comportamento.
	private static List<TaskFiles> taskFiles(SpecSet specs, List<FileChange> changes) {
		Map<String, String> requirementFiles = specs.requirements()
			.stream()
			.collect(Collectors.toMap(Requirement::id, requirement -> slashes(requirement.file())));
		return specs.tasks().stream().filter(task -> task.status() != TaskStatus.CANCELLED).map(task -> {
			Set<String> own = new HashSet<>();
			own.add(slashes(task.file()));
			task.implementsIds().forEach(id -> own.add(requirementFiles.get(id)));
			Set<String> code = changes.stream()
				.filter(change -> change.taskId().equals(task.id()))
				.map(FileChange::file)
				.filter(RepositoryGraph::isCode)
				.collect(Collectors.toSet());
			return new TaskFiles(task.id(), own, code);
		}).filter(task -> !task.code().isEmpty()).toList();
	}

	private static boolean isCode(String file) {
		return !file.startsWith("specs/") && !file.matches("(?i).*\\.(md|png|jpg|jpeg|gif|svg|webp)")
				&& !file.endsWith("package-lock.json");
	}

	private static String slashes(Path file) {
		return file.toString().replace('\\', '/');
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
