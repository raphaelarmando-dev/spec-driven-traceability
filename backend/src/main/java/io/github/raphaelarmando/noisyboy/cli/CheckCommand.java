package io.github.raphaelarmando.noisyboy.cli;

import java.io.PrintStream;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.List;

import io.github.raphaelarmando.noisyboy.graph.GraphResult;
import io.github.raphaelarmando.noisyboy.graph.Node;
import io.github.raphaelarmando.noisyboy.graph.NodeType;
import io.github.raphaelarmando.noisyboy.graph.RepositoryGraph;

// Comando "check <pasta>": para o CI. Sai com 1 quando há drift, critério quebrado ou erro nas specs.
// Promessa sem prova é só informada: sem relatórios no CI, ela não diz que algo quebrou.
public final class CheckCommand {

	public static final String NAME = "check";

	private static final String USAGE = "usage: java -jar noisy-boy.jar check <folder>";

	private CheckCommand() {
	}

	public static int run(String[] args, PrintStream out, PrintStream err) {
		if (args.length != 1) {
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

		List<Node> nodes = result.graph().nodes();
		List<Node> drifted = nodes.stream().filter(node -> node.drift() != null).toList();
		List<Node> broken = nodes.stream().filter(node -> "broken".equals(node.proof())).toList();
		long promises = nodes.stream()
			.filter(node -> node.type() == NodeType.CRITERION && Boolean.TRUE.equals(node.covered())
					&& "unproven".equals(node.proof()))
			.count();

		drifted.forEach(node -> {
			out.println("drift  " + node.id());
			node.drift()
				.forEach(commit -> out.println("       " + commit.commit() + " " + commit.message() + " ("
						+ String.join(", ", commit.files()) + ")"));
		});
		broken.forEach(node -> out.println("broken " + node.id()));
		out.println("check: " + drifted.size() + " with drift, " + broken.size() + " broken, " + promises
				+ " promised without proof");
		return drifted.isEmpty() && broken.isEmpty() ? GraphCommand.OK : GraphCommand.SPEC_ERRORS;
	}

}
