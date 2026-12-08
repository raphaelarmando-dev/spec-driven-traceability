package io.github.raphaelarmando.noisyboy.spec;

import java.util.LinkedHashMap;
import java.util.Map;

import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import org.yaml.snakeyaml.error.YAMLException;

// Separa o bloco YAML entre as linhas "---" do resto do Markdown (o corpo)
record FrontMatter(Map<String, Object> fields, String body) {

	private static final String FENCE = "---\n";

	static FrontMatter parse(String content) throws SpecFormatException {
		String text = content.replace("\r\n", "\n");
		if (text.startsWith("\uFEFF")) {
			text = text.substring(1);
		}
		if (!text.endsWith("\n")) {
			text = text + "\n";
		}
		if (!text.startsWith(FENCE)) {
			throw new SpecFormatException("missing front matter: the file must start with a '---' line");
		}

		int end = text.indexOf("\n" + FENCE, FENCE.length() - 1);
		if (end < 0) {
			throw new SpecFormatException("front matter is not closed: missing the second '---' line");
		}
		String yaml = text.substring(FENCE.length(), end + 1);
		String body = text.substring(end + 1 + FENCE.length());

		return new FrontMatter(loadFields(yaml), body);
	}

	// SafeConstructor: o YAML vira só mapas, listas e textos, nunca objetos Java arbitrários
	private static Map<String, Object> loadFields(String yaml) throws SpecFormatException {
		Object loaded;
		try {
			loaded = new Yaml(new SafeConstructor(new LoaderOptions())).load(yaml);
		}
		catch (YAMLException e) {
			throw new SpecFormatException("invalid YAML in front matter: " + firstLine(e.getMessage()));
		}
		if (!(loaded instanceof Map<?, ?> map)) {
			throw new SpecFormatException("front matter must be a list of 'key: value' fields");
		}
		Map<String, Object> fields = new LinkedHashMap<>();
		map.forEach((key, value) -> fields.put(String.valueOf(key), value));
		return fields;
	}

	private static String firstLine(String message) {
		if (message == null) {
			return "unknown error";
		}
		int newline = message.indexOf('\n');
		return newline < 0 ? message : message.substring(0, newline);
	}

}
