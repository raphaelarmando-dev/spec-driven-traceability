package io.github.raphaelarmando.noisyboy.spec;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

// Lê os campos do front matter e anota cada problema, em vez de parar no primeiro
final class Fields {

	private final Map<String, Object> values;

	private final List<String> problems = new ArrayList<>();

	Fields(Map<String, Object> values) {
		this.values = values;
	}

	String text(String key) {
		Object value = values.get(key);
		if (value == null) {
			problems.add("missing field '" + key + "'");
			return null;
		}
		if (!(value instanceof String text) || text.isBlank()) {
			problems.add("field '" + key + "' must be a non-empty text");
			return null;
		}
		return text.strip();
	}

	String oneOf(String key, Set<String> allowed) {
		String value = text(key);
		if (value != null && !allowed.contains(value)) {
			problems.add("unknown " + key + " '" + value + "' (expected: " + String.join(", ", allowed.stream().sorted().toList()) + ")");
			return null;
		}
		return value;
	}

	<S> S status(Function<String, Optional<S>> parse, List<String> allowed) {
		String value = text("status");
		if (value == null) {
			return null;
		}
		Optional<S> status = parse.apply(value);
		if (status.isEmpty()) {
			problems.add("unknown status '" + value + "' (expected: " + String.join(", ", allowed) + ")");
			return null;
		}
		return status.get();
	}

	List<String> list(String key) {
		Object value = values.get(key);
		if (value == null) {
			problems.add("missing field '" + key + "' (use [] for an empty list)");
			return List.of();
		}
		if (!(value instanceof List<?> items)) {
			problems.add("field '" + key + "' must be a list, like [A, B]");
			return List.of();
		}
		List<String> texts = new ArrayList<>();
		for (Object item : items) {
			if (item instanceof String text && !text.isBlank()) {
				texts.add(text.strip());
			}
			else {
				problems.add("field '" + key + "' must contain only IDs");
			}
		}
		return List.copyOf(texts);
	}

	void problem(String message) {
		problems.add(message);
	}

	List<String> problems() {
		return List.copyOf(problems);
	}

}
