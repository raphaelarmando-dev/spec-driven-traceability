---
id: TASK-028
title: Contexto e tarefas prontas para agentes
status: done
implements: [REQ-010]
covers: [REQ-010/AC-1, REQ-010/AC-3, REQ-010/AC-4]
depends_on: [TASK-026]
milestone: M3
---

## Objetivo

Um orquestrador de agentes recebe, por JSON versionado, tudo o que uma tarefa precisa e a lista do que já pode começar.

## Plano

1. `GET /api/tasks/{id}/context`: tarefa, requisitos, critérios com os testes, dependências, arquivos.
2. `GET /api/tasks/ready`: tarefas `todo` com todas as dependências `done`.
3. Todo JSON do contrato traz `schemaVersion`.

## Testes

- Contexto completo, só as tarefas prontas e o `schemaVersion` nas respostas.

## Definição de pronto

- [x] Merge na `main` com `Refs: TASK-028`.
