package io.github.raphaelarmando.noisyboy.plan;

import tools.jackson.core.util.DefaultIndenter;
import tools.jackson.core.util.DefaultPrettyPrinter;
import tools.jackson.core.util.Separators;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

// Escreve o impacto em JSON (formato em specs/README.md, "Formato do impacto")
public final class ImpactJson {

	// Indentação de 2 espaços e quebra de linha "\n" em qualquer sistema, para a saída ser sempre igual
	private static final DefaultIndenter INDENTER = new DefaultIndenter("  ", "\n");

	// JsonMapper do Jackson 3 é imutável e seguro entre threads: um só para a classe
	private static final JsonMapper MAPPER = JsonMapper.builder()
		.enable(SerializationFeature.INDENT_OUTPUT)
		.defaultPrettyPrinter(new DefaultPrettyPrinter(
				Separators.createDefaultInstance().withObjectNameValueSpacing(Separators.Spacing.AFTER))
			.withObjectIndenter(INDENTER)
			.withArrayIndenter(INDENTER))
		.build();

	private ImpactJson() {
	}

	public static String write(Impact impact) {
		ObjectNode root = MAPPER.createObjectNode();
		root.put("schemaVersion", Impact.SCHEMA_VERSION);
		root.put("id", impact.source().id());
		root.put("type", impact.source().type().value());

		ArrayNode affected = root.putArray("affected");
		for (Impact.Affected item : impact.affected()) {
			ObjectNode json = affected.addObject();
			json.put("id", item.node().id());
			json.put("type", item.node().type().value());
			if (item.node().title() != null) {
				json.put("title", item.node().title());
			}
			if (item.node().status() != null) {
				json.put("status", item.node().status());
			}
			ArrayNode path = json.putArray("path");
			item.path().forEach(path::add);
		}
		return MAPPER.writeValueAsString(root);
	}

}
