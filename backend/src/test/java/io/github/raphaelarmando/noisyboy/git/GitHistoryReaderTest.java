package io.github.raphaelarmando.noisyboy.git;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.lib.PersonIdent;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

// Cada teste cria um repositório git de verdade em uma pasta temporária
class GitHistoryReaderTest {

	private static final PersonIdent AUTHOR = new PersonIdent("Teste", "teste@example.com");

	@TempDir
	Path folder;

	private Git init() throws GitAPIException {
		return Git.init().setDirectory(folder.toFile()).setInitialBranch("main").call();
	}

	private void write(String file, String content) throws IOException {
		Path path = folder.resolve(file);
		Files.createDirectories(path.getParent());
		Files.writeString(path, content);
	}

	// Autor fixo e sem assinatura, para o teste não depender da configuração de git da máquina
	private static void commit(Git git, String message) throws GitAPIException {
		git.add().addFilepattern(".").call();
		git.add().addFilepattern(".").setUpdate(true).call();
		git.commit().setMessage(message).setAuthor(AUTHOR).setCommitter(AUTHOR).setSign(false).call();
	}

	private History read() {
		return new GitHistoryReader().read(folder, Set.of("TASK-001", "TASK-002"));
	}

	@Test
	@Tag("REQ-006/AC-1")
	void linksEachTaskToTheFilesChangedByItsCommits() throws IOException, GitAPIException {
		try (Git git = init()) {
			write("src/A.java", "a");
			write("src/Old.java", "old");
			commit(git, "feat: first\n\nRefs: TASK-001");
			write("src/A.java", "a, changed");
			write("src/B.java", "b");
			Files.delete(folder.resolve("src/Old.java"));
			commit(git, "feat: second\n\nWhat changed:\n- something\n\nRefs: TASK-002");
		}

		History history = read();

		// Old.java foi apagado depois, então não aparece
		assertThat(history.changes()).containsExactlyInAnyOrder(new FileChange("TASK-001", "src/A.java"),
				new FileChange("TASK-002", "src/A.java"), new FileChange("TASK-002", "src/B.java"));
		assertThat(history.warnings()).isEmpty();
	}

	@Test
	@Tag("REQ-006/AC-2")
	void ignoresCommitsWithoutRefsAndWarnsAboutUnknownTasks() throws IOException, GitAPIException {
		try (Git git = init()) {
			write("A.java", "a");
			commit(git, "feat: linked\n\nRefs: TASK-001");
			write("B.java", "b");
			commit(git, "chore: no footer");
			write("C.java", "c");
			commit(git, "feat: wrong id\n\nRefs: TASK-999");
		}

		History history = read();

		assertThat(history.changes()).containsExactly(new FileChange("TASK-001", "A.java"));
		assertThat(history.warnings()).singleElement().asString().contains("unknown task 'TASK-999'");
	}

	@Test
	@Tag("REQ-006/AC-1")
	void readsOnlyTheMainBranch() throws IOException, GitAPIException {
		try (Git git = init()) {
			write("A.java", "a");
			commit(git, "feat: on main\n\nRefs: TASK-001");
			git.checkout().setCreateBranch(true).setName("feat/other").call();
			write("B.java", "b");
			commit(git, "feat: not merged yet\n\nRefs: TASK-002");
		}

		assertThat(read().changes()).containsExactly(new FileChange("TASK-001", "A.java"));
	}

	@Test
	@Tag("REQ-006/AC-2")
	void returnsNothingWhenTheFolderIsNotARepository() {
		assertThat(read()).isEqualTo(History.empty());
	}

}
