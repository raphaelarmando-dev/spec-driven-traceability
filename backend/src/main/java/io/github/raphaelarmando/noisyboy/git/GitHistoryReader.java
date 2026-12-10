package io.github.raphaelarmando.noisyboy.git;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.eclipse.jgit.diff.DiffEntry;
import org.eclipse.jgit.diff.DiffFormatter;
import org.eclipse.jgit.lib.ObjectId;
import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.revwalk.RevCommit;
import org.eclipse.jgit.revwalk.RevWalk;
import org.eclipse.jgit.storage.file.FileRepositoryBuilder;
import org.eclipse.jgit.treewalk.AbstractTreeIterator;
import org.eclipse.jgit.treewalk.CanonicalTreeParser;
import org.eclipse.jgit.treewalk.EmptyTreeIterator;
import org.eclipse.jgit.treewalk.TreeWalk;
import org.eclipse.jgit.util.io.NullOutputStream;

// Lê os commits da main e liga cada arquivo alterado às tarefas citadas no rodapé "Refs:"
public final class GitHistoryReader {

	// A segunda é usada quando só existe a cópia remota, como no checkout do CI
	private static final List<String> MAIN_BRANCHES = List.of("refs/heads/main", "refs/remotes/origin/main");

	private static final Pattern TASK_ID = Pattern.compile("\\bTASK-\\d+\\b");

	public History read(Path root, Set<String> knownTasks) {
		// Só a própria pasta: sem isto, o JGit subiria até achar o repositório de um diretório pai
		if (!Files.exists(root.resolve(".git"))) {
			return History.empty();
		}
		try (Repository repository = new FileRepositoryBuilder().findGitDir(root.toAbsolutePath().toFile()).build()) {
			ObjectId main = findMain(repository);
			if (main == null) {
				return new History(List.of(), List.of("git: branch 'main' not found, files were not linked"));
			}
			return walk(repository, main, knownTasks);
		}
		catch (IOException e) {
			return new History(List.of(), List.of("git: could not read the history: " + e.getMessage()));
		}
	}

	private static ObjectId findMain(Repository repository) throws IOException {
		for (String branch : MAIN_BRANCHES) {
			ObjectId id = repository.resolve(branch);
			if (id != null) {
				return id;
			}
		}
		return null;
	}

	private static History walk(Repository repository, ObjectId main, Set<String> knownTasks) throws IOException {
		Set<FileChange> changes = new LinkedHashSet<>();
		List<String> warnings = new ArrayList<>();
		// Em um clone raso, os commits da borda não têm o pai para comparar
		Set<ObjectId> shallow = repository.getObjectDatabase().getShallowCommits();

		try (RevWalk walk = new RevWalk(repository);
				DiffFormatter diff = new DiffFormatter(NullOutputStream.INSTANCE)) {
			diff.setRepository(repository);
			RevCommit tip = walk.parseCommit(main);
			walk.markStart(tip);
			for (RevCommit commit : walk) {
				Set<String> tasks = referencedTasks(commit);
				if (tasks.isEmpty()) {
					continue;
				}
				String shortId = commit.abbreviate(7).name();
				tasks.stream()
					.filter(task -> !knownTasks.contains(task))
					.forEach(task -> warnings
						.add("git: commit " + shortId + " refers to unknown task '" + task + "'"));
				tasks.retainAll(knownTasks);
				if (tasks.isEmpty()) {
					continue;
				}
				if (shallow.contains(commit)) {
					warnings.add("git: commit " + shortId + " skipped, the history is incomplete (shallow clone)");
					continue;
				}
				for (String file : changedFiles(repository, diff, commit)) {
					if (existsIn(repository, tip, file)) {
						tasks.forEach(task -> changes.add(new FileChange(task, file)));
					}
				}
			}
		}
		return new History(List.copyOf(changes), warnings);
	}

	// "Refs: TASK-001, TASK-002" no rodapé do commit
	private static Set<String> referencedTasks(RevCommit commit) {
		Set<String> tasks = new LinkedHashSet<>();
		for (String value : commit.getFooterLines("Refs")) {
			Matcher matcher = TASK_ID.matcher(value);
			while (matcher.find()) {
				tasks.add(matcher.group());
			}
		}
		return tasks;
	}

	// Compara o commit com o primeiro pai; o primeiro commit do repositório é comparado com nada
	private static List<String> changedFiles(Repository repository, DiffFormatter diff, RevCommit commit)
			throws IOException {
		try (RevWalk parents = new RevWalk(repository)) {
			AbstractTreeIterator before = commit.getParentCount() == 0 ? new EmptyTreeIterator()
					: tree(repository, parents.parseCommit(commit.getParent(0)));
			return diff.scan(before, tree(repository, commit))
				.stream()
				.filter(entry -> entry.getChangeType() != DiffEntry.ChangeType.DELETE)
				.map(DiffEntry::getNewPath)
				.toList();
		}
	}

	private static CanonicalTreeParser tree(Repository repository, RevCommit commit) throws IOException {
		try (var reader = repository.newObjectReader()) {
			return new CanonicalTreeParser(null, reader, commit.getTree());
		}
	}

	// Arquivo que foi apagado depois não entra no grafo
	private static boolean existsIn(Repository repository, RevCommit commit, String file) throws IOException {
		try (TreeWalk found = TreeWalk.forPath(repository, file, commit.getTree())) {
			return found != null;
		}
	}

}
