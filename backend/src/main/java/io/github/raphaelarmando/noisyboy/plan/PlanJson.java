package io.github.raphaelarmando.noisyboy.plan;

import io.github.raphaelarmando.noisyboy.spec.Task;
import tools.jackson.core.util.DefaultIndenter;
import tools.jackson.core.util.DefaultPrettyPrinter;
import tools.jackson.core.util.Separators;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

// Escreve o plano em JSON, com a mesma formatação do grafo (formato em specs/README.md, "Formato do plano")
public final class PlanJson {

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

	private PlanJson() {
	}

	public static String write(Plan plan) {
		ObjectNode root = MAPPER.createObjectNode();
		root.put("schemaVersion", Plan.SCHEMA_VERSION);
		if (plan.milestone() != null) {
			root.put("milestone", plan.milestone());
		}
		writeTasks(root.putArray("order"), plan.order());
		writeTasks(root.putArray("criticalPath"), plan.criticalPath());
		return MAPPER.writeValueAsString(root);
	}

	private static void writeTasks(ArrayNode array, Iterable<Task> tasks) {
		for (Task task : tasks) {
			ObjectNode json = array.addObject();
			json.put("id", task.id());
			json.put("title", task.title());
			json.put("status", task.status().value());
			json.put("milestone", task.milestone());
		}
	}

}
