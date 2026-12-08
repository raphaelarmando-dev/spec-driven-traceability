package io.github.raphaelarmando.noisyboy.spec;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Stream;

// Lê specs/requirements e specs/tasks de um repositório.
// Uma spec com problema não interrompe a leitura: o problema vira um ReadError e as outras seguem.
public final class SpecReader {

	static final Path REQUIREMENTS_DIR = Path.of("specs", "requirements");

	static final Path TASKS_DIR = Path.of("specs", "tasks");

	private static final Pattern REQUIREMENT_ID = Pattern.compile("REQ-\\d{3}");

	private static final Pattern TASK_ID = Pattern.compile("TASK-\\d{3}");

	private static final Set<String> TYPES = Set.of("functional", "non-functional");

	private static final Set<String> PRIORITIES = Set.of("must", "should", "could");

	public SpecSet read(Path repositoryRoot) {
		List<ReadError> errors = new ArrayList<>();

		List<Requirement> requirements = new ArrayList<>();
		for (Path file : markdownFiles(repositoryRoot, REQUIREMENTS_DIR, errors)) {
			readRequirement(repositoryRoot, file, errors).ifPresent(requirements::add);
		}

		List<Task> tasks = new ArrayList<>();
		for (Path file : markdownFiles(repositoryRoot, TASKS_DIR, errors)) {
			readTask(repositoryRoot, file, errors).ifPresent(tasks::add);
		}

		requirements.sort(Comparator.comparing(Requirement::id));
		tasks.sort(Comparator.comparing(Task::id));
		return new SpecSet(requirements, tasks, errors);
	}

	private Optional<Requirement> readRequirement(Path root, Path file, List<ReadError> errors) {
		Path relative = root.relativize(file);
		Optional<FrontMatter> frontMatter = parse(file, relative, errors);
		if (frontMatter.isEmpty()) {
			return Optional.empty();
		}

		Fields fields = new Fields(frontMatter.get().fields());
		String id = id(fields, REQUIREMENT_ID, file);
		String title = fields.text("title");
		String type = fields.oneOf("type", TYPES);
		RequirementStatus status = fields.status(RequirementStatus::fromValue, allowed(RequirementStatus.values()));
		String priority = fields.oneOf("priority", PRIORITIES);
		String milestone = fields.text("milestone");
		List<String> dependsOn = fields.list("depends_on");

		if (report(relative, fields, errors)) {
			return Optional.empty();
		}
		return Optional.of(new Requirement(id, title, type, status, priority, milestone, dependsOn, List.of(), relative));
	}

	private Optional<Task> readTask(Path root, Path file, List<ReadError> errors) {
		Path relative = root.relativize(file);
		Optional<FrontMatter> frontMatter = parse(file, relative, errors);
		if (frontMatter.isEmpty()) {
			return Optional.empty();
		}

		Fields fields = new Fields(frontMatter.get().fields());
		String id = id(fields, TASK_ID, file);
		String title = fields.text("title");
		TaskStatus status = fields.status(TaskStatus::fromValue, allowed(TaskStatus.values()));
		List<String> implementsIds = fields.list("implements");
		List<String> covers = fields.list("covers");
		List<String> dependsOn = fields.list("depends_on");
		String milestone = fields.text("milestone");

		if (report(relative, fields, errors)) {
			return Optional.empty();
		}
		return Optional.of(new Task(id, title, status, implementsIds, covers, dependsOn, milestone, relative));
	}

	private Optional<FrontMatter> parse(Path file, Path relative, List<ReadError> errors) {
		try {
			return Optional.of(FrontMatter.parse(Files.readString(file, StandardCharsets.UTF_8)));
		}
		catch (IOException e) {
			errors.add(new ReadError(relative, "cannot read the file: " + e.getMessage()));
		}
		catch (SpecFormatException e) {
			errors.add(new ReadError(relative, e.getMessage()));
		}
		return Optional.empty();
	}

	// O ID segue o padrão e é o começo do nome do arquivo: REQ-001-base-do-projeto.md
	private String id(Fields fields, Pattern pattern, Path file) {
		String id = fields.text("id");
		if (id == null) {
			return null;
		}
		if (!pattern.matcher(id).matches()) {
			fields.problem("id '" + id + "' does not follow the pattern " + pattern.pattern());
			return null;
		}
		if (!file.getFileName().toString().startsWith(id + "-")) {
			fields.problem("id '" + id + "' does not match the file name");
			return null;
		}
		return id;
	}

	// Anota os problemas do arquivo. Devolve true se houver algum: a spec fica de fora.
	private boolean report(Path relative, Fields fields, List<ReadError> errors) {
		fields.problems().forEach(problem -> errors.add(new ReadError(relative, problem)));
		return !fields.problems().isEmpty();
	}

	private List<Path> markdownFiles(Path root, Path folder, List<ReadError> errors) {
		Path dir = root.resolve(folder);
		if (!Files.isDirectory(dir)) {
			errors.add(new ReadError(folder, "folder not found"));
			return List.of();
		}
		try (Stream<Path> files = Files.list(dir)) {
			return files.filter(path -> path.getFileName().toString().endsWith(".md")).sorted().toList();
		}
		catch (IOException e) {
			errors.add(new ReadError(folder, "cannot list the folder: " + e.getMessage()));
			return List.of();
		}
	}

	private static List<String> allowed(Enum<?>[] values) {
		return Arrays.stream(values).map(value -> value.name().toLowerCase(Locale.ROOT)).toList();
	}

}
