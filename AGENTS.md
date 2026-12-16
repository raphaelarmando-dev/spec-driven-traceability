# AGENTS.md

Instructions for AI coding agents (and humans) working on this repository.

## Project

**spec-driven-traceability** (internal codename: *Noisy Boy*) is a local desktop tool for spec-driven development. It reads requirements and tasks written in Markdown inside a git repository, builds a traceability graph (requirement → task → code → test) and warns when code changed after its spec (drift).

- Status: pre-alpha. Milestone M0 (project base) is done: backend, frontend, single jar, git hooks, CI, README and community files. Milestone M1 (traceability graph) is in progress: the `graph` command prints the specs as a graph in a versioned JSON format; tests are linked to acceptance criteria and files to tasks (through the git history); the app shows it as a tree per requirement (`GET /api/graph`). The UI has a blue HUD look: a home screen with live repository counts and the traceability tree (REQ-002).
- Source of truth: Markdown files in git. No database; the index lives in memory.
- AI stays out of the tool: Noisy Boy is the source of truth and the checker. An agent orchestrator (M3) talks to it through a versioned JSON contract (REQ-010). Do not add AI model calls or API keys.

## Tech stack

- Backend: Java 25 (Temurin), Spring Boot, Maven Wrapper. CommonMark, YAML front matter, JGit.
- Frontend: React, TypeScript, Vite. No UI or graph libraries: the traceability tree is plain React.
- Tests: JUnit and AssertJ; Vitest and Testing Library; Playwright for end-to-end tests (later).
- Tool versions are pinned in `mise.toml`.
- Distribution: executable jar and a Windows app image built with `jpackage`. The UI opens in a browser window in app mode.

## Repository layout

Update this section whenever the layout changes.

```
README.md, CONTRIBUTING.md, SECURITY.md  public project docs
docs/images/       images used by the README
specs/              requirements and tasks (see specs/README.md)
backend/            Spring Boot application; `spec` reads specs/, `marker` finds the criterion IDs in tests, `git` reads which files each task changed and finds drift, `proof` reads the test reports, `graph` builds the graph and its JSON, `plan` orders the tasks, finds the critical path and the impact of a change, `cli` is the command line (all pure Java, no Spring); `api` holds the REST controllers for the graph
frontend/           React application; `src/home/` is the home screen, `src/graph/` is the traceability screen
.githooks/          local git hooks: pre-commit and pre-push (see "Git hooks")
.github/workflows/  CI (ci.yml: secret scan, lint, build, tests) and, later, release pipelines
.github/dependabot.yml  weekly dependency updates (Maven, npm, GitHub Actions)
```

## Commands

Run from the `backend/` folder (on Windows, use `mvnw.cmd` instead of `./mvnw`):

| Command | What it does |
|---|---|
| `./mvnw verify` | Build the frontend, compile, run all tests (backend and frontend) and build the jar |
| `./mvnw test` | Run the tests only (Spotless checks the Java formatting first) |
| `./mvnw spotless:apply` | Fix Java formatting (imports, trailing whitespace, final newline) |
| `./mvnw test -Dgroups='!integration' -Dskip.installnodenpm -Dskip.npm` | Run only the unit tests (what `pre-commit` runs): skips tests tagged `integration` and the Node steps |
| `java -jar target/noisy-boy-<version>.jar` | Start the application (UI at http://localhost:8080, API under `/api`). It shows the repository of the current folder; `--noisy-boy.repository=<folder>` picks another. Listens on `127.0.0.1` only |
| `java -jar target/noisy-boy-<version>.jar graph <folder>` | Print the traceability graph of a repository as JSON and exit (0 success, 1 spec errors, 2 wrong usage) |
| `java -jar target/noisy-boy-<version>.jar init <folder>` | Create `specs/` with an example requirement and task, without overwriting |
| `java -jar target/noisy-boy-<version>.jar check <folder>` | List drift and broken criteria; exit 1 when there is any (for CI) |
| `java -jar target/noisy-boy-<version>.jar plan <folder> [--milestone M2]` | Print the order of the tasks and the critical path as JSON and exit (same exit codes) |
| `java -jar target/noisy-boy-<version>.jar impact <folder> <requirement-id \| file>` | Print what a change to a requirement or file affects, as JSON (same exit codes) |

The Maven build downloads Node into `frontend/node/` (ignored by git) and copies `frontend/dist` into the jar.

Run from the `frontend/` folder (packages come from the public npm registry, set in `frontend/.npmrc`):

| Command | What it does |
|---|---|
| `npm install` | Install dependencies |
| `npm run dev` | Start the dev server with hot reload |
| `npm run build` | Type-check and build into `dist/` |
| `npm test` | Run the tests once (Vitest) |
| `npm run lint` | Run the linter (oxlint, warnings count as errors) |

## Git hooks

The hooks live in `.githooks/` and are plain `sh` scripts (they run in Git Bash on Windows, no extra tools). Enable them once per clone:

```
git config core.hooksPath .githooks
```

| Hook | Runs | Blocks when |
|---|---|---|
| `pre-commit` | Spotless and backend unit tests, frontend lint and all frontend tests (about 25 s) | any of them fails |
| `pre-push` | `./mvnw verify` in `backend/`: both linters, frontend build, every test and the jar | the build, a linter or any test fails |

- Every backend test that starts Spring (`@SpringBootTest`) carries `@Tag("integration")`. Tests without that tag count as unit tests and run on `pre-commit`.
- The hooks test the files on disk, not only what is staged. Unstaged changes take part in the run.
- `git commit --no-verify` and `git push --no-verify` skip the hooks. They are a local safety net, not a gate: the CI is the one that cannot be skipped.

## How work is done (spec-driven)

1. Every change starts from a task in `specs/`. If there is no task for it, write or update the spec first.
2. One branch per task: `type/task-id-short-description`.
3. Code and tests reference the IDs of their task and requirement, as defined in `specs/README.md`.
4. Tests are written together with the feature. A commit only happens with the test suite passing.
5. When the work is done, update the task status in its front matter.

## Git conventions

- Conventional Commits in English, with a `Refs: <task-id>` footer.
- No direct commits to `main`. Each slice goes in through a pull request, squash-merged into `main` as a single commit.
- The PR title is the commit subject (Conventional Commits) and the PR body is the commit body: What changed / Why / How to test / `Refs: <task-id>`.
- Single maintainer: no required reviewers. The CI must be green before the merge.
- No `Co-Authored-By` trailers.
- SemVer tags: `vMAJOR.MINOR.PATCH`.
- LF line endings, enforced by `.gitattributes`.

## Code style

- Short `//` comments that name the thing or briefly explain it. Portuguese or English.
- No decorative comments, humor or emoji. Do not restate what the code already says.

## Boundaries

- Never commit secrets, keys, tokens or personal email addresses.
- Ask the maintainer before: adding a dependency, changing the folder structure or an architecture decision, creating or changing CI workflows, and any action on the remote repository or on git history.
- Never delete or weaken a test to make the suite pass.
