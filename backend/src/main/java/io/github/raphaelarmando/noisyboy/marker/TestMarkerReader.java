package io.github.raphaelarmando.noisyboy.marker;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import io.github.raphaelarmando.noisyboy.spec.ReadError;

// Procura nos testes do repositório os marcadores de critério:
// Java: @Tag("REQ-001/AC-1") em arquivos .java dentro de src/test/
// TypeScript: it("[REQ-001/AC-1] ...") em arquivos .test.ts(x) ou .spec.ts(x)
public final class TestMarkerReader {

	// Pastas com dependências ou arquivos gerados
	private static final Set<String> SKIPPED_FOLDERS = Set.of("node_modules", "node", "target", "build", "dist");

	private static final Pattern CRITERION_ID = Pattern.compile("REQ-\\d+/AC-\\d+");

	private static final Pattern JAVA_TAG = Pattern.compile("@Tag\\s*\\(\\s*\"([^\"\\n]*)\"\\s*\\)");

	private static final Pattern ANNOTATION = Pattern.compile("\\s*@[\\w.]+");

	private static final Pattern JAVA_TYPE_NAME = Pattern.compile("\\b(?:class|interface|record|enum)\\s+(\\w+)");

	private static final Pattern JAVA_METHOD_NAME = Pattern.compile("(\\w+)\\s*\\(");

	private static final Pattern TYPESCRIPT_FILE = Pattern.compile(".*\\.(test|spec)\\.tsx?");

	// it("nome"), test('nome'), describe(`nome`) e variações como it.only(
	private static final Pattern TYPESCRIPT_TEST = Pattern
		.compile("\\b(?:it|test|describe)(?:\\.\\w+)*\\s*\\(\\s*([\"'`])([^\"'`]*)\\1");

	private static final Pattern BRACKETED_ID = Pattern.compile("\\[(REQ-\\d+/AC-\\d+)\\]");

	public MarkerSet read(Path root, Set<String> knownCriteria) {
		List<TestMarker> found = new ArrayList<>();
		List<ReadError> errors = new ArrayList<>();

		for (Path file : testFiles(root, errors)) {
			String relative = slashes(root.relativize(file));
			try {
				String source = Files.readString(file, StandardCharsets.UTF_8).replace("\r\n", "\n");
				found.addAll(relative.endsWith(".java") ? java(source, relative) : typescript(source, relative));
			}
			catch (IOException e) {
				errors.add(new ReadError(Path.of(relative), "cannot read the file: " + e.getMessage()));
			}
		}

		// Marcador para critério que não existe é erro: quase sempre é um número digitado errado
		List<TestMarker> valid = new ArrayList<>();
		for (TestMarker marker : found) {
			if (knownCriteria.contains(marker.criterionId())) {
				valid.add(marker);
			}
			else {
				errors.add(new ReadError(Path.of(marker.file()), "test '" + marker.testName()
						+ "' refers to unknown criterion '" + marker.criterionId() + "'"));
			}
		}
		return new MarkerSet(valid, errors);
	}

	private List<Path> testFiles(Path root, List<ReadError> errors) {
		List<Path> files = new ArrayList<>();
		try {
			Files.walkFileTree(root, new SimpleFileVisitor<>() {
				@Override
				public FileVisitResult preVisitDirectory(Path folder, BasicFileAttributes attributes) {
					if (folder.equals(root)) {
						return FileVisitResult.CONTINUE;
					}
					String name = folder.getFileName().toString();
					// Pastas ocultas (.git, .idea...) também ficam de fora
					boolean skip = name.startsWith(".") || SKIPPED_FOLDERS.contains(name);
					return skip ? FileVisitResult.SKIP_SUBTREE : FileVisitResult.CONTINUE;
				}

				@Override
				public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) {
					if (isTestFile(slashes(root.relativize(file)))) {
						files.add(file);
					}
					return FileVisitResult.CONTINUE;
				}
			});
		}
		catch (IOException e) {
			errors.add(new ReadError(root, "cannot search for tests: " + e.getMessage()));
		}
		// Ordem fixa: a ordem dos arquivos muda de um sistema para outro
		files.sort(Comparator.comparing(file -> slashes(root.relativize(file))));
		return files;
	}

	private static boolean isTestFile(String path) {
		if (path.endsWith(".java")) {
			return path.startsWith("src/test/") || path.contains("/src/test/");
		}
		return TYPESCRIPT_FILE.matcher(path).matches();
	}

	private List<TestMarker> java(String source, String file) {
		String code = SourceMask.mask(source);
		List<TestMarker> markers = new ArrayList<>();
		Matcher tag = JAVA_TAG.matcher(code);
		while (tag.find()) {
			// A posição vem do código mascarado; o texto, do original
			String value = source.substring(tag.start(1), tag.end(1));
			if (CRITERION_ID.matcher(value).matches()) {
				markers.add(new TestMarker(value, annotatedName(code, tag.end()), file, lineAt(source, tag.start())));
			}
		}
		return markers;
	}

	// Nome do método ou da classe que vem depois da anotação, pulando as outras anotações
	private static String annotatedName(String code, int from) {
		int position = from;
		Matcher annotation = ANNOTATION.matcher(code);
		while (annotation.region(position, code.length()).lookingAt()) {
			position = afterArguments(code, annotation.end());
		}
		int brace = code.indexOf('{', position);
		String declaration = code.substring(position, brace < 0 ? code.length() : brace);
		Matcher type = JAVA_TYPE_NAME.matcher(declaration);
		if (type.find()) {
			return type.group(1);
		}
		Matcher method = JAVA_METHOD_NAME.matcher(declaration);
		return method.find() ? method.group(1) : "unknown";
	}

	// Pula os parênteses de uma anotação, se houver
	private static int afterArguments(String code, int from) {
		int i = from;
		while (i < code.length() && Character.isWhitespace(code.charAt(i))) {
			i++;
		}
		if (i >= code.length() || code.charAt(i) != '(') {
			return from;
		}
		int depth = 0;
		for (; i < code.length(); i++) {
			if (code.charAt(i) == '(') {
				depth++;
			}
			else if (code.charAt(i) == ')' && --depth == 0) {
				return i + 1;
			}
		}
		return code.length();
	}

	private List<TestMarker> typescript(String source, String file) {
		String code = SourceMask.mask(source);
		List<TestMarker> markers = new ArrayList<>();
		Matcher test = TYPESCRIPT_TEST.matcher(code);
		while (test.find()) {
			String name = source.substring(test.start(2), test.end(2));
			Matcher id = BRACKETED_ID.matcher(name);
			while (id.find()) {
				markers.add(new TestMarker(id.group(1), name, file, lineAt(source, test.start())));
			}
		}
		return markers;
	}

	private static int lineAt(String source, int position) {
		return (int) source.substring(0, position).chars().filter(c -> c == '\n').count() + 1;
	}

	private static String slashes(Path path) {
		return path.toString().replace('\\', '/');
	}

}
