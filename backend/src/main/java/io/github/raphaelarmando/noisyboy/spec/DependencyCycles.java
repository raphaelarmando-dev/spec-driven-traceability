package io.github.raphaelarmando.noisyboy.spec;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

// Encontra ciclos em depends_on com uma busca em profundidade de três estados:
// NEW (não visitado), ACTIVE (na pilha da busca atual) e DONE (já explorado).
// Chegar num nó ACTIVE significa que voltamos para um nó do caminho atual: é um ciclo.
final class DependencyCycles {

	private enum State {

		NEW, ACTIVE, DONE

	}

	private final Map<String, List<String>> dependsOn;

	private final Map<String, State> states = new HashMap<>();

	private final List<String> path = new ArrayList<>();

	private final List<List<String>> cycles = new ArrayList<>();

	private DependencyCycles(Map<String, List<String>> dependsOn) {
		// Ordem por ID, para os mesmos ciclos saírem sempre na mesma ordem
		this.dependsOn = new TreeMap<>(dependsOn);
	}

	// Cada ciclo vem como caminho fechado: [A, B, A]. IDs desconhecidos são ignorados (já viram erro antes).
	static List<List<String>> find(Map<String, List<String>> dependsOn) {
		DependencyCycles search = new DependencyCycles(dependsOn);
		for (String id : search.dependsOn.keySet()) {
			if (search.state(id) == State.NEW) {
				search.visit(id);
			}
		}
		return search.cycles;
	}

	private void visit(String id) {
		states.put(id, State.ACTIVE);
		path.add(id);
		for (String dependency : dependsOn.get(id).stream().sorted().toList()) {
			if (!dependsOn.containsKey(dependency)) {
				continue;
			}
			switch (state(dependency)) {
				case NEW -> visit(dependency);
				case ACTIVE -> {
					List<String> cycle = new ArrayList<>(path.subList(path.indexOf(dependency), path.size()));
					cycle.add(dependency);
					cycles.add(List.copyOf(cycle));
				}
				case DONE -> {
					// Já explorado por outro caminho, sem ciclo a partir dele
				}
			}
		}
		path.removeLast();
		states.put(id, State.DONE);
	}

	private State state(String id) {
		return states.getOrDefault(id, State.NEW);
	}

}
