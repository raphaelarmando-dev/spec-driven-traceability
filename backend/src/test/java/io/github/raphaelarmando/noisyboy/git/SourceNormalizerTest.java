package io.github.raphaelarmando.noisyboy.git;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class SourceNormalizerTest {

	@Test
	@Tag("REQ-011/AC-4")
	void ignoresCommentsAndSpacingButNotTextsOrWords() {
		assertThat(SourceNormalizer.normalize("int a = 1; // um\n/* dois */")).isEqualTo("int a=1;");
		// Dentro de texto, espaços e "//" contam
		assertThat(SourceNormalizer.normalize("url = \"http://x  y\"")).isEqualTo("url=\"http://x  y\"");
		assertThat(SourceNormalizer.normalize("int a")).isNotEqualTo(SourceNormalizer.normalize("inta"));
	}

}
