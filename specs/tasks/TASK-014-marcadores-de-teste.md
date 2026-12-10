---
id: TASK-014
title: Ligação com os testes pelos marcadores
status: doing
implements: [REQ-005]
covers: [REQ-005/AC-1, REQ-005/AC-2, REQ-005/AC-3]
depends_on: [TASK-012]
milestone: M1
---

## Objetivo

O grafo ganha nós de teste, ligados aos critérios pelos marcadores, e o estado de cobertura de cada critério.

## Plano

1. Procurar `@Tag("REQ-x/AC-n")` nos testes Java e `[REQ-x/AC-n]` nos testes Vitest.
2. Criar nós `test` e arestas `tested_by`.
3. Calcular a cobertura de cada critério pela regra do `specs/README.md`.

## Testes

- Testes com arquivos de exemplo em Java e TypeScript (AC-1).
- Marcador para critério inexistente gera erro (AC-2).
- Critério com todas as tarefas `done` aparece coberto; com uma tarefa pendente, não (AC-3).

## Definição de pronto

- [ ] Merge na `main` com `Refs: TASK-014`.
