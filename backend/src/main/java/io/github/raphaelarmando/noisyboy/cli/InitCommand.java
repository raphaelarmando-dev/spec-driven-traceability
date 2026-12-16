package io.github.raphaelarmando.noisyboy.cli;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

// Comando "init <pasta>": cria a pasta specs/ com um requisito e uma tarefa de exemplo.
// Nunca sobrescreve: com uma specs/ já existente, não faz nada.
public final class InitCommand {

	public static final String NAME = "init";

	private static final String USAGE = "usage: java -jar noisy-boy.jar init <folder>";

	private static final Map<String, String> FILES = Map.of("specs/requirements/REQ-001-example.md", """
			---
			id: REQ-001
			title: Example requirement
			type: functional
			status: draft
			priority: must
			milestone: M0
			depends_on: []
			---

			## Context

			Why this is needed.

			## Acceptance criteria

			- **AC-1:** Given something, when something happens, then a result can be checked.
			""", "specs/tasks/TASK-001-example.md", """
			---
			id: TASK-001
			title: Example task
			status: todo
			implements: [REQ-001]
			covers: [REQ-001/AC-1]
			depends_on: []
			milestone: M0
			---

			## Goal

			What changes when the task is done.

			Mark the test with REQ-001/AC-1 and end the commit message with "Refs: TASK-001".
			""");

	private InitCommand() {
	}

	public static int run(String[] args, PrintStream out, PrintStream err) {
		if (args.length != 1) {
			err.println(USAGE);
			return GraphCommand.USAGE_ERROR;
		}
		try {
			Path folder = Path.of(args[0]);
			if (!Files.isDirectory(folder)) {
				err.println("not a folder: " + args[0]);
				return GraphCommand.USAGE_ERROR;
			}
			if (Files.exists(folder.resolve("specs"))) {
				err.println("the folder already has a specs/ folder, nothing was changed");
				return GraphCommand.USAGE_ERROR;
			}
			for (String file : List.copyOf(FILES.keySet()).stream().sorted().toList()) {
				Path path = folder.resolve(file);
				Files.createDirectories(path.getParent());
				Files.writeString(path, FILES.get(file), StandardCharsets.UTF_8);
				out.println("created " + file);
			}
			return GraphCommand.OK;
		}
		catch (InvalidPathException e) {
			err.println("invalid folder: " + args[0]);
			return GraphCommand.USAGE_ERROR;
		}
		catch (IOException e) {
			err.println("could not create the files: " + e.getMessage());
			return GraphCommand.SPEC_ERRORS;
		}
	}

}
