package io.github.raphaelarmando.noisyboy.proof;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

// Lê os relatórios que o build já gerou: XML do Surefire/Failsafe e o JSON do Vitest (vitest-report.json).
// Não roda teste nenhum.
final class ReportReader {

	private static final String VITEST_REPORT = "vitest-report.json";

	private static final Set<String> SKIPPED_FOLDERS = Set.of("node_modules", "node");

	// Nome do método sem os parâmetros que o JUnit acrescenta
	private static final Pattern METHOD = Pattern.compile("^\\w+");

	List<Execution> read(Path root, List<String> warnings) {
		List<Execution> executions = new ArrayList<>();
		try {
			Files.walkFileTree(root, new SimpleFileVisitor<>() {
				@Override
				public FileVisitResult preVisitDirectory(Path folder, BasicFileAttributes attributes) {
					String name = folder.equals(root) ? "" : folder.getFileName().toString();
					boolean skip = name.startsWith(".") || SKIPPED_FOLDERS.contains(name);
					return skip ? FileVisitResult.SKIP_SUBTREE : FileVisitResult.CONTINUE;
				}

				@Override
				public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) {
					String name = file.getFileName().toString();
					Instant time = attributes.lastModifiedTime().toInstant();
					try {
						if (isJUnit(file, name)) {
							junit(file, time, executions);
						}
						else if (name.equals(VITEST_REPORT)) {
							vitest(file, time, executions);
						}
					}
					catch (IOException | SAXException | ParserConfigurationException | JacksonException e) {
						warnings.add("reports: could not read " + root.relativize(file).toString().replace('\\', '/'));
					}
					return FileVisitResult.CONTINUE;
				}
			});
		}
		catch (IOException e) {
			warnings.add("reports: could not search for test reports");
		}
		return executions;
	}

	private static boolean isJUnit(Path file, String name) {
		if (!name.startsWith("TEST-") || !name.endsWith(".xml") || file.getParent() == null) {
			return false;
		}
		String folder = file.getParent().getFileName().toString();
		return folder.equals("surefire-reports") || folder.equals("failsafe-reports");
	}

	private static void junit(Path file, Instant time, List<Execution> executions)
			throws IOException, SAXException, ParserConfigurationException {
		DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
		// O relatório vem do repositório analisado: sem DTD, um XML malicioso não lê arquivos da máquina (XXE)
		factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
		factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
		DocumentBuilder builder = factory.newDocumentBuilder();
		builder.setErrorHandler(new org.xml.sax.helpers.DefaultHandler());

		NodeList cases = builder.parse(file.toFile()).getElementsByTagName("testcase");
		for (int i = 0; i < cases.getLength(); i++) {
			Element test = (Element) cases.item(i);
			Matcher method = METHOD.matcher(test.getAttribute("name"));
			executions.add(new Execution(test.getAttribute("classname"),
					method.find() ? List.of(method.group()) : List.of(), junitResult(test), time));
		}
	}

	private static TestResult junitResult(Element test) {
		if (test.getElementsByTagName("failure").getLength() > 0
				|| test.getElementsByTagName("error").getLength() > 0) {
			return TestResult.FAILED;
		}
		return test.getElementsByTagName("skipped").getLength() > 0 ? TestResult.SKIPPED : TestResult.PASSED;
	}

	private static void vitest(Path file, Instant time, List<Execution> executions) throws IOException {
		for (JsonNode suite : new ObjectMapper().readTree(Files.readAllBytes(file)).path("testResults")) {
			String path = suite.path("name").asString("").replace('\\', '/');
			for (JsonNode test : suite.path("assertionResults")) {
				List<String> names = new ArrayList<>();
				names.add(test.path("title").asString(""));
				test.path("ancestorTitles").forEach(title -> names.add(title.asString("")));
				executions.add(new Execution(path, names, vitestResult(test.path("status").asString("")), time));
			}
		}
	}

	private static TestResult vitestResult(String status) {
		return switch (status) {
			case "passed" -> TestResult.PASSED;
			case "failed" -> TestResult.FAILED;
			default -> TestResult.SKIPPED;
		};
	}

}
