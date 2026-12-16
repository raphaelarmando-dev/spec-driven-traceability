package io.github.raphaelarmando.noisyboy.spec;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

// Lê specs/requirements e specs/tasks de um repositório.
// Uma spec com problema não interrompe a leitura: o problema vira um ReadError e as outras seguem.
public final class SpecReader {

	static final Path REQUIREMENTS_DIR = Path.of("specs", "requirements");

	static final Path TASKS_DIR = Path.of("specs", "tasks");

	private static final Pattern REQUIREMENT_ID = Pattern.compile("REQ-\\d{3}");

	private static final Pattern TASK_ID = Pattern.compile("TASK-\\d{3}");

	private static final String CRITERIA_HEADING = "## Critérios de aceite";

	private static final String ENGLISH_CRITERIA_HEADING = "## Acceptance criteria";

	// Linha de critério: "- **AC-1:** Dado ..."
	private static final Pattern CRITERION_LINE = Pattern.compile("^- \\*\\*(AC-\\d+):\\*\\*\\s*(\\S.*)$");

	private static final Pattern COVERS_ENTRY = Pattern.compile("(REQ-\\d{3})/(AC-\\d+)");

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

		requirements = withoutDuplicates(requirements, Requirement::id, Requirement::file, errors);
		tasks = withoutDuplicates(tasks, Task::id, Task::file, errors);
		checkReferences(requirements, tasks, errors);
		checkCycles(requirements, Requirement::id, Requirement::dependsOn, Requirement::file, errors);
		checkCycles(tasks, Task::id, Task::dependsOn, Task::file, errors);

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

		List<Criterion> criteria = id == null ? List.of() : criteria(id, frontMatter.get().body(), relative, errors);

		if (report(relative, fields, errors)) {
			return Optional.empty();
		}
		return Optional.of(new Requirement(id, title, type, status, priority, milestone, dependsOn, criteria, relative));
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

	// Lê as linhas "- **AC-n:** texto" da seção "Critérios de aceite". Problemas aqui não descartam o requisito.
	private List<Criterion> criteria(String requirementId, String body, Path file, List<ReadError> errors) {
		Map<String, Criterion> criteria = new LinkedHashMap<>();
		boolean inSection = false;
		for (String line : body.split("\n")) {
			if (line.startsWith("## ")) {
				inSection = line.strip().equals(CRITERIA_HEADING)
						|| line.strip().equals(ENGLISH_CRITERIA_HEADING);
				continue;
			}
			Matcher matcher = CRITERION_LINE.matcher(line.strip());
			if (!inSection || !matcher.matches()) {
				continue;
			}
			String id = matcher.group(1);
			if (criteria.containsKey(id)) {
				errors.add(new ReadError(file, "duplicate criterion '" + id + "'"));
			}
			else {
				criteria.put(id, new Criterion(requirementId, id, matcher.group(2).strip()));
			}
		}
		if (criteria.isEmpty()) {
			errors.add(new ReadError(file, "no acceptance criteria found: expected lines like '- **AC-1:** text' under '"
					+ CRITERIA_HEADING + "'"));
		}
		return List.copyOf(criteria.values());
	}

	// Dois arquivos com o mesmo ID: o primeiro (em ordem de nome) vale, o outro é reportado
	private <T> List<T> withoutDuplicates(List<T> items, Function<T, String> id,
			Function<T, Path> file, List<ReadError> errors) {
		Map<String, Path> firstFileById = new LinkedHashMap<>();
		List<T> kept = new ArrayList<>();
		for (T item : items) {
			Path first = firstFileById.putIfAbsent(id.apply(item), file.apply(item));
			if (first == null) {
				kept.add(item);
			}
			else {
				errors.add(new ReadError(file.apply(item),
						"duplicate id '" + id.apply(item) + "' (already used in " + first.toString().replace('\\', '/') + ")"));
			}
		}
		return kept;
	}

	// Todo ID citado numa spec precisa existir: implements, covers e depends_on
	private void checkReferences(List<Requirement> requirements, List<Task> tasks, List<ReadError> errors) {
		Set<String> requirementIds = new HashSet<>();
		Set<String> criterionIds = new HashSet<>();
		for (Requirement requirement : requirements) {
			requirementIds.add(requirement.id());
			requirement.criteria().forEach(criterion -> criterionIds.add(criterion.fullId()));
		}
		Set<String> taskIds = new HashSet<>();
		tasks.forEach(task -> taskIds.add(task.id()));

		for (Requirement requirement : requirements) {
			for (String ref : requirement.dependsOn()) {
				if (!requirementIds.contains(ref)) {
					errors.add(new ReadError(requirement.file(), "depends_on refers to unknown requirement '" + ref + "'"));
				}
			}
		}
		for (Task task : tasks) {
			for (String ref : task.implementsIds()) {
				if (!requirementIds.contains(ref)) {
					errors.add(new ReadError(task.file(), "implements refers to unknown requirement '" + ref + "'"));
				}
			}
			for (String ref : task.covers()) {
				if (!COVERS_ENTRY.matcher(ref).matches()) {
					errors.add(new ReadError(task.file(), "covers entry '" + ref + "' must look like REQ-001/AC-1"));
				}
				else if (!criterionIds.contains(ref)) {
					errors.add(new ReadError(task.file(), "covers refers to unknown criterion '" + ref + "'"));
				}
			}
			for (String ref : task.dependsOn()) {
				if (!taskIds.contains(ref)) {
					errors.add(new ReadError(task.file(), "depends_on refers to unknown task '" + ref + "'"));
				}
			}
		}
	}

	// Um ciclo em depends_on torna impossível ordenar o trabalho: vira erro no arquivo onde o ciclo começa
	private <T> void checkCycles(List<T> items, Function<T, String> id, Function<T, List<String>> dependsOn,
			Function<T, Path> file, List<ReadError> errors) {
		Map<String, List<String>> graph = new LinkedHashMap<>();
		Map<String, Path> files = new LinkedHashMap<>();
		for (T item : items) {
			graph.put(id.apply(item), dependsOn.apply(item));
			files.put(id.apply(item), file.apply(item));
		}
		for (List<String> cycle : DependencyCycles.find(graph)) {
			errors.add(new ReadError(files.get(cycle.get(0)), "depends_on cycle: " + String.join(" -> ", cycle)));
		}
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
