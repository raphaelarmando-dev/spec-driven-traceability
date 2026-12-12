package io.github.raphaelarmando.noisyboy.plan;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.github.raphaelarmando.noisyboy.spec.Task;
import io.github.raphaelarmando.noisyboy.spec.TaskStatus;

// Caminho crítico: a maior cadeia de dependências entre as tarefas ainda abertas.
// Percorre a ordem topológica guardando, para cada tarefa, o tamanho da maior cadeia que termina nela
// e de qual dependência ela veio (programação dinâmica num grafo sem ciclos).
public final class CriticalPath {

	private CriticalPath() {
	}

	// milestone nulo considera todos os marcos
	public static List<Task> of(List<Task> tasks, String milestone) {
		List<Task> open = tasks.stream()
			.filter(task -> task.status() != TaskStatus.DONE && task.status() != TaskStatus.CANCELLED)
			.filter(task -> milestone == null || milestone.equals(task.milestone()))
			.toList();

		Map<String, Integer> length = new HashMap<>();
		Map<String, Task> previous = new HashMap<>();
		Map<String, Task> byId = new HashMap<>();
		open.forEach(task -> byId.put(task.id(), task));

		Task end = null;
		for (Task task : TaskOrder.of(open)) {
			int best = 0;
			Task from = null;
			// Dependências em ordem de ID: no empate fica a de menor ID
			for (String dependency : task.dependsOn().stream().sorted().toList()) {
				Integer candidate = length.get(dependency);
				if (candidate != null && candidate > best) {
					best = candidate;
					from = byId.get(dependency);
				}
			}
			length.put(task.id(), best + 1);
			if (from != null) {
				previous.put(task.id(), from);
			}
			if (end == null || best + 1 > length.get(end.id())) {
				end = task;
			}
		}

		List<Task> path = new ArrayList<>();
		for (Task task = end; task != null; task = previous.get(task.id())) {
			path.add(task);
		}
		Collections.reverse(path);
		return path;
	}

}
