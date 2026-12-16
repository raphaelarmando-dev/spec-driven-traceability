<h1 align="center">NOISY BOY</h1>

<p align="center">
  <img src="docs/images/home.png" alt="Noisy Boy home screen: a sci-fi HUD in blue with a blueprint of the traceability chain (requirement, task, test, file), a radar, the name in yellow LED lettering, Japanese words in yellow, purple frame lines and the live counts of the repository" width="760">
</p>

<p align="center">
  <strong>Spec-driven development with a traceability graph and drift warnings.</strong>
</p>

<p align="center">
  <a href="https://github.com/raphaelarmando-dev/spec-driven-traceability/actions/workflows/ci.yml"><img src="https://github.com/raphaelarmando-dev/spec-driven-traceability/actions/workflows/ci.yml/badge.svg?branch=main" alt="CI status on main"></a>
</p>

---

Noisy Boy is a local tool for teams that write requirements and tasks as Markdown files in git. It reads those specs, links each requirement to its tasks, code and tests, and warns when code changed after the spec it came from (drift).

The repository is named `spec-driven-traceability`; **Noisy Boy** is the name of the tool.

## Status

Pre-alpha. The graph (M1) and most of the check (M2) work. Today the project has:

- a `graph` command that reads the specs of a repository and prints the traceability graph as JSON, including which tests prove each acceptance criterion and which files each task changed;
- a `plan` command with the order of the tasks and the critical path of a milestone;
- an `impact` command (and `GET /api/impact`) that shows what a change to a requirement or a file affects;
- a traceability screen in the app: a tree per requirement, like `tree` in a terminal, showing which criteria are covered and the tasks, tests and files behind each one;
- a Spring Boot backend with the same graph at `GET /api/graph` and a status endpoint (`GET /api/status`);
- a React frontend with the Noisy Boy home screen, served by the backend from a single jar;
- tests for both sides, local git hooks, and a CI that lints, scans for secrets, builds and tests every push.

It also detects drift from the git history, proves criteria with the test reports, shows both on screen with a link to open each item in the editor, and has `init` and `check` commands. The interface is in English or Portuguese.

## How it will work

Specs live in `specs/` and are the source of truth (no database):

```
specs/
├── requirements/   what the tool must do and why (REQ-001, REQ-002, ...)
└── tasks/          units of work that implement requirements (TASK-001, ...)
```

Each file has a YAML front matter with its ID, status and links. Code and tests point back to the specs:

| Link | How it is recorded |
|---|---|
| Requirement → task | `implements` and `covers` in the task front matter |
| Task → code | the branch name and the `Refs: TASK-001` footer of the commit |
| Requirement → test | `@Tag("REQ-001/AC-1")` in JUnit, `[REQ-001/AC-1]` in Vitest test names |

The full format is in [`specs/README.md`](specs/README.md).

## Run it

You need [mise](https://mise.jdx.dev/) to install the pinned tool versions (Java 25 and Node 26, see `mise.toml`), or the same versions installed by hand.

```
mise install
cd backend
./mvnw verify
java -jar target/noisy-boy-0.1.0-SNAPSHOT.jar
```

Then open http://localhost:8080 and click **Graph** to see the traceability tree. On Windows, use `mvnw.cmd` instead of `./mvnw`.

The app shows the repository of the folder it was started from. To show another one, add `--noisy-boy.repository=<folder>`.

The server only accepts connections from your own machine, because the API exposes the content of your specs. To open it to your network, add `--server.address=0.0.0.0`.

`./mvnw verify` downloads Node into `frontend/node/`, builds the frontend, runs the linters and every test, and packs everything into one jar.

### Print the graph

From `backend/`, point the `graph` command at any repository that has a `specs/` folder (`..` is this one):

```
java -jar target/noisy-boy-0.1.0-SNAPSHOT.jar graph ..
```

It prints the JSON and exits without starting the web server. If a spec has a problem, it prints every error to standard error instead of the JSON. Exit codes: `0` success, `1` errors in the specs, `2` wrong usage. The format is described in [`specs/README.md`](specs/README.md#graph-format-json).

### Start in another project

The `init` command creates `specs/` with an example requirement and task, and never overwrites anything:

```
java -jar target/noisy-boy-0.1.0-SNAPSHOT.jar init <folder>
```

### Check for drift and broken criteria

The `check` command lists code that changed after its spec and criteria with failing tests, and exits with `1` when there is any, so a CI can block the merge. Run it after the tests, so it can read their reports:

```
java -jar target/noisy-boy-0.1.0-SNAPSHOT.jar check ..
```

### Plan the work

The `plan` command orders the tasks so each one comes after its dependencies, and shows the critical path: the longest chain of open tasks, the one that holds the milestone back.

```
java -jar target/noisy-boy-0.1.0-SNAPSHOT.jar plan .. --milestone M2
```

### See what a change affects

The `impact` command takes a requirement ID or a file and lists everything linked to it, with the path that links each item. The app serves the same answer at `GET /api/impact?id=...`.

```
java -jar target/noisy-boy-0.1.0-SNAPSHOT.jar impact .. REQ-013
```

The format is described in [`specs/README.md`](specs/README.md#impact-format-json).

A cycle in `depends_on` (A needs B, B needs A) is an error in every command, with the whole cycle in the message. The format is described in [`specs/README.md`](specs/README.md#plan-format-json).

## Develop

| Where | Command | What it does |
|---|---|---|
| `backend/` | `./mvnw test` | Java tests (Spotless checks the formatting first) |
| `backend/` | `./mvnw spotless:apply` | fixes Java formatting |
| `frontend/` | `npm install` | installs the dependencies |
| `frontend/` | `npm run dev` | dev server with hot reload |
| `frontend/` | `npm test` | Vitest tests |
| `frontend/` | `npm run lint` | oxlint, warnings count as errors |

Enable the local git hooks once per clone:

```
git config core.hooksPath .githooks
```

`pre-commit` runs the lint and the unit tests; `pre-push` runs the full build. Details are in [CONTRIBUTING.md](CONTRIBUTING.md).

## Roadmap

- **M0, project base:** backend, frontend, single jar, hooks and CI. Done.
- **M1, the graph:** specs become nodes and edges, first as JSON on the command line, then on screen, with a link to open each item in the editor.
- **M2, the check:** the tool finds problems on its own: drift between specs and code from the git history, criteria proven (or broken) by real test results, and the impact of a change. A `check` command, a Docker image and a GitHub Action fail a build on them.
- **M3, live and agents:** the graph updates by itself, links reach classes and methods, and a versioned JSON contract lets an agent orchestrator ask what a task needs and whether it was delivered.

## Contributing and security

- How to contribute: [CONTRIBUTING.md](CONTRIBUTING.md)
- How to report a vulnerability: [SECURITY.md](SECURITY.md)

## License

[Apache License 2.0](LICENSE).

## Disclaimer

Noisy Boy is an independent open-source project. It is not affiliated with, endorsed by or sponsored by Real Steel or its rights holders.
