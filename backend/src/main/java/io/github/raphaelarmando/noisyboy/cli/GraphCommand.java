package io.github.raphaelarmando.noisyboy.cli;

import java.io.PrintStream;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Set;
import java.util.stream.Collectors;

import io.github.raphaelarmando.noisyboy.git.GitHistoryReader;
import io.github.raphaelarmando.noisyboy.git.History;
import io.github.raphaelarmando.noisyboy.graph.GraphBuilder;
import io.github.raphaelarmando.noisyboy.graph.GraphJson;
import io.github.raphaelarmando.noisyboy.marker.MarkerSet;
import io.github.raphaelarmando.noisyboy.marker.TestMarkerReader;
import io.github.raphaelarmando.noisyboy.spec.Criterion;
import io.github.raphaelarmando.noisyboy.spec.SpecReader;
import io.github.raphaelarmando.noisyboy.spec.SpecSet;
import io.github.raphaelarmando.noisyboy.spec.Task;

// Comando "graph <pasta>": lê as specs e imprime o grafo em JSON, sem subir o Spring.
// As saídas vêm por parâmetro para o teste conseguir capturar o que foi impresso.
public final class GraphCommand {

	public static final String NAME = "graph";

	// Códigos de saída: scripts e o CI decidem o que fazer por eles
	static final int OK = 0;
	static final int SPEC_ERRORS = 1;
	static final int USAGE_ERROR = 2;

	private static final String USAGE = "usage: java -jar noisy-boy.jar graph <folder>";

	private GraphCommand() {
	}

	// args são os argumentos depois da palavra "graph"
	public static int run(String[] args, PrintStream out, PrintStream err) {
		if (args.length != 1) {
			err.println(USAGE);
			return USAGE_ERROR;
		}
		Path folder;
		try {
			folder = Path.of(args[0]);
		}
		catch (InvalidPathException e) {
			err.println("invalid folder: " + args[0]);
			return USAGE_ERROR;
		}

		SpecSet specs = new SpecReader().read(folder);
		if (specs.hasErrors()) {
			// Sem JSON: um grafo incompleto não pode passar por completo
			specs.errors().forEach(err::println);
			return SPEC_ERRORS;
		}

		// Os testes só são lidos com as specs certas, senão todo marcador pareceria errado
		MarkerSet tests = new TestMarkerReader().read(folder, criterionIds(specs));
		if (tests.hasErrors()) {
			tests.errors().forEach(err::println);
			return SPEC_ERRORS;
		}

		// Problema no histórico é só aviso: vai para o stderr e o grafo sai mesmo assim
		History history = new GitHistoryReader().read(folder, taskIds(specs));
		history.warnings().forEach(err::println);

		out.print(GraphJson.write(GraphBuilder.build(specs, tests.markers(), history.changes())));
		out.print('\n');
		return OK;
	}

	private static Set<String> taskIds(SpecSet specs) {
		return specs.tasks().stream().map(Task::id).collect(Collectors.toSet());
	}

	private static Set<String> criterionIds(SpecSet specs) {
		return specs.requirements()
			.stream()
			.flatMap(requirement -> requirement.criteria().stream())
			.map(Criterion::fullId)
			.collect(Collectors.toSet());
	}

}
