package io.github.raphaelarmando.noisyboy.cli;

import java.io.PrintStream;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;

import io.github.raphaelarmando.noisyboy.plan.Plan;
import io.github.raphaelarmando.noisyboy.plan.PlanJson;
import io.github.raphaelarmando.noisyboy.spec.SpecReader;
import io.github.raphaelarmando.noisyboy.spec.SpecSet;

// Comando "plan <pasta> [--milestone M2]": ordem das tarefas e caminho crítico em JSON.
// Só lê as specs (sem git e sem testes), então é rápido. Mesmos códigos de saída do "graph".
public final class PlanCommand {

	public static final String NAME = "plan";

	private static final String USAGE = "usage: java -jar noisy-boy.jar plan <folder> [--milestone <name>]";

	private PlanCommand() {
	}

	// args são os argumentos depois da palavra "plan"
	public static int run(String[] args, PrintStream out, PrintStream err) {
		String milestone = null;
		if (args.length == 3 && args[1].equals("--milestone") && !args[2].isBlank()) {
			milestone = args[2];
		}
		else if (args.length != 1) {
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

		SpecSet specs = new SpecReader().read(folder);
		if (specs.hasErrors()) {
			specs.errors().forEach(err::println);
			return GraphCommand.SPEC_ERRORS;
		}

		out.print(PlanJson.write(Plan.of(specs.tasks(), milestone)));
		out.print('\n');
		return GraphCommand.OK;
	}

}
