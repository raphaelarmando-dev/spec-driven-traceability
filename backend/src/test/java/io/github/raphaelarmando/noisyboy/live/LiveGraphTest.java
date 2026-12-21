package io.github.raphaelarmando.noisyboy.live;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

// Um repositório temporário só com specs; o observador roda de verdade, com tempos curtos
class LiveGraphTest {

	@TempDir
	Path repository;

	private final List<String> events = new CopyOnWriteArrayList<>();

	private LiveGraph live;

	private static String requirement(String title) {
		return """
				---
				id: REQ-001
				title: %s
				type: functional
				status: approved
				priority: must
				milestone: M0
				depends_on: []
				---

				## Critérios de aceite

				- **AC-1:** Dado algo, quando acontece, então funciona.
				""".formatted(title);
	}

	private void write(String file, String content) throws IOException {
		Path path = repository.resolve(file);
		Files.createDirectories(path.getParent());
		Files.writeString(path, content);
	}

	private void watch() throws Exception {
		write("specs/requirements/REQ-001-x.md", requirement("Original"));
		// O leitor exige as duas pastas de specs
		write("specs/tasks/TASK-001-x.md", """
				---
				id: TASK-001
				title: Tarefa
				status: todo
				implements: [REQ-001]
				covers: [REQ-001/AC-1]
				depends_on: []
				milestone: M0
				---
				""");
		live = new LiveGraph(repository, 50, 150, events::add);
		live.start();
		Thread.sleep(400);
	}

	// Espera até 2 segundos (o limite do REQ-009/AC-1) pelo primeiro evento
	private void waitForAnEvent() throws InterruptedException {
		for (int i = 0; i < 40 && events.isEmpty(); i++) {
			Thread.sleep(50);
		}
		assertThat(events).isNotEmpty();
	}

	@AfterEach
	void stop() {
		live.close();
	}

	@Test
	@Tag("REQ-009/AC-2")
	void anEditToASpecSendsAnEventWithWhatChanged() throws Exception {
		watch();

		write("specs/requirements/REQ-001-x.md", requirement("Renamed"));

		waitForAnEvent();
		assertThat(events.getFirst()).contains("\"schemaVersion\":1").contains("\"changed\":[\"REQ-001\"]");
	}

	@Test
	@Tag("REQ-009/AC-3")
	void aBurstOfChangesBuildsTheGraphOnlyOnce() throws Exception {
		watch();

		for (int i = 0; i < 6; i++) {
			write("specs/requirements/REQ-001-x.md", requirement("Version " + i));
			Thread.sleep(20);
		}

		waitForAnEvent();
		Thread.sleep(600);
		assertThat(events).hasSize(1);
	}

	@Test
	@Tag("REQ-009/AC-4")
	void aBrokenSpecSendsTheErrors() throws Exception {
		watch();

		write("specs/requirements/REQ-001-x.md", "not a spec");

		waitForAnEvent();
		assertThat(events.getFirst()).contains("\"errors\":[");
	}

}
