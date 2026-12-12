package io.github.raphaelarmando.noisyboy.plan;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

import io.github.raphaelarmando.noisyboy.spec.Task;

// Ordem topológica das tarefas pelo algoritmo de Kahn: entra na fila quem não tem mais dependência pendente.
// A fila é por ID, então no empate vence o menor ID e a saída é sempre a mesma.
public final class TaskOrder {

	private TaskOrder() {
	}

	// Espera specs sem ciclo (o SpecReader já recusa); dependências para fora da lista são ignoradas
	public static List<Task> of(List<Task> tasks) {
		Map<String, Task> byId = new HashMap<>();
		tasks.forEach(task -> byId.put(task.id(), task));

		Map<String, Integer> pending = new HashMap<>();
		Map<String, List<Task>> dependents = new HashMap<>();
		for (Task task : tasks) {
			List<String> known = task.dependsOn().stream().filter(byId::containsKey).distinct().toList();
			pending.put(task.id(), known.size());
			known.forEach(dependency -> dependents.computeIfAbsent(dependency, key -> new ArrayList<>()).add(task));
		}

		PriorityQueue<String> ready = new PriorityQueue<>();
		pending.forEach((id, count) -> {
			if (count == 0) {
				ready.add(id);
			}
		});

		List<Task> order = new ArrayList<>();
		while (!ready.isEmpty()) {
			Task task = byId.get(ready.poll());
			order.add(task);
			for (Task dependent : dependents.getOrDefault(task.id(), List.of())) {
				if (pending.merge(dependent.id(), -1, Integer::sum) == 0) {
					ready.add(dependent.id());
				}
			}
		}

		if (order.size() != tasks.size()) {
			throw new IllegalStateException("depends_on has a cycle");
		}
		return order;
	}

}
