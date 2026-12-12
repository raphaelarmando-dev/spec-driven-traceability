package io.github.raphaelarmando.noisyboy.spec;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

// Critérios de aceite do corpo do requisito e referências entre os IDs.
class SpecReaderReferencesTest {

	private static final String REQUIREMENT = """
			---
			id: REQ-001
			title: Base do projeto
			type: non-functional
			status: approved
			priority: must
			milestone: M0
			depends_on: []
			---

			## Contexto

			- **AC-9:** isto está fora da seção de critérios e não conta.

			## Critérios de aceite

			- **AC-1:** Dado um clone limpo, quando eu rodo o build, então tudo passa.
			- **AC-2:** Dado o jar, quando eu o executo, então a aplicação sobe.

			## Fora de escopo

			- **AC-8:** também não conta.
			""";

	@TempDir
	Path root;

	private final SpecReader reader = new SpecReader();

	@Test
	@Tag("REQ-013/AC-4")
	void dependencyCycleBetweenTasksIsAnError() throws IOException {
		write("specs/requirements/REQ-001-base.md", REQUIREMENT);
		write("specs/tasks/TASK-001-a.md", task("TASK-001", "[REQ-001]", "[]", "[TASK-002]"));
		write("specs/tasks/TASK-002-b.md", task("TASK-002", "[REQ-001]", "[]", "[TASK-001]"));

		SpecSet specs = reader.read(root);

		assertThat(specs.errors()).extracting(ReadError::toString)
			.containsExactly("specs/tasks/TASK-001-a.md: depends_on cycle: TASK-001 -> TASK-002 -> TASK-001");
	}

	@Test
	@Tag("REQ-003/AC-1")
	void readsTheCriteriaOfTheCriteriaSectionOnly() throws IOException {
		write("specs/requirements/REQ-001-base.md", REQUIREMENT);
		write("specs/tasks/TASK-001-status.md", task("TASK-001", "[REQ-001]", "[REQ-001/AC-1]", "[]"));

		SpecSet specs = reader.read(root);

		assertThat(specs.errors()).isEmpty();
		List<Criterion> criteria = specs.requirements().get(0).criteria();
		assertThat(criteria).extracting(Criterion::fullId).containsExactly("REQ-001/AC-1", "REQ-001/AC-2");
		assertThat(criteria.get(0).text()).isEqualTo("Dado um clone limpo, quando eu rodo o build, então tudo passa.");
	}

	@Test
	@Tag("REQ-003/AC-1")
	void requirementWithoutCriteriaIsReportedButStillRead() throws IOException {
		write("specs/requirements/REQ-001-base.md", REQUIREMENT.replace("- **AC-1:**", "- AC-1:").replace("- **AC-2:**", "- AC-2:"));
		write("specs/tasks/TASK-001-status.md", task("TASK-001", "[REQ-001]", "[]", "[]"));

		SpecSet specs = reader.read(root);

		assertThat(specs.errors()).singleElement()
			.satisfies(error -> assertThat(error.message()).startsWith("no acceptance criteria found"));
		assertThat(specs.requirements()).extracting(Requirement::id).containsExactly("REQ-001");
	}

	@Test
	@Tag("REQ-003/AC-1")
	void duplicateCriterionInsideARequirementIsReported() throws IOException {
		write("specs/requirements/REQ-001-base.md", REQUIREMENT.replace("**AC-2:**", "**AC-1:**"));
		write("specs/tasks/TASK-001-status.md", task("TASK-001", "[REQ-001]", "[]", "[]"));

		SpecSet specs = reader.read(root);

		assertThat(specs.errors()).extracting(ReadError::message).containsExactly("duplicate criterion 'AC-1'");
	}

	@Test
	@Tag("REQ-003/AC-3")
	void referenceToAnUnknownRequirementIsReportedWithTheSourceFile() throws IOException {
		write("specs/requirements/REQ-001-base.md", REQUIREMENT);
		write("specs/tasks/TASK-001-status.md", task("TASK-001", "[REQ-999]", "[]", "[]"));

		SpecSet specs = reader.read(root);

		assertThat(specs.errors()).extracting(ReadError::toString)
			.containsExactly("specs/tasks/TASK-001-status.md: implements refers to unknown requirement 'REQ-999'");
	}

	@Test
	@Tag("REQ-003/AC-3")
	void coverageOfAnUnknownCriterionIsReported() throws IOException {
		write("specs/requirements/REQ-001-base.md", REQUIREMENT);
		write("specs/tasks/TASK-001-status.md", task("TASK-001", "[REQ-001]", "[REQ-001/AC-7]", "[]"));

		SpecSet specs = reader.read(root);

		assertThat(specs.errors()).extracting(ReadError::message)
			.containsExactly("covers refers to unknown criterion 'REQ-001/AC-7'");
	}

	@Test
	@Tag("REQ-003/AC-3")
	void coversEntryWithoutTheCriterionPartIsReported() throws IOException {
		write("specs/requirements/REQ-001-base.md", REQUIREMENT);
		write("specs/tasks/TASK-001-status.md", task("TASK-001", "[REQ-001]", "[REQ-001]", "[]"));

		SpecSet specs = reader.read(root);

		assertThat(specs.errors()).extracting(ReadError::message)
			.containsExactly("covers entry 'REQ-001' must look like REQ-001/AC-1");
	}

	@Test
	@Tag("REQ-003/AC-3")
	void dependencyOnAnUnknownTaskIsReported() throws IOException {
		write("specs/requirements/REQ-001-base.md", REQUIREMENT);
		write("specs/tasks/TASK-001-status.md", task("TASK-001", "[REQ-001]", "[]", "[TASK-042]"));

		SpecSet specs = reader.read(root);

		assertThat(specs.errors()).extracting(ReadError::message)
			.containsExactly("depends_on refers to unknown task 'TASK-042'");
	}

	@Test
	@Tag("REQ-003/AC-3")
	void requirementDependingOnAnUnknownRequirementIsReported() throws IOException {
		write("specs/requirements/REQ-001-base.md", REQUIREMENT.replace("depends_on: []", "depends_on: [REQ-050]"));
		write("specs/tasks/TASK-001-status.md", task("TASK-001", "[REQ-001]", "[]", "[]"));

		SpecSet specs = reader.read(root);

		assertThat(specs.errors()).extracting(ReadError::message)
			.containsExactly("depends_on refers to unknown requirement 'REQ-050'");
	}

	@Test
	@Tag("REQ-003/AC-3")
	void secondFileWithTheSameIdIsReportedAsDuplicate() throws IOException {
		write("specs/requirements/REQ-001-base.md", REQUIREMENT);
		write("specs/requirements/REQ-001-copy.md", REQUIREMENT);
		write("specs/tasks/TASK-001-status.md", task("TASK-001", "[REQ-001]", "[]", "[]"));

		SpecSet specs = reader.read(root);

		assertThat(specs.errors()).extracting(ReadError::toString)
			.containsExactly("specs/requirements/REQ-001-copy.md: duplicate id 'REQ-001' (already used in specs/requirements/REQ-001-base.md)");
		assertThat(specs.requirements()).hasSize(1);
	}

	private static String task(String id, String implementsIds, String covers, String dependsOn) {
		return """
				---
				id: %s
				title: Uma tarefa
				status: todo
				implements: %s
				covers: %s
				depends_on: %s
				milestone: M0
				---
				""".formatted(id, implementsIds, covers, dependsOn);
	}

	private void write(String relativePath, String content) throws IOException {
		Path file = root.resolve(relativePath);
		Files.createDirectories(file.getParent());
		Files.writeString(file, content, StandardCharsets.UTF_8);
	}

}
