package io.github.raphaelarmando.noisyboy.api;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import io.github.raphaelarmando.noisyboy.graph.GraphJson;
import io.github.raphaelarmando.noisyboy.graph.GraphResult;
import io.github.raphaelarmando.noisyboy.graph.RepositoryGraph;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Grafo do repositório para a tela. Lido de novo a cada chamada: as specs mudam enquanto o app está aberto.
@RestController
@RequestMapping("/api/graph")
public class GraphController {

	private final Path repository;

	// Pasta do repositório: por padrão, a pasta onde o app foi aberto.
	// Chega como texto: o Spring converteria direto para Path como recurso web, e lá ".." é bloqueado.
	public GraphController(@Value("${noisy-boy.repository:.}") String repository) {
		this.repository = Path.of(repository);
	}

	// O texto sai do mesmo GraphJson do comando "graph", então o JSON é o mesmo, byte a byte
	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?> graph() {
		GraphResult result = RepositoryGraph.read(repository);
		if (result.hasErrors()) {
			// 422: o pedido está certo, mas as specs do repositório não formam um grafo válido
			return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT)
				.body(Map.<String, List<String>>of("errors", result.errors()));
		}
		return ResponseEntity.ok(GraphJson.write(result.graph()));
	}

}
