package io.github.raphaelarmando.noisyboy.spec;

import java.nio.file.Path;
import java.util.List;

// Um arquivo de specs/requirements já lido e validado
public record Requirement(String id, String title, String type, RequirementStatus status, String priority,
		String milestone, List<String> dependsOn, List<Criterion> criteria, Path file) {

	public Requirement {
		dependsOn = List.copyOf(dependsOn);
		criteria = List.copyOf(criteria);
	}

}
