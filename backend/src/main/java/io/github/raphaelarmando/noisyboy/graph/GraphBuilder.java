package io.github.raphaelarmando.noisyboy.graph;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

import io.github.raphaelarmando.noisyboy.git.DriftCommit;
import io.github.raphaelarmando.noisyboy.git.FileChange;
import io.github.raphaelarmando.noisyboy.marker.TestMarker;
import io.github.raphaelarmando.noisyboy.proof.TestResult;
import io.github.raphaelarmando.noisyboy.spec.Criterion;
import io.github.raphaelarmando.noisyboy.spec.Requirement;
import io.github.raphaelarmando.noisyboy.spec.SpecSet;
import io.github.raphaelarmando.noisyboy.spec.Task;
import io.github.raphaelarmando.noisyboy.spec.TaskStatus;

// Monta o grafo a partir das specs lidas. A ordem do resultado não depende da ordem da entrada,
// para a mesma entrada gerar sempre o mesmo JSON.
public final class GraphBuilder {

	// Critérios em ordem numérica: AC-2 antes de AC-10
	private static final Comparator<Criterion> CRITERION_ORDER = Comparator
		.comparingInt(criterion -> Integer.parseInt(criterion.id().substring("AC-".length())));

	private GraphBuilder() {
	}

	// Marca as tarefas com drift e os critérios que elas cobrem
	public static Graph withDrift(Graph graph, Map<String, List<DriftCommit>> drift) {
		if (drift.isEmpty()) {
			return graph;
		}
		Map<String, Map<String, DriftCommit>> byNode = new TreeMap<>();
		drift.forEach((task, commits) -> {
			List<String> affected = new ArrayList<>(List.of(task));
			graph.edges()
				.stream()
				.filter(edge -> edge.type() == EdgeType.COVERS && edge.from().equals(task))
				.forEach(edge -> affected.add(edge.to()));
			affected.forEach(id -> commits.forEach(
					commit -> byNode.computeIfAbsent(id, key -> new LinkedHashMap<>()).put(commit.commit(), commit)));
		});
		List<Node> nodes = graph.nodes()
			.stream()
			.map(node -> byNode.containsKey(node.id()) ? node.withDrift(newestFirst(byNode.get(node.id()))) : node)
			.toList();
		return new Graph(graph.schemaVersion(), graph.root(), nodes, graph.edges());
	}

	// Provado: tem teste e todos passaram. Quebrado: algum falhou. O resto é promessa sem prova.
	public static Graph withProof(Graph graph, Map<String, TestResult> results) {
		if (results.isEmpty()) {
			return graph;
		}
		List<Node> nodes = graph.nodes().stream().map(node -> {
			if (node.type() == NodeType.TEST) {
				return node.withResult(results.getOrDefault(node.id(), TestResult.NOT_RUN).value());
			}
			if (node.type() != NodeType.CRITERION) {
				return node;
			}
			List<TestResult> own = graph.edges()
				.stream()
				.filter(edge -> edge.type() == EdgeType.TESTED_BY && edge.from().equals(node.id()))
				.map(edge -> results.getOrDefault(edge.to(), TestResult.NOT_RUN))
				.toList();
			return node.withProof(proofOf(own));
		}).toList();
		return new Graph(graph.schemaVersion(), graph.root(), nodes, graph.edges());
	}

	private static String proofOf(List<TestResult> results) {
		if (results.contains(TestResult.FAILED)) {
			return "broken";
		}
		boolean proven = !results.isEmpty() && results.stream().allMatch(result -> result == TestResult.PASSED);
		return proven ? "proven" : "unproven";
	}

	private static List<DriftCommit> newestFirst(Map<String, DriftCommit> commits) {
		return commits.values()
			.stream()
			.sorted(Comparator.comparing(DriftCommit::date).reversed().thenComparing(DriftCommit::commit))
			.toList();
	}

	public static Graph build(SpecSet specs, List<TestMarker> markers, List<FileChange> changes) {
		List<Requirement> requirements = specs.requirements()
			.stream()
			.sorted(Comparator.comparing(Requirement::id))
			.toList();
		List<Task> tasks = specs.tasks().stream().sorted(Comparator.comparing(Task::id)).toList();

		// Nós: cada requisito seguido dos seus critérios, depois as tarefas, os testes e os arquivos
		List<Node> nodes = new ArrayList<>();
		for (Requirement requirement : requirements) {
			nodes.add(Node.spec(requirement.id(), NodeType.REQUIREMENT, requirement.title(),
					requirement.status().value(), slashes(requirement.file())));
			requirement.criteria()
				.stream()
				.sorted(CRITERION_ORDER)
				.forEach(criterion -> nodes.add(
						Node.criterion(criterion.fullId(), criterion.text(), isCovered(criterion.fullId(), tasks))));
		}
		for (Task task : tasks) {
			nodes.add(Node.spec(task.id(), NodeType.TASK, task.title(), task.status().value(), slashes(task.file())));
		}
		// Um nó por teste, mesmo que ele prove vários critérios
		Map<String, Node> tests = new TreeMap<>();
		markers.forEach(marker -> tests.putIfAbsent(testId(marker),
				Node.test(testId(marker), marker.testName(), marker.file()).withLine(marker.line())));
		nodes.addAll(tests.values());
		// Um nó por arquivo, mesmo que várias tarefas tenham mexido nele
		changes.stream()
			.map(FileChange::file)
			.collect(Collectors.toCollection(TreeSet::new))
			.forEach(file -> nodes.add(Node.file(file)));

		// Arestas: só entre nós que existem. Referência quebrada já é erro de leitura, não vira aresta solta.
		Set<String> nodeIds = new HashSet<>();
		nodes.forEach(node -> nodeIds.add(node.id()));
		List<Edge> edges = new ArrayList<>();
		for (Requirement requirement : requirements) {
			requirement.criteria()
				.forEach(criterion -> edges.add(new Edge(requirement.id(), criterion.fullId(), EdgeType.HAS_CRITERION)));
			requirement.dependsOn().forEach(ref -> edges.add(new Edge(requirement.id(), ref, EdgeType.DEPENDS_ON)));
		}
		for (Task task : tasks) {
			task.implementsIds().forEach(ref -> edges.add(new Edge(task.id(), ref, EdgeType.IMPLEMENTS)));
			task.covers().forEach(ref -> edges.add(new Edge(task.id(), ref, EdgeType.COVERS)));
			task.dependsOn().forEach(ref -> edges.add(new Edge(task.id(), ref, EdgeType.DEPENDS_ON)));
		}

		markers.forEach(
				marker -> edges.add(new Edge(marker.criterionId(), testId(marker), EdgeType.TESTED_BY)));

		changes.forEach(change -> edges.add(new Edge(change.taskId(), change.file(), EdgeType.CHANGED)));

		List<Edge> validEdges = edges.stream()
			.filter(edge -> nodeIds.contains(edge.from()) && nodeIds.contains(edge.to()))
			.distinct()
			.sorted(Edge.ORDER)
			.toList();
		return new Graph(Graph.SCHEMA_VERSION, nodes, validEdges);
	}

	// Regra do specs/README.md: coberto quando todas as tarefas que listam o critério estão done.
	// Tarefa cancelada não conta; critério que nenhuma tarefa lista não está coberto.
	private static boolean isCovered(String criterionId, List<Task> tasks) {
		List<Task> listing = tasks.stream()
			.filter(task -> task.covers().contains(criterionId))
			.filter(task -> task.status() != TaskStatus.CANCELLED)
			.toList();
		return !listing.isEmpty() && listing.stream().allMatch(task -> task.status() == TaskStatus.DONE);
	}

	private static String testId(TestMarker marker) {
		return marker.file() + "#" + marker.testName();
	}

	// Caminho com "/" em qualquer sistema, para o JSON ser igual no Windows e no Linux
	private static String slashes(Path file) {
		return file == null ? null : file.toString().replace('\\', '/');
	}

}
