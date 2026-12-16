package io.github.raphaelarmando.noisyboy.proof;

import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import io.github.raphaelarmando.noisyboy.git.LastChangeReader;
import io.github.raphaelarmando.noisyboy.marker.TestMarker;

// Junta cada teste com marcador ao resultado dele nos relatórios
public final class ProofReader {

	// Vazio quando o repositório não tem relatório nenhum: sem build, não há o que dizer
	public Proof read(Path root, List<TestMarker> markers) {
		List<String> warnings = new ArrayList<>();
		List<Execution> executions = new ReportReader().read(root, warnings);
		if (executions.isEmpty()) {
			return new Proof(Map.of(), warnings);
		}
		Map<String, Instant> changed = new LastChangeReader().read(root,
				markers.stream().map(TestMarker::file).collect(java.util.stream.Collectors.toSet()));
		Map<TestMarker, TestResult> results = new java.util.LinkedHashMap<>();
		markers.forEach(marker -> results.put(marker, resultOf(marker, executions, changed.get(marker.file()))));

		Map<String, TestResult> byTest = new TreeMap<>();
		results.forEach((marker, result) -> byTest.put(marker.file() + "#" + marker.testName(), result));
		return new Proof(byTest, warnings);
	}

	private static TestResult resultOf(TestMarker marker, List<Execution> executions, Instant changed) {
		List<Execution> own = executions.stream().filter(execution -> matches(marker, execution)).toList();
		if (own.isEmpty()) {
			return TestResult.NOT_RUN;
		}
		if (changed != null && own.stream().anyMatch(execution -> execution.time().isBefore(changed))) {
			return TestResult.STALE;
		}
		// Um teste pode aparecer várias vezes (parametrizado ou classe inteira): uma falha basta
		if (own.stream().anyMatch(execution -> execution.result() == TestResult.FAILED)) {
			return TestResult.FAILED;
		}
		return own.stream().anyMatch(execution -> execution.result() == TestResult.SKIPPED) ? TestResult.SKIPPED
				: TestResult.PASSED;
	}

	private static boolean matches(TestMarker marker, Execution execution) {
		String file = marker.file();
		if (!file.endsWith(".java")) {
			return (execution.suite().endsWith("/" + file) || execution.suite().equals(file))
					&& execution.names().contains(marker.testName());
		}
		// .../src/test/java/a/b/XTest.java é a classe a.b.XTest (e as classes internas dela)
		int start = file.indexOf("src/test/java/");
		if (start < 0) {
			return false;
		}
		String type = file.substring(start + "src/test/java/".length(), file.length() - ".java".length())
			.replace('/', '.');
		if (!execution.suite().equals(type) && !execution.suite().startsWith(type + "$")) {
			return false;
		}
		// Marcador na classe vale para todos os testes dela
		return type.endsWith("." + marker.testName()) || type.equals(marker.testName())
				|| execution.names().contains(marker.testName());
	}

}
