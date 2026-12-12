package io.github.raphaelarmando.noisyboy;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import io.github.raphaelarmando.noisyboy.cli.GraphCommand;
import io.github.raphaelarmando.noisyboy.cli.PlanCommand;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class NoisyBoyApplication {

	public static void main(String[] args) {
		// Linha de comando: responde e termina, sem iniciar o Spring
		if (args.length > 0 && (args[0].equals(GraphCommand.NAME) || args[0].equals(PlanCommand.NAME))) {
			// Sem o Spring, o Logback imprimiria logs de debug do JGit no meio do JSON
			System.setProperty("logback.configurationFile", "logback-cli.xml");
			PrintStream out = utf8(FileDescriptor.out);
			PrintStream err = utf8(FileDescriptor.err);
			String[] rest = Arrays.copyOfRange(args, 1, args.length);
			int exitCode = args[0].equals(GraphCommand.NAME) ? GraphCommand.run(rest, out, err)
					: PlanCommand.run(rest, out, err);
			out.flush();
			err.flush();
			System.exit(exitCode);
		}
		SpringApplication.run(NoisyBoyApplication.class, args);
	}

	// No Windows a saída padrão do Java não é UTF-8, e os acentos das specs sairiam quebrados
	private static PrintStream utf8(FileDescriptor descriptor) {
		return new PrintStream(new FileOutputStream(descriptor), false, StandardCharsets.UTF_8);
	}

}
