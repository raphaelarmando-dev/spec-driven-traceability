package io.github.raphaelarmando.noisyboy.live;

import java.util.List;

import io.github.raphaelarmando.noisyboy.graph.Graph;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

// JSON do evento "graph" (formato em specs/README.md): o resumo do que mudou, ou os erros das specs
final class LiveEvent {

	private static final JsonMapper MAPPER = JsonMapper.builder().build();

	private LiveEvent() {
	}

	static String changed(GraphDiff diff) {
		ObjectNode root = MAPPER.createObjectNode();
		root.put("schemaVersion", Graph.SCHEMA_VERSION);
		if (diff != null) {
			fill(root.putArray("added"), diff.added());
			fill(root.putArray("removed"), diff.removed());
			fill(root.putArray("changed"), diff.changed());
		}
		return MAPPER.writeValueAsString(root);
	}

	static String errors(List<String> errors) {
		ObjectNode root = MAPPER.createObjectNode();
		root.put("schemaVersion", Graph.SCHEMA_VERSION);
		fill(root.putArray("errors"), errors);
		return MAPPER.writeValueAsString(root);
	}

	private static void fill(ArrayNode array, List<String> values) {
		values.forEach(array::add);
	}

}
