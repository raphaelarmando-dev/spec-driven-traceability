package io.github.raphaelarmando.noisyboy.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

// Repositório temporário completo: specs, código, teste, commits e relatório
class CheckCommandTest {

	@TempDir
	Path repository;

	private final ByteArrayOutputStream out = new ByteArrayOutputStream();

	private Git git;

	private void write(String file, String content) throws IOException {
		Path path = repository.resolve(file);
		Files.createDirectories(path.getParent());
		Files.writeString(path, content);
	}

	private void commit(String message) throws GitAPIException {
		git.add().addFilepattern(".").call();
		git.commit().setMessage(message).setSign(false).call();
	}

	private void deliver() throws IOException, GitAPIException {
		git = Git.init().setDirectory(repository.toFile()).setInitialBranch("main").call();
		write("README.md", "x");
		commit("initial");
		write("specs/requirements/REQ-001-exemplo.md", """
				---
				id: REQ-001
				title: Exemplo
				type: functional
				status: approved
				priority: must
				milestone: M0
				depends_on: []
				---

				## Critérios de aceite

				- **AC-1:** Dado algo, quando acontece, então funciona.
				""");
		write("specs/tasks/TASK-001-exemplo.md", """
				---
				id: TASK-001
				title: Exemplo
				status: done
				implements: [REQ-001]
				covers: [REQ-001/AC-1]
				depends_on: []
				milestone: M0
				---
				""");
		write("src/main/java/Code.java", "class Code { int a = 1; }");
		write("src/test/java/CodeTest.java", """
				class CodeTest {
					@Tag("REQ-001/AC-1")
					void works() {
					}
				}
				""");
		commit("deliver\n\nRefs: TASK-001");
	}

	private void report(String testcase) throws IOException {
		write("target/surefire-reports/TEST-CodeTest.xml", "<testsuite>" + testcase + "</testsuite>");
	}

	private int check() {
		return CheckCommand.run(new String[] { repository.toString() },
				new PrintStream(out, true, StandardCharsets.UTF_8), new PrintStream(new ByteArrayOutputStream()));
	}

	@Test
	@Tag("REQ-011/AC-5")
	void driftIsListedAndFailsTheCheck() throws Exception {
		deliver();
		assertThat(check()).isZero();

		write("src/main/java/Code.java", "class Code { int a = 2; }");
		commit("change the value");

		assertThat(check()).isEqualTo(1);
		assertThat(out.toString(StandardCharsets.UTF_8)).contains("drift  TASK-001", "drift  REQ-001/AC-1",
				"change the value", "check: 2 with drift, 0 broken");
	}

	@Test
	@Tag("REQ-012/AC-5")
	void aBrokenCriterionFailsTheCheck() throws Exception {
		deliver();
		report("<testcase classname=\"CodeTest\" name=\"works\"><failure/></testcase>");

		assertThat(check()).isEqualTo(1);
		assertThat(out.toString(StandardCharsets.UTF_8)).contains("broken REQ-001/AC-1");
	}

}
