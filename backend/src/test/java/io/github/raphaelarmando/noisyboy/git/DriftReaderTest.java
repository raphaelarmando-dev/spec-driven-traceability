package io.github.raphaelarmando.noisyboy.git;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.lib.PersonIdent;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

// Repositório git temporário: uma spec, um arquivo de código e commits em sequência
class DriftReaderTest {

	private static final List<TaskFiles> TASKS = List
		.of(new TaskFiles("TASK-001", Set.of("specs/task.md"), Set.of("Code.java")));

	@TempDir
	Path root;

	private Git git;

	private void commit(String message, Map<String, String> files) throws IOException, GitAPIException {
		if (git == null) {
			git = Git.init().setDirectory(root.toFile()).setInitialBranch("main").call();
			commit("initial", Map.of("README.md", "x"));
		}
		for (var file : files.entrySet()) {
			Path path = root.resolve(file.getKey());
			Files.createDirectories(path.getParent());
			Files.writeString(path, file.getValue());
		}
		git.add().addFilepattern(".").call();
		PersonIdent author = new PersonIdent("Dev", "dev@example.invalid");
		git.commit().setMessage(message).setAuthor(author).setCommitter(author).setSign(false).call();
	}

	private Map<String, List<DriftCommit>> drift() {
		return new DriftReader().read(root, TASKS);
	}

	// O primeiro commit leva spec e código juntos, como o squash de uma tarefa
	private void deliverTask() throws IOException, GitAPIException {
		commit("deliver", Map.of("specs/task.md", "spec", "Code.java", "class Code { int a = 1; }"));
	}

	@Test
	@Tag("REQ-011/AC-1")
	void codeAndSpecInTheSameCommitIsNotDrift() throws Exception {
		deliverTask();

		assertThat(drift()).isEmpty();
	}

	@Test
	@Tag("REQ-011/AC-2")
	void codeChangedAfterTheSpecIsDriftWithTheCommitDetails() throws Exception {
		deliverTask();
		commit("change the value", Map.of("Code.java", "class Code { int a = 2; }"));

		assertThat(drift().get("TASK-001")).singleElement().satisfies(commit -> {
			assertThat(commit.message()).isEqualTo("change the value");
			assertThat(commit.author()).isEqualTo("Dev");
			assertThat(commit.files()).containsExactly("Code.java");
		});
	}

	@Test
	@Tag("REQ-011/AC-3")
	void updatingTheSpecRemovesTheDrift() throws Exception {
		deliverTask();
		commit("change the value", Map.of("Code.java", "class Code { int a = 2; }"));
		commit("update the spec", Map.of("specs/task.md", "new spec"));

		assertThat(drift()).isEmpty();
	}

	@Test
	@Tag("REQ-011/AC-7")
	void aCommitThatDeliversAnotherTaskIsNotDriftButAPlainChangeIs() throws Exception {
		deliverTask();
		commit("deliver another task", Map.of("specs/other.md", "spec", "Code.java", "class Code { int a = 2; }"));

		assertThat(drift()).isEmpty();

		commit("plain edit", Map.of("Code.java", "class Code { int a = 3; }"));

		assertThat(drift().get("TASK-001")).singleElement()
			.satisfies(commit -> assertThat(commit.message()).isEqualTo("plain edit"));
	}

	@Test
	@Tag("REQ-011/AC-4")
	void formattingAndCommentsAreNotDrift() throws Exception {
		deliverTask();
		commit("format", Map.of("Code.java", "// comentário\nclass Code {\n\tint a = 1;\n}\n"));

		assertThat(drift()).isEmpty();
	}

}
