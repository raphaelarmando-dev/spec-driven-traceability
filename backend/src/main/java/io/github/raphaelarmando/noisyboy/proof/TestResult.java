package io.github.raphaelarmando.noisyboy.proof;

// Resultado de um teste com marcador no último build. STALE: o relatório é mais antigo que o teste.
public enum TestResult {

	PASSED, FAILED, SKIPPED, NOT_RUN, STALE;

	public String value() {
		return name().toLowerCase(java.util.Locale.ROOT);
	}

}
