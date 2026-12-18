package io.github.raphaelarmando.noisyboy.git;

import java.util.Set;

// Quais arquivos de uma tarefa contam para o drift. Specs, documentação, imagens e lock files não contam,
// nem os arquivos de build e de configuração: eles mudam por qualquer tarefa (uma dependência nova, uma
// porta) sem mudar o que cada uma entrega.
public final class CodeFiles {

	private static final Set<String> SHARED_NAMES = Set.of("pom.xml", "package.json", "package-lock.json",
			"application.properties", "mise.toml", ".gitattributes", ".gitignore", "dependabot.yml");

	private static final Set<String> SHARED_FOLDERS = Set.of("specs/", ".github/", ".githooks/", "docs/");

	private CodeFiles() {
	}

	public static boolean count(String file) {
		String name = file.substring(file.lastIndexOf('/') + 1);
		return SHARED_FOLDERS.stream().noneMatch(file::startsWith) && !SHARED_NAMES.contains(name)
				&& !file.matches("(?i).*\\.(md|png|jpg|jpeg|gif|svg|webp)");
	}

}
