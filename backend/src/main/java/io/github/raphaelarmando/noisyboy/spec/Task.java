package io.github.raphaelarmando.noisyboy.spec;

import java.nio.file.Path;
import java.util.List;

// Um arquivo de specs/tasks já lido e validado
public record Task(String id, String title, TaskStatus status, List<String> implementsIds, List<String> covers,
		List<String> dependsOn, String milestone, Path file) {

	public Task {
		implementsIds = List.copyOf(implementsIds);
		covers = List.copyOf(covers);
		dependsOn = List.copyOf(dependsOn);
	}

}
