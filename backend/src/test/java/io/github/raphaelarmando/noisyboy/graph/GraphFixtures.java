package io.github.raphaelarmando.noisyboy.graph;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import io.github.raphaelarmando.noisyboy.spec.Criterion;
import io.github.raphaelarmando.noisyboy.spec.Requirement;
import io.github.raphaelarmando.noisyboy.spec.RequirementStatus;
import io.github.raphaelarmando.noisyboy.spec.Task;
import io.github.raphaelarmando.noisyboy.spec.TaskStatus;

// Specs montadas à mão para os testes do grafo, sem ler arquivos
final class GraphFixtures {

	private GraphFixtures() {
	}

	static Requirement requirement(String id, List<String> dependsOn, String... criterionIds) {
		List<Criterion> criteria = Arrays.stream(criterionIds)
			.map(criterionId -> new Criterion(id, criterionId, "text of " + criterionId))
			.toList();
		return new Requirement(id, "Title of " + id, "functional", RequirementStatus.APPROVED, "must", "M1", dependsOn,
				criteria, Path.of("specs", "requirements", id + "-x.md"));
	}

	static Task task(String id, List<String> implementsIds, List<String> covers, List<String> dependsOn) {
		return new Task(id, "Title of " + id, TaskStatus.TODO, implementsIds, covers, dependsOn, "M1",
				Path.of("specs", "tasks", id + "-x.md"));
	}

}
