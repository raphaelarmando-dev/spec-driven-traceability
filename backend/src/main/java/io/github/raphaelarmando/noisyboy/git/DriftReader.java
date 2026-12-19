package io.github.raphaelarmando.noisyboy.git;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.eclipse.jgit.diff.DiffEntry;
import org.eclipse.jgit.diff.DiffFormatter;
import org.eclipse.jgit.lib.ObjectId;
import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.revwalk.RevCommit;
import org.eclipse.jgit.revwalk.RevWalk;
import org.eclipse.jgit.storage.file.FileRepositoryBuilder;
import org.eclipse.jgit.util.io.NullOutputStream;

// Drift: código de uma tarefa que mudou depois da última mudança nas specs dela.
// Commits que mexem em qualquer spec não contam: são entregas de tarefas. Anda pela main do commit mais novo para o mais antigo. Cada tarefa junta os commits que mudaram o
// código dela até encontrar um que mudou a spec; ali a busca dela termina.
public final class DriftReader {

	private static final List<String> MAIN_BRANCHES = List.of("refs/heads/main", "refs/remotes/origin/main");

	public Map<String, List<DriftCommit>> read(Path root, List<TaskFiles> tasks) {
		if (tasks.isEmpty() || !Files.exists(root.resolve(".git"))) {
			return Map.of();
		}
		try (Repository repository = new FileRepositoryBuilder().findGitDir(root.toAbsolutePath().toFile()).build()) {
			for (String branch : MAIN_BRANCHES) {
				ObjectId main = repository.resolve(branch);
				if (main != null) {
					return walk(repository, main, tasks);
				}
			}
			return Map.of();
		}
		catch (IOException e) {
			// O GitHistoryReader já avisa quando o histórico não pode ser lido
			return Map.of();
		}
	}

	private static Map<String, List<DriftCommit>> walk(Repository repository, ObjectId main, List<TaskFiles> tasks)
			throws IOException {
		Set<ObjectId> shallow = repository.getObjectDatabase().getShallowCommits();
		List<TaskFiles> open = new ArrayList<>(tasks);
		Map<String, List<DriftCommit>> pending = new HashMap<>();
		Map<String, List<DriftCommit>> found = new TreeMap<>();

		try (RevWalk walk = new RevWalk(repository);
				DiffFormatter diff = new DiffFormatter(NullOutputStream.INSTANCE)) {
			diff.setRepository(repository);
			walk.setFirstParent(true);
			walk.markStart(walk.parseCommit(main));
			for (RevCommit commit : walk) {
				// Na borda de um clone raso não há com o que comparar: o que sobrou fica sem resposta
				if (open.isEmpty() || shallow.contains(commit) || commit.getParentCount() == 0) {
					break;
				}
				List<DiffEntry> entries = entries(repository, diff, commit);
				// Commit que também mexe em alguma spec entrega outra tarefa: o código mudou com spec, não à toa
				boolean specDriven = entries.stream().anyMatch(entry -> path(entry).startsWith("specs/"));
				Map<String, Boolean> meaningful = new HashMap<>();
				for (var iterator = open.iterator(); iterator.hasNext();) {
					TaskFiles task = iterator.next();
					if (entries.stream().anyMatch(entry -> touches(entry, task.specs()))) {
						iterator.remove();
						List<DriftCommit> commits = pending.get(task.taskId());
						if (commits != null) {
							found.put(task.taskId(), List.copyOf(commits));
						}
						continue;
					}
					if (specDriven) {
						continue;
					}
					List<String> changed = new ArrayList<>();
					for (DiffEntry entry : entries) {
						if (touches(entry, task.code())) {
							String file = path(entry);
							if (!meaningful.containsKey(file)) {
								meaningful.put(file, isMeaningful(repository, entry));
							}
							if (meaningful.get(file)) {
								changed.add(file);
							}
						}
					}
					if (!changed.isEmpty()) {
						pending.computeIfAbsent(task.taskId(), key -> new ArrayList<>())
							.add(describe(commit, changed));
					}
				}
			}
		}
		return found;
	}

	private static List<DiffEntry> entries(Repository repository, DiffFormatter diff, RevCommit commit)
			throws IOException {
		try (RevWalk parents = new RevWalk(repository)) {
			RevCommit parent = parents.parseCommit(commit.getParent(0));
			return diff.scan(parent.getTree(), commit.getTree());
		}
	}

	private static String path(DiffEntry entry) {
		return entry.getChangeType() == DiffEntry.ChangeType.DELETE ? entry.getOldPath() : entry.getNewPath();
	}

	private static boolean touches(DiffEntry entry, Set<String> files) {
		return files.contains(path(entry));
	}

	// Em Java e TypeScript, mudar só comentário ou formatação não conta
	private static boolean isMeaningful(Repository repository, DiffEntry entry) throws IOException {
		if (entry.getChangeType() != DiffEntry.ChangeType.MODIFY || !SourceNormalizer.supports(path(entry))) {
			return true;
		}
		String before = SourceNormalizer.normalize(content(repository, entry.getOldId().toObjectId()));
		String after = SourceNormalizer.normalize(content(repository, entry.getNewId().toObjectId()));
		return !before.equals(after);
	}

	private static String content(Repository repository, ObjectId id) throws IOException {
		return new String(repository.open(id).getBytes(), StandardCharsets.UTF_8);
	}

	private static DriftCommit describe(RevCommit commit, List<String> files) {
		var author = commit.getAuthorIdent();
		return new DriftCommit(commit.abbreviate(7).name(),
				author.getWhenAsInstant().truncatedTo(ChronoUnit.SECONDS).toString(), author.getName(),
				commit.getShortMessage(), files.stream().sorted().toList());
	}

}
