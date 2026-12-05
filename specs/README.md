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
