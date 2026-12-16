package io.github.raphaelarmando.noisyboy.marker;

// Um teste que diz provar um critério. file é relativo à raiz do repositório, sempre com "/".
// line é a linha do marcador; 0 quando não é conhecida.
public record TestMarker(String criterionId, String testName, String file, int line) {

	public TestMarker(String criterionId, String testName, String file) {
		this(criterionId, testName, file, 0);
	}

}
