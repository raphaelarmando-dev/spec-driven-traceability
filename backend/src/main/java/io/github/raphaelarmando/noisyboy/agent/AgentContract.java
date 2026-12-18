package io.github.raphaelarmando.noisyboy.agent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import io.github.raphaelarmando.noisyboy.graph.Edge;
import io.github.raphaelarmando.noisyboy.graph.EdgeType;
import io.github.raphaelarmando.noisyboy.graph.Graph;
import io.github.raphaelarmando.noisyboy.graph.Node;
import io.github.raphaelarmando.noisyboy.graph.NodeType;

// O que um orquestrador de agentes pergunta ao Noisy Boy (REQ-010). Tudo sai do grafo já montado:
// a ferramenta não executa nada e não chama modelo nenhum.
public final class AgentContract {

	// Sobe só quando o formato muda de um jeito que quebra quem já lê
	public static final int SCHEMA_VERSION = 1;

	private final Graph graph;

	private final Map<String, Node> nodes;

	public AgentContract(Graph graph) {
		this.graph = graph;
		this.nodes = graph.nodes().stream().collect(Collectors.toMap(Node::id, Function.identity()));
	}

	// Critério coberto pela tarefa, com os testes que têm o marcador dele
	public record CriterionContext(Node criterion, List<Node> tests) {
	}

	public record TaskContext(Node task, List<Node> requirements, List<CriterionContext> criteria,
			List<Node> dependencies, List<Node> files) {
	}

	public Optional<TaskContext> context(String taskId) {
		Node task = nodes.get(taskId);
		if (task == null || task.type() != NodeType.TASK) {
			return Optional.empty();
		}
		List<CriterionContext> criteria = targets(taskId, EdgeType.COVERS).stream()
			.map(criterion -> new CriterionContext(criterion, targets(criterion.id(), EdgeType.TESTED_BY)))
			.toList();
		return Optional.of(new TaskContext(task, targets(taskId, EdgeType.IMPLEMENTS), criteria,
				targets(taskId, EdgeType.DEPENDS_ON), targets(taskId, EdgeType.CHANGED)));
	}

	// Um critério coberto pela tarefa e quantos testes têm o marcador dele
	public record CriterionCheck(Node criterion, int tests) {
	}

	// missing: tudo o que impede a tarefa de virar done; vazio quando a entrega está completa
	public record Verification(Node task, List<CriterionCheck> criteria, List<String> missing) {

		public boolean deliverable() {
			return missing.isEmpty();
		}
	}

	public Optional<Verification> verification(String taskId) {
		return context(taskId).map(context -> {
			List<String> missing = new ArrayList<>();
			context.dependencies()
				.stream()
				.filter(dependency -> !"done".equals(dependency.status()))
				.forEach(dependency -> missing.add(dependency.id() + " is not done"));
			List<CriterionCheck> checks = new ArrayList<>();
			for (CriterionContext criterion : context.criteria()) {
				String id = criterion.criterion().id();
				checks.add(new CriterionCheck(criterion.criterion(), criterion.tests().size()));
				if (criterion.tests().isEmpty()) {
					missing.add(id + " has no test with its marker");
				}
				else if ("broken".equals(criterion.criterion().proof())) {
					missing.add(id + " has a failing test");
				}
			}
			return new Verification(context.task(), checks, missing);
		});
	}

	// Tarefas que um agente pode começar: todo, com todas as dependências done
	public List<Node> ready() {
		return graph.nodes()
			.stream()
			.filter(node -> node.type() == NodeType.TASK && "todo".equals(node.status()))
			.filter(node -> targets(node.id(), EdgeType.DEPENDS_ON).stream()
				.allMatch(dependency -> "done".equals(dependency.status())))
			.toList();
	}

	// Nós ligados por arestas do tipo dado que saem de from, na ordem do grafo
	List<Node> targets(String from, EdgeType type) {
		List<Node> found = new ArrayList<>();
		for (Edge edge : graph.edges()) {
			if (edge.type() == type && edge.from().equals(from) && nodes.containsKey(edge.to())) {
				found.add(nodes.get(edge.to()));
			}
		}
		return found;
	}

	Graph graph() {
		return graph;
	}

}
