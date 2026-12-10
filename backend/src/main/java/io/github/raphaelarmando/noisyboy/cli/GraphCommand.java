package io.github.raphaelarmando.noisyboy.cli;

import java.io.PrintStream;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;

import io.github.raphaelarmando.noisyboy.graph.GraphJson;
import io.github.raphaelarmando.noisyboy.graph.GraphResult;
import io.github.raphaelarmando.noisyboy.graph.RepositoryGraph;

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

		GraphResult result = RepositoryGraph.read(folder);
		// Avisos e erros vão para o stderr; o stdout fica só com o JSON
		result.warnings().forEach(err::println);
		if (result.hasErrors()) {
			result.errors().forEach(err::println);
			return SPEC_ERRORS;
		}

		out.print(GraphJson.write(result.graph()));
		out.print('\n');
		return OK;
	}

}
