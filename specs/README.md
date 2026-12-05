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
4. A requirement becomes `implemented` when every acceptance criterion is covered by a `done` task with passing tests.
