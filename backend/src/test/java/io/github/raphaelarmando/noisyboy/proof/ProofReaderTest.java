package io.github.raphaelarmando.noisyboy.proof;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import io.github.raphaelarmando.noisyboy.marker.TestMarker;
import org.eclipse.jgit.api.Git;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

// Relatórios de mentira numa pasta temporária, no formato do Surefire e do Vitest
class ProofReaderTest {

	private static final String JAVA = "backend/src/test/java/a/ReaderTest.java";

	private static final String TS = "frontend/src/App.test.tsx";

	@TempDir
	Path root;

	private Path write(String file, String content) throws IOException {
		Path path = root.resolve(file);
		Files.createDirectories(path.getParent());
		return Files.writeString(path, content);
	}

	private Path junit(String cases) throws IOException {
		return write("backend/target/surefire-reports/TEST-a.ReaderTest.xml", "<testsuite>" + cases + "</testsuite>");
	}

	private static TestMarker marker(String name, String file) {
		return new TestMarker("REQ-001/AC-1", name, file);
	}

	private Proof read(TestMarker... markers) {
		return new ProofReader().read(root, List.of(markers));
	}

	@Test
	@Tag("REQ-012/AC-1")
	void eachMarkedTestGetsTheResultFromTheReports() throws IOException {
		junit("""
				<testcase classname="a.ReaderTest" name="passes"/>
				<testcase classname="a.ReaderTest" name="fails(String)[1]"><failure/></testcase>
				<testcase classname="a.ReaderTest" name="ignored"><skipped/></testcase>
				""");
		write("frontend/target/vitest-report.json", """
				{"testResults":[{"name":"C:/repo/frontend/src/App.test.tsx","assertionResults":[
				{"title":"[REQ-001/AC-1] shows","ancestorTitles":[],"status":"passed"}]}]}
				""");

		assertThat(read(marker("passes", JAVA), marker("fails", JAVA), marker("ignored", JAVA), marker("missing", JAVA),
				marker("[REQ-001/AC-1] shows", TS))
			.results()).containsEntry(JAVA + "#passes", TestResult.PASSED)
			.containsEntry(JAVA + "#fails", TestResult.FAILED)
			.containsEntry(JAVA + "#ignored", TestResult.SKIPPED)
			.containsEntry(JAVA + "#missing", TestResult.NOT_RUN)
			.containsEntry(TS + "#[REQ-001/AC-1] shows", TestResult.PASSED);
	}

	@Test
	@Tag("REQ-012/AC-4")
	void aReportOlderThanTheTestCommitIsStale() throws Exception {
		Path report = junit("<testcase classname=\"a.ReaderTest\" name=\"passes\"/>");
		Files.setLastModifiedTime(report, FileTime.from(Instant.now().minus(1, ChronoUnit.HOURS)));
		try (Git git = Git.init().setDirectory(root.toFile()).call()) {
			write("README.md", "x");
			git.add().addFilepattern("README.md").call();
			git.commit().setMessage("initial").setSign(false).call();
			write(JAVA, "class ReaderTest {}");
			git.add().addFilepattern(JAVA).call();
			git.commit().setMessage("change the test").setSign(false).call();
		}

		assertThat(read(marker("passes", JAVA)).results()).containsEntry(JAVA + "#passes", TestResult.STALE);
	}

	@Test
	@Tag("REQ-012/AC-1")
	void aReportWithADoctypeIsRefusedWithAWarning() throws IOException {
		write("target/surefire-reports/TEST-evil.xml", "<!DOCTYPE x [<!ENTITY e SYSTEM \"file:///etc/passwd\">]><x>&e;</x>");

		Proof proof = read(marker("passes", JAVA));

		assertThat(proof.results()).isEmpty();
		assertThat(proof.warnings()).containsExactly("reports: could not read target/surefire-reports/TEST-evil.xml");
	}

}
