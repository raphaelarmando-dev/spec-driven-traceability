package io.github.raphaelarmando.noisyboy.graph;

import java.util.List;

import io.github.raphaelarmando.noisyboy.git.DriftCommit;
import tools.jackson.core.util.DefaultIndenter;
import tools.jackson.core.util.DefaultPrettyPrinter;
import tools.jackson.core.util.Separators;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

// Escreve o grafo em JSON. O formato está documentado em specs/README.md ("Formato do grafo").
// O modelo (Graph, Node, Edge) não conhece o Jackson: a ordem dos campos é decidida aqui.
public final class GraphJson {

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

	private GraphJson() {
	}

	public static String write(Graph graph) {
		ObjectNode root = MAPPER.createObjectNode();
		root.put("schemaVersion", graph.schemaVersion());
		putIfPresent(root, "root", graph.root());

		ArrayNode nodes = root.putArray("nodes");
		for (Node node : graph.nodes()) {
			ObjectNode json = nodes.addObject();
			json.put("id", node.id());
			json.put("type", node.type().value());
			putIfPresent(json, "title", node.title());
			putIfPresent(json, "status", node.status());
			putIfPresent(json, "file", node.file());
			putIfPresent(json, "text", node.text());
			if (node.covered() != null) {
				json.put("covered", node.covered().booleanValue());
			}
			if (node.line() != null) {
				json.put("line", node.line().intValue());
			}
			putIfPresent(json, "result", node.result());
			putIfPresent(json, "proof", node.proof());
			if (node.drift() != null) {
				writeDrift(json.putArray("drift"), node.drift());
			}
		}

		ArrayNode edges = root.putArray("edges");
		for (Edge edge : graph.edges()) {
			ObjectNode json = edges.addObject();
			json.put("from", edge.from());
			json.put("to", edge.to());
			json.put("type", edge.type().value());
		}

		return MAPPER.writeValueAsString(root);
	}

	private static void writeDrift(ArrayNode array, List<DriftCommit> commits) {
		for (DriftCommit commit : commits) {
			ObjectNode json = array.addObject();
			json.put("commit", commit.commit());
			json.put("date", commit.date());
			json.put("author", commit.author());
			json.put("message", commit.message());
			ArrayNode files = json.putArray("files");
			commit.files().forEach(files::add);
		}
	}

	// Campo que não se aplica ao tipo do nó fica fora do JSON, em vez de aparecer como null
	private static void putIfPresent(ObjectNode json, String name, String value) {
		if (value != null) {
			json.put(name, value);
		}
	}

}
