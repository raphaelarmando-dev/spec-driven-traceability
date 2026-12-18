---
id: TASK-029
title: Verificação da entrega de uma tarefa
status: done
implements: [REQ-010]
covers: [REQ-010/AC-2]
depends_on: [TASK-028]
milestone: M3
---

## Objetivo

O orquestrador pergunta se uma tarefa entregou e recebe o que ainda falta.

## Plano

1. `GET /api/tasks/{id}/verification`: por critério coberto, se há teste com o marcador, e a lista `missing`.
2. Falta: dependência que não está `done`, critério sem teste e critério com teste falhando.

## Testes

- Entrega completa passa; dependência aberta e critério sem teste aparecem em `missing`.

## Definição de pronto

- [x] Merge na `main` com `Refs: TASK-029`.
