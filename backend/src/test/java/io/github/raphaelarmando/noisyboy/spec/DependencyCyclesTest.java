package io.github.raphaelarmando.noisyboy.spec;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

// O algoritmo de ciclos isolado, sobre mapas montados no próprio teste
class DependencyCyclesTest {

	@Test
	@Tag("REQ-013/AC-4")
	void findsADirectCycle() {
		Map<String, List<String>> dependsOn = Map.of("TASK-001", List.of("TASK-002"), "TASK-002", List.of("TASK-001"));

		assertThat(DependencyCycles.find(dependsOn)).containsExactly(List.of("TASK-001", "TASK-002", "TASK-001"));
	}

	@Test
	@Tag("REQ-013/AC-4")
	void findsALongCycleWithTheWholePath() {
		Map<String, List<String>> dependsOn = Map.of("TASK-001", List.of("TASK-002"), "TASK-002", List.of("TASK-003"),
				"TASK-003", List.of("TASK-001"), "TASK-004", List.of("TASK-001"));

		assertThat(DependencyCycles.find(dependsOn))
			.containsExactly(List.of("TASK-001", "TASK-002", "TASK-003", "TASK-001"));
	}

	// Diamante: dois caminhos até o mesmo nó não são ciclo
	@Test
	@Tag("REQ-013/AC-4")
	void aDiamondIsNotACycle() {
		Map<String, List<String>> dependsOn = Map.of("TASK-001", List.of(), "TASK-002", List.of("TASK-001"), "TASK-003",
				List.of("TASK-001"), "TASK-004", List.of("TASK-002", "TASK-003"), "TASK-005", List.of("TASK-404"));

		assertThat(DependencyCycles.find(dependsOn)).isEmpty();
	}

}
