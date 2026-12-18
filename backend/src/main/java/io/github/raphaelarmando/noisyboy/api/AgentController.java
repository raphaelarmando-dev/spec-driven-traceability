package io.github.raphaelarmando.noisyboy.api;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import io.github.raphaelarmando.noisyboy.agent.AgentContract;
import io.github.raphaelarmando.noisyboy.agent.AgentJson;
import io.github.raphaelarmando.noisyboy.graph.GraphResult;
import io.github.raphaelarmando.noisyboy.graph.RepositoryGraph;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Contrato para orquestradores de agentes (REQ-010). Só leitura: o git continua sendo a fonte da verdade.
// O ID da tarefa só é comparado com os nós do grafo: nunca vira um caminho no disco.
@RestController
@RequestMapping("/api/tasks")
public class AgentController {

	private final Path repository;

	public AgentController(@Value("${noisy-boy.repository:.}") String repository) {
		this.repository = Path.of(repository);
	}

	@GetMapping(path = "/ready", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?> ready() {
		return answer(contract -> Optional.of(AgentJson.ready(contract.ready())), null);
	}

	@GetMapping(path = "/{id}/context", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?> context(@PathVariable String id) {
		return answer(contract -> contract.context(id).map(AgentJson::context), id);
	}

	@GetMapping(path = "/{id}/verification", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?> verification(@PathVariable String id) {
		return answer(contract -> contract.verification(id).map(AgentJson::verification), id);
	}

	private ResponseEntity<?> answer(java.util.function.Function<AgentContract, Optional<String>> action, String id) {
		GraphResult result = RepositoryGraph.read(repository);
		if (result.hasErrors()) {
			return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT)
				.body(Map.<String, List<String>>of("errors", result.errors()));
		}
		return action.apply(new AgentContract(result.graph()))
			.<ResponseEntity<?>>map(ResponseEntity::ok)
			.orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
				.body(Map.<String, List<String>>of("errors", List.of("no task with id: " + id))));
	}

}
