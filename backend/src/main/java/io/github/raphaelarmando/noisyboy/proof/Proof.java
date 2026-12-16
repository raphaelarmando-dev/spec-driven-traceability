package io.github.raphaelarmando.noisyboy.proof;

import java.util.List;
import java.util.Map;

// Resultado por teste (arquivo#nome) e os relatórios que não puderam ser lidos
public record Proof(Map<String, TestResult> results, List<String> warnings) {

	public Proof {
		results = Map.copyOf(results);
		warnings = List.copyOf(warnings);
	}

}
