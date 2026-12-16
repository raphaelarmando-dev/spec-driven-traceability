package io.github.raphaelarmando.noisyboy.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;

import io.github.raphaelarmando.noisyboy.graph.GraphResult;
import io.github.raphaelarmando.noisyboy.graph.RepositoryGraph;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class InitCommandTest {

	@TempDir
	Path folder;

	private int init() {
		PrintStream sink = new PrintStream(new ByteArrayOutputStream());
		return InitCommand.run(new String[] { folder.toString() }, sink, sink);
	}

	@Test
	@Tag("REQ-015/AC-1")
	@Tag("REQ-015/AC-3")
	void createsSpecsInEnglishThatTheToolReadsWithoutErrors() {
		assertThat(init()).isZero();

		GraphResult result = RepositoryGraph.read(folder);

		assertThat(result.errors()).isEmpty();
		assertThat(result.graph().nodes()).extracting(node -> node.id())
			.contains("REQ-001", "REQ-001/AC-1", "TASK-001");
	}

	@Test
	@Tag("REQ-015/AC-2")
	void neverOverwritesAnExistingSpecsFolder() throws IOException {
		Path own = Files.createDirectories(folder.resolve("specs")).resolve("mine.md");
		Files.writeString(own, "mine");

		assertThat(init()).isEqualTo(2);
		assertThat(folder.resolve("specs/requirements")).doesNotExist();
		assertThat(own).hasContent("mine");
	}

}
