package io.github.raphaelarmando.noisyboy.api;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import io.github.raphaelarmando.noisyboy.graph.GraphResult;
import io.github.raphaelarmando.noisyboy.graph.Node;
import io.github.raphaelarmando.noisyboy.graph.RepositoryGraph;
import io.github.raphaelarmando.noisyboy.plan.Impact;
import io.github.raphaelarmando.noisyboy.plan.ImpactJson;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// Impacto de um requisito ou arquivo. O ID vem como parâmetro porque o de um arquivo tem barras.
// O ID só é comparado com os nós do grafo: nunca vira um caminho no disco.
@RestController
@RequestMapping("/api/impact")
public class ImpactController {

	private final Path repository;

	public ImpactController(@Value("${noisy-boy.repository:.}") String repository) {
		this.repository = Path.of(repository);
	}

	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?> impact(@RequestParam String id) {
		GraphResult result = RepositoryGraph.read(repository);
		if (result.hasErrors()) {
			return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT)
				.body(Map.<String, List<String>>of("errors", result.errors()));
		}
		Optional<Node> source = Impact.find(result.graph(), id).filter(Impact::supports);
		if (source.isEmpty()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
				.body(Map.<String, List<String>>of("errors", List.of("no requirement or file with id: " + id)));
		}
		return ResponseEntity.ok(ImpactJson.write(Impact.of(result.graph(), source.get())));
	}

}
