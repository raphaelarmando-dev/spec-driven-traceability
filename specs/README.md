# Specs

Requirements and tasks for this project, written in Markdown with a YAML front matter. They are the source of truth: code and tests trace back to them. Spec content is written in Portuguese; front matter keys and values are in English.

## Layout

```
specs/
├── requirements/   what the tool must do and why (REQ-xxx)
└── tasks/          units of work that implement requirements (TASK-xxx)
```

One file per item, named `<ID>-<short-slug>.md`, for example `requirements/REQ-001-base-do-projeto.md`.

## IDs

- Requirements: `REQ-001`, `REQ-002`, ...
- Tasks: `TASK-001`, `TASK-002`, ...
- Acceptance criteria: `AC-1`, `AC-2`, ... inside a requirement. Referenced from outside as `REQ-001/AC-1`.
- IDs are never reused or renumbered. A dropped item keeps its ID with status `deprecated` (requirement) or `cancelled` (task).

## Requirement

```yaml
---
id: REQ-001
title: Short title
type: functional            # functional | non-functional
status: draft               # draft | approved | implemented | deprecated
priority: must              # must | should | could
milestone: M0
depends_on: []              # other REQ IDs
---
```

Body sections:

- **Contexto:** the problem and why it matters.
- **Requisito:** what is needed, from the user's point of view.
- **Critérios de aceite:** numbered `AC-n`, each one testable, in the form *Dado / Quando / Então* (Given / When / Then).
- **Fora de escopo:** what this requirement deliberately does not cover.

The criteria heading may also be written in English, `## Acceptance criteria`. `noisy-boy init <folder>` creates an example in English.

## Task

```yaml
---
id: TASK-001
title: Short title
status: todo                # todo | doing | done | blocked | cancelled
implements: [REQ-001]       # requirement IDs
covers: [REQ-001/AC-1]      # acceptance criteria this task makes pass
depends_on: []              # other TASK IDs
milestone: M0
---
```

Body sections:

- **Objetivo:** what changes when the task is done.
- **Plano:** the steps, small enough to review.
- **Testes:** which tests prove each covered criterion.
- **Definição de pronto:** checklist to close the task.

## Lifecycle

1. A requirement is written as `draft` and becomes `approved` after review.
2. Tasks are created from an approved requirement and list the criteria they cover.
3. A task becomes `doing` when its branch is created and `done` when it is merged into `main`.
4. An acceptance criterion is covered when every task that lists it in `covers` is `done` and its tests pass. Several tasks may share a criterion when each one delivers part of it.
5. A requirement becomes `implemented` when all of its acceptance criteria are covered.

## Traceability links

How each edge of the graph `requirement → task → code → test` is recorded:

| Link | Where it is recorded |
|---|---|
| Task → requirement | `implements` and `covers` in the task front matter |
| Task → task | `depends_on` in the task front matter |
| Task → code | The branch name (`type/task-001-...`) and the `Refs: TASK-001` footer of the squash commit on `main`. The files changed by that commit belong to the task. |
| Test → acceptance criterion | A marker with the criterion ID in the test itself (see below) |

Test markers, so a test can be traced to the criterion it proves:

- Java (JUnit): `@Tag("REQ-001/AC-2")` on the test method or class.
- TypeScript (Vitest): the criterion ID in brackets in the test name, for example `it("[REQ-001/AC-1] renders the tool name", ...)`.

Both follow the same pattern (`REQ-\d+/AC-\d+`), so one search finds them in any language.

Drift: when a file linked to a task changes after the last change to that task's spec, the tool will flag it for review.

## Graph format (JSON)

The specs are turned into a graph and written as JSON. This JSON is a contract for scripts, the CI and other tools, so it is versioned and stable.

```json
{
  "schemaVersion": 1,
  "nodes": [
    { "id": "REQ-003", "type": "requirement", "title": "...", "status": "implemented", "file": "specs/requirements/REQ-003-leitura-das-specs.md" },
    { "id": "REQ-003/AC-1", "type": "criterion", "text": "...", "covered": true },
    { "id": "TASK-011", "type": "task", "title": "...", "status": "done", "file": "specs/tasks/TASK-011-leitura-das-specs.md" },
    { "id": "backend/.../SpecReaderTest.java#readsTheSpecs", "type": "test", "title": "readsTheSpecs", "file": "backend/.../SpecReaderTest.java" },
    { "id": "backend/.../SpecReader.java", "type": "file", "file": "backend/.../SpecReader.java" }
  ],
  "edges": [
    { "from": "REQ-003", "to": "REQ-003/AC-1", "type": "has_criterion" },
    { "from": "TASK-011", "to": "REQ-003", "type": "implements" },
    { "from": "TASK-011", "to": "REQ-003/AC-1", "type": "covers" },
    { "from": "TASK-011", "to": "backend/.../SpecReader.java", "type": "changed" },
    { "from": "REQ-003/AC-1", "to": "backend/.../SpecReaderTest.java#readsTheSpecs", "type": "tested_by" },
    { "from": "TASK-012", "to": "TASK-011", "type": "depends_on" }
  ]
}
```

Nodes:

| `type` | Fields |
|---|---|
| `requirement` | `id`, `type`, `title`, `status`, `file` |
| `criterion` | `id` (`REQ-001/AC-1`), `type`, `text`, `covered` |
| `task` | `id`, `type`, `title`, `status`, `file` |
| `test` | `id` (`<file>#<name>`), `type`, `title`, `file` |
| `file` | `id` (the path), `type`, `file` |

Edges (every edge has `from`, `to` and `type`):

| `type` | From → to |
|---|---|
| `has_criterion` | requirement → its acceptance criterion |
| `implements` | task → requirement |
| `covers` | task → acceptance criterion |
| `changed` | task → file changed by one of its commits |
| `tested_by` | acceptance criterion → test with its marker |
| `depends_on` | requirement → requirement, or task → task |

Rules:

- `schemaVersion` is an integer. It goes up only when a change breaks existing readers (a field removed, renamed or with a new meaning). New optional fields keep the same version.
- Fields that do not apply to a node type are left out, never written as `null`.
- `file` is relative to the repository root and always uses `/`.
- `covered` is `true` when at least one task lists the criterion in `covers` and all of them are `done` (cancelled tasks do not count). The tool does not run the tests: a covered criterion with no `tested_by` edge has no test pointing to it.
- Test markers are read from `.java` files under `src/test/` and from `.test.ts(x)` / `.spec.ts(x)` files. Markers inside comments or string literals are ignored, and so are dependency and build folders. A marker that points to an unknown criterion is an error.
- Stable order: each requirement followed by its criteria (`AC-2` before `AC-10`), then the tasks, then the tests, then the files, all by ID. Edges are sorted by `from`, then `type`, then `to`. Two runs over the same specs give the same text, with `\n` line endings on any system.
- Files come from the history of the `main` branch (or `origin/main`): a commit with a `Refs: TASK-xxx` footer links that task to every file it changed. Files that no longer exist are left out. A `Refs:` to an unknown task is a warning on standard error, not a failure. A folder without git gives a graph without files.
- Drift: a `task` node, and the criteria it covers, get an optional `drift` list when code linked to the task changed on `main` after the last commit that changed the task or its requirements. Each entry has `commit`, `date`, `author`, `message` and `files`, newest first. A commit that changes spec and code together is not drift, and neither is one that changes the code of a task together with the spec of another; in Java and TypeScript, a change only in comments or formatting does not count; documentation, images, lock files and shared build or configuration files (`pom.xml`, `package.json`, `application.properties`, `.github/`...) are ignored.
- Proof: when the repository has test reports (Surefire/Failsafe XML in `target/`, or a Vitest JSON report named `vitest-report.json`), each `test` node gets `result` (`passed`, `failed`, `skipped`, `not_run` or `stale`, when the report is older than the last commit of the test file) and each `criterion` node gets `proof` (`proven`: has tests and all passed; `broken`: any failed; otherwise `unproven`).
- Optional fields for opening an item in an editor: `root` (absolute path of the repository that was read) and `line` on each `test` node (line of the criterion marker).
- Edges only connect nodes that exist. A broken reference is reported as a read error, not written as an edge.
- A cycle in `depends_on` (between tasks or between requirements) is a read error that shows the whole cycle, for example `depends_on cycle: TASK-001 -> TASK-002 -> TASK-001`.

## Plan format (JSON)

The `plan` command writes the order in which the tasks can be done and the critical path. Same rules as the graph: versioned, stable order, `\n` line endings.

```json
{
  "schemaVersion": 1,
  "milestone": "M2",
  "order": [
    { "id": "TASK-019", "title": "...", "status": "doing", "milestone": "M2" }
  ],
  "criticalPath": [
    { "id": "TASK-019", "title": "...", "status": "doing", "milestone": "M2" }
  ]
}
```

- `milestone` is present only when the command was run with `--milestone`; then `order` and `criticalPath` only have tasks of that milestone.
- `order` is a topological order: every task comes after the tasks it depends on. Ties go by ID.
- `criticalPath` is the longest chain of dependencies among the tasks that are not `done` or `cancelled`, from the first task to the last. Ties go by ID.

## Impact format (JSON)

The `impact` command and `GET /api/impact?id=...` answer what a change to a requirement or a file affects.

```json
{
  "schemaVersion": 1,
  "id": "REQ-003",
  "type": "requirement",
  "affected": [
    { "id": "TASK-011", "type": "task", "title": "...", "status": "done", "path": ["REQ-003", "TASK-011"] }
  ]
}
```

- `id` is a requirement ID or a file path (with `/`). Any other ID is an error: exit code `2` in the command, `404` in the API.
- From a requirement, the search follows its criteria, the tasks that implement or cover them, their tests and the files they changed.
- From a file, it follows the tasks that changed it, then the criteria and requirements they cover or implement.
- `depends_on` is not followed: the question is what is linked to the item, not what comes after it.
- `path` starts at `id` and ends at the affected item, using the shortest way. Items come in the same order as the graph nodes.

## Agent contract (JSON)

For agent orchestrators (REQ-010). Read-only; every answer has `schemaVersion` (currently 1).

- `GET /api/tasks/ready`: `tasks`, the tasks with status `todo` whose dependencies are all `done` (`id`, `title`, `status`, `file`).
- `GET /api/tasks/{id}/context`: `task`, `requirements`, `criteria` (each with `text`, `covered`, optional `proof` and its `tests`), `dependencies` (each with `done`) and `files`.
- `GET /api/tasks/{id}/verification`: `criteria` (each with `hasTest`, `tests` and optional `proof`), `deliverable` and `missing`, the list of what still blocks the task from being `done` (dependencies not done, criteria without a test, criteria with a failing test).
- An unknown task answers `404`; specs with errors answer `422` with `errors`, like the graph.

## Live events

`GET /api/graph/events` is a Server-Sent Events stream (REQ-009). Each `graph` event is JSON with `schemaVersion` and either `added`, `removed` and `changed` (node IDs) or, when the specs cannot be built into a graph, `errors`. The server waits until the files stop changing before it builds the graph, so a burst of changes gives one event.
