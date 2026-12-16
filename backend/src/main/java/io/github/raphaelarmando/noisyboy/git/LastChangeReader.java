package io.github.raphaelarmando.noisyboy.git;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.eclipse.jgit.diff.DiffEntry;
import org.eclipse.jgit.diff.DiffFormatter;
import org.eclipse.jgit.lib.ObjectId;
import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.revwalk.RevCommit;
import org.eclipse.jgit.revwalk.RevWalk;
import org.eclipse.jgit.storage.file.FileRepositoryBuilder;
import org.eclipse.jgit.util.io.NullOutputStream;

// Quando cada arquivo mudou pela última vez num commit da branch atual
public final class LastChangeReader {

	public Map<String, Instant> read(Path root, Set<String> files) {
		Map<String, Instant> found = new HashMap<>();
		if (files.isEmpty() || !Files.exists(root.resolve(".git"))) {
			return found;
		}
		try (Repository repository = new FileRepositoryBuilder().findGitDir(root.toAbsolutePath().toFile()).build();
				RevWalk walk = new RevWalk(repository);
				DiffFormatter diff = new DiffFormatter(NullOutputStream.INSTANCE)) {
			ObjectId head = repository.resolve("HEAD");
			if (head == null) {
				return found;
			}
			diff.setRepository(repository);
			walk.setFirstParent(true);
			walk.markStart(walk.parseCommit(head));
			Set<String> missing = new HashSet<>(files);
			for (RevCommit commit : walk) {
				if (missing.isEmpty() || commit.getParentCount() == 0) {
					break;
				}
				try (RevWalk parents = new RevWalk(repository)) {
					for (DiffEntry entry : diff.scan(parents.parseCommit(commit.getParent(0)).getTree(),
							commit.getTree())) {
						if (missing.remove(entry.getNewPath())) {
							found.put(entry.getNewPath(), commit.getCommitterIdent().getWhenAsInstant());
						}
					}
				}
			}
		}
		catch (IOException e) {
			// Sem histórico não há como dizer se o relatório é antigo
			return found;
		}
		return found;
	}

}
