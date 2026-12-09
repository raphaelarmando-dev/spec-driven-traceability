package io.github.raphaelarmando.noisyboy.spec;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

// Ciclo de vida de um requisito (specs/README.md)
public enum RequirementStatus {

	DRAFT, APPROVED, IMPLEMENTED, DEPRECATED;

	// Como aparece no front matter: em minúsculas
	public String value() {
		return name().toLowerCase(Locale.ROOT);
	}

	static Optional<RequirementStatus> fromValue(String value) {
		return Arrays.stream(values()).filter(status -> status.value().equals(value)).findFirst();
	}

}
