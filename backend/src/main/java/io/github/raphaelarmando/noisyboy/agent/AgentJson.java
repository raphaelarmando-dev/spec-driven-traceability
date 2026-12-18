package io.github.raphaelarmando.noisyboy.agent;

import java.util.List;

import io.github.raphaelarmando.noisyboy.graph.Node;
import tools.jackson.core.util.DefaultIndenter;
import tools.jackson.core.util.DefaultPrettyPrinter;
import tools.jackson.core.util.Separators;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

// JSON do contrato (formato em specs/README.md, "Formato do contrato para agentes")
public final class AgentJson {

	private static final DefaultIndenter INDENTER = new DefaultIndenter("  ", "\n");

	private static final JsonMapper MAPPER = JsonMapper.builder()
		.enable(SerializationFeature.INDENT_OUTPUT)
		.defaultPrettyPrinter(new DefaultPrettyPrinter(
				Separators.createDefaultInstance().withObjectNameValueSpacing(Separators.Spacing.AFTER))
			.withObjectIndenter(INDENTER)
			.withArrayIndenter(INDENTER))
		.build();

	private AgentJson() {
	}

	public static String context(AgentContract.TaskContext context) {
		ObjectNode root = start();
		item(root.putObject("task"), context.task());
		ArrayNode requirements = root.putArray("requirements");
		context.requirements().forEach(node -> item(requirements.addObject(), node));

		ArrayNode criteria = root.putArray("criteria");
		for (AgentContract.CriterionContext criterion : context.criteria()) {
			ObjectNode json = criteria.addObject();
			json.put("id", criterion.criterion().id());
			putIfPresent(json, "text", criterion.criterion().text());
			json.put("covered", Boolean.TRUE.equals(criterion.criterion().covered()));
			putIfPresent(json, "proof", criterion.criterion().proof());
			ArrayNode tests = json.putArray("tests");
			criterion.tests().forEach(test -> {
				ObjectNode testJson = tests.addObject();
				testJson.put("id", test.id());
				putIfPresent(testJson, "title", test.title());
				putIfPresent(testJson, "file", test.file());
				putIfPresent(testJson, "result", test.result());
			});
		}

		ArrayNode dependencies = root.putArray("dependencies");
		context.dependencies().forEach(node -> {
			ObjectNode json = dependencies.addObject();
			item(json, node);
			json.put("done", "done".equals(node.status()));
		});
		ArrayNode files = root.putArray("files");
		context.files().forEach(node -> files.add(node.id()));
		return MAPPER.writeValueAsString(root);
	}

	public static String verification(AgentContract.Verification verification) {
		ObjectNode root = start();
		item(root.putObject("task"), verification.task());
		ArrayNode criteria = root.putArray("criteria");
		for (AgentContract.CriterionCheck check : verification.criteria()) {
			ObjectNode json = criteria.addObject();
			json.put("id", check.criterion().id());
			json.put("hasTest", check.tests() > 0);
			json.put("tests", check.tests());
			putIfPresent(json, "proof", check.criterion().proof());
		}
		root.put("deliverable", verification.deliverable());
		ArrayNode missing = root.putArray("missing");
		verification.missing().forEach(missing::add);
		return MAPPER.writeValueAsString(root);
	}

	public static String ready(List<Node> tasks) {
		ObjectNode root = start();
		ArrayNode array = root.putArray("tasks");
		tasks.forEach(node -> item(array.addObject(), node));
		return MAPPER.writeValueAsString(root);
	}

	static ObjectNode start() {
		ObjectNode root = MAPPER.createObjectNode();
		root.put("schemaVersion", AgentContract.SCHEMA_VERSION);
		return root;
	}

	static String write(ObjectNode root) {
		return MAPPER.writeValueAsString(root);
	}

	static void item(ObjectNode json, Node node) {
		json.put("id", node.id());
		putIfPresent(json, "title", node.title());
		putIfPresent(json, "status", node.status());
		putIfPresent(json, "file", node.file());
	}

	static void putIfPresent(ObjectNode json, String name, String value) {
		if (value != null) {
			json.put(name, value);
		}
	}

}
