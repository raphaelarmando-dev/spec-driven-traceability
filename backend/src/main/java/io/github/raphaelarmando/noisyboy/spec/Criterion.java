package io.github.raphaelarmando.noisyboy.spec;

// Critério de aceite de um requisito: "AC-1" e o texto dele
public record Criterion(String requirementId, String id, String text) {

	// ID usado fora do requisito, nas tarefas e nos testes: REQ-001/AC-1
	public String fullId() {
		return requirementId + "/" + id;
	}

}
