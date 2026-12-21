package io.github.raphaelarmando.noisyboy.live;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.List;
import java.util.Objects;
import java.util.Set;

// Um número que muda quando algum arquivo do repositório muda (nome, data ou tamanho).
// Do .git só entram HEAD e a ponta da main: é o que muda quando chega um commit.
final class Fingerprint {

	private static final Set<String> SKIPPED = Set.of("node_modules", "node", "target", "build", "dist");

	private static final List<String> GIT_FILES = List.of(".git/HEAD", ".git/refs/heads/main", ".git/packed-refs");

	private Fingerprint() {
	}

	static long of(Path root) {
		long[] sum = { 0 };
		try {
			Files.walkFileTree(root, new SimpleFileVisitor<>() {
				@Override
				public FileVisitResult preVisitDirectory(Path folder, BasicFileAttributes attributes) {
					String name = folder.getFileName() == null ? "" : folder.getFileName().toString();
					boolean skip = !folder.equals(root) && (name.startsWith(".") || SKIPPED.contains(name));
					return skip ? FileVisitResult.SKIP_SUBTREE : FileVisitResult.CONTINUE;
				}

				@Override
				public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) {
					sum[0] += entry(root, file, attributes);
					return FileVisitResult.CONTINUE;
				}

				@Override
				public FileVisitResult visitFileFailed(Path file, IOException e) {
					// Arquivo que sumiu no meio da leitura: a próxima leitura enxerga
					return FileVisitResult.CONTINUE;
				}
			});
		}
		catch (IOException e) {
			// Sem leitura, o número fica como está e o próximo ciclo tenta de novo
		}
		for (String git : GIT_FILES) {
			Path file = root.resolve(git);
			try {
				if (Files.exists(file)) {
					sum[0] += entry(root, file, Files.readAttributes(file, BasicFileAttributes.class));
				}
			}
			catch (IOException e) {
				// Idem
			}
		}
		return sum[0];
	}

	private static long entry(Path root, Path file, BasicFileAttributes attributes) {
		return Objects.hash(root.relativize(file).toString(), attributes.lastModifiedTime().toMillis(), attributes.size());
	}

}
