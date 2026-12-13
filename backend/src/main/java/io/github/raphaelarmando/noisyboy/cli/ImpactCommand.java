package io.github.raphaelarmando.noisyboy.cli;

import java.io.PrintStream;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Optional;

import io.github.raphaelarmando.noisyboy.graph.GraphResult;
import io.github.raphaelarmando.noisyboy.graph.Node;
import io.github.raphaelarmando.noisyboy.graph.RepositoryGraph;
import io.github.raphaelarmando.noisyboy.plan.Impact;
import io.github.raphaelarmando.noisyboy.plan.ImpactJson;

// Comando "impact <pasta> <id>": o que uma mudança num requisito ou arquivo afeta, em JSON.
// Mesmos códigos de saída do "graph".
public final class ImpactCommand {

	public static final String NAME = "impact";

	private static final String USAGE = "usage: java -jar noisy-boy.jar impact <folder> <requirement-id | file>";

	private ImpactCommand() {
	}

	// args são os argumentos depois da palavra "impact"
	public static int run(String[] args, PrintStream out, PrintStream err) {
		if (args.length != 2) {
			err.println(USAGE);
			return GraphCommand.USAGE_ERROR;
		}
		Path folder;
		try {
			folder = Path.of(args[0]);
		}
		catch (InvalidPathException e) {
			err.println("invalid folder: " + args[0]);
			return GraphCommand.USAGE_ERROR;
		}

		GraphResult result = RepositoryGraph.read(folder);
		result.warnings().forEach(err::println);
		if (result.hasErrors()) {
			result.errors().forEach(err::println);
			return GraphCommand.SPEC_ERRORS;
		}

		// No Windows o caminho costuma vir com "\"; no grafo os IDs de arquivo usam "/"
		String id = args[1].replace('\\', '/');
		Optional<Node> source = Impact.find(result.graph(), id).filter(Impact::supports);
		if (source.isEmpty()) {
			err.println("no requirement or file with id: " + id);
			return GraphCommand.USAGE_ERROR;
		}

		out.print(ImpactJson.write(Impact.of(result.graph(), source.get())));
		out.print('\n');
		return GraphCommand.OK;
	}

}
