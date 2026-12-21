package io.github.raphaelarmando.noisyboy.live;

import java.nio.file.Path;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

import io.github.raphaelarmando.noisyboy.graph.Graph;
import io.github.raphaelarmando.noisyboy.graph.GraphResult;
import io.github.raphaelarmando.noisyboy.graph.RepositoryGraph;

// Observa a pasta do repositório e, quando algo muda, monta o grafo de novo e avisa o listener (REQ-009).
// Uma rajada de mudanças gera um aviso só: o grafo é montado quando os arquivos ficam parados por "quiet".
public final class LiveGraph implements AutoCloseable {

	private final Path folder;

	private final long quietMillis;

	private final long periodMillis;

	private final Consumer<String> listener;

	private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor(task -> {
		Thread thread = new Thread(task, "live-graph");
		thread.setDaemon(true);
		return thread;
	});

	// Estado usado só pela thread do executor, depois do start
	private Graph baseline;

	private long lastFingerprint;

	private long changedAt;

	private boolean pending;

	public LiveGraph(Path folder, long periodMillis, long quietMillis, Consumer<String> listener) {
		this.folder = folder;
		this.periodMillis = periodMillis;
		this.quietMillis = quietMillis;
		this.listener = listener;
	}

	public void start() {
		executor.execute(() -> {
			GraphResult first = RepositoryGraph.read(folder);
			baseline = first.hasErrors() ? null : first.graph();
			lastFingerprint = Fingerprint.of(folder);
		});
		executor.scheduleWithFixedDelay(this::tick, periodMillis, periodMillis, TimeUnit.MILLISECONDS);
	}

	private void tick() {
		try {
			long now = System.currentTimeMillis();
			long fingerprint = Fingerprint.of(folder);
			if (fingerprint != lastFingerprint) {
				lastFingerprint = fingerprint;
				changedAt = now;
				pending = true;
			}
			else if (pending && now - changedAt >= quietMillis) {
				pending = false;
				rebuild();
			}
		}
		catch (RuntimeException e) {
			// Um ciclo com problema não pode parar a observação
		}
	}

	private void rebuild() {
		GraphResult result = RepositoryGraph.read(folder);
		if (result.hasErrors()) {
			// A spec pode estar no meio da edição: avisa, e o último grafo válido continua valendo
			listener.accept(LiveEvent.errors(result.errors()));
			return;
		}
		GraphDiff diff = baseline == null ? null : GraphDiff.between(baseline, result.graph());
		if (diff == null || !diff.isEmpty()) {
			listener.accept(LiveEvent.changed(diff));
		}
		baseline = result.graph();
	}

	@Override
	public void close() {
		executor.shutdownNow();
	}

}
