package io.github.raphaelarmando.noisyboy.plan;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.List;

import io.github.raphaelarmando.noisyboy.spec.Task;
import io.github.raphaelarmando.noisyboy.spec.TaskStatus;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

// Ordem topológica e caminho crítico, com tarefas montadas no próprio teste (sem arquivos)
class PlanTest {

	private static Task task(String id, TaskStatus status, String milestone, String... dependsOn) {
		return new Task(id, "Task " + id, status, List.of(), List.of(), List.of(dependsOn), milestone,
				Path.of("specs/tasks/" + id + ".md"));
	}

	private static Task open(String id, String... dependsOn) {
		return task(id, TaskStatus.TODO, "M2", dependsOn);
	}

	private static List<String> ids(List<Task> tasks) {
		return tasks.stream().map(Task::id).toList();
	}

	// Diamante: 4 depende de 2 e 3, que dependem de 1. A entrada fora de ordem não pode mudar o resultado.
	@Test
	@Tag("REQ-013/AC-3")
	void everyTaskComesAfterItsDependenciesAndTiesGoByIdOrder() {
		List<Task> tasks = List.of(open("TASK-004", "TASK-003", "TASK-002"), open("TASK-003", "TASK-001"),
				open("TASK-002", "TASK-001"), open("TASK-001"));

		assertThat(ids(TaskOrder.of(tasks))).containsExactly("TASK-001", "TASK-002", "TASK-003", "TASK-004");
	}

	@Test
	@Tag("REQ-013/AC-3")
	void independentTasksComeInIdOrder() {
		List<Task> tasks = List.of(open("TASK-003"), open("TASK-001", "TASK-003"), open("TASK-002"));

		assertThat(ids(TaskOrder.of(tasks))).containsExactly("TASK-002", "TASK-003", "TASK-001");
	}

	// Cadeia longa 1 → 2 → 3 contra uma curta 4 → 5: vence a longa
	@Test
	@Tag("REQ-013/AC-5")
	void criticalPathIsTheLongestOpenChain() {
		List<Task> tasks = List.of(open("TASK-001"), open("TASK-002", "TASK-001"), open("TASK-003", "TASK-002"),
				open("TASK-004"), open("TASK-005", "TASK-004"));

		assertThat(ids(CriticalPath.of(tasks, "M2"))).containsExactly("TASK-001", "TASK-002", "TASK-003");
	}

	// Feitas e de outro marco ficam de fora: a cadeia 1 → 2 → 3 perde a 1 (done) e a 3 (M3)
	@Test
	@Tag("REQ-013/AC-5")
	void criticalPathSkipsDoneTasksAndOtherMilestones() {
		List<Task> tasks = List.of(task("TASK-001", TaskStatus.DONE, "M2"), open("TASK-002", "TASK-001"),
				task("TASK-003", TaskStatus.TODO, "M3", "TASK-002"), open("TASK-004"), open("TASK-005", "TASK-004"),
				open("TASK-006", "TASK-005"));

		assertThat(ids(CriticalPath.of(tasks, "M2"))).containsExactly("TASK-004", "TASK-005", "TASK-006");
	}

	@Test
	@Tag("REQ-013/AC-5")
	void noOpenTasksMeansAnEmptyCriticalPath() {
		List<Task> tasks = List.of(task("TASK-001", TaskStatus.DONE, "M2"));

		assertThat(CriticalPath.of(tasks, "M2")).isEmpty();
	}

	@Test
	@Tag("REQ-013/AC-3")
	void planKeepsOnlyTheTasksOfTheMilestoneInOrder() {
		List<Task> tasks = List.of(open("TASK-002", "TASK-001"), task("TASK-001", TaskStatus.DONE, "M1"));

		Plan plan = Plan.of(tasks, "M2");

		assertThat(ids(plan.order())).containsExactly("TASK-002");
		assertThat(ids(plan.criticalPath())).containsExactly("TASK-002");
	}

}
