package io.github.raphaelarmando.noisyboy.api;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import io.github.raphaelarmando.noisyboy.live.LiveGraph;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.SmartLifecycle;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

// Avisa quem estiver ouvindo quando o grafo muda (Server-Sent Events). A observação da pasta só
// começa na primeira conexão, então o app sem tela aberta não gasta nada.
@RestController
@RequestMapping("/api/graph/events")
public class LiveGraphController implements SmartLifecycle {

	private final Path repository;

	private final List<SseEmitter> listeners = new CopyOnWriteArrayList<>();

	private LiveGraph live;

	private volatile boolean running;

	public LiveGraphController(@Value("${noisy-boy.repository:.}") String repository) {
		this.repository = Path.of(repository);
	}

	@GetMapping(produces = MediaType.TEXT_EVENT_STREAM_VALUE)
	public synchronized SseEmitter events() {
		SseEmitter emitter = new SseEmitter(0L);
		listeners.add(emitter);
		emitter.onCompletion(() -> listeners.remove(emitter));
		emitter.onTimeout(() -> listeners.remove(emitter));
		emitter.onError(error -> listeners.remove(emitter));
		try {
			// Sem enviar nada, os cabeçalhos HTTP só sairiam no primeiro evento e o cliente ficaria esperando
			emitter.send(SseEmitter.event().comment("connected"));
		}
		catch (IOException e) {
			listeners.remove(emitter);
		}
		if (live == null) {
			live = new LiveGraph(repository, 250, 400, this::publish);
			live.start();
		}
		return emitter;
	}

	private void publish(String json) {
		for (SseEmitter emitter : listeners) {
			try {
				emitter.send(SseEmitter.event().name("graph").data(json));
			}
			catch (IOException | IllegalStateException e) {
				listeners.remove(emitter);
			}
		}
	}

	// Para antes do servidor web: com conexões de eventos abertas ele demoraria 30 segundos para desligar
	@Override
	public void start() {
		running = true;
	}

	@Override
	public void stop() {
		running = false;
		if (live != null) {
			live.close();
		}
		listeners.forEach(SseEmitter::complete);
	}

	@Override
	public boolean isRunning() {
		return running;
	}

	@Override
	public int getPhase() {
		return Integer.MAX_VALUE - 10;
	}

}
