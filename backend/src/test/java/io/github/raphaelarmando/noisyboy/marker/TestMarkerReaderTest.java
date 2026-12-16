package io.github.raphaelarmando.noisyboy.marker;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TestMarkerReaderTest {

	private static final Set<String> CRITERIA = Set.of("REQ-001/AC-1", "REQ-001/AC-2");

	@TempDir
	Path repository;

	private void write(String file, String content) throws IOException {
		Path path = repository.resolve(file);
		Files.createDirectories(path.getParent());
		Files.writeString(path, content);
	}

	private MarkerSet read() {
		return new TestMarkerReader().read(repository, CRITERIA);
	}

	@Test
	@Tag("REQ-005/AC-1")
	void findsTagsInJavaTestsWithTheNameOfTheMethodOrClass() throws IOException {
		write("backend/src/test/java/ExampleTest.java", """
				@Tag("REQ-001/AC-2")
				class ExampleTest {

					@Test
					@Tag("integration")
					@Tag("REQ-001/AC-1")
					@DisplayName("with (parentheses)")
					void doesSomething() {
					}
				}
				""");

		MarkerSet result = read();

		assertThat(result.errors()).isEmpty();
		assertThat(result.markers()).containsExactly(
				new TestMarker("REQ-001/AC-2", "ExampleTest", "backend/src/test/java/ExampleTest.java", 1),
				new TestMarker("REQ-001/AC-1", "doesSomething", "backend/src/test/java/ExampleTest.java", 6));
	}

	@Test
	@Tag("REQ-005/AC-1")
	void findsBracketedIdsInTypeScriptTestNames() throws IOException {
		write("frontend/src/App.test.tsx", """
				describe('app', () => {
				  it('[REQ-001/AC-1] shows the "title"', () => {})
				  test.only("[REQ-001/AC-1][REQ-001/AC-2] does both", () => {})
				  it('has no marker', () => {})
				})
				""");

		MarkerSet result = read();

		assertThat(result.errors()).isEmpty();
		assertThat(result.markers()).extracting(TestMarker::criterionId, TestMarker::testName)
			.containsExactly(tuple("REQ-001/AC-1", "[REQ-001/AC-1] shows the \"title\""),
					tuple("REQ-001/AC-1", "[REQ-001/AC-1][REQ-001/AC-2] does both"),
					tuple("REQ-001/AC-2", "[REQ-001/AC-1][REQ-001/AC-2] does both"));
	}

	@Test
	@Tag("REQ-005/AC-1")
	void ignoresMarkersInsideCommentsAndTexts() throws IOException {
		write("src/test/java/ExampleTest.java", """
				class ExampleTest {
					// @Tag("REQ-001/AC-1")
					/* @Tag("REQ-001/AC-1") */
					String line = "@Tag(\\"REQ-001/AC-1\\")";
					String block = \"""
							@Tag("REQ-001/AC-1")
							void fake() {}
							\""";
				}
				""");
		write("src/example.test.ts", """
				// it('[REQ-001/AC-1] commented out', () => {})
				const sample = `
				  it('[REQ-001/AC-1] inside a template', () => {})
				`
				""");

		MarkerSet result = read();

		assertThat(result.markers()).isEmpty();
		assertThat(result.errors()).isEmpty();
	}

	@Test
	@Tag("REQ-005/AC-1")
	void looksOnlyAtTestFilesAndSkipsDependencies() throws IOException {
		write("src/main/java/Main.java", "@Tag(\"REQ-001/AC-1\") class Main {}");
		write("src/App.tsx", "it('[REQ-001/AC-1] not a test file', () => {})");
		write("node_modules/lib/lib.test.ts", "it('[REQ-001/AC-1] from a dependency', () => {})");
		write("target/src/test/java/Copy.java", "@Tag(\"REQ-001/AC-1\") class Copy {}");

		assertThat(read().markers()).isEmpty();
	}

	@Test
	@Tag("REQ-005/AC-2")
	void reportsAMarkerThatPointsToAnUnknownCriterion() throws IOException {
		write("src/test/java/ExampleTest.java", """
				class ExampleTest {
					@Tag("REQ-001/AC-9")
					void wrongNumber() {
					}
				}
				""");

		MarkerSet result = read();

		assertThat(result.markers()).isEmpty();
		assertThat(result.errors()).singleElement()
			.asString()
			.contains("src/test/java/ExampleTest.java", "wrongNumber", "REQ-001/AC-9");
	}

}
