<h1 align="center">NOISY BOY</h1>

<p align="center">
  <img src="docs/images/home.png" alt="Noisy Boy home screen: the name in yellow LED lettering over a dark blue and violet background, with the Japanese words for specification, tracking and verification on the left" width="760">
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

Pre-alpha, milestone M0 (project base). Today the project has:

- a Spring Boot backend with a status endpoint (`GET /api/status`);
- a React frontend with the Noisy Boy home screen, served by the backend from a single jar;
- tests for both sides, local git hooks, and a CI that lints, scans for secrets, builds and tests every push.

The traceability graph and the drift check are **not built yet**. They are the next milestones.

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

Then open http://localhost:8080. On Windows, use `mvnw.cmd` instead of `./mvnw`.

`./mvnw verify` downloads Node into `frontend/node/`, builds the frontend, runs the linters and every test, and packs everything into one jar.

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

- **M0, project base:** backend, frontend, single jar, hooks and CI. This is what exists today.
- **M1, the graph:** specs become nodes and edges, first as JSON on the command line, then on screen.
- **M2, the check:** a `check` command, a Docker image and a GitHub Action to fail a build on drift.

## Contributing and security

- How to contribute: [CONTRIBUTING.md](CONTRIBUTING.md)
- How to report a vulnerability: [SECURITY.md](SECURITY.md)

## License

[Apache License 2.0](LICENSE).

## Disclaimer

Noisy Boy is an independent open-source project. It is not affiliated with, endorsed by or sponsored by Real Steel or its rights holders.
