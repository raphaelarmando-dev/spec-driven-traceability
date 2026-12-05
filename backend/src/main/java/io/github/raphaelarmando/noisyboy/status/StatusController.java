package io.github.raphaelarmando.noisyboy.status;

import org.springframework.boot.info.BuildProperties;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Informa que a aplicação está no ar e qual versão está rodando
@RestController
@RequestMapping("/api/status")
public class StatusController {

	private final BuildProperties buildProperties;

	// Injeção pelo construtor
	public StatusController(BuildProperties buildProperties) {
		this.buildProperties = buildProperties;
	}

	@GetMapping
	public StatusResponse status() {
		return new StatusResponse(buildProperties.getName(), buildProperties.getVersion());
	}

}
