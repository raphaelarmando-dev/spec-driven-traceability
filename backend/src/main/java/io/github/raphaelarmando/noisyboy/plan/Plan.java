package io.github.raphaelarmando.noisyboy.plan;

import java.util.List;

import io.github.raphaelarmando.noisyboy.spec.Task;

// Ordem das tarefas e caminho crítico de um marco (ou de todos, se milestone for nulo)
public record Plan(String milestone, List<Task> order, List<Task> criticalPath) {

	public static final int SCHEMA_VERSION = 1;

	public Plan {
		order = List.copyOf(order);
		criticalPath = List.copyOf(criticalPath);
	}

	public static Plan of(List<Task> tasks, String milestone) {
		List<Task> order = TaskOrder.of(tasks)
			.stream()
			.filter(task -> milestone == null || milestone.equals(task.milestone()))
			.toList();
		return new Plan(milestone, order, CriticalPath.of(tasks, milestone));
	}

}
