package io.github.raphaelarmando.noisyboy.git;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class CodeFilesTest {

	@Test
	@Tag("REQ-011/AC-6")
	void sourceCountsButBuildConfigurationAndDocsDoNot() {
		assertThat(CodeFiles.count("backend/src/main/java/a/Code.java")).isTrue();
		assertThat(CodeFiles.count("frontend/src/App.tsx")).isTrue();
		assertThat(CodeFiles.count("backend/src/main/resources/application.yml")).isTrue();

		assertThat(CodeFiles.count("backend/pom.xml")).isFalse();
		assertThat(CodeFiles.count("frontend/package.json")).isFalse();
		assertThat(CodeFiles.count("backend/src/main/resources/application.properties")).isFalse();
		assertThat(CodeFiles.count(".github/workflows/ci.yml")).isFalse();
		assertThat(CodeFiles.count("specs/tasks/TASK-001.md")).isFalse();
		assertThat(CodeFiles.count("README.md")).isFalse();
		assertThat(CodeFiles.count("docs/images/home.png")).isFalse();
	}

}
